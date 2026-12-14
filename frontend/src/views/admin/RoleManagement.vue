<template>
    <div class="page-container">
        <el-card shadow="never" class="search-card">
            <el-form :model="searchForm" :inline="true" class="search-form">
                <el-form-item label="角色编码">
                    <el-input v-model="searchForm.roleCode" placeholder="请输入角色编码" clearable @keyup.enter="handleSearch">
                        <template #prefix>
                            <el-icon>
                                <Search />
                            </el-icon>
                        </template>
                    </el-input>
                </el-form-item>
                <el-form-item label="角色名称">
                    <el-input v-model="searchForm.roleName" placeholder="请输入角色名称" clearable @keyup.enter="handleSearch">
                        <template #prefix>
                            <el-icon>
                                <User />
                            </el-icon>
                        </template>
                    </el-input>
                </el-form-item>
                <el-form-item class="search-btns">
                    <el-tooltip content="查询" placement="top">
                        <el-button type="primary" @click="handleSearch" circle>
                            <el-icon>
                                <Search />
                            </el-icon>
                        </el-button>
                    </el-tooltip>

                    <el-tooltip content="重置" placement="top">
                        <el-button @click="resetSearch" circle>
                            <el-icon>
                                <Refresh />
                            </el-icon>
                        </el-button>
                    </el-tooltip>
                </el-form-item>
            </el-form>
        </el-card>

        <el-card shadow="never" class="table-card">
            <div class="table-header">
                <div class="left-panel">
                    <span class="title">角色列表</span>
                </div>
                <div class="right-panel">
                    <el-tooltip content="新增角色" placement="top">
                        <el-button type="primary" @click="handleAdd" circle>
                            <el-icon>
                                <Plus />
                            </el-icon>
                        </el-button>
                    </el-tooltip>
                </div>
            </div>

            <el-table :data="tableData" v-loading="loading" style="width: 100%" :header-cell-style="{
                background: '#f5f7fa',
                color: '#606266',
                fontWeight: '600'
            }" class="custom-table" stripe>
                <el-table-column prop="id" label="ID" width="80" align="center" />
                <el-table-column prop="roleCode" label="角色编码" min-width="120" show-overflow-tooltip />
                <el-table-column prop="roleName" label="角色名称" min-width="150" show-overflow-tooltip />
                <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
                <el-table-column prop="createTime" label="创建时间" min-width="170" align="center" />
                <el-table-column prop="updateTime" label="更新时间" min-width="170" align="center" />
                <el-table-column label="操作" width="220" fixed="right" align="center">
                    <template #default="scope">
                        <el-button type="primary" link size="small" @click="handleEdit(scope.row)">
                            <el-icon>
                                <Edit />
                            </el-icon> 编辑
                        </el-button>
                        <el-button type="success" link size="small" @click="handleAssignPermissions(scope.row)">
                            <el-icon>
                                <Setting />
                            </el-icon> 分配权限
                        </el-button>
                        <el-button type="danger" link size="small" @click="handleDelete(scope.row)">
                            <el-icon>
                                <Delete />
                            </el-icon> 删除
                        </el-button>
                    </template>
                </el-table-column>
            </el-table>
        </el-card>

        <el-drawer v-model="drawerVisible" :title="drawerTitle" :size="drawerSize" direction="rtl" destroy-on-close
            @closed="handleDrawerClose">
            <el-form :model="form" :rules="rules" ref="formRef" label-width="80px" status-icon>
                <el-form-item label="角色编码" prop="roleCode">
                    <el-input v-model="form.roleCode" placeholder="请输入角色编码" />
                </el-form-item>
                <el-form-item label="角色名称" prop="roleName">
                    <el-input v-model="form.roleName" placeholder="请输入角色名称" />
                </el-form-item>
                <el-form-item label="描述" prop="description">
                    <el-input v-model="form.description" type="textarea" :rows="4" placeholder="请输入描述" />
                </el-form-item>
            </el-form>

            <template #footer>
                <div style="flex: auto">
                    <el-button @click="drawerVisible = false">取消</el-button>
                    <el-button type="primary" @click="submitForm" :loading="submitLoading">确定</el-button>
                </div>
            </template>
        </el-drawer>

        <!-- 权限分配抽屉 -->
        <el-drawer v-model="permissionDrawerVisible" title="分配权限" :size="drawerSize" direction="rtl" destroy-on-close
            @opened="handlePermissionDrawerOpen">
            <el-alert title="请选择要分配给该角色的权限" type="info" show-icon style="margin-bottom: 16px;" />

            <div style="margin-bottom: 16px;">
                <el-input v-model="permissionFilter" placeholder="搜索权限..." clearable>
                    <template #prefix>
                        <el-icon>
                            <Search />
                        </el-icon>
                    </template>
                </el-input>
            </div>

            <el-tree ref="permissionTreeRef" :data="filteredPermissions" show-checkbox node-key="id"
                :props="permissionProps" :default-checked-keys="selectedPermissionIds"
                :filter-node-method="filterPermissionNodes"
                style="border: 1px solid #ebeef5; border-radius: 4px; padding: 10px;">
                <template #default="{ node, data }">
                    <span class="permission-node">
                        <span>{{ data.permName }}</span>
                        <span class="permission-code">({{ data.permCode }})</span>
                    </span>
                </template>
            </el-tree>

            <template #footer>
                <div style="flex: auto">
                    <el-button @click="permissionDrawerVisible = false">取消</el-button>
                    <el-button type="primary" @click="submitPermissionAssignment"
                        :loading="permissionSubmitLoading">保存</el-button>
                </div>
            </template>
        </el-drawer>
    </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed, onUnmounted, nextTick, watch } from 'vue'
