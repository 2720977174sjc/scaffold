package com.aurora.scaffold.entity;

import com.mybatisflex.annotation.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Table("user_role")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserRole {

    private String userId;

    private Long roleId;

}
