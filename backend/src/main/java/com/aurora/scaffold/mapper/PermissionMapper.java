package com.aurora.scaffold.mapper;

import com.aurora.scaffold.entity.Permission;
import com.mybatisflex.core.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface PermissionMapper extends BaseMapper<Permission> {
    /**
     * 根据多个角色 ID 查询去重的权限编码
     */
    @Select("""
        SELECT DISTINCT p.perm_code
        FROM permission p
        INNER JOIN role_permission rp ON p.id = rp.permission_id
        WHERE rp.role_id IN
        <foreach collection="roleIds" item="id" open="(" separator="," close=")">
            #{id}
        </foreach>
        """)
    List<String> selectPermissionCodesByRoleIds(@Param("roleIds") List<Long> roleIds);

}
