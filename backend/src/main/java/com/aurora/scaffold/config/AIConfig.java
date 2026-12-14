package com.aurora.scaffold.config;

import com.aurora.scaffold.service.KnowledgeBaseAgent;
import com.aurora.scaffold.service.PromptService;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.chat.StreamingChatLanguageModel;
import dev.langchain4j.model.dashscope.QwenChatModel;
import dev.langchain4j.model.dashscope.QwenEmbeddingModel;
import dev.langchain4j.model.dashscope.QwenStreamingChatModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import dev.langchain4j.store.embedding.pgvector.PgVectorEmbeddingStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.File;

@Configuration
public class AIConfig {
    @Value("${langchain4j.llm.api-key}")
    private String API_KEY;
    @Value("${langchain4j.llm.chat-model-name}")
    private String CHAT_MODEL_NAME;
    @Value("${langchain4j.llm.embedding-model-name}")
    private String EMBEDDING_MODEL_NAME;
    @Value("${langchain4j.pgvector.host}")
    private String PG_VECTOR_HOST;
    @Value("${langchain4j.pgvector.port}")
    private int PG_VECTOR_PORT;
    @Value("${langchain4j.pgvector.database}")
    private String PG_VECTOR_DATABASE;
    @Value("${langchain4j.pgvector.username}")
    private String PG_VECTOR_USERNAME;
    @Value("${langchain4j.pgvector.password}")
    private String PG_VECTOR_PASSWORD;
    @Value("${langchain4j.pgvector.table-name}")
    private String PG_VECTOR_TABLE_NAME;
    @Value("${langchain4j.pgvector.dimension}")
    private int PG_VECTOR_DIMENSION;



    @Autowired
    private PromptService promptService;



    // 1. 配置千问大模型 (阻塞)
    @Bean
    ChatLanguageModel chatLanguageModel() {
        return QwenChatModel.builder()
                .apiKey(API_KEY)
                .modelName(CHAT_MODEL_NAME)
                .build();
    }
    // 1. 配置千问大模型 (流式)
    @Bean
    StreamingChatLanguageModel streamingChatLanguageModel() {
        return QwenStreamingChatModel.builder()
                .apiKey(API_KEY)
                .modelName(CHAT_MODEL_NAME)
                .build();
    }

    // 2. 配置千问 Embedding 模型
    @Bean
    EmbeddingModel embeddingModel() {
        return QwenEmbeddingModel.builder()
                .apiKey(API_KEY)
                .modelName(EMBEDDING_MODEL_NAME)
                .build();
    }

    /**
     * 【重点修改】配置 PgVector 向量数据库
     * 替换掉了之前的 InMemoryEmbeddingStore 文件存储逻辑
     */
    @Bean
    EmbeddingStore<TextSegment> embeddingStore() {
        return PgVectorEmbeddingStore.builder()
                .host(PG_VECTOR_HOST)        // Docker 宿主机 IP
                .port(PG_VECTOR_PORT)               // 映射端口
                .database(PG_VECTOR_DATABASE)    // docker-compose 中配置的数据库名
                .user(PG_VECTOR_USERNAME)           // 用户名
                .password(PG_VECTOR_PASSWORD)   // 密码
                .table(PG_VECTOR_TABLE_NAME)    // 表名 (LangChain4j 会自动创建)
                .dimension(PG_VECTOR_DIMENSION)          // 【⚠️关键】必须与千问模型维度一致 (v1/v2=1536, v3=1024)
                .build();
    }

    // 4. 配置检索器 (连接向量库和 Embedding 模型)
    @Bean
    ContentRetriever contentRetriever(EmbeddingStore<dev.langchain4j.data.segment.TextSegment> embeddingStore,
                                      EmbeddingModel embeddingModel) {
        return EmbeddingStoreContentRetriever.builder()
                .embeddingStore(embeddingStore)
                .embeddingModel(embeddingModel)
                .maxResults(3) // 每次检索最相关的3条
                .minScore(0.6) // 相似度阈值
                .build();
    }

    /**
     * 配置聊天记忆提供者,根据 @MemoryId 为不同用户创建独立的记忆
     */
    @Bean
    public ChatMemoryProvider chatMemoryProvider() {
        return memoryId -> MessageWindowChatMemory.withMaxMessages(10);
    }


    // 5. 构建 AI 服务接口
    @Bean
    KnowledgeBaseAgent knowledgeBaseAgent(
                                          StreamingChatLanguageModel streamingChatLanguageModel,
                                          ContentRetriever contentRetriever,
                                          ChatMemoryProvider chatMemoryProvider) {
        return AiServices.builder(KnowledgeBaseAgent.class)
                // 注入流式大模型
                .streamingChatLanguageModel(streamingChatLanguageModel)
                // 注入 RAG 能力
                .contentRetriever(contentRetriever)
                // 注入聊天记忆提供者
                .chatMemoryProvider(chatMemoryProvider)
                // 使用 provider 动态获取提示词
                .systemMessageProvider(memoryId -> promptService.generatePrompt(memoryId))
                .build();
    }




}
