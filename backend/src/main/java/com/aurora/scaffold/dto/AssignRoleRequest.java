package com.aurora.scaffold.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;


@Data
public class AssignRoleRequest {
        /**
         * 用户ID
         */
        @NotNull(message = "用户ID不能为空")
        private String userId;

        /**
         * 角色ID列表
         */
        private List<Long> roleIds;
}
