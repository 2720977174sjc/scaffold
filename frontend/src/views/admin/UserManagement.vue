<template>
    <div class="page-container">
        <el-card shadow="never" class="search-card">
            <el-form :model="searchForm" :inline="true" class="search-form">
                <el-form-item label="用户名">
                    <el-input v-model="searchForm.userName" placeholder="请输入用户名" clearable @keyup.enter="handleSearch">
                        <template #prefix><el-icon>
                                <Search />
                            </el-icon></template>
                    </el-input>
                </el-form-item>
                <el-form-item label="手机号">
                    <el-input v-model="searchForm.phone" placeholder="请输入手机号" clearable @keyup.enter="handleSearch">
                        <template #prefix><el-icon>
                                <Iphone />
                            </el-icon></template>
                    </el-input>
                </el-form-item>
                <el-form-item label="状态">
                    <el-select v-model="searchForm.status" placeholder="全部状态" clearable style="width: 140px;">
                        <el-option label="启用" :value="1" />
                        <el-option label="禁用" :value="0" />
                    </el-select>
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
                    <span class="title">用户列表</span>
                </div>
                <div class="right-panel">
                    <el-tooltip content="批量导入" placement="top">
                        <el-button type="primary" @click="handleBatchImport" circle>
                            <el-icon>
                                <Upload />
                            </el-icon>
                        </el-button>
                    </el-tooltip>
                    <el-tooltip content="批量删除" placement="top">
                        <el-button type="danger" @click="handleBatchDelete" :disabled="selectedUsers.length === 0"
                            circle>
                            <el-icon>
                                <Delete />
                            </el-icon>
                        </el-button>
                    </el-tooltip>
                </div>
            </div>

            <el-table :data="tableData" v-loading="loading" style="width: 100%"
                :header-cell-style="{ background: '#f5f7fa', color: '#606266', fontWeight: '600' }" class="custom-table"
                stripe @selection-change="handleSelectionChange">
                <el-table-column type="selection" width="55" align="center" />

                <el-table-column prop="id" label="ID" min-width="80" align="center" show-overflow-tooltip />

                <el-table-column label="用户名" min-width="150" show-overflow-tooltip>
                    <template #default="scope">
                        <div class="user-cell">
                            <!-- <el-avatar :size="32"
                                :src="scope.row.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" /> -->
                            <span class="username">{{ scope.row.userName }}</span>
                        </div>
                    </template>
                </el-table-column>

                <el-table-column prop="email" label="邮箱" min-width="180" show-overflow-tooltip class-name="hidden-xs" />

                <el-table-column label="手机号" width="150" align="center">
                    <template #default="scope">
                        <el-tooltip content="点击切换显示/隐藏" placement="top" :enterable="false">
                            <div class="phone-wrapper" @click="togglePhoneVisibility(scope.row.id)">
                                <span class="phone-text">
                                    {{ isPhoneVisible(scope.row.id) ? scope.row.phone : maskPhone(scope.row.phone) }}
                                </span>
                                <el-icon class="phone-icon" :class="{ 'is-visible': isPhoneVisible(scope.row.id) }">
                                    <View v-if="isPhoneVisible(scope.row.id)" />
                                    <Hide v-else />
                                </el-icon>
                            </div>
                        </el-tooltip>
                    </template>
                </el-table-column>

                <el-table-column prop="status" label="状态" width="100" align="center">
                    <template #default="scope">
                        <el-switch v-model="scope.row.status" :active-value="1" :inactive-value="0"
                            active-color="#13ce66" inactive-color="#ff4949" inline-prompt active-text="启用"
                            inactive-text="禁用" @change="handleStatusChange(scope.row)" />
                    </template>
                </el-table-column>

                <el-table-column label="角色" min-width="150" align="center">
                    <template #default="scope">
                        <div class="roles-container">
                            <el-tag v-for="(role, index) in scope.row.roles" :key="index" type="primary" effect="light"
                                class="role-tag">
                                {{ role }}
                            </el-tag>
                        </div>
                    </template>
                </el-table-column>

                <el-table-column prop="createTime" label="创建时间" min-width="170" align="center"
                    class-name="hidden-sm-and-down" />

                <el-table-column label="操作" width="220" fixed="right" align="center">
                    <template #default="scope">
                        <el-button type="primary" link size="small" @click="handleEdit(scope.row)">
                            <el-icon>
                                <Edit />
                            </el-icon> 编辑
                        </el-button>
                        <el-button type="success" link size="small" @click="handleAssignRoles(scope.row)">
                            <el-icon>
                                <User />
                            </el-icon> 分配角色
                        </el-button>
                        <el-button type="danger" link size="small" @click="handleDelete(scope.row)">
                            <el-icon>
                                <Delete />
                            </el-icon> 删除
                        </el-button>
                    </template>
                </el-table-column>
            </el-table>

            <div class="pagination-container">
                <el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
                    :current-page="currentPage" :page-sizes="[10, 20, 50, 100]" :page-size="pageSize"
                    :layout="paginationLayout" :total="total" background />
            </div>
        </el-card>

        <el-drawer v-model="drawerVisible" title="编辑用户" :size="drawerSize" direction="rtl" destroy-on-close
            @closed="handleDrawerClose">
            <el-form :model="form" :rules="rules" ref="formRef" label-width="80px" status-icon>
                <el-form-item label="用户名" prop="userName">
                    <el-input v-model="form.userName" placeholder="请输入用户名" />
                </el-form-item>
                <el-form-item label="邮箱" prop="email">
                    <el-input v-model="form.email" placeholder="请输入邮箱" />
                </el-form-item>
                <el-form-item label="手机号" prop="phone">
                    <el-input v-model="form.phone" placeholder="请输入手机号" />
                </el-form-item>
                <el-form-item label="状态" prop="status">
                    <el-radio-group v-model="form.status">
                        <el-radio :label="1">启用</el-radio>
                        <el-radio :label="0">禁用</el-radio>
                    </el-radio-group>
                </el-form-item>
            </el-form>

            <template #footer>
                <div style="flex: auto">
                    <el-button @click="drawerVisible = false">取消</el-button>
                    <el-button type="primary" @click="submitForm" :loading="submitLoading">确定</el-button>
                </div>
            </template>
        </el-drawer>

        <!-- 批量导入对话框 -->
        <el-dialog title="批量导入用户" v-model="importDialogVisible" width="500px" append-to-body>
            <div style="padding: 20px 0;">
                <el-alert title="请按照标准模板格式准备Excel文件" type="info" show-icon :closable="false"
                    style="margin-bottom: 20px;" />

                <el-upload ref="uploadRef" class="upload-demo" drag :auto-upload="false" :show-file-list="true"
                    accept=".xlsx,.xls" :limit="1" :on-change="handleFileChange" :on-exceed="handleExceed">
                    <el-icon class="el-icon--upload">
                        <Upload />
                    </el-icon>
                    <div class="el-upload__text">
                        将文件拖到此处，或<em>点击上传</em>
                    </div>
                    <template #tip>
                        <div class="el-upload__tip">
                            <div>支持.xlsx格式的Excel文件，文件大小不超过5MB</div>
                        </div>
                    </template>
                </el-upload>
            </div>

            <template #footer>
                <div style="display: flex; justify-content: flex-end; gap: 10px;">
                    <el-button @click="cancelImport">取消</el-button>
                    <el-button type="primary" @click="submitImport" :loading="importLoading">确定导入</el-button>
                </div>
            </template>
        </el-dialog>

        <!-- 角色分配抽屉 -->
        <el-drawer v-model="roleDrawerVisible" title="分配角色" :size="drawerSize" direction="rtl" destroy-on-close>
            <el-alert :title="`为用户 ${currentUser.userName || ''} 分配角色`" type="info" show-icon
                style="margin-bottom: 16px;" />

            <el-checkbox-group v-model="selectedRoleIds" style="display: flex; flex-direction: column; gap: 12px;">
                <el-checkbox v-for="role in allRoles" :key="role.id" :label="role.id" border class="role-checkbox">
                    <div style="display: flex; justify-content: space-between; width: 100%;">
                        <span>{{ role.roleName }}</span>&nbsp;
                        <span style="color: #909399; font-size: 12px;">{{ role.roleCode }}</span>
                    </div>
                </el-checkbox>
            </el-checkbox-group>

            <template #footer>
                <div style="flex: auto">
                    <el-button @click="roleDrawerVisible = false">取消</el-button>
                    <el-button type="primary" @click="submitRoleAssignment" :loading="roleSubmitLoading">保存</el-button>
                </div>
            </template>
        </el-drawer>
    </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed, onUnmounted, nextTick } from 'vue'
