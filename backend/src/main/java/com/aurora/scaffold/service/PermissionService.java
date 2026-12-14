package com.aurora.scaffold.service;

import com.aurora.scaffold.common.util.ApiResponse;
import com.aurora.scaffold.dto.AddPermRequest;
import com.aurora.scaffold.dto.UpdatePermRequest;
import com.aurora.scaffold.entity.Permission;
import com.mybatisflex.core.service.IService;

import java.util.List;

public interface PermissionService extends IService<Permission> {
    /**
     * 添加权限
     * @param addPermRequest 添加权限请求
     * @return 新增结果
     */
     ApiResponse<?> addPermission(AddPermRequest addPermRequest);

     /**
     * 删除权限
     * @param id 权限ID
     * @return 删除结果
     */
     ApiResponse<?> deletePermission(Long id);

     /**
     * 获取所有权限（可选根据权限码或权限名查询）
     * @param permCode 权限码
     * @param permName 权限名
     * @param module 模块
     * @return 所有权限列表
     */
     ApiResponse<?> getAllPermissions(String permCode, String permName, String module);

     /**
     * 更新权限
     * @param updatePermRequest 更新权限请求
     * @return 更新结果
     */
     ApiResponse<?> updatePermission(UpdatePermRequest updatePermRequest);

     /**
     * 分配权限给角色
     * @param roleId 角色ID
     * @param permIds 权限ID列表
     * @return 分配结果
     */
     ApiResponse<?> assignPermissionToRole(Long roleId, List<Long> permIds);

     /**
     * 获取角色已分配的权限列表
     * @param roleId 角色ID
     * @return 已分配权限列表
     */
     ApiResponse<?> getAssignedPermsByRoleId(Long roleId);

}