import { getRoleList, addRole, updateRole, deleteRole, getPermissionList, assignPermissionToRole, getRolePermissions } from '@/api/admin.js'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Edit, Delete, User, Plus, Setting } from '@element-plus/icons-vue'

//#region 响应式布局相关
const screenWidth = ref(window.innerWidth)
const drawerSize = computed(() => screenWidth.value < 768 ? '100%' : '500px')

const handleResize = () => {
    screenWidth.value = window.innerWidth
}
window.addEventListener('resize', handleResize)
onUnmounted(() => window.removeEventListener('resize', handleResize))
//#endregion

//#region 搜索相关
const searchForm = reactive({
    roleCode: '',
    roleName: ''
})

const handleSearch = () => {
    fetchRoleList()
}

const resetSearch = () => {
    searchForm.roleCode = ''
    searchForm.roleName = ''
    handleSearch()
}
//#endregion

//#region 表格数据相关
const tableData = ref([])
const loading = ref(false)

const fetchRoleList = async () => {
    loading.value = true
    try {
        const params = {
            ...searchForm
        }
        const res = await getRoleList(params)
        tableData.value = res.data
    } catch (error) {
        console.error('获取角色列表失败:', error)
    } finally {
        loading.value = false
    }
}
//#endregion

//#region 抽屉(Drawer)相关
const drawerVisible = ref(false)
const submitLoading = ref(false)
const formRef = ref(null)
const isEdit = ref(false)

const drawerTitle = computed(() => isEdit.value ? '编辑角色' : '新增角色')

// 定义一个初始状态对象，方便重置
const initialForm = {
    id: '',
    roleCode: '',
    roleName: '',
    description: ''
}

// 使用 reactive 定义表单
const form = reactive({ ...initialForm })

const rules = {
    roleCode: [
        { required: true, message: '请输入角色编码', trigger: 'blur' },
        { pattern: /^[A-Za-z]{2,30}$/, message: '角色编码只能包含英文大小写字母，长度为2-30个字符', trigger: 'blur' }
    ],
    roleName: [
        { required: true, message: '请输入角色名称', trigger: 'blur' },
        { min: 2, max: 6, message: '角色名称长度必须在2-6个字符之间', trigger: 'blur' }
    ],
    description: [
        { required: true, message: '请输入角色描述', trigger: 'blur' },
        { min: 2, max: 20, message: '角色描述长度必须在2-20个字符之间', trigger: 'blur' }
    ]
}

