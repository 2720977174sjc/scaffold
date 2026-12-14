package com.aurora.scaffold.service;

/**
 * 提示服务接口
 */
public interface PromptService {

    /**
     * 生成基于用户问题的提示
     *
     * @param memoryId
     * @return 生成的提示字符串
     */
    String generatePrompt(Object memoryId);
}
