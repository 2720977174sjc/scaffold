package com.aurora.scaffold.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Table("knowledge_base_file")
public class KnowledgeBaseFile {
    @Id
    private String id;

    private String fileName;

    // 文件大小 (字节)
    private Long fileSize;

    // 上传时间(格式：yyyy-MM-dd HH:mm:ss)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    //上传用户ID
    private String uploadUserId;

    // 状态 (例如：PROCESSING, FINISHED, FAILED)
    private String status;

    // 向量切片数量 (统计用)
    private Integer segmentCount;

    public KnowledgeBaseFile(
            String fileName,
            Long fileSize,
            String uploadUserId
    ) {
        this.id = UUID.randomUUID().toString();
        this.fileName = fileName;
        this.fileSize = fileSize;
        this.createTime = LocalDateTime.now();
        this.uploadUserId = uploadUserId;
        this.status = "PROCESSING";
    }
}
