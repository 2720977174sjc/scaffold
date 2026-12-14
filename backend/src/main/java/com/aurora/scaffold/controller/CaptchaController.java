package com.aurora.scaffold.controller;

import com.aurora.scaffold.service.CaptchaService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@Slf4j
@RestController
@RequestMapping("/captcha")
public class CaptchaController {

    @Autowired
    private CaptchaService captchaService;

    /**
     * 获取验证码（返回图片 + 验证码值存入 Sa-Token 会话）
     *
     * @param response HttpServletResponse
     * 响应头 Captcha-Id 包含验证码ID
     */
    @GetMapping
    public void captcha(HttpServletResponse response) {
        captchaService.generateCaptcha(response);
    }
}