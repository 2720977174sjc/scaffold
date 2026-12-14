package com.aurora.scaffold.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaMode;
import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.stp.StpUtil;
import com.aurora.scaffold.common.util.ApiResponse;
import com.aurora.scaffold.service.IngestionService;
import com.aurora.scaffold.service.KnowledgeBaseAgent;
import com.aurora.scaffold.service.KnowledgeBaseFileService;
import dev.langchain4j.service.TokenStream;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static com.aurora.scaffold.common.util.SseExceptionHandler.handleSseException;

/**
 * 知识库RAG查询控制器
 */
@RestController
@RequestMapping("/rag")
public class RAGController {

    @Autowired
    private IngestionService ingestionService;
    @Autowired
    private KnowledgeBaseAgent knowledgeBaseAgent;
    @Autowired
    private KnowledgeBaseFileService knowledgeBaseFileService;


    // 限制同时只处理 5 个文件
    private final ExecutorService executor = Executors.newFixedThreadPool(5);

    /**
     * 上传文件到知识库进行索引
     *
     * @param files 前端上传的文件数组 (PDF/DOCX/TXT等)
     */
    @PostMapping("/upload")
    @SaCheckLogin
    @SaCheckRole(value = {"USER", "ADMIN"}, mode = SaMode.OR)
    public ApiResponse<?> ingestDocument(@RequestParam("files") MultipartFile[] files) {
        String userId = StpUtil.getLoginIdAsString();
        // 创建一组异步任务
        List<CompletableFuture<String>> futures = Arrays.stream(files)
                .filter(f -> !f.isEmpty())
                .map(file -> CompletableFuture.supplyAsync(() -> {
                    try {
                        ingestionService.ingestDocument(file, userId);
                        return "成功: " + file.getOriginalFilename();
                    } catch (Exception e) {
                        return "失败: " + file.getOriginalFilename();
                    }
                }, executor))
                .toList();

        // 等待所有任务完成 (阻塞主线程直到全部搞定)
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

        long successCount = futures.stream()
                .map(CompletableFuture::join)
                .filter(s -> s.startsWith("成功"))
                .count();
        return ApiResponse.success("成功处理 " + successCount + " 个文件");
    }


    /**
     * 删除知识库文件
     *
     * @param fileId 文件ID
     * @return 删除结果
     */
    @PostMapping("/delete")
    @SaCheckLogin
    @SaCheckRole(value = {"USER", "ADMIN"}, mode = SaMode.OR)
    public ApiResponse<?> deleteFile(@RequestParam String fileId) {
        return knowledgeBaseFileService.deleteFileAndVectors(fileId);
    }

    /**
     * 查询用户上传的所有文件
     *
     * @return 用户上传的文件列表
     */
    @GetMapping("/get")
    @SaCheckLogin
    @SaCheckRole(value = {"USER", "ADMIN"}, mode = SaMode.OR)
    public ApiResponse<?> listFilesByUser() {
        String userId = StpUtil.getLoginIdAsString();
        return knowledgeBaseFileService.listFilesByUser(userId);
    }


    /**
     * 知识库对话接口
     *
     * @param question 用户的问题
     * @return AI 的回答
     */
    @GetMapping(value = "/chat", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter chatStream(@RequestParam("question") String question) {
        SseEmitter emitter = new SseEmitter(0L);

        try {
            // 2. 手动进行登录检查（包裹在 try-catch 中）
            StpUtil.checkLogin();
            StpUtil.checkRoleOr("USER", "ADMIN");

            String userId = StpUtil.getLoginIdAsString();

            // 3. 正常业务逻辑
            TokenStream tokenStream = knowledgeBaseAgent.chat(question, userId);
            tokenStream
                    .onNext(token -> {
                        try {
                            emitter.send(token);
                        } catch (Exception e) {
                            emitter.completeWithError(e);
                        }
                    })
                    .onComplete(token -> emitter.complete())
                    .onError(Throwable::printStackTrace)
                    .start();

        } catch (NotLoginException e) {
            // 4. 【关键】捕获登录异常，通过 SSE 通道发送错误信息
            handleSseException(emitter, e);
        } catch (Exception e) {
            // 处理其他未知异常
            try {
                emitter.send(SseEmitter.event()
                        .name("error")
                        .data(ApiResponse.error("系统繁忙，请稍后再试")));
                emitter.complete();
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }

        return emitter;
    }

}
