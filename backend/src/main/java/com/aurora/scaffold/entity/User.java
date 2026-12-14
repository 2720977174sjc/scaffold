package com.aurora.scaffold.entity;

import com.aurora.scaffold.dto.UpdateUserRequest;
import lombok.AllArgsConstructor;
import lombok.Data;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.Table;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 用户实体类
 */
@Data
@Table("user")
@AllArgsConstructor
@NoArgsConstructor
public class User {

    /**
     * 主键ID
     */
    @Id
    private String  id;

    /**
     * 用户名
     */
    private String userName;

    /**
     * 密码
     */
    private String passWord;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 昵称
     */
    private String nickName;

    /**
     * 状态：0-禁用，1-启用
     */
    private Integer status = 1;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    //注册
    public User(String userName, String passWord, String email, String phone) {
        this.id = UUID.randomUUID().toString();
        this.userName = userName;
        this.passWord = passWord;
        this.email = email;
        this.phone = phone;
        this.createTime = LocalDateTime.now();
        this.updateTime = LocalDateTime.now();
    }

    //更新
    public User(UpdateUserRequest updateUserDTO) {
        this.id = updateUserDTO.getId();
        this.userName = updateUserDTO.getUserName();
        this.email = updateUserDTO.getEmail();
        this.phone = updateUserDTO.getPhone();
        this.updateTime = LocalDateTime.now();
        this.status = updateUserDTO.getStatus();
    }

}