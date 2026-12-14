import request from '@/api/request.js'

//----------------------------------用户管理部分----------------------------------

// 获取用户列表(分页查询)
export function getUserList(params) {
    return request({
        url: '/admin/users/select',
        method: 'get',
        params,
        showSuccessMessage: false
    })
}

// 更新用户信息
export function updateUser(userData) {
    return request({
        url: '/admin/users/update',
        method: 'post',
        data: userData,
        showSuccessMessage: true
    })
}

// 删除用户
export function deleteUser(id) {
    return request({
        url: `/admin/users/delete`,
        method: 'post',
        params: {
            id
        },
        showSuccessMessage: true
    })
}

//批量删除用户
export function batchDeleteUsers(userIds) {
    return request({
        url: '/admin/users/batch-delete',
        method: 'post',
        params: {
            userIds
        },
        showSuccessMessage: true
    })
}



// 批量导入用户
export function batchImportUsers(file) {
    const formData = new FormData()
    formData.append('file', file)

    return request({
        url: '/admin/users/batch-import',
        method: 'post',
        data: formData,
        headers: {
            'Content-Type': 'multipart/form-data'
        },
        showSuccessMessage: true
    })
}

// 启用/禁用用户
export function enableDisableUser(id, status) {
    return request({
        url: '/admin/users/enable-disable',
        method: 'post',
        data: {
            id,
            status
        },
        showSuccessMessage: false
    })
}

//----------------------------------用户管理部分----------------------------------


//----------------------------------角色管理部分----------------------------------

// 获取角色列表
export function getRoleList(params) {
    return request({
        url: '/admin/roles/select',
        method: 'get',
        params,
        showSuccessMessage: false
    })
}

// 更新角色信息
export function updateRole(roleData) {
    return request({
        url: '/admin/roles/update',
        method: 'post',
        data: roleData,
        showSuccessMessage: true
    })
}

// 删除角色
export function deleteRole(id) {
    return request({
        url: `/admin/roles/delete`,
        method: 'post',
        params: {
            id
        },
        showSuccessMessage: true
    })
}

//添加角色
export function addRole(roleData) {
    return request({
        url: '/admin/roles/add',
        method: 'post',
        data: roleData,
        showSuccessMessage: true
    })
}

//为用户分配角色
export function assignRoleToUser(data) {
    return request({
        url: '/admin/roles/assign',
        method: 'post',
        data: data,
        showSuccessMessage: true
    })
}

// 获取用户已分配的角色
export function getUserRoles(userId) {
    return request({
        url: `/admin/roles/assigned`,
        method: 'get',
        params: {
            userId
        },
        showSuccessMessage: false
    })
}



//----------------------------------角色管理部分----------------------------------


//----------------------------------权限管理部分----------------------------------

// 获取权限列表
export function getPermissionList(params) {
    return request({
        url: '/admin/permissions/select',
        method: 'get',
        params,
        showSuccessMessage: false
    })
}

// 更新权限信息
export function updatePermission(permissionData) {
    return request({
        url: '/admin/permissions/update',
        method: 'post',
        data: permissionData,
        showSuccessMessage: true
    })
}

// 删除权限
export function deletePermission(id) {
    return request({
        url: `/admin/permissions/delete`,
        method: 'post',
        params: {
            id
        },
        showSuccessMessage: true
    })
}

// 添加权限
export function addPermission(permissionData) {
    return request({
        url: '/admin/permissions/add',
        method: 'post',
        data: permissionData,
        showSuccessMessage: true
    })
}

// 分配权限给角色
export function assignPermissionToRole(data) {
    return request({
        url: '/admin/permissions/assign',
        method: 'post',
        data: data,
        showSuccessMessage: true
    })
}

// 获取角色已分配的权限
export function getRolePermissions(roleId) {
    return request({
        url: `/admin/permissions/assigned`,
        method: 'get',
        params: {
            roleId
        },
        showSuccessMessage: false
    })
}




//----------------------------------权限管理部分----------------------------------