const handleAdd = () => {
    isEdit.value = false
    resetForm() // 确保数据是空的
    drawerVisible.value = true
    // 打开后清除校验（防止重置数据后触发 required 校验变红）
    nextTick(() => {
        if (formRef.value) formRef.value.clearValidate()
    })
}

const handleEdit = (row) => {
    isEdit.value = true
    // 先重置成初始状态，防止之前的脏数据残留
    resetForm()
    Object.assign(form, row)

    drawerVisible.value = true

    nextTick(() => {
        if (formRef.value) formRef.value.clearValidate()
    })
}

// 通用的重置方法
const resetForm = () => {
    Object.assign(form, initialForm)
}

const handleDrawerClose = () => {
    resetForm()
    if (formRef.value) {
        formRef.value.clearValidate()
    }
}
//#endregion

//#region 权限分配相关
const permissionDrawerVisible = ref(false)
const permissionSubmitLoading = ref(false)
const permissionTreeRef = ref(null)
const currentRole = ref({})
const allPermissions = ref([])
const selectedPermissionIds = ref([])
const permissionFilter = ref('')

// 权限树属性配置
const permissionProps = {
    label: 'permName',
    children: 'children'
}

// 过滤后的权限列表（用于树形组件）
const filteredPermissions = computed(() => {
    if (!permissionFilter.value) {
        return allPermissions.value
    }
    return filterPermissions(allPermissions.value, permissionFilter.value)
})

// 递归过滤权限
const filterPermissions = (permissions, keyword) => {
    return permissions.filter(permission => {
        // 检查当前节点是否匹配
        const matches = permission.permName.includes(keyword) ||
            permission.permCode.includes(keyword) ||
            permission.module?.includes(keyword)

        // 如果当前节点匹配，或者有子节点匹配，则保留该节点
        if (matches) {
            return true
        }

        // 检查子节点
        if (permission.children && permission.children.length) {
            const filteredChildren = filterPermissions(permission.children, keyword)
            if (filteredChildren.length) {
                // 如果有匹配的子节点，保留父节点但只保留匹配的子节点
                return true
            }
        }

        return false
    }).map(permission => {
        // 如果有过滤关键字，返回带有过滤后子节点的新对象
        if (permission.children && permission.children.length) {
            return {
                ...permission,
                children: filterPermissions(permission.children, keyword)
            }
        }
        return permission
    })
}

// 树节点过滤方法
const filterPermissionNodes = (value, data) => {
    if (!value) return true
    return data.permName.includes(value) ||
        data.permCode.includes(value) ||
        data.module?.includes(value)
}

// 处理权限分配按钮点击
const handleAssignPermissions = async (row) => {
    currentRole.value = row
    try {
        await fetchAllPermissions()
        permissionDrawerVisible.value = true
    } catch (error) {
        console.error('获取权限列表失败:', error)
    }
}

// 获取所有权限列表
const fetchAllPermissions = async () => {
    try {
        const res = await getPermissionList({})
        allPermissions.value = res.data.map(permission => ({
            ...permission,
            children: [] // 如果需要支持权限分类，可以在这里处理
        }))
    } catch (error) {
        console.error('获取权限列表失败:', error)
        ElMessage.error('获取权限列表失败')
        throw error // 重新抛出错误，让调用者知道获取权限失败
    }
}

// 权限抽屉打开时的处理
const handlePermissionDrawerOpen = async () => {
    // 获取当前角色已分配的权限
    try {
        if (!currentRole.value.id) {
            selectedPermissionIds.value = []
            return
        }
        const res = await getRolePermissions(currentRole.value.id)
        selectedPermissionIds.value = res.data?.map(permission => permission.id) || []

        // 设置默认选中的权限
        if (permissionTreeRef.value) {
            // 等待DOM更新后再设置选中项
            await nextTick()
            permissionTreeRef.value.setCheckedKeys(selectedPermissionIds.value)
        }
    } catch (error) {
        console.error('获取角色权限失败:', error)
        selectedPermissionIds.value = []
    }
}

