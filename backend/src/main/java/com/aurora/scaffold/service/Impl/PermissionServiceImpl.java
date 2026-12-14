package com.aurora.scaffold.service.Impl;

import com.aurora.scaffold.common.constant.ResultMessage;
import com.aurora.scaffold.common.util.ApiResponse;
import com.aurora.scaffold.dto.AddPermRequest;
import com.aurora.scaffold.vo.PermVO;
import com.aurora.scaffold.dto.UpdatePermRequest;
import com.aurora.scaffold.entity.Permission;
import com.aurora.scaffold.entity.RolePermission;
import com.aurora.scaffold.mapper.PermissionMapper;
import com.aurora.scaffold.mapper.RolePermissionMapper;
import com.aurora.scaffold.service.PermissionService;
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

@Slf4j
@Service
public class PermissionServiceImpl extends ServiceImpl<PermissionMapper, Permission> implements PermissionService {
    @Autowired
    private RolePermissionMapper rolePermissionMapper;
    @Autowired
    private PermissionMapper permissionMapper;



    /**
     * 添加权限
     * @param addPermRequest 添加权限请求
     * @return 新增结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ApiResponse<?> addPermission(AddPermRequest addPermRequest) {
        if(exists(new QueryWrapper().eq(Permission::getPermCode, addPermRequest.getPermCode()))) {
            log.error("权限编码已存在: {}", addPermRequest.getPermCode());
            return ApiResponse.error("权限编码已存在");
        }
        Permission permission = new Permission(addPermRequest);
        try {
            save(permission);
        } catch (Exception e) {
            log.error("添加权限失败：{}", e.getMessage());
            return ApiResponse.error(ResultMessage.OPERATION_FAILED);
        }
        return ApiResponse.success(ResultMessage.ADDED_SUCCESSFULLY);
    }

    /**
     * 删除权限
     * @param id 权限ID
     * @return 删除结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ApiResponse<?> deletePermission(Long id) {
        try {
            boolean b = removeById(id);
            rolePermissionMapper.deleteByQuery(new QueryWrapper().eq(RolePermission::getPermissionId, id));
            if (!b ) {
                log.error("删除权限失败：权限不存在");
                return ApiResponse.error("权限不存在");
            }
        } catch (Exception e) {
            log.error("删除权限失败：{}", e.getMessage());
            return ApiResponse.error(ResultMessage.OPERATION_FAILED);
        }
        return ApiResponse.success(ResultMessage.DELETED_SUCCESSFULLY);
    }

    /**
     * 查询所有权限（可选根据权限码或权限名或模块查询）
     * @param permCode 权限码
     * @param permName 权限名
     * @param module 模块
     * @return 权限列表
     */
     @Override
    public ApiResponse<?> getAllPermissions(String permCode, String permName, String module) {
        try {
            QueryWrapper queryWrapper = new QueryWrapper();
            if (StringUtils.hasText(permCode)) {
                queryWrapper.like(Permission::getPermCode, permCode);
            }
            if (StringUtils.hasText(permName)) {
                queryWrapper.like(Permission::getPermName, permName);
            }
            if (StringUtils.hasText(module)) {
                queryWrapper.like(Permission::getModule, module);
            }
            List<Permission> permissions = list(queryWrapper);
            List<PermVO> permVOList = permissions.stream().map(PermVO::new).collect(Collectors.toList());
            return ApiResponse.success(ResultMessage.QUERY_SUCCESSFULLY, permVOList);
        } catch (Exception e) {
            log.error("查询权限失败：{}", e.getMessage());
            return ApiResponse.error(ResultMessage.OPERATION_FAILED);
        }
    }

    /**
     * 修改权限
     * @param updatePermRequest 更新权限请求
     * @return 修改结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ApiResponse<?> updatePermission(UpdatePermRequest updatePermRequest) {
        // 1. 检查要修改的角色是否存在
        Permission existingPermission = getById(updatePermRequest.getId());
        if (existingPermission == null) {
            log.error("修改权限失败：权限不存在，ID={}", updatePermRequest.getId());
            return ApiResponse.error("权限不存在");
        }

        // 2. 检查角色编码是否重复（排除自身）
        if (updatePermRequest.getPermCode() != null && !updatePermRequest.getPermCode().equals(existingPermission.getPermCode())) {
            boolean codeExists = this.exists(new QueryWrapper().where(Permission::getPermCode).eq(updatePermRequest.getPermCode())
                    .and(Permission::getId).ne(updatePermRequest.getId()));
            if (codeExists) {
                log.error("修改权限失败：权限编码已存在，Code={}", updatePermRequest.getPermCode());
                return ApiResponse.error("权限编码已存在");
            }
        }

        // 3. 执行更新操作
        Permission permission = new Permission(updatePermRequest);
        try {
            boolean updated = updateById(permission);
            if (!updated) {
                log.error("修改权限失败：更新未生效，ID={}", updatePermRequest.getId());
                return ApiResponse.error(ResultMessage.OPERATION_FAILED);
            }
        } catch (Exception e) {
            log.error("修改权限失败：数据库异常，ID={}", updatePermRequest.getId(), e);
            return ApiResponse.error(ResultMessage.OPERATION_FAILED);
        }

        return ApiResponse.success(ResultMessage.MODIFIED_SUCCESSFULLY);
    }

    /**
     * 分配权限给角色
     * @param roleId 角色ID
     * @param permIds 权限ID列表
     * @return 分配结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ApiResponse<?> assignPermissionToRole(Long roleId, List<Long> permIds) {
        try {
            // 删除角色原有权限关系
            rolePermissionMapper.deleteByQuery(new QueryWrapper().eq(RolePermission::getRoleId, roleId));

            // 批量插入新角色权限关系
            if (!CollectionUtils.isEmpty(permIds)) {
                List<RolePermission> rolePermissions = permIds.stream()
                        .map(permId -> {
                            RolePermission rp = new RolePermission();
                            rp.setRoleId(roleId);
                            rp.setPermissionId(permId);
                            return rp;
                        })
                        .collect(Collectors.toList());

                rolePermissionMapper.insertBatch(rolePermissions);
            }
        } catch (Exception e) {
            log.error("为角色分配权限失败：{}", e.getMessage(), e);
            return ApiResponse.error(ResultMessage.OPERATION_FAILED);
        }
        return ApiResponse.success(ResultMessage.OPERATION_SUCCESSFULLY);
    }

    /**
     * 获取角色已分配的权限列表
     * @param roleId 角色ID
     * @return 已分配权限列表
     */
    @Override
    public ApiResponse<?> getAssignedPermsByRoleId(Long roleId) {
        try {
            // 先查询角色对应的权限ID列表
            List<Long> permIds = rolePermissionMapper.selectListByQuery(new QueryWrapper().eq(RolePermission::getRoleId, roleId))
                    .stream()
                    .map(RolePermission::getPermissionId)
                    .collect(Collectors.toList());

            // 根据权限ID列表查询完整的权限对象
            List<Permission> permissions = new ArrayList<>();
            if (!permIds.isEmpty()) {
                permissions = permissionMapper.selectListByQuery(new QueryWrapper().in(Permission::getId, permIds));
            }

            return ApiResponse.success(ResultMessage.QUERY_SUCCESSFULLY, permissions);
        } catch (Exception e) {
            log.error("查询角色已分配权限列表失败：{}", e.getMessage(), e);
            return ApiResponse.error(ResultMessage.OPERATION_FAILED);
        }
    }
}
