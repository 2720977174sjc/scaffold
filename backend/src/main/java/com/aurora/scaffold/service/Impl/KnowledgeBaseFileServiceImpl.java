package com.aurora.scaffold.service.Impl;

import com.aurora.scaffold.common.constant.ResultMessage;
import com.aurora.scaffold.common.util.ApiResponse;
import com.aurora.scaffold.entity.KnowledgeBaseFile;
import com.aurora.scaffold.mapper.KnowledgeBaseFileMapper;
import com.aurora.scaffold.service.KnowledgeBaseFileService;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.filter.MetadataFilterBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
public class KnowledgeBaseFileServiceImpl extends ServiceImpl<KnowledgeBaseFileMapper, KnowledgeBaseFile> implements KnowledgeBaseFileService {
    @Autowired
    private EmbeddingStore<TextSegment> embeddingStore;

    /**
     * 查询用户上传的所有文件
     *
     * @param userId 用户ID
     * @return 用户上传的所有文件
     */
    @Override
    public ApiResponse<?> listFilesByUser(String userId) {
        // 1. 查询用户上传的所有文件
        List<KnowledgeBaseFile> files = list(new QueryWrapper().eq(KnowledgeBaseFile::getUploadUserId, userId));
        return ApiResponse.success(ResultMessage.QUERY_SUCCESSFULLY, files);
    }

    /**
     * 删除知识库文件
     *
     * @param fileId 文件ID
     * @return 删除结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ApiResponse<?> deleteFileAndVectors(String fileId) {
        try {
            // 1. 删除 PgVector 中的向量数据
            embeddingStore.removeAll(
                    MetadataFilterBuilder.metadataKey("fileId").isEqualTo(fileId)
            );
            //2. 删除数据库中的文件记录
            removeById(fileId);
            return ApiResponse.success(ResultMessage.DELETED_SUCCESSFULLY);
        } catch (Exception e) {
            log.error("删除文件 {} 失败: {}", fileId, e.getMessage(), e);
            return ApiResponse.error(ResultMessage.OPERATION_FAILED);
        }

    }
}
