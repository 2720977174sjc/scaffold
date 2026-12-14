package com.aurora.scaffold.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateUserRequest {
        /**
         * 用户ID
         */
        @NotNull(message = "用户ID不能为空")
        private String id;
        /**
         * 用户名
         */
        @NotBlank(message = "用户名不能为空")
        @Size(min = 4, max = 20, message = "用户名长度必须在4-20个字符之间")
        private String userName;
        /**
         * 手机号
         */
        @NotBlank(message = "手机号不能为空")
        private String phone;
        /**
         * 邮箱
         */
        @NotBlank(message = "邮箱不能为空")
        @Email(message = "邮箱格式不正确")
        private String email;

        /**
         * 状态
         */
        @NotNull(message = "状态不能为空")
        private Integer status;

}
