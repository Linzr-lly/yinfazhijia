package com.xhzb.nursing.mapper;

import com.xhzb.nursing.domain.KnowledgeChunk;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 知识库切片Mapper接口
 *
 * @author xhzb
 */
@Mapper
public interface KnowledgeChunkMapper {

    /**
     * 批量新增切片
     */
    int batchInsert(@Param("list") List<KnowledgeChunk> list);

    /**
     * 按知识库ID删除切片
     */
    int deleteByKnowledgeId(@Param("knowledgeId") Long knowledgeId);

    /**
     * 按知识库ID集合删除切片
     */
    int deleteByKnowledgeIds(@Param("ids") Long[] ids);

    /**
     * 按知识库ID查询切片（调试/评测用）
     */
    List<KnowledgeChunk> selectByKnowledgeId(@Param("knowledgeId") Long knowledgeId);

    /**
     * 关键词召回：MySQL FULLTEXT ngram 全文检索，按相关度倒序
     */
    List<KnowledgeChunk> searchByKeywords(@Param("query") String query, @Param("limit") int limit);
}
