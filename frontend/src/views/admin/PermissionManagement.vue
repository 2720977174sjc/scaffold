<template>
    <div class="page-container">
        <el-card shadow="never" class="search-card">
            <el-form :model="searchForm" :inline="true" class="search-form">
                <el-form-item label="权限编码">
                    <el-input v-model="searchForm.permCode" placeholder="请输入权限编码" clearable @keyup.enter="handleSearch">
                        <template #prefix>
                            <el-icon>
                                <Search />
                            </el-icon>
                        </template>
                    </el-input>
                </el-form-item>
                <el-form-item label="权限名称">
                    <el-input v-model="searchForm.permName" placeholder="请输入权限名称" clearable @keyup.enter="handleSearch">
                        <template #prefix>
                            <el-icon>
                                <Lock />
                            </el-icon>
                        </template>
                    </el-input>
                </el-form-item>
                <el-form-item label="模块">
                    <el-input v-model="searchForm.module" placeholder="请输入模块" clearable @keyup.enter="handleSearch">
                        <template #prefix>
                            <el-icon>
                                <Menu />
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
                    <span class="title">权限列表</span>
                </div>
                <div class="right-panel">
                    <el-tooltip content="新增权限" placement="top">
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
                <el-table-column prop="permCode" label="权限编码" min-width="120" show-overflow-tooltip />
                <el-table-column prop="permName" label="权限名称" min-width="150" show-overflow-tooltip />
                <el-table-column prop="module" label="模块" min-width="120" show-overflow-tooltip />
                <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
                <el-table-column prop="createTime" label="创建时间" min-width="170" align="center" />
                <el-table-column prop="updateTime" label="更新时间" min-width="170" align="center" />
                <el-table-column label="操作" width="160" fixed="right" align="center">
                    <template #default="scope">
                        <el-button type="primary" link size="small" @click="handleEdit(scope.row)">
                            <el-icon>
                                <Edit />
                            </el-icon> 编辑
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
                <el-form-item label="权限编码" prop="permCode">
                    <el-input v-model="form.permCode" placeholder="请输入权限编码" />
                </el-form-item>
                <el-form-item label="权限名称" prop="permName">
                    <el-input v-model="form.permName" placeholder="请输入权限名称" />
                </el-form-item>
                <el-form-item label="模块" prop="module">
                    <el-input v-model="form.module" placeholder="请输入模块" />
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
    </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed, onUnmounted, nextTick } from 'vue'
import { getPermissionList, addPermission, updatePermission, deletePermission } from '@/api/admin.js'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Edit, Delete, Lock, Menu, Plus } from '@element-plus/icons-vue'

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
    permCode: '',
    permName: '',
    module: ''
})

const handleSearch = () => {
    fetchPermissionList()
}

const resetSearch = () => {
    searchForm.permCode = ''
    searchForm.permName = ''
    searchForm.module = ''
    handleSearch()
}
//#endregion

//#region 表格数据相关
const tableData = ref([])
const loading = ref(false)

const fetchPermissionList = async () => {
    loading.value = true
    try {
        const params = {
            ...searchForm
        }
        const res = await getPermissionList(params)
        tableData.value = res.data
    } catch (error) {
        console.error('获取权限列表失败:', error)
        ElMessage.error('获取权限列表失败')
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

const drawerTitle = computed(() => isEdit.value ? '编辑权限' : '新增权限')

// 定义一个初始状态对象，方便重置
const initialForm = {
    id: '',
    permCode: '',
    permName: '',
    module: '',
    description: ''
}

// 使用 reactive 定义表单
const form = reactive({ ...initialForm })

const rules = {
    permCode: [
        { required: true, message: '请输入权限编码', trigger: 'blur' },
        { pattern: /^[a-zA-Z]+:[a-zA-Z]+$/, message: '权限编码格式不正确，应为 \'xxx:yyy\' 形式，仅允许英文字母', trigger: 'blur' }
    ],
    permName: [{ required: true, message: '请输入权限名称', trigger: 'blur' }],
    module: [{ required: true, message: '请输入模块', trigger: 'blur' }]
}

const handleAdd = () => {
    isEdit.value = false
    resetForm()
    drawerVisible.value = true
    nextTick(() => {
        if (formRef.value) formRef.value.clearValidate()
    })
}

const handleEdit = (row) => {
    isEdit.value = true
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
                        permCode: form.permCode,
                        permName: form.permName,
                        module: form.module,
                        description: form.description
                    }
                    await updatePermission(submitData)
                } else {
                    const submitData = {
                        permCode: form.permCode,
                        permName: form.permName,
                        module: form.module,
                        description: form.description
                    }
                    await addPermission(submitData)
                }
                drawerVisible.value = false
                fetchPermissionList()
            } catch (error) {
                console.error('操作失败:', error)
            } finally {
                submitLoading.value = false
            }
        }
    })
}
//#endregion

//#region 删除权限
const handleDelete = (row) => {
    if (!row.id) {
        ElMessage.warning('数据异常，无法获取ID')
        return
    }
    ElMessageBox.confirm(
        `确定要删除权限 "${row.permName}" 吗？此操作不可恢复。`,
        '警告',
        { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    ).then(async () => {
        try {
            await deletePermission(row.id)
            fetchPermissionList()
        } catch (error) {
            console.error('删除权限失败:', error)
        }
    }).catch(() => { })
}
//#endregion

onMounted(() => {
    fetchPermissionList()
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
</style>