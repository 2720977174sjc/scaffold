package com.aurora.scaffold.common.aspect;

import cn.dev33.satoken.stp.StpUtil;
import com.aurora.scaffold.common.annotation.Idempotent;
import com.aurora.scaffold.common.util.ApiResponse;
import com.aurora.scaffold.common.util.Toolbox;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.SimpleEvaluationContext;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.concurrent.TimeUnit;



@Slf4j
@Aspect
@Component
public class IdempotentAspect {

    @Autowired
    private StringRedisTemplate redisTemplate;

    private final ExpressionParser parser = new SpelExpressionParser();
    private final EvaluationContext context = SimpleEvaluationContext.forReadOnlyDataBinding().build();


    @Around("@annotation(idempotent)")
    public Object handleIdempotent(ProceedingJoinPoint joinPoint, Idempotent idempotent) throws Throwable {
        // 1. 获取当前请求（用于日志或扩展）
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = attributes != null ? attributes.getRequest() : null;

        // 2. 生成幂等 Key
        String key = generateKey(joinPoint, idempotent, request);

        // 3. 构造 Redis Key（加上统一前缀）
        String redisKey = "idempotent:" + key;

        // 4. 尝试获取锁（SETNX）
        Boolean success = redisTemplate.opsForValue().setIfAbsent(redisKey, "1", idempotent.timeout(), TimeUnit.SECONDS);
        if (Boolean.FALSE.equals(success)) {
            log.warn("拦截重复请求，key={}", redisKey);
            // 返回统一格式的错误（假设你有 ApiResponse）
            return ApiResponse.error(idempotent.message());
        }

        // 5. 执行原方法
        try {
            return joinPoint.proceed();
        } catch (Throwable e) {
            // 如果业务抛异常，可选择是否删除 key（通常保留，避免重试成功）
            // redisTemplate.delete(redisKey); // 按需开启
            throw e;
        }
    }

    private String generateKey(ProceedingJoinPoint joinPoint, Idempotent idempotent, HttpServletRequest request) {
        StringBuilder keyBuilder = new StringBuilder();
        // 加入用户标识（Sa-Token 登录 ID），防止 A 用户的请求影响 B 用户
        if (StpUtil.isLogin()) {
            keyBuilder.append("user:").append(StpUtil.getLoginId()).append(":");
        } else {
            // 未登录用户用 IP 或 SessionId（根据需求调整）
            if (request != null) {
                String ip = Toolbox.getClientIP(request);
                keyBuilder.append("ip:").append(ip).append(":");
            }
        }

        // 如果指定了 SpEL 表达式 key
        if (StringUtils.isNotBlank(idempotent.key())) {
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            String[] paramNames = signature.getParameterNames();
            Object[] args = joinPoint.getArgs();

            // 构建 SpEL 上下文
            for (int i = 0; i < paramNames.length; i++) {
                context.setVariable(paramNames[i], args[i]);
            }

            String spelKey = parser.parseExpression(idempotent.key()).getValue(context, String.class);
            keyBuilder.append(spelKey);
        } else {
            // 默认：类名 + 方法名 + 参数 MD5
            String className = joinPoint.getTarget().getClass().getSimpleName();
            String methodName = joinPoint.getSignature().getName();
            String params = serializeArgs(joinPoint.getArgs());
            String hash = md5(className + ":" + methodName + ":" + params);
            keyBuilder.append(hash);
        }

        return keyBuilder.toString();
    }

    private String serializeArgs(Object[] args) {
        if (args == null || args.length == 0) return "";
        StringBuilder sb = new StringBuilder();
        for (Object arg : args) {
            if (arg != null) {
                sb.append(arg.toString());
            }
        }
        return sb.toString();
    }

    private String md5(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("MD5 failed", e);
        }
    }
}