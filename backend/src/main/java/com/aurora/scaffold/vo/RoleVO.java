package com.aurora.scaffold.vo;

import com.aurora.scaffold.entity.Role;
import lombok.Data;

import java.time.format.DateTimeFormatter;

@Data
public class RoleVO {

    private Long id;

    private String roleCode;

    private String roleName;

    private String description;


    private String createTime;

    private String updateTime;

    public RoleVO(Role role) {
        this.id = role.getId();
        this.roleCode = role.getRoleCode();
        this.roleName = role.getRoleName();
        this.description = role.getDescription();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");


        this.createTime = role.getCreateTime() != null ? role.getCreateTime().format(formatter) : null;
        this.updateTime = role.getUpdateTime() != null ? role.getUpdateTime().format(formatter) : null;
    }
}