import { getUserList, updateUser, deleteUser, batchImportUsers, enableDisableUser, batchDeleteUsers, getRoleList, assignRoleToUser, getUserRoles } from '@/api/admin.js'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Edit, Delete, Iphone, View, Hide, Upload } from '@element-plus/icons-vue'

//#region 响应式布局相关
const screenWidth = ref(window.innerWidth)
// 更新点 1：调整 Drawer 的宽度计算逻辑
const drawerSize = computed(() => screenWidth.value < 768 ? '100%' : '500px')
const paginationLayout = computed(() => screenWidth.value < 768 ? 'prev, pager, next' : 'total, sizes, prev, pager, next, jumper')

const handleResize = () => {
    screenWidth.value = window.innerWidth
}
window.addEventListener('resize', handleResize)
onUnmounted(() => window.removeEventListener('resize', handleResize))

//#endregion

//#region 搜索相关
const searchForm = reactive({
    userName: '',
    phone: '',
    status: ''
})

const handleSearch = () => {
    currentPage.value = 1
    fetchUserList()
}

const resetSearch = () => {
    searchForm.userName = ''
    searchForm.phone = ''
    searchForm.status = ''
    handleSearch()
}

//#endregion

//#region 表格数据相关
const tableData = ref([])
const loading = ref(false)
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const selectedUsers = ref([])

