package com.aurora.scaffold.service.Impl;

import com.aurora.scaffold.entity.KnowledgeBaseFile;
import com.aurora.scaffold.service.IngestionService;
import com.aurora.scaffold.service.KnowledgeBaseFileService;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.document.parser.apache.tika.ApacheTikaDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class IngestionServiceImpl implements IngestionService {
    @Autowired
    private EmbeddingModel embeddingModel;

    @Autowired
    private EmbeddingStore<TextSegment> embeddingStore;

    @Autowired
    private KnowledgeBaseFileService fileService;

    // LangChain4j 的核心摄入工具
    private EmbeddingStoreIngestor ingestor;

    /**
     * 初始化 Ingestor
     * 在 Bean 依赖注入完成后执行
     */
    @PostConstruct
    public void init() {
        this.ingestor = EmbeddingStoreIngestor.builder()
                // 1. 文档切分策略：递归切分，每块500字符，重叠50字符（防上下文丢失）
                .documentSplitter(DocumentSplitters.recursive(500, 50))
                // 2. 注入嵌入模型 (千问)
                .embeddingModel(embeddingModel)
                // 3. 注入向量存储 (内存/Milvus等)
                .embeddingStore(embeddingStore)
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class) // 添加事务
    public void ingestDocument(MultipartFile file, String userId) { // 建议传入 userId
        Path tempFile = null;
        try {
            // 1. 保存业务数据到 knowledge_base_file 表
            String originalFilename = file.getOriginalFilename();
            KnowledgeBaseFile kbFile = new KnowledgeBaseFile(originalFilename, file.getSize(), userId);
            // 保存后，kbFile.getId() 就有值了 (UUID)
            fileService.save(kbFile);

            // 2. 文件转临时文件
            String suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
            tempFile = Files.createTempFile("ai-upload-", suffix);
            Files.copy(file.getInputStream(), tempFile, StandardCopyOption.REPLACE_EXISTING);

            // 3. 加载文档
            Document document = FileSystemDocumentLoader.loadDocument(tempFile, new ApacheTikaDocumentParser());

            // 4. 手动切分 (为了统计分片数量和绑定 ID)
            var splitter = DocumentSplitters.recursive(500, 50);
            List<TextSegment> segments = splitter.split(document);

            // 5. 【关键步骤】给每个分片打上 fileId 的标签 (Metadata)
            for (TextSegment segment : segments) {
                segment.metadata().put("fileId", kbFile.getId()); // 绑定业务ID
                segment.metadata().put("fileName", originalFilename);
            }

            // 6. 调用 EmbeddingModel 生成向量并存入 PgVector
            // LangChain4j 会自动把 metadata 存入数据库的 json 字段中
            embeddingStore.addAll(embeddingModel.embedAll(segments).content(), segments);

            // 7. 更新文件状态和分片数量
            kbFile.setStatus("FINISHED");
            kbFile.setSegmentCount(segments.size());
            fileService.updateById(kbFile);

            log.info("文件 {} 处理完成，生成 {} 个向量分片", originalFilename, segments.size());

        } catch (Exception e) {
            log.error("文件处理失败", e);
            throw new RuntimeException("文件处理失败: " + e.getMessage());
        } finally {
            if (tempFile != null) {
                try { Files.deleteIfExists(tempFile); } catch (IOException ignored) {}
            }
        }
    }
}
