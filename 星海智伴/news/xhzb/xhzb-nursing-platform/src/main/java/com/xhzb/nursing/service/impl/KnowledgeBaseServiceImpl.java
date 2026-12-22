package com.xhzb.nursing.service.impl;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.xhzb.common.exception.ServiceException;
import com.xhzb.common.utils.DateUtils;
import com.xhzb.oss.client.OSSAliyunFileStorageService;
import com.xhzb.nursing.constants.KnowledgeBaseConstants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.ExtractedTextFormatter;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.stereotype.Service;
import com.xhzb.nursing.mapper.KnowledgeBaseMapper;
import com.xhzb.nursing.mapper.KnowledgeChunkMapper;
import com.xhzb.nursing.domain.KnowledgeBase;
import com.xhzb.nursing.domain.KnowledgeChunk;
import com.xhzb.nursing.service.IKnowledgeBaseService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * 知识库Service业务层处理
 * <p>
 * 第一周改造要点：
 * 1. 新增知识库时“先落库拿到主键，再切片写入向量库”，保证数据库记录与向量切片使用同一个 knowledgeId；
 * 2. 每个切片注入 knowledgeId / title / category / source / chunkIndex 元数据，为后续过滤检索与引用溯源做准备；
 * 3. 删除知识库时按 metadata.knowledgeId 过滤删除向量，不再依赖把切片 id 列表塞进 remark 字段；
 * 4. 向量入库失败时回滚数据库记录，避免“有记录无向量”的不一致状态。
 *
 * @author ruoyi
 * @date 2026-11-08
 */
@Slf4j
@Service
public class KnowledgeBaseServiceImpl extends ServiceImpl<KnowledgeBaseMapper, KnowledgeBase> implements IKnowledgeBaseService
{
    @Autowired
    private KnowledgeBaseMapper knowledgeBaseMapper;
    @Autowired
    private KnowledgeChunkMapper knowledgeChunkMapper;
    @Autowired
    private OSSAliyunFileStorageService aliyunFileStorageService;
    @Autowired
    private VectorStore vectorStore;

    /**
     * 查询知识库
     * 
     * @param id 知识库主键
     * @return 知识库
     */
    @Override
    public KnowledgeBase selectKnowledgeBaseById(Long id)
    {
        return getById(id);
    }

    /**
     * 查询知识库列表
     * 
     * @param knowledgeBase 知识库
     * @return 知识库
     */
    @Override
    public List<KnowledgeBase> selectKnowledgeBaseList(KnowledgeBase knowledgeBase)
    {
        return knowledgeBaseMapper.selectKnowledgeBaseList(knowledgeBase);
    }

    /**
     * 新增知识库
     * <p>
     * 顺序：先保存数据库拿到自增主键 → 解析 PDF 并切片 → 注入元数据 → 写入向量库。
     * 若向量写入失败，删除刚保存的数据库记录并抛出异常，保证两者一致。
     *
     * @param knowledgeBase 知识库
     * @return 结果
     */
    @Override
    public int insertKnowledgeBase(KnowledgeBase knowledgeBase)
    {
        if (StrUtil.isBlank(knowledgeBase.getDocumentUrl())) {
            throw new ServiceException("文档地址不能为空");
        }

        // 1. 先落库，拿到自增主键 id（后续切片元数据 knowledgeId 依赖它）
        knowledgeBase.setCreateTime(DateUtils.getNowDate());
        if (!this.save(knowledgeBase)) {
            return 0;
        }
        Long knowledgeId = knowledgeBase.getId();

        try {
            // 2. 下载 PDF 并解析、切片
            List<Document> chunks = parseAndSplit(knowledgeBase);

            // 3. 为每个切片注入来源元数据
            List<Document> documents = attachMetadata(chunks, knowledgeBase);

            // 4. 切片写入 MySQL（供关键词召回 / 混合检索使用），与向量库共用同一个切片 id
            saveChunks(documents, knowledgeBase);

            // 5. 写入向量库
            vectorStore.add(documents);

            log.info("知识库[{}]入库完成，标题：{}，切片数：{}", knowledgeId, knowledgeBase.getTitle(), documents.size());
            return 1;
        } catch (Exception e) {
            // 向量写入失败，回滚数据库记录，避免出现“有记录无向量”的脏数据
            try {
                knowledgeChunkMapper.deleteByKnowledgeId(knowledgeId);
            } catch (Exception cleanupEx) {
                log.warn("知识库[{}]回滚切片记录失败：{}", knowledgeId, cleanupEx.getMessage());
            }
            this.removeById(knowledgeId);
            log.error("知识库[{}]向量入库失败，已回滚数据库记录", knowledgeId, e);
            throw new ServiceException("知识库向量入库失败：" + e.getMessage());
        }
    }

