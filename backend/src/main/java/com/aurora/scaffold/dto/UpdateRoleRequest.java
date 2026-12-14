package com.aurora.scaffold.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateRoleRequest {
    /**
     * 角色ID
     */
    @NotNull(message = "角色ID不能为空")
    private Long id;

    /**
     * 角色编码
     */
    @NotBlank(message = "角色编码不能为空")
    @Pattern(
            regexp = "^[a-zA-Z0-9_]{2,30}$",
            message = "角色编码只能包含英文大小写字母、数字和下划线，长度为2-30个字符"
    )
    private String roleCode;

    /**
     * 角色名称
     */
    @NotBlank(message = "角色名称不能为空")
    @Size(min = 2, max = 6, message = "角色名称长度必须在2-6个字符之间")
    private String roleName;

    /**
     * 角色描述
     */
    @NotBlank(message = "角色描述不能为空")
    @Size(min = 2, max = 20, message = "角色描述长度必须在2-20个字符之间")
    private String description;

}
