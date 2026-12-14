package com.aurora.scaffold.service;

import com.aurora.scaffold.common.util.ApiResponse;
import com.aurora.scaffold.dto.AddRoleRequest;
import com.aurora.scaffold.dto.UpdateRoleRequest;
import com.aurora.scaffold.entity.Role;
import com.mybatisflex.core.service.IService;

import java.util.List;

public interface RoleService extends IService<Role> {
    /**
     * 添加角色
     * @return 添加结果
     */
    ApiResponse<?> addRole(AddRoleRequest addRoleRequest);

    /**
     * 删除角色
     * @param id 角色ID
     * @return 删除结果
     */
    ApiResponse<?> deleteRole(Long id);

    /**
     * 修改角色
     * @param updateRoleRequest 角色更新请求
     * @return 修改结果
     */
    ApiResponse<?> updateRole(UpdateRoleRequest updateRoleRequest);

    /**
     * 查询角色
     * @param roleCode 角色编码
     * @param roleName 角色名称
     * @return 角色列表
     */
    ApiResponse<?> selectRole(String roleCode, String roleName);

    /**
     * 为用户分配角色
     * @param userId 用户ID
     * @param roleIds 角色ID列表
     * @return 分配结果
     */
    ApiResponse<?> assignRoleToUser(String userId, List<Long> roleIds);

    /**
     * 查询用户已分配的角色
     * @param userId 用户ID
     * @return 用户角色列表
     */
    ApiResponse<?> selectUserRoles(String userId);
}
