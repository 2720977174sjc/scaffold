package com.aurora.scaffold.entity;

import com.mybatisflex.annotation.Table;
import lombok.Data;

@Table("role_permission")
@Data
public class RolePermission {

    private Long roleId;

    private Long permissionId;

}