//#endregion

//#region 手机号脱敏逻辑
const visiblePhoneIds = ref(new Set())

const isPhoneVisible = (id) => {
    return visiblePhoneIds.value.has(id)
}

const togglePhoneVisibility = (id) => {
    if (visiblePhoneIds.value.has(id)) {
        visiblePhoneIds.value.delete(id)
    } else {
        visiblePhoneIds.value.add(id)
    }
}

const maskPhone = (phone) => {
    if (!phone) return '-'
    const str = String(phone)
    if (str.length <= 3) return str
    return str.substring(0, 3) + '********'
}

//#endregion

//#region 抽屉(Drawer)相关
const drawerVisible = ref(false)
const submitLoading = ref(false)
const formRef = ref(null)

const form = reactive({
    id: '',
    userName: '',
    email: '',
    phone: '',
    status: ''
})

const rules = {
    userName: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
    email: [
        { required: true, message: '请输入邮箱', trigger: 'blur' },
        { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
    ],
    phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }],
    status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

//#endregion

//#region 批量导入相关
const importDialogVisible = ref(false)
const importLoading = ref(false)
const importFile = ref(null)
const uploadRef = ref(null)

//#endregion

//#region 角色分配相关
const roleDrawerVisible = ref(false)
const roleSubmitLoading = ref(false)
const allRoles = ref([])
const selectedRoleIds = ref([])
const currentUser = ref({})

// 获取所有角色列表
const fetchAllRoles = async () => {
    try {
        const res = await getRoleList({})
        allRoles.value = res.data
    } catch (error) {
        console.error('获取角色列表失败:', error)
    }
}

