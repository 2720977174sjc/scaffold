package com.aurora.scaffold.common.aspect;


import com.aurora.scaffold.common.annotation.LoginProtect;
import com.aurora.scaffold.common.constant.ResultMessage;
import com.aurora.scaffold.common.util.ApiResponse;
import com.aurora.scaffold.common.util.Toolbox;
import io.micrometer.common.util.StringUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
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

import java.util.concurrent.TimeUnit;

@Slf4j
@Aspect
@Component
public class LoginProtectAspect {

    @Autowired
    private StringRedisTemplate redisTemplate;

    private final ExpressionParser parser = new SpelExpressionParser();
    private final EvaluationContext context = SimpleEvaluationContext.forReadOnlyDataBinding().build();

    @Around("@annotation(loginProtect)")
    public Object protectLogin(ProceedingJoinPoint joinPoint, LoginProtect loginProtect) throws Throwable {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return joinPoint.proceed(); // 非 Web 环境，跳过
        }
        HttpServletRequest request = attributes.getRequest();

        // 1. 获取客户端 IP
        String ip = Toolbox.getClientIP(request);
        String ipRateKey = "login:rate:ip:" + ip;

        // 2. IP 限流（全局频率控制）
        if (!checkIpRateLimit(ipRateKey, loginProtect.ipRateLimit(), loginProtect.ipRateWindow())) {
            log.warn("IP 访问频率超过限制，限流标识：{}", ipRateKey);
            // 提供更友好的错误信息，包含重试时间
            return ApiResponse.error("操作过于频繁，请在" + loginProtect.ipRateWindow() + "秒后重试");
        }

        // 3. 从参数中提取用户名
        String username = extractUsername(joinPoint, loginProtect.username());
        if (StringUtils.isBlank(username)) {
            log.warn("无法提取用户名，跳过登录保护");
            return joinPoint.proceed();
        }

        String userLockKey = "login:lock:user:" + username;
        String failCountKey = "login:fail:" + username;

        // 4. 检查是否被锁定
        if (redisTemplate.hasKey(userLockKey)) {
            Long ttl = redisTemplate.getExpire(userLockKey, TimeUnit.SECONDS);
            return ApiResponse.error("账号登录失败次数过多，已被锁定，请 " + (ttl > 0 ? ttl : 1) + " 秒后重试");
        }

        // 5. 检查失败次数并计算剩余机会
        String failCountStr = redisTemplate.opsForValue().get(failCountKey);
        int failCount = failCountStr != null ? Integer.parseInt(failCountStr) : 0;
        int maxFailures = loginProtect.maxFailures();
        int remainingAttempts = maxFailures - failCount - 1; // 减1是因为这次失败后还会增加一次

        // 6. 执行原方法
        try {
            Object result = joinPoint.proceed();
            // 登录成功：清除失败计数（可选）
            redisTemplate.delete(failCountKey);
            return result;
        } catch (Exception e) {
            // 只要不是密码错误，都返回统一错误信息
            String errorMessage = e.getMessage();
            if (!errorMessage.contains(ResultMessage.PASSWORD_ERROR)) {
                return ApiResponse.error(e.getMessage());
            }

            // 7. 登录失败：记录次数
            Long newFailCount = redisTemplate.opsForValue().increment(failCountKey);
            if (newFailCount != null && newFailCount == 1) {
                // 设置过期时间（避免永久占用）
                redisTemplate.expire(failCountKey, loginProtect.lockTime() + 60, TimeUnit.SECONDS);
            }

            // 8. 达到阈值，锁定账号
            if (newFailCount != null && newFailCount >= maxFailures) {
                redisTemplate.opsForValue().set(userLockKey, "1", loginProtect.lockTime(), TimeUnit.SECONDS);
                redisTemplate.delete(failCountKey);
                return ApiResponse.error("密码错误次数过多，账号已被锁定" + (loginProtect.lockTime() / 60) + "分钟");
            }

            // 9. 返回带有剩余机会的错误信息
            if (remainingAttempts > 0) {
                return ApiResponse.error("密码错误，还有" + remainingAttempts + "次登录机会");
            } else {
                return ApiResponse.error("密码错误，账号即将被锁定");
            }
        }
    }

    // --- 工具方法 ---

    private boolean checkIpRateLimit(String key, int maxRequests, int windowSeconds) {
        String current = redisTemplate.opsForValue().get(key);

        if (current == null) {
            redisTemplate.opsForValue().set(key, "1", windowSeconds, TimeUnit.SECONDS);
            return true;
        }
        int count = Integer.parseInt(current);
        if (count >= maxRequests) {
            return false;
        }
        redisTemplate.opsForValue().increment(key);
        return true;
    }

    private String extractUsername(ProceedingJoinPoint joinPoint, String spelExpression) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String[] paramNames = signature.getParameterNames();
        Object[] args = joinPoint.getArgs();

        for (int i = 0; i < paramNames.length; i++) {
            context.setVariable(paramNames[i], args[i]);
        }

        try {
            return parser.parseExpression(spelExpression).getValue(context, String.class);
        } catch (Exception e) {
            log.warn("SpEL 解析用户名失败: {}", spelExpression, e);
            return null;
        }
    }

}
