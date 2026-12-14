
package com.aurora.scaffold.common.annotation;

import java.lang.annotation.*;

/**
 * 幂等性注解
 * 用于防止重复提交/重放攻击
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Idempotent {

    /**
     * 幂等键的 SpEL 表达式（可选）
     * 示例: "#userId", "#orderDto.orderNo"
     * 若不指定，则使用方法签名 + 参数哈希
     */
    String key() default "";

    /**
     * 超时时间（秒），默认 60 秒
     */
    long timeout() default 60;

    /**
     * 错误提示信息
     */
    String message() default "请勿重复提交";
}