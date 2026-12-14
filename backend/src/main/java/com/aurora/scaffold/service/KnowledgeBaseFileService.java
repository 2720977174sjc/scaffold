package com.aurora.scaffold.service;

import com.aurora.scaffold.common.util.ApiResponse;
import com.aurora.scaffold.entity.KnowledgeBaseFile;
import com.mybatisflex.core.service.IService;

public interface KnowledgeBaseFileService extends IService<KnowledgeBaseFile> {
    //查询用户上传的所有文件
    ApiResponse<?> listFilesByUser(String userId);

    //删除知识库文件
    ApiResponse<?> deleteFileAndVectors(String fileId);
}
