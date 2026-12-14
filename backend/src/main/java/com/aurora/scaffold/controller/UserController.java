package com.aurora.scaffold.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.aurora.scaffold.common.annotation.LoginProtect;
import com.aurora.scaffold.common.util.ApiResponse;
import com.aurora.scaffold.dto.LoginRequest;
import com.aurora.scaffold.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 用户登录
     * @param loginRequest 用户登录请求
     * @return 登录结果
     */
    @PostMapping("/login")
    @LoginProtect(
            username = "#loginRequest.phone",
            ipRateLimit = 5,       // 同一IP每5秒最多5次登录尝试
            ipRateWindow = 5,   // 时间窗口设为5秒
            maxFailures = 3,       // 同一账号最多允许3次失败
            lockTime = 300        // 账号锁定5分钟（300秒）
    )
    public ApiResponse<?> login(@RequestBody @Validated LoginRequest loginRequest) {
        return userService.login(loginRequest);
    }

    /**
     * 注销登录
     * @return 注销结果
     */
    @PostMapping("/logout")
    @SaCheckLogin
    public ApiResponse<?> logout(HttpServletRequest request) {
        return userService.logout(request);
    }
}
