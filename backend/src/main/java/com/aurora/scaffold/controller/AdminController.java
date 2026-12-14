package com.aurora.scaffold.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaCheckRole;
import com.aurora.scaffold.common.annotation.Idempotent;
import com.aurora.scaffold.common.util.ApiResponse;
import com.aurora.scaffold.dto.*;
import com.aurora.scaffold.service.PermissionService;
import com.aurora.scaffold.service.RoleService;
import com.aurora.scaffold.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 管理员控制器
 */
@Slf4j
@RestController
@RequestMapping("/admin")
@SaCheckLogin
@SaCheckRole("ADMIN")
public class AdminController {
    @Autowired
    private RoleService roleService;
    @Autowired
    private UserService userService;
    @Autowired
    private PermissionService permissionService;


    // ========== 用户管理（/admin/users） ==========

    /**
     * 注册用户
     *
     * @param registerUserRequest 用户注册请求
     * @return 注册结果
     */
    @PostMapping("/users/register")
    @Idempotent(timeout = 2, message = "您已提交注册，请勿重复操作")
    public ApiResponse<?> register(@RequestBody @Validated RegisterUserRequest registerUserRequest) {
        return userService.register(registerUserRequest);
    }

    /**
     * 批量导入用户
     *
     * @param file Excel文件
     * @return 导入结果
     */
    @PostMapping("/users/batch-import")
    @Idempotent(timeout = 10, message = "您已提交批量导入，请勿重复操作")
    public ApiResponse<?> batchImportUsers(@RequestBody MultipartFile file) {
        return userService.batchImportUsers(file);
    }

    /**
     * 分页查询用户列表
     *
     * @param page 页码
     * @param size 每页数量
     * @return 用户列表
     */
    @GetMapping("/users/select")
    public ApiResponse<?> selectUserList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String userName,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) Integer status) {
        return userService.selectUserList(page, size, userName, phone, status);
    }

    /**
     * 更新用户信息
     *
     * @param updateUserRequest 用户更新请求
     * @return 更新结果
     */
    @PostMapping("/users/update")
    @Idempotent(key = "#updateUserRequest.id", timeout = 2, message = "您已提交更新，请勿重复操作")
    public ApiResponse<?> updateUser(@RequestBody @Validated UpdateUserRequest updateUserRequest) {
        return userService.updateUser(updateUserRequest);
    }

    /**
     * 删除用户
     *
     * @param id 用户ID
     * @return 删除结果
     */
    @PostMapping("/users/delete")
    @Idempotent(key = "#id", timeout = 2, message = "您已提交删除，请勿重复操作")
    public ApiResponse<?> deleteUser(@RequestParam String id) {
        return userService.deleteUser(id);
    }


    /**
     * 批量删除用户
     *
     * @param userIds 用户ID列表
     * @return 删除结果
     */
    @PostMapping("/users/batch-delete")
    public ApiResponse<?> batchDeleteUsers(@RequestParam List<String> userIds) {
        return userService.batchDeleteUsers(userIds);
    }


    /**
     * 启用/禁用用户
     *
     * @param userStatusRequest 用户状态请求
     * @return 操作结果
     */
    @PostMapping("/users/enable-disable")
    public ApiResponse<?> enableDisableUser(@RequestBody @Validated UserStatusRequest userStatusRequest) {
        return userService.enableDisableUser(userStatusRequest.getId(), userStatusRequest.getStatus());
    }


// ========== 角色管理（/admin/roles） ==========

    /**
     * 添加角色
     *
     * @param addRoleRequest 角色DTO
     * @return 添加结果
     */
    @PostMapping("/roles/add")
    public ApiResponse<?> addRole(@RequestBody @Validated AddRoleRequest addRoleRequest) {
        return roleService.addRole(addRoleRequest);
    }

    /**
     * 删除角色
     *
     * @param id 角色ID
     * @return 删除结果
     */
    @PostMapping("/roles/delete")
    @Idempotent(key = "#id", timeout = 2, message = "您已提交删除，请勿重复操作")
    public ApiResponse<?> deleteRole(@RequestParam Long id) {
        return roleService.deleteRole(id);
    }

    /**
     * 修改角色
     *
     * @param updateRoleRequest 角色更新请求
     * @return 修改结果
     */
    @PostMapping("/roles/update")
    @Idempotent(key = "#updateRoleRequest.id", timeout = 2, message = "您已提交更新，请勿重复操作")
    public ApiResponse<?> updateRole(@RequestBody @Validated UpdateRoleRequest updateRoleRequest) {
        return roleService.updateRole(updateRoleRequest);
    }

    /**
     * 查询角色
     *
     * @param roleCode 角色编码
     * @param roleName 角色名称
     * @return 角色列表
     */
    @GetMapping("/roles/select")
    public ApiResponse<?> selectRole(
            @RequestParam(required = false) String roleCode,
            @RequestParam(required = false) String roleName) {
        return roleService.selectRole(roleCode, roleName);
    }

    /**
     * 为用户分配角色
     *
     * @param assignRoleRequest 分配角色请求
     * @return 分配结果
     */
    @PostMapping("/roles/assign")
    @Idempotent(key = "#assignRoleRequest.userId", timeout = 2, message = "您已提交分配，请勿重复操作")
    public ApiResponse<?> assignRoleToUser(@RequestBody @Validated AssignRoleRequest assignRoleRequest) {
        return roleService.assignRoleToUser(assignRoleRequest.getUserId(), assignRoleRequest.getRoleIds());
    }

    /**
     * 查询用户已分配的角色
     *
     * @param userId 用户ID
     * @return 用户角色列表
     */
    @GetMapping("/roles/assigned")
    public ApiResponse<?> selectUserRoles(@RequestParam String userId) {
        return roleService.selectUserRoles(userId);
    }


    // ========== 权限管理（/admin/permissions） ==========

    /**
     * 添加权限
     *
     * @param addPermRequest 添加权限请求
     * @return 添加结果
     */
    @PostMapping("/permissions/add")
    public ApiResponse<?> addPermission(@RequestBody @Validated AddPermRequest addPermRequest) {
        return permissionService.addPermission(addPermRequest);
    }

    /**
     * 删除权限
     *
     * @param id 权限ID
     * @return 删除结果
     */
    @PostMapping("/permissions/delete")
    @Idempotent(key = "#id", timeout = 2, message = "您已提交删除，请勿重复操作")
    public ApiResponse<?> deletePermission(@RequestParam Long id) {
        return permissionService.deletePermission(id);
    }

    /**
     * 修改权限
     *
     * @param updatePermRequest 更新权限请求
     * @return 修改结果
     */
    @PostMapping("/permissions/update")
    @Idempotent(key = "#updatePermRequest.id", timeout = 2, message = "您已提交更新，请勿重复操作")
    public ApiResponse<?> updatePermission(@RequestBody @Validated UpdatePermRequest updatePermRequest) {
        return permissionService.updatePermission(updatePermRequest);
    }

    /**
     * 查询权限
     * @param permCode 权限码
     * @param permName 权限名
     * @param module 模块
     * @return 权限列表
     */
    @GetMapping("/permissions/select")
    public ApiResponse<?> selectPermission(
            @RequestParam(required = false) String permCode,
            @RequestParam(required = false) String permName,
            @RequestParam(required = false) String module
    ) {
        return permissionService.getAllPermissions(permCode, permName, module);
    }

    /**
     * 为角色分配权限
     *
     * @param assignPermRequest 分配权限请求
     * @return 分配结果
     */
    @PostMapping("/permissions/assign")
    @Idempotent(key = "#assignPermRequest.roleId", timeout = 5, message = "您已提交分配，请勿重复操作")
    public ApiResponse<?> assignPermissionToRole(@RequestBody @Validated AssignPermRequest assignPermRequest) {
        return permissionService.assignPermissionToRole(assignPermRequest.getRoleId(), assignPermRequest.getPermIds());
    }

     /**
     * 获取角色已分配的权限列表
     * @param roleId 角色ID
     * @return 已分配权限ID列表
     */
    @GetMapping("/permissions/assigned")
    public ApiResponse<?> getAssignedPermsByRoleId(@RequestParam Long roleId) {
        return permissionService.getAssignedPermsByRoleId(roleId);
    }


}
