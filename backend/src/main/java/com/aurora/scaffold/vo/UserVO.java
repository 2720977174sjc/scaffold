package com.aurora.scaffold.vo;

import com.aurora.scaffold.common.util.Encryption;
import com.aurora.scaffold.entity.User;
import lombok.Data;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Data
public class UserVO {
    /**
     * 主键ID
     */
    private String id;

    /**
     * 用户名
     */
    private String userName;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 手机号（已解密）
     */
    private String phone;
    /**
     * 状态：0-禁用，1-启用
     */
    private Integer status;

    /**
     * 创建时间（已格式化）
     */
    private String createTime;

     /**
     * 角色列表
     */
    private List<String> roles;

    public UserVO(User user) {
        this.id = user.getId();
        this.userName = user.getUserName();
        this.email = user.getEmail();
        this.status = user.getStatus();

        // 解密手机号
        if (user.getPhone() != null && !user.getPhone().isEmpty()) {
            try {
                this.phone = Encryption.aesDecrypt(user.getPhone());
            } catch (Exception e) {
                // 解密失败时保留原值
                this.phone = user.getPhone();
            }
        } else {
            this.phone = user.getPhone();
        }

        // 格式化时间
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        this.createTime = user.getCreateTime() != null ? user.getCreateTime().format(formatter) : null;
    }
}