// 提交权限分配
const submitPermissionAssignment = async () => {
    if (!currentRole.value.id) {
        ElMessage.warning('未选择角色')
        return
    }

    permissionSubmitLoading.value = true
    try {
        // 获取选中的权限ID
        const checkedKeys = permissionTreeRef.value.getCheckedKeys()
        const halfCheckedKeys = permissionTreeRef.value.getHalfCheckedKeys()

        // 合并选中的权限ID（包括半选中的父节点）
        const permIds = [...new Set([...checkedKeys, ...halfCheckedKeys])]

        // 调用API分配权限
        await assignPermissionToRole({
            roleId: currentRole.value.id,
            permIds: permIds
        })

        permissionDrawerVisible.value = false
    } catch (error) {
        console.error('权限分配失败:', error)
    } finally {
        permissionSubmitLoading.value = false
    }
}
//#endregion

//#region 提交表单
const submitForm = async () => {
    if (!formRef.value) return
    await formRef.value.validate(async (valid) => {
        if (valid) {
            submitLoading.value = true
            try {
                if (isEdit.value) {
                    const submitData = {
                        id: form.id,
                        roleCode: form.roleCode,
                        roleName: form.roleName,
                        description: form.description
                    }
                    await updateRole(submitData)
                } else {
                    const submitData = {
                        roleCode: form.roleCode,
                        roleName: form.roleName,
                        description: form.description
                    }
                    await addRole(submitData)
                }
                drawerVisible.value = false
                fetchRoleList()
            } catch (error) {
                console.error('操作失败:', error)
            } finally {
                submitLoading.value = false
            }
        }
    })
}
//#endregion

//#region 删除角色
const handleDelete = (row) => {
    if (!row.id) {
        ElMessage.warning('数据异常，无法获取ID')
        return
    }
    ElMessageBox.confirm(
        `确定要删除角色 "${row.roleName}" 吗？此操作不可恢复。`,
        '警告',
        { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    ).then(async () => {
        try {
            await deleteRole(row.id)
            fetchRoleList()
        } catch (error) {
            console.error('删除角色失败:', error)
        }
    }).catch(() => { })
}
//#endregion

onMounted(() => {
    fetchRoleList()
})
</script>

<style scoped lang="scss">
.page-container {
    padding: 20px;
    background-color: #f0f2f5;
    min-height: 100%;

    .search-card {
        margin-bottom: 16px;
        border: none;
        border-radius: 8px;

        :deep(.el-card__body) {
            padding: 20px 20px 0 20px;
        }

        .search-form {
            display: flex;
            flex-wrap: wrap;

            .el-form-item {
                margin-bottom: 20px;
                margin-right: 24px;
            }

            @media (max-width: 768px) {
                .el-form-item {
                    margin-right: 10px;
                    width: 100%;

                    :deep(.el-form-item__content),
                    :deep(.el-input),
                    :deep(.el-select) {
                        width: 100% !important;
                    }
                }

                .search-btns {
                    width: 100%;

                    :deep(.el-form-item__content) {
                        justify-content: center;
                    }
                }
            }
        }
    }

    .table-card {
        border: none;
        border-radius: 8px;

        .table-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 20px;

            .title {
                font-size: 16px;
                font-weight: 600;
                color: #303133;
                position: relative;
                padding-left: 12px;

                &::before {
                    content: '';
                    position: absolute;
                    left: 0;
                    top: 50%;
                    transform: translateY(-50%);
                    width: 4px;
                    height: 16px;
                    background-color: #409eff;
                    border-radius: 2px;
                }
            }

            .right-panel {
                display: flex;
                gap: 12px;

                @media (max-width: 768px) {
                    .el-button {
                        padding: 8px 12px;
                        font-size: 12px;
                    }
                }
            }

            @media (max-width: 768px) {
                flex-direction: column;
                align-items: flex-start;
                gap: 12px;

                .right-panel {
                    width: 100%;
                    justify-content: center;
                }
            }
        }
    }
}

.permission-node {
    display: flex;
    justify-content: space-between;
    width: 100%;
}

.permission-code {
    color: #909399;
    font-size: 12px;
    margin-left: 8px;
}
</style>