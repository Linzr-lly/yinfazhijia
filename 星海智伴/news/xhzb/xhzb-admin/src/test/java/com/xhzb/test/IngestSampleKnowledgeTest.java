package com.xhzb.test;

import cn.hutool.core.collection.CollUtil;
import com.aliyun.oss.OSS;
import com.xhzb.common.utils.DateUtils;
import com.xhzb.nursing.constants.KnowledgeBaseConstants;
import com.xhzb.nursing.domain.KnowledgeBase;
import com.xhzb.nursing.domain.KnowledgeChunk;
import com.xhzb.nursing.job.AmqpClient;
import com.xhzb.nursing.mapper.KnowledgeChunkMapper;
import com.xhzb.nursing.service.IKnowledgeBaseService;
import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.ExtractedTextFormatter;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.core.io.FileSystemResource;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 本地示例知识库入库（不经过 OSS，直接读取仓库里的示例 PDF）
 * <p>
 * 用于在没有配置 OSS 的情况下，把《银发之家养老护理制度手册》写入 knowledge_base、knowledge_chunk 与向量库，
 * 以便运行 RetrievalEvalTest / RagEvalTest 生成实验数据。
 * <p>
 * 重复运行会先删除同名旧知识库（含向量与切片）再重新入库。
 */
@SpringBootTest
public class IngestSampleKnowledgeTest {

    private static final String TITLE = "养老护理制度手册";
    private static final String CATEGORY = "1";

    @Autowired
    private IKnowledgeBaseService knowledgeBaseService;

    @Autowired
    private KnowledgeChunkMapper knowledgeChunkMapper;

    @Autowired
    private VectorStore vectorStore;

    @MockBean
    private AmqpClient amqpClient;

    @MockBean
    private OSS ossClient;

    @Test
    public void ingestSamplePdf() throws Exception {
        Path pdf = Path.of("..", "..", "..", "毕设交付", "示例知识库", "银发之家养老护理制度手册.pdf").normalize();
        if (!Files.exists(pdf)) {
            throw new IllegalStateException("示例 PDF 不存在: " + pdf.toAbsolutePath());
        }
        System.out.println("读取示例 PDF: " + pdf.toAbsolutePath());

        // 1. 清理同名旧知识库（同时删除向量、切片、OSS 记录）
        List<KnowledgeBase> oldList = knowledgeBaseService.lambdaQuery()
                .eq(KnowledgeBase::getTitle, TITLE).list();
        if (CollUtil.isNotEmpty(oldList)) {
            Long[] ids = oldList.stream().map(KnowledgeBase::getId).toArray(Long[]::new);
            knowledgeBaseService.deleteKnowledgeBaseByIds(ids);
            System.out.println("已清理同名旧知识库: " + oldList.size() + " 条");
        }

        // 2. 先落库拿到自增 id
        KnowledgeBase kb = new KnowledgeBase();
        kb.setTitle(TITLE);
        kb.setCategory(CATEGORY);
        kb.setStatus(1);
        kb.setPriority("3");
        kb.setDocumentUrl("local://示例知识库/银发之家养老护理制度手册.pdf");
        kb.setCreateTime(DateUtils.getNowDate());
        knowledgeBaseService.save(kb);
        Long kbId = kb.getId();

        // 3. 解析 PDF 并切片（与 KnowledgeBaseServiceImpl 参数保持一致）
        PagePdfDocumentReader reader = new PagePdfDocumentReader(
                new FileSystemResource(pdf.toFile()),
                PdfDocumentReaderConfig.builder()
                        .withPageTopMargin(0)
                        .withPageExtractedTextFormatter(ExtractedTextFormatter.builder()
                                .withNumberOfTopTextLinesToDelete(0)
                                .build())
                        .withPagesPerDocument(1)
                        .build());
        TokenTextSplitter splitter = TokenTextSplitter.builder()
                .withChunkSize(500)
                .withMinChunkSizeChars(200)
                .withMinChunkLengthToEmbed(10)
                .withMaxNumChunks(10000)
                .withKeepSeparator(false)
                .build();
        List<Document> chunks = splitter.apply(reader.read());

        // 4. 注入元数据并组装切片行
        Date now = DateUtils.getNowDate();
        List<Document> documents = new ArrayList<>();
        List<KnowledgeChunk> chunkRows = new ArrayList<>();
        for (int i = 0; i < chunks.size(); i++) {
            Document chunk = chunks.get(i);
            Map<String, Object> metadata = new HashMap<>(chunk.getMetadata());
            metadata.put(KnowledgeBaseConstants.META_KNOWLEDGE_ID, String.valueOf(kbId));
            metadata.put(KnowledgeBaseConstants.META_TITLE, TITLE);
            metadata.put(KnowledgeBaseConstants.META_CATEGORY, CATEGORY);
            metadata.put(KnowledgeBaseConstants.META_SOURCE, kb.getDocumentUrl());
            metadata.put(KnowledgeBaseConstants.META_CHUNK_INDEX, i);

            Document document = chunk.getId() != null
                    ? new Document(chunk.getId(), chunk.getText(), metadata)
                    : new Document(chunk.getText(), metadata);
            documents.add(document);

            KnowledgeChunk row = new KnowledgeChunk();
            row.setId(document.getId());
            row.setKnowledgeId(kbId);
            row.setChunkIndex(i);
            row.setTitle(TITLE);
            row.setCategory(Integer.valueOf(CATEGORY));
            row.setSource(kb.getDocumentUrl());
            row.setContent(document.getText());
            row.setCreateTime(now);
            chunkRows.add(row);
        }

        // 5. 写切片表 + 写向量库
        for (List<KnowledgeChunk> batch : CollUtil.split(chunkRows, 500)) {
            knowledgeChunkMapper.batchInsert(batch);
        }
        vectorStore.add(documents);

        System.out.printf("示例知识库入库完成: knowledgeId=%d, 切片数=%d%n", kbId, documents.size());

        // 6. 自检：向量检索
        List<Document> hits = vectorStore.similaritySearch(SearchRequest.builder()
                .query("噎食急救").topK(3).similarityThreshold(0.3).build());
        System.out.println("向量检索自检（噎食急救）命中数: " + (hits == null ? 0 : hits.size()));
        if (hits != null) {
            for (Document hit : hits) {
                String text = hit.getText() == null ? "" : hit.getText().replace("\n", " ");
                System.out.println("  - score=" + hit.getScore() + " chunkIndex=" + hit.getMetadata().get("chunkIndex")
                        + " | " + text.substring(0, Math.min(40, text.length())));
            }
        }
    }
}
