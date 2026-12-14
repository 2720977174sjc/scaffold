package com.aurora.scaffold.service.Impl;

import com.aurora.scaffold.service.CaptchaService;
import com.wf.captcha.SpecCaptcha;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class CaptchaServiceImpl implements CaptchaService {
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    //验证码有效时间
    @Value("${captcha.expiration}")
    private long CAPTCHA_EXPIRATION;

    /**
     * 生成验证码图片
     *
     * @param response HTTP响应对象
     */
    @Override
    public void generateCaptcha(HttpServletResponse response) {
        try {
            // 1. 生成普通文本验证码（4位字符）
            SpecCaptcha captcha = new SpecCaptcha(130, 48, 4);

            // 获取验证码答案
            String code = captcha.text();

            // 2. 生成一个唯一的验证码ID
            String captchaId = UUID.randomUUID().toString();

            // 3. 将验证码存入Redis
            stringRedisTemplate.opsForValue().set(
                    "captcha:" + captchaId,
                    code.toLowerCase(),
                    CAPTCHA_EXPIRATION,
                    TimeUnit.SECONDS
            );

            // 4. 将captchaId通过响应头返回给前端
            response.setHeader("captcha-id", captchaId);
            response.setHeader("Access-Control-Expose-Headers", "captcha-id");

            // 5. 设置响应头
            response.setContentType("image/png");

            // 6. 输出图片到前端
            captcha.out(response.getOutputStream());
        } catch (Exception e) {
            log.error("生成验证码失败", e);
            try {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.getWriter().write("验证码生成失败");
            } catch (Exception ex) {
                log.error("返回错误信息失败", ex);
            }
        }
    }

    /**
     * 验证验证码
     *
     * @param captchaId 验证码ID
     * @param code      用户输入的验证码
     * @return 验证结果
     */
    @Override
    public boolean validateCaptcha(String captchaId, String code) {
        try {
            // 从Redis中获取验证码
            String storedCode = stringRedisTemplate.opsForValue().get("captcha:" + captchaId);

            // 检查验证码是否存在
            if (storedCode == null) {
                return false;
            }

            // 比较验证码（忽略大小写）
            boolean isValid = storedCode.equalsIgnoreCase(code);

            // 验证成功后删除验证码（一次性使用）
            if (isValid) {
                stringRedisTemplate.delete("captcha:" + captchaId);
            }

            return isValid;
        } catch (Exception e) {
            log.error("验证验证码失败", e);
            return false;
        }
    }
}
