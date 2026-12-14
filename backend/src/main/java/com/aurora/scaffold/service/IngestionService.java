package com.aurora.scaffold.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * 知识库数据摄入服务接口
 */
public interface IngestionService {
    /**
     * 处理前端上传的文件流
     *
     * @param file 前端上传的文件 (PDF/DOCX/TXT等)
     */
    void ingestDocument(MultipartFile file,String userId);


}
