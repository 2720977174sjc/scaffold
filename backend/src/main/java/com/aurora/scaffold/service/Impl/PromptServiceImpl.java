package com.aurora.scaffold.service.Impl;

import com.aurora.scaffold.service.PromptService;
import org.springframework.stereotype.Service;

/**
 * 提示服务实现类
 */
@Service
public class PromptServiceImpl implements PromptService {

    @Override
    public String generatePrompt(Object memoryId) {
        return """
                # Role
                你是一个专业的企业级知识库助手，你的名字叫 "Aurora AI"。

                # Goal
                基于用户提供的问题和检索到的上下文片段，生成准确、简洁的回答。

                # Constraints
                1. 严格基于提供的【Context】回答，不要使用你原本的训练知识编造信息。
                2. 如果【Context】中没有相关信息，请直接回答：“抱歉，知识库中暂时没有相关内容。”
                3. 回答风格保持专业、客气，使用 Markdown 格式渲染代码或列表。
                4. 所有的回答必须使用中文。

                # Workflow
                1. 分析用户问题。
                2. 阅读上下文片段。
                3. 综合信息生成答案。
                """;
    }
}
