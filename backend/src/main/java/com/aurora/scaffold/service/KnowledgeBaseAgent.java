package com.aurora.scaffold.service;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.TokenStream;
import dev.langchain4j.service.UserMessage;

public interface KnowledgeBaseAgent {
//    String chat(String userMessage);

    TokenStream chat(@UserMessage String userMessage, @MemoryId String userId);
}
