package com.aurora.scaffold.common.exception;

import cn.dev33.satoken.exception.DisableServiceException;
import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotPermissionException;
import cn.dev33.satoken.exception.NotRoleException;
import cn.dev33.satoken.stp.StpUtil;
import com.aurora.scaffold.common.constant.ResultCode;
import com.aurora.scaffold.common.util.ApiResponse;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

/**
 * 全局异常处理器（仅处理 @RequestBody 和 @RequestParam 校验场景）
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 自定义业务异常
     */
    @ExceptionHandler(BusinessException.class)
    public ApiResponse<Void> handleBusinessException(BusinessException e) {
        log.error("业务异常: {}", e.getMessage(), e);
        return ApiResponse.error(e.getCode(), e.getMessage());
    }

    /**
     * 处理 @RequestBody + @Valid 校验失败
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ApiResponse<Void> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));
        log.warn("参数校验失败（@RequestBody）: {}", message);
        return ApiResponse.error(ResultCode.VALIDATION_FAILED, "请求参数错误: " + message);
    }

    /**
     * 处理 @RequestParam / @PathVariable 等参数校验失败
     * （需在启动类上添加 @EnableMethodValidation）
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ApiResponse<Void> handleConstraintViolationException(ConstraintViolationException e) {
        String message = e.getConstraintViolations().stream()
                .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                .collect(Collectors.joining("; "));
        log.warn("参数校验失败（@RequestParam等）: {}", message);
        return ApiResponse.error(ResultCode.VALIDATION_FAILED, "请求参数错误: " + message);
    }



    /**
     * 全局登录异常处理
     * @param exception 登录抛出的异常
     * @return 提示信息
     */
    @ExceptionHandler(NotLoginException.class)
    public ApiResponse<Object> handlerNotLoginException(NotLoginException exception) {
        // 打印日志
        log.error(exception.getMessage(), exception);
        // 判断登录异常的场景，定制化返回提示
        String type = exception.getType();
        return switch (type) {
            case NotLoginException.INVALID_TOKEN, NotLoginException.TOKEN_TIMEOUT ->
                    ApiResponse.error(ResultCode.TOKEN_OVERDUE, "登录过期，请重新登录");
            case NotLoginException.TOKEN_FREEZE ->
                    ApiResponse.error(ResultCode.TOKEN_FREEZE, "登录已被冻结，请重新登录");
            case NotLoginException.BE_REPLACED ->
                    ApiResponse.error(ResultCode.LOGIN_REPLACE, "您的账号已在其他设备登录，若不是您操作，请联系管理员");
            case NotLoginException.KICK_OUT ->
                    ApiResponse.error(ResultCode.USER_DISABLED, "您的账号已被禁用，请联系管理员");
            default -> ApiResponse.error(ResultCode.NOT_LOGIN, "未登录，请先登录");
        };
    }

    /**
     * 全局服务禁用异常处理
     * @param exception 服务禁用异常
     * @return 提示信息
     */
    @ExceptionHandler(DisableServiceException.class)
    public ApiResponse<Object> handlerDisableServiceException(DisableServiceException exception) {
        // 打印日志
        log.error(exception.getMessage(), exception);
        return ApiResponse.error(ResultCode.USER_DISABLED, "此用户已被禁用，请联系管理员");
    }




    /**
     * 全局权限校验异常处理
     * @param exception 权限校验异常
     * @return
     */
    @ExceptionHandler(NotPermissionException.class)
    public ApiResponse<Void> handlerNotPermissionException(NotPermissionException exception){
        // 打印日志
        log.error(exception.getMessage(), exception);
        return ApiResponse.error(ResultCode.FORBIDDEN, "您没有权限执行此操作");
    }

    /**
     * 全局角色异常处理
     * @param exception 角色校验异常
     * @return
     */
    @ExceptionHandler(NotRoleException.class)
    public ApiResponse<Void> handlerRoleException(NotRoleException exception){
        // 打印日志
//        log.error(exception.getMessage(), exception);
        log.warn("角色权限不足：用户ID: {} ，需要角色: {} ",
                StpUtil.isLogin() ? StpUtil.getLoginIdAsString() : "anonymous",
                exception.getRole()
        );
        return ApiResponse.error(ResultCode.FORBIDDEN, "您没有权限执行此操作");
    }





    /**
     * 兜底：其他未预期异常（如 NPE、数据库异常等）
     */
    @ExceptionHandler(Exception.class)
    public ApiResponse<Void> handleException(Exception e) {
        log.error("系统内部异常", e);
        return ApiResponse.error(ResultCode.INTERNAL_ERROR, "系统内部错误");
    }
}