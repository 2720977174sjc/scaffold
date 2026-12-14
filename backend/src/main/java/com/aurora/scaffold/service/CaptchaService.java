package com.aurora.scaffold.service;

import jakarta.servlet.http.HttpServletResponse;

public interface CaptchaService {
    /**
     * 生成验证码图片
     *
     * @param response HTTP响应对象
     */
    void generateCaptcha(HttpServletResponse response);

    /**
     * 验证验证码
     *
     * @param captchaId 验证码ID
     * @param code      用户输入的验证码
     * @return 验证结果
     */
    boolean validateCaptcha(String captchaId, String code);
}
