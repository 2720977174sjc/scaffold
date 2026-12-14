package com.aurora.scaffold.common.util;

import cn.dev33.satoken.secure.BCrypt;
import cn.dev33.satoken.secure.SaSecureUtil;

/**
 * 加密工具类
 */
public class Encryption {

    private static final String AES_KEY = "k3Vh7X9q2LmN8sP0oR5tY6uI1wE4aZxCvBnM7jKlOpQ=";

    /**
     * 使用 AES 加密数据
     *
     * @param data 待加密数据
     * @return 加密后的字符串
     */
    public static String aesEncrypt(String data) {
        return SaSecureUtil.aesEncrypt(AES_KEY, data);
    }
    /**
     * 使用 AES 解密数据
     *
     * @param encryptedData 待解密数据
     * @return 解密后的字符串
     */
    public static String aesDecrypt(String encryptedData) {
        return SaSecureUtil.aesDecrypt(AES_KEY, encryptedData);
    }

    // BCrypt 密码哈希
    public static String hashPassword(String rawPassword) {
        if (rawPassword == null) {
            throw new IllegalArgumentException("密码不能为空");
        }
        return BCrypt.hashpw(rawPassword, BCrypt.gensalt(8)); // 12 是强度因子（默认10，可选10-12）
    }

    // 验证原始密码与哈希是否匹配
    public static boolean checkPassword(String rawPassword, String hashedPassword) {
        if (rawPassword == null || hashedPassword == null) {
            return false;
        }
        return BCrypt.checkpw(rawPassword, hashedPassword);
    }
}
