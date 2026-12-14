package com.aurora.scaffold.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UserStatusRequest {
        /**
         * 用户ID
         */
        @NotNull(message = "用户ID不能为空")
        private String id;
        /**
         * 状态
         */
        @NotNull(message = "状态不能为空")
        private Integer status;
}
