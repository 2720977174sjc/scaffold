package com.aurora.scaffold.entity;

import com.aurora.scaffold.dto.AddRoleRequest;
import com.aurora.scaffold.dto.UpdateRoleRequest;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Table("role")
@AllArgsConstructor
@NoArgsConstructor
public class Role {

    @Id(keyType = KeyType.Auto)
    private Long id;

    private String roleCode;

    private String roleName;

    private String description;


    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    //添加
    public Role(AddRoleRequest roleDTO) {
        this.roleCode = roleDTO.getRoleCode();
        this.roleName = roleDTO.getRoleName();
        this.description = roleDTO.getDescription();
        this.createTime = LocalDateTime.now();
        this.updateTime = LocalDateTime.now();
    }

    //更新
    public Role(UpdateRoleRequest roleDTO) {
        this.id = roleDTO.getId();
        this.roleCode = roleDTO.getRoleCode();
        this.roleName = roleDTO.getRoleName();
        this.description = roleDTO.getDescription();
        this.updateTime = LocalDateTime.now();
    }

}
