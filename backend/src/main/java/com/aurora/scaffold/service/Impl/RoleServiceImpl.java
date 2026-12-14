package com.aurora.scaffold.service.Impl;

import com.aurora.scaffold.common.constant.ResultMessage;
import com.aurora.scaffold.common.util.ApiResponse;
import com.aurora.scaffold.dto.AddRoleRequest;
import com.aurora.scaffold.vo.RoleVO;
import com.aurora.scaffold.dto.UpdateRoleRequest;
import com.aurora.scaffold.entity.Role;
import com.aurora.scaffold.entity.RolePermission;
import com.aurora.scaffold.entity.UserRole;
import com.aurora.scaffold.mapper.RoleMapper;
import com.aurora.scaffold.mapper.RolePermissionMapper;
import com.aurora.scaffold.mapper.UserRoleMapper;
import com.aurora.scaffold.service.RoleService;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 角色服务实现类
 */
@Slf4j
@Service
public class RoleServiceImpl extends ServiceImpl<RoleMapper, Role> implements RoleService {
    @Autowired
    private UserRoleMapper userRoleMapper;
    @Autowired
    private RoleMapper roleMapper;
    @Autowired
    private RolePermissionMapper rolePermissionMapper;

    /**
     * 添加角色
     * @param addRoleRequest 添加角色请求
     * @return 添加结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ApiResponse<?> addRole(AddRoleRequest addRoleRequest) {
        if (exists(new QueryWrapper().where(Role::getRoleCode).eq(addRoleRequest.getRoleCode()))) {
            log.error("添加角色失败：角色编码已存在，Code={}", addRoleRequest.getRoleCode());
            return ApiResponse.error("角色编码已存在");
        }
        // 2. 转换为实体类并保存
        Role role = new Role(addRoleRequest);
        try {
            save(role);
        } catch (Exception e) {
            log.error("添加角色失败：{}", e.getMessage());
            return ApiResponse.error(ResultMessage.OPERATION_FAILED);
        }
        return ApiResponse.success(ResultMessage.ADDED_SUCCESSFULLY);
    }

    /**
     * 删除角色
     * @param id 角色ID
     * @return 删除结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ApiResponse<?> deleteRole(Long id) {
        try {
            boolean b = removeById(id);
            userRoleMapper.deleteByQuery(new QueryWrapper().where(UserRole::getRoleId).eq(id));
            rolePermissionMapper.deleteByQuery(new QueryWrapper().where(RolePermission::getRoleId).eq(id));
            if (!b) {
                log.error("删除角色失败：角色不存在");
                return ApiResponse.error("角色不存在");
            }
        } catch (Exception e) {
            log.error("删除角色失败：{}", e.getMessage());
            return ApiResponse.error(ResultMessage.OPERATION_FAILED);
        }
        return ApiResponse.success(ResultMessage.DELETED_SUCCESSFULLY);
    }

    /**
     * 修改角色
     *
     * @param updateRoleRequest 角色更新请求
     * @return 修改结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ApiResponse<?> updateRole(UpdateRoleRequest updateRoleRequest) {
        // 1. 检查要修改的角色是否存在
        Role existingRole = getById(updateRoleRequest.getId());
        if (existingRole == null) {
            log.error("修改角色失败：角色不存在，ID={}", updateRoleRequest.getId());
            return ApiResponse.error("角色不存在");
        }

        // 2. 检查角色编码是否重复（排除自身）
        if (updateRoleRequest.getRoleCode() != null && !updateRoleRequest.getRoleCode().equals(existingRole.getRoleCode())) {
            boolean codeExists = this.exists(new QueryWrapper().where(Role::getRoleCode).eq(updateRoleRequest.getRoleCode())
                    .and(Role::getId).ne(updateRoleRequest.getId()));
            if (codeExists) {
                log.error("修改角色失败：角色编码已存在，Code={}", updateRoleRequest.getRoleCode());
                return ApiResponse.error("角色编码已存在");
            }
        }

        // 3. 执行更新操作
        Role role = new Role(updateRoleRequest);
        try {
            boolean updated = updateById(role);
            if (!updated) {
                log.error("修改角色失败：更新未生效，ID={}", updateRoleRequest.getId());
                return ApiResponse.error(ResultMessage.OPERATION_FAILED);
            }
        } catch (Exception e) {
            log.error("修改角色失败：数据库异常，ID={}", updateRoleRequest.getId(), e);
            return ApiResponse.error(ResultMessage.OPERATION_FAILED);
        }

        return ApiResponse.success(ResultMessage.MODIFIED_SUCCESSFULLY);
    }

     /**
     * 查询角色
     * @param roleCode 角色编码
     * @param roleName 角色名称
     * @return 角色列表
     */
    @Override
    public ApiResponse<?> selectRole(String roleCode, String roleName) {
        try {
            QueryWrapper queryWrapper = new QueryWrapper();
            if (StringUtils.hasText(roleCode)) {
                queryWrapper.like(Role::getRoleCode, roleCode);
            }
            if (StringUtils.hasText(roleName)) {
                queryWrapper.like(Role::getRoleName, roleName);
            }
            List<RoleVO> roleVOS = list(queryWrapper).stream()
                    .map(RoleVO::new)
                    .collect(Collectors.toList());
            return ApiResponse.success(ResultMessage.QUERY_SUCCESSFULLY, roleVOS);
        } catch (Exception e) {
            log.error("查询角色失败：{}", e.getMessage());
            return ApiResponse.error(ResultMessage.OPERATION_FAILED);
        }
    }

