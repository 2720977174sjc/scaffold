package com.aurora.scaffold.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 分配权限请求
 */
@Data
public class AssignPermRequest {
    /**
     * 角色ID
     */
    @NotNull(message = "角色ID不能为空")
    private Long roleId;
     /**
     * 权限ID列表
     */
    private List<Long> permIds;
}