// 处理角色分配按钮点击
const handleAssignRoles = async (row) => {
    currentUser.value = row
    try {
        // 获取所有角色
        await fetchAllRoles()
        // 获取用户已分配的角色
        const res = await getUserRoles(row.id)
        selectedRoleIds.value = res.data?.map(role => role.id) || []
        roleDrawerVisible.value = true
    } catch (error) {
        console.error('获取用户角色失败:', error)
    }
}

// 提交角色分配
const submitRoleAssignment = async () => {
    if (!currentUser.value.id) {
        ElMessage.warning('未选择用户')
        return
    }

    roleSubmitLoading.value = true
    try {
        await assignRoleToUser({
            userId: currentUser.value.id,
            roleIds: selectedRoleIds.value
        })
        // 刷新用户列表
        fetchUserList()
        roleDrawerVisible.value = false
    } catch (error) {
        console.error('角色分配失败:', error)
    } finally {
        roleSubmitLoading.value = false
    }
}
//#endregion

//#region API 操作

// 批量导入用户
const handleBatchImport = () => {
    importDialogVisible.value = true
    importFile.value = null
    if (uploadRef.value) {
        uploadRef.value.clearFiles()
    }
}
const handleExceed = () => {
    ElMessage.warning('只能上传一个文件')
}
const handleFileChange = (uploadFile, fileList) => {
    // 获取最新上传的文件
    const file = uploadFile.raw

    if (file) {
        // 验证文件类型
        const allowedTypes = [
            'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
            'application/vnd.ms-excel',
            'application/octet-stream'
        ]

        if (!allowedTypes.includes(file.type) && !file.name.endsWith('.xlsx')) {
            ElMessage.warning('请上传Excel文件 (.xlsx)')
            // 清空文件选择
            if (uploadRef.value) {
                uploadRef.value.clearFiles()
            }
            importFile.value = null
            return false
        }

        // 验证文件大小 (限制为5MB)
        if (file.size > 5 * 1024 * 1024) {
            ElMessage.warning('文件大小不能超过5MB')
            // 清空文件选择
            if (uploadRef.value) {
                uploadRef.value.clearFiles()
            }
            importFile.value = null
            return false
        }

        importFile.value = file
    }
}

//#endregion

//#region 提交批量导入
const cancelImport = () => {
    importDialogVisible.value = false
    importFile.value = null
    if (uploadRef.value) {
        uploadRef.value.clearFiles()
    }
}

const submitImport = async () => {
    if (!importFile.value) {
        ElMessage.warning('请选择要上传的文件')
        return
    }

    importLoading.value = true
    try {
        await batchImportUsers(importFile.value)
        importDialogVisible.value = false
        fetchUserList()
    } catch (error) {
        console.error('批量导入用户失败:', error)
    } finally {
        importLoading.value = false
        // 清空文件列表
        if (uploadRef.value) {
            uploadRef.value.clearFiles()
        }
        importFile.value = null
    }
}

//#endregion

//#region 获取用户列表
const fetchUserList = async () => {
    loading.value = true
    try {
        const params = {
            page: currentPage.value,
            size: pageSize.value,
            ...searchForm
        }
        const res = await getUserList(params)
        tableData.value = res.data.list
        total.value = res.data.total
    } catch (error) {
        console.error('获取用户列表失败:', error)
    } finally {
        loading.value = false
    }
}

const handleSizeChange = (val) => {
    pageSize.value = val
    currentPage.value = 1
    fetchUserList()
}

const handleCurrentChange = (val) => {
    currentPage.value = val
    fetchUserList()
}

//#endregion

const handleEdit = (row) => {
    drawerVisible.value = true
    nextTick(() => {
        if (formRef.value) formRef.value.clearValidate()
        form.id = row.id
        form.userName = row.userName
        form.email = row.email
        form.phone = row.phone
        form.status = row.status
    })
}

// 抽屉关闭时的处理函数
const handleDrawerClose = () => {
    // 重置表单数据
    form.id = ''
    form.userName = ''
    form.email = ''
    form.phone = ''
    form.status = ''
    if (formRef.value) {
        formRef.value.clearValidate()
    }
}