    /**
     * 切片写入 MySQL（knowledge_chunk），供关键词召回使用
     */
    private void saveChunks(List<Document> documents, KnowledgeBase knowledgeBase)
    {
        Date now = DateUtils.getNowDate();
        List<KnowledgeChunk> chunks = new ArrayList<>(documents.size());
        for (Document document : documents) {
            KnowledgeChunk chunk = new KnowledgeChunk();
            chunk.setId(document.getId());
            chunk.setKnowledgeId(knowledgeBase.getId());
            chunk.setChunkIndex(toInt(document.getMetadata().get(KnowledgeBaseConstants.META_CHUNK_INDEX), 0));
            chunk.setTitle(knowledgeBase.getTitle());
            chunk.setCategory(parseCategory(knowledgeBase.getCategory()));
            chunk.setSource(knowledgeBase.getDocumentUrl());
            chunk.setContent(document.getText());
            chunk.setCreateTime(now);
            chunks.add(chunk);
        }
        // 分批写入，避免单条 SQL 过大
        for (List<KnowledgeChunk> batch : CollUtil.split(chunks, 500)) {
            knowledgeChunkMapper.batchInsert(batch);
        }
    }

    /**
     * 分类字段在 KnowledgeBase 中是字符串，切片表中为 int，这里做一次安全转换
     */
    private Integer parseCategory(String category)
    {
        if (StrUtil.isBlank(category)) {
            return null;
        }
        try {
            return Integer.valueOf(category.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private int toInt(Object value, int defaultValue)
    {
        if (value instanceof Number number) {
            return number.intValue();
        }
        if (value != null) {
            try {
                return Integer.parseInt(value.toString());
            } catch (NumberFormatException ignored) {
                return defaultValue;
            }
        }
        return defaultValue;
    }

    /**
     * 下载并解析 PDF，按 500 token 切片
     */
    private List<Document> parseAndSplit(KnowledgeBase knowledgeBase) throws Exception
    {
        try (InputStream inputStream = aliyunFileStorageService.download(knowledgeBase.getDocumentUrl())) {
            InputStreamResource inputStreamResource = new InputStreamResource(inputStream);

            PagePdfDocumentReader reader = new PagePdfDocumentReader(inputStreamResource, PdfDocumentReaderConfig.builder()
                    .withPageTopMargin(0)
                    .withPageExtractedTextFormatter(ExtractedTextFormatter.builder()
                            .withNumberOfTopTextLinesToDelete(0)
                            .build())
                    .withPagesPerDocument(1)
                    .build());

            List<Document> pageDocuments = reader.read();

            TokenTextSplitter tokenTextSplitter = TokenTextSplitter.builder()
                    .withChunkSize(500)  //目标块大小  token数
                    .withMinChunkSizeChars(200) // 最小块的字符数
                    .withMinChunkLengthToEmbed(10) // 最小的文本字符长度
                    .withMaxNumChunks(10000)  //文档最大块数
                    .withKeepSeparator(false)   //不保留换行符
                    .build();
            return tokenTextSplitter.apply(pageDocuments);
        }
    }

    /**
     * 为切片注入元数据（保留 PDF 解析器自带的页码等元数据）
     */
    private List<Document> attachMetadata(List<Document> chunks, KnowledgeBase knowledgeBase)
    {
        List<Document> documents = new ArrayList<>(chunks.size());
        String knowledgeId = String.valueOf(knowledgeBase.getId());

        for (int i = 0; i < chunks.size(); i++) {
            Document chunk = chunks.get(i);
            Map<String, Object> metadata = new HashMap<>(chunk.getMetadata());
            metadata.put(KnowledgeBaseConstants.META_KNOWLEDGE_ID, knowledgeId);
            metadata.put(KnowledgeBaseConstants.META_CHUNK_INDEX, i);
            if (StrUtil.isNotBlank(knowledgeBase.getTitle())) {
                metadata.put(KnowledgeBaseConstants.META_TITLE, knowledgeBase.getTitle());
            }
            if (knowledgeBase.getCategory() != null) {
                metadata.put(KnowledgeBaseConstants.META_CATEGORY, String.valueOf(knowledgeBase.getCategory()));
            }
            if (StrUtil.isNotBlank(knowledgeBase.getDocumentUrl())) {
                metadata.put(KnowledgeBaseConstants.META_SOURCE, knowledgeBase.getDocumentUrl());
            }

            // 保留原切片 id，保证同一切片的 id 与文本一一对应
            if (chunk.getId() != null) {
                documents.add(new Document(chunk.getId(), chunk.getText(), metadata));
            } else {
                documents.add(new Document(chunk.getText(), metadata));
            }
        }
        return documents;
    }

    /**
     * 修改知识库
     * 
     * @param knowledgeBase 知识库
     * @return 结果
     */
    @Override
    public int updateKnowledgeBase(KnowledgeBase knowledgeBase)
    {
        return updateById(knowledgeBase)? 1 : 0;
    }

    /**
     * 批量删除知识库
     * <p>
     * 删除顺序：按 knowledgeId 删除向量 → 删除 OSS 文件 → 删除数据库记录。
     * 向量删除失败会抛出异常并保留数据库记录，便于重试，避免残留无法清理的向量。
     *
     * @param ids 需要删除的知识库主键
     * @return 结果
     */
    @Override
    public int deleteKnowledgeBaseByIds(Long[] ids)
    {
        if (ids == null || ids.length == 0) {
            return 0;
        }

        // 查询所有知识库
        List<KnowledgeBase> knowledgeBaseList = this.listByIds(Arrays.asList(ids));
        if(CollUtil.isEmpty(knowledgeBaseList)) {
            return 0;
        }

        for (KnowledgeBase knowledgeBase : knowledgeBaseList) {
            Long knowledgeId = knowledgeBase.getId();

            // 1. 按 metadata.knowledgeId 过滤删除向量库的数据
            try {
                Filter.Expression filter = new FilterExpressionBuilder()
                        .eq(KnowledgeBaseConstants.META_KNOWLEDGE_ID, String.valueOf(knowledgeId))
                        .build();
                vectorStore.delete(filter);
            } catch (Exception e) {
                log.error("知识库[{}]向量删除失败", knowledgeId, e);
                throw new ServiceException("知识库向量删除失败：" + e.getMessage());
            }

            // 兼容历史数据：旧版本把切片 id 列表 JSON 存在 remark 字段，顺带清理一次
            deleteLegacyVectors(knowledgeBase.getRemark());

            // 删除 MySQL 中的切片记录（关键词召回数据）
            knowledgeChunkMapper.deleteByKnowledgeId(knowledgeId);

            // 2. 删除 OSS 的数据（失败只记录日志，不阻断数据库删除）
            if (StrUtil.isNotBlank(knowledgeBase.getDocumentUrl())) {
                try {
                    aliyunFileStorageService.delete(knowledgeBase.getDocumentUrl());
                } catch (Exception e) {
                    log.warn("知识库[{}]删除 OSS 文件失败：{}", knowledgeId, e.getMessage());
                }
            }
        }

        // 3. 删除数据库的数据
        boolean result = this.removeByIds(Arrays.asList(ids));
        return result ? 1 :0;
    }

    /**
     * 清理旧版本写入 remark 字段的切片 id 列表（仅当 remark 是 JSON 数组时才处理）
     */
    private void deleteLegacyVectors(String remark)
    {
        if (StrUtil.isBlank(remark) || !JSONUtil.isTypeJSONArray(remark)) {
            return;
        }
        try {
            List<String> legacyIds = JSONUtil.toList(remark, String.class);
            if (CollUtil.isNotEmpty(legacyIds)) {
                vectorStore.delete(legacyIds);
            }
        } catch (Exception e) {
            log.warn("清理历史 remark 中的向量 id 失败，已忽略：{}", e.getMessage());
        }
    }

    /**
     * 删除知识库信息
     * 
     * @param id 知识库主键
     * @return 结果
     */
    @Override
    public int deleteKnowledgeBaseById(Long id)
    {
        return deleteKnowledgeBaseByIds(new Long[]{id});
    }
}
