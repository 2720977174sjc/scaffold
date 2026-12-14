package com.aurora.scaffold.common.constant;

public final class ResultMessage {
    // 私有构造函数，防止实例化
    private ResultMessage() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }


    public static final String SYSTEM_BUSY = "系统繁忙，请稍后重试";
    public static final String OPERATION_SUCCESSFULLY  = "操作成功";
    public static final String OPERATION_FAILED = "操作失败";
    public static final String REGISTERED_SUCCESSFULLY = "注册成功";
    public static final String ADDED_SUCCESSFULLY = "添加成功";
    public static final String QUERY_SUCCESSFULLY = "查询成功";
    public static final String MODIFIED_SUCCESSFULLY = "修改成功";
    public static final String DELETED_SUCCESSFULLY = "删除成功";


    // 登录相关
    public static final String LOGIN_SUCCESSFULLY = "登录成功";
    public static final String LOGIN_FAILED = "登录失败";
    public static final String LOGOUT_SUCCESSFULLY = "退出成功";
    public static final String LOGOUT_FAILED = "退出失败";
    public static final String ACCOUNT_NOT_FOUND = "账号不存在";
    public static final String PASSWORD_ERROR = "密码错误";
    public static final String ACCOUNT_DISABLED = "账号已被禁用";
    public static final String CAPTCHA_ERROR = "验证码错误";


    // 知识库相关
    public static final String KNOWLEDGE_BASE_CHAT_SUCCESSFULLY = "模型响应成功";
}
