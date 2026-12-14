package com.aurora.scaffold.common.constant;


/**
 * 统一响应状态码常量
 */

public final class ResultCode {

    // 私有构造函数，防止实例化
    private ResultCode() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    // ========== 成功 ==========
    public static final int SUCCESS = 200;

    // ========== 客户端错误 ==========
    public static final int FORBIDDEN = 403;

    // ========== 业务错误 ==========
    public static final int BUSINESS_ERROR = 1000;// 业务错误
    public static final int VALIDATION_FAILED = 1001;// 校验失败
    public static final int USER_NOT_FOUND = 1002;// 用户不存在
    public static final int USER_EMAIL_EXISTS = 1003;// 邮箱已存在
    public static final int USER_PHONE_EXISTS = 1004;// 手机号已存在


    public static final int NOT_LOGIN = 1005;// 未登录
    public static final int TOKEN_OVERDUE = 1006;// 登录过期
    public static final int LOGIN_REPLACE = 1007;// 登录被替换
    public static final int TOKEN_FREEZE = 1008;// 登录已被冻结
    public static final int USER_DISABLED = 1009;// 用户已被禁用



    // ========== 服务端错误 ==========
    public static final int INTERNAL_ERROR = 500;
}