const handleDelete = (row) => {
    if (!row.id) {
        ElMessage.warning('数据异常，无法获取ID')
        return
    }
    ElMessageBox.confirm(
        `确定要删除用户 "${row.userName}" 吗？此操作不可恢复。`,
        '警告',
        { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    ).then(async () => {
        try {
            await deleteUser(row.id)
            fetchUserList()
        } catch (error) {
            console.error('删除用户失败:', error)
        }
    }).catch(() => { })
}

//#region 批量删除相关
const handleSelectionChange = (selection) => {
    selectedUsers.value = selection
}

// 批量删除用户
const handleBatchDelete = () => {
    if (selectedUsers.value.length === 0) {
        ElMessage.warning('请至少选择一个用户')
        return
    }

    ElMessageBox.confirm(
        `确定要删除选中的 ${selectedUsers.value.length} 个用户吗？此操作不可恢复。`,
        '警告',
        { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    ).then(async () => {
        try {
            // 提取选中用户的ID
            const ids = selectedUsers.value.map(user => user.id)
            await batchDeleteUsers(ids)
            fetchUserList()
            // 清空选择
            selectedUsers.value = []
        } catch (error) {
            console.error('批量删除用户失败:', error)
        }
    }).catch(() => { })
}
//#endregion

//#region 处理用户状态变更
const handleStatusChange = async (row) => {
    try {
        await enableDisableUser(row.id, row.status)
        fetchUserList()
    } catch (error) {
        // 请求失败，回滚状态
        row.status = row.status === 1 ? 0 : 1
        console.error('状态变更失败:', error)
    }
}

//#endregion

//#region 提交表单（编辑用户）
const submitForm = async () => {
    if (!formRef.value) return
    await formRef.value.validate(async (valid) => {
        if (valid) {
            submitLoading.value = true
            try {
                const submitData = {
                    id: form.id,
                    userName: form.userName,
                    email: form.email,
                    phone: form.phone,
                    status: form.status
                }
                await updateUser(submitData)
                drawerVisible.value = false
                fetchUserList()
            } catch (error) {
                console.error('更新用户失败:', error)
            } finally {
                submitLoading.value = false
            }
        }
    })
}


//#endregion

onMounted(() => {
    fetchUserList()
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
        }

        .use .right-panel {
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

        r-cell {
            display: flex;
            align-items: center;
            gap: 10px;

            .username {
                font-weight: 500;
                color: #303133;
            }
        }

        .phone-wrapper {
            display: flex;
            align-items: center;
            justify-content: center;
            cursor: pointer;
            padding: 4px 8px;
            border-radius: 4px;
            transition: background-color 0.2s;

            &:hover {
                background-color: #ecf5ff;

                .phone-text {
                    color: #409eff;
                }

                .phone-icon {
                    color: #409eff;
                }
            }

            .phone-text {
                margin-right: 6px;
                font-family: monospace;
                font-size: 13px;
                color: #606266;
            }

            .phone-icon {
                font-size: 14px;
                color: #909399;

                &.is-visible {
                    color: #409eff;
                }
            }
        }

        .pagination-container {
            margin-top: 24px;
            display: flex;
            justify-content: flex-end;
        }

        @media (max-width: 768px) {
            .pagination-container {
                justify-content: center;
            }
        }
    }
}

@media only screen and (max-width: 768px) {
    :deep(.hidden-xs) {
        display: none !important;
    }
}

@media only screen and (max-width: 992px) {
    :deep(.hidden-sm-and-down) {
        display: none !important;
    }
}

/* 角色分配抽屉样式优化 */
.role-checkbox {
    width: 100%;
}

@media (max-width: 768px) {
    .role-checkbox {
        margin-right: 0;
    }
}

/* 用户角色展示样式 */
.roles-container {
    display: flex;
    flex-wrap: wrap;
    gap: 6px;
    justify-content: center;
}

.role-tag {
    margin: 0;
}

.role-tag:not(:last-child) {
    margin-right: 6px;
}
</style>