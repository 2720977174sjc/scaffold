package com.aurora.scaffold.service.Impl;

import cn.dev33.satoken.stp.StpInterface;
import com.aurora.scaffold.entity.Role;
import com.aurora.scaffold.mapper.PermissionMapper;
import com.aurora.scaffold.mapper.RoleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class StpInterfaceImpl implements StpInterface {
    @Autowired
    private RoleMapper roleMapper;
    @Autowired
    private PermissionMapper permissionMapper;


    /**
     * 获取用户权限列表
     */
    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        String userId = (String) loginId;
        if (userId == null) {
            return Collections.emptyList();
        }

        List<Role> roles = roleMapper.selectRolesByUserId(userId);
        List<Long> roleIds = roles.stream().map(Role::getId).toList();
        return permissionMapper.selectPermissionCodesByRoleIds(roleIds);
    }
    /**
     * 获取用户角色列表
     */
    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        String userId = (String) loginId;
        if (userId == null) {
            return Collections.emptyList();
        }
        List<Role> roles = roleMapper.selectRolesByUserId(userId);
        return roles.stream().map(Role::getRoleCode).toList();
    }
}
