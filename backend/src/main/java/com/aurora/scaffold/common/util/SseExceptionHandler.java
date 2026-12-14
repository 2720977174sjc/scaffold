package com.aurora.scaffold.common.util;

import cn.dev33.satoken.exception.NotLoginException;
import com.aurora.scaffold.common.constant.ResultCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;

@Slf4j
public class SseExceptionHandler {
    public static void handleSseException(SseEmitter emitter, NotLoginException exception) {
        try {
            // 复用你之前的 switch 逻辑，生成对应的错误信息
            String message;
            int code;
            String type = exception.getType();

            switch (type) {
                case NotLoginException.INVALID_TOKEN:
                case NotLoginException.TOKEN_TIMEOUT:
                    message = "登录过期，请重新登录";
                    code = ResultCode.TOKEN_OVERDUE;
                    break;
                case NotLoginException.TOKEN_FREEZE:
                    message = "登录已被冻结，请重新登录";
                    code = ResultCode.TOKEN_FREEZE;
                    break;
                case NotLoginException.BE_REPLACED:
                    message = "您的账号已在其他设备登录";
                    code = ResultCode.LOGIN_REPLACE;
                    break;
                case NotLoginException.KICK_OUT:
                    message = "您的账号已被禁用";
                    code = ResultCode.USER_DISABLED;
                    break;
                default:
                    message = "未登录，请先登录";
                    code = ResultCode.NOT_LOGIN;
            }

            // 构建 ApiResponse
            ApiResponse<Object> errorResponse = ApiResponse.error(code, message);

            // 发送一个特殊的事件，比如名为 "auth_error" 或 "error"
            emitter.send(SseEmitter.event()
                    .name("auth_error") // 前端监听这个事件名
                    .data(errorResponse));

            // 发送完错误后，结束流
            emitter.complete();

        } catch (IOException ioException) {
            // 发送失败通常意味着连接已断开，打印日志即可
            log.error("SSE发送未登录错误失败", ioException);
        }
    }
}
