package com.aurora.scaffold.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class UpdatePermRequest {
    /**
     * 权限ID
     */
    @NotNull(message = "权限ID不能为空")
    private Long id;

    /**
     * 权限编码
     */
    @NotBlank(message = "权限编码不能为空")
    @Pattern(regexp = "^[a-zA-Z]+:[a-zA-Z]+$", message = "权限编码格式不正确，应为 'xxx:yyy' 形式，仅允许英文字母")
    private String permCode;
    /**
     * 权限名称
     */
    @NotBlank(message = "权限名称不能为空")
    private String permName;
    /**
     * 所属模块
     */
    @NotBlank(message = "所属模块不能为空")
    private String module;
    /**
     * 权限描述
     */
    private String description;
}
