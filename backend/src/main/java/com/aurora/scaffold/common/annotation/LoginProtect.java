
package com.aurora.scaffold.common.annotation;

import java.lang.annotation.*;

/**
 * 登录保护注解
 * 用于防止暴力破解、高频登录
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface LoginProtect {

    /**
     * 用户名字段的 SpEL 表达式（用于提取账号）
     * 示例: "#loginDTO.username", "#username"
     */
    String username() default "#username";

    /**
     * 最大失败次数（超过则锁定）
     */
    int maxFailures() default 5;

    /**
     * 锁定时间（秒）
     */
    int lockTime() default 300; // 5分钟

    /**
     * IP 限流：每秒最多请求次数（防脚本刷）
     */
    int ipRateLimit() default 5;

    /**
     * IP 限流窗口（秒）
     */
    int ipRateWindow() default 1;
}