    /**
     * 为用户分配角色
     * @param userId 用户ID
     * @param roleIds 角色ID列表
     * @return 分配结果
     */
     @Override
    @Transactional(rollbackFor = Exception.class)
    public ApiResponse<?> assignRoleToUser(String userId, List<Long> roleIds) {
        try {
            // 删除用户原有角色关系
            userRoleMapper.deleteByQuery(new QueryWrapper().eq(UserRole::getUserId, userId));

            // 批量插入新角色关系
            if (!CollectionUtils.isEmpty(roleIds)) {
                List<UserRole> userRoles = roleIds.stream()
                        .map(roleId -> {
                            UserRole ur = new UserRole();
                            ur.setUserId(userId);
                            ur.setRoleId(roleId);
                            return ur;
                        })
                        .collect(Collectors.toList());

                userRoleMapper.insertBatch(userRoles);
            }
        } catch (Exception e) {
            log.error("为用户分配角色失败：{}", e.getMessage(), e);
            return ApiResponse.error(ResultMessage.OPERATION_FAILED);
        }
        return ApiResponse.success(ResultMessage.OPERATION_SUCCESSFULLY);
    }

    /**
     * 查询用户已分配的角色
     * @param userId 用户ID
     * @return 用户角色列表
     */
// ... existing code ...
    @Override
    public ApiResponse<?> selectUserRoles(String userId) {
        try {
            // 先查询用户的角色ID列表
            List<Long> roleIds = userRoleMapper.selectListByQuery(new QueryWrapper().eq(UserRole::getUserId, userId))
                    .stream()
                    .map(UserRole::getRoleId)
                    .collect(Collectors.toList());

            // 根据角色ID列表查询完整的角色信息
            List<Role> roles = new ArrayList<>();
            if (!roleIds.isEmpty()) {
                roles = roleMapper.selectListByQuery(new QueryWrapper().in(Role::getId, roleIds));
            }

            // 转换为RoleVO对象
            List<RoleVO> roleVOs = roles.stream()
                    .map(RoleVO::new)
                    .collect(Collectors.toList());

            return ApiResponse.success(ResultMessage.QUERY_SUCCESSFULLY, roleVOs);
        } catch (Exception e) {
            log.error("查询用户已分配角色失败：{}", e.getMessage(), e);
            return ApiResponse.error(ResultMessage.OPERATION_FAILED);
        }
    }
// ... existing code ...


}
