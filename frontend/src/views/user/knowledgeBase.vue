<template>
    <div class="app-container">
        <el-card class="main-card" shadow="hover">

            <div class="header-section">
                <div class="header-left">
                    <div class="title-wrapper">
                        <h2>知识库管理</h2>
                        <el-tag type="info" effect="plain" round size="small" class="count-tag">
                            {{ knowledgeFiles.length }} 个文件
                        </el-tag>
                    </div>
                    <p class="sub-title">管理您的 RAG 知识库文件，这些文档将被用于增强 AI 的回答准确性。</p>
                </div>

                <div class="header-right">
                    <el-button type="primary" :icon="Plus" @click="uploadVisible = true">
                        上传文档
                    </el-button>
                </div>
            </div>

            <div class="toolbar-section">
                <div class="search-wrapper">
                    <el-input v-model="searchKeyword" placeholder="搜索文件名..." prefix-icon="Search" clearable
                        style="width: 300px" />
                </div>
                <div class="actions-wrapper">
                    <el-tooltip content="刷新列表" placement="top">
                        <el-button circle :icon="Refresh" @click="fetchKnowledgeFiles" :loading="loading" />
                    </el-tooltip>
                </div>
            </div>

            <el-table :data="filteredFiles" style="width: 100%" v-loading="loading"
                :header-cell-style="{ background: '#f8f9fb', color: '#606266' }" stripe>
                <el-table-column prop="fileName" label="文件名" min-width="220">
                    <template #default="scope">
                        <div class="file-info">
                            <div class="file-icon-box">
                                <el-icon>
                                    <Document />
                                </el-icon>
                            </div>
                            <span class="file-name" :title="scope.row.fileName">{{ scope.row.fileName }}</span>
                        </div>
                    </template>
                </el-table-column>

                <el-table-column prop="fileSize" label="大小" width="120">
                    <template #default="scope">
                        <span class="text-secondary">{{ formatFileSize(scope.row.fileSize) }}</span>
                    </template>
                </el-table-column>

                <el-table-column prop="segmentCount" label="分段数" width="100">
                    <template #default="scope">
                        <el-tag type="info" effect="light" size="small">{{ scope.row.segmentCount }}</el-tag>
                    </template>
                </el-table-column>

                <el-table-column prop="status" label="状态" width="140">
                    <template #default="scope">
                        <div class="status-wrapper">
                            <span class="status-dot" :class="getStatusType(scope.row.status)"></span>
                            <span>{{ getStatusText(scope.row.status) }}</span>
                        </div>
                    </template>
                </el-table-column>

                <el-table-column prop="createTime" label="上传时间" width="180">
                    <template #default="scope">
                        <span class="text-secondary">{{ scope.row.createTime }}</span>
                    </template>
                </el-table-column>

                <el-table-column label="操作" width="100" fixed="right" align="center">
                    <template #default="scope">
                        <el-tooltip content="删除文件" placement="top" :enterable="false">
                            <el-button type="danger" link :icon="Delete"
                                @click="handleDelete(scope.row.id, scope.row.fileName)"
                                :disabled="scope.row.status !== 'FINISHED' && scope.row.status !== 'FAILED'" />
                        </el-tooltip>
                    </template>
                </el-table-column>

                <template #empty>
                    <el-empty description="暂无知识库文件" :image-size="100" />
                </template>
            </el-table>
        </el-card>

        <el-dialog v-model="uploadVisible" title="上传知识库文档" width="500px" :close-on-click-modal="false"
            @close="handleUploadClose" destroy-on-close>
            <el-upload ref="uploadRef" class="upload-demo" drag action="#" multiple :auto-upload="false"
                :on-change="handleFileChange" :on-remove="handleFileChange" :file-list="fileList"
                accept=".pdf,.doc,.docx,.txt,.md">
                <el-icon class="el-icon--upload">
                    <UploadFilled />
                </el-icon>
                <div class="el-upload__text">
                    将文件拖到此处，或 <em>点击上传</em>
                </div>
                <template #tip>
                    <div class="el-upload__tip">
                        支持 PDF, Word, TXT, MD 文件，建议单次上传不超过 10 个文件
                    </div>
                </template>
            </el-upload>

            <template #footer>
                <span class="dialog-footer">
                    <el-button @click="uploadVisible = false">取消</el-button>
                    <el-button type="primary" @click="submitUpload" :loading="uploading"
                        :disabled="fileList.length === 0">
                        {{ uploading ? '上传解析中...' : '开始上传' }}
                    </el-button>
                </span>
            </template>
        </el-dialog>
    </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Document, Refresh, Delete, Search, Plus, UploadFilled } from '@element-plus/icons-vue'
// 注意：这里引入了 uploadKnowledgeFiles，请确保 api/rag.js 已更新
import { queryKnowledgeFiles, deleteKnowledgeFile, uploadKnowledgeFiles } from '@/api/rag.js'

// === 状态管理 ===
const knowledgeFiles = ref([])
const loading = ref(false)
const searchKeyword = ref('') // 搜索关键词

// === 上传相关状态 ===
const uploadVisible = ref(false)
const uploading = ref(false)
const fileList = ref([])
const uploadRef = ref(null)

// === 计算属性：前端过滤 ===
const filteredFiles = computed(() => {
    if (!searchKeyword.value) return knowledgeFiles.value
    return knowledgeFiles.value.filter(file =>
        file.fileName.toLowerCase().includes(searchKeyword.value.toLowerCase())
    )
})

// === 方法：上传逻辑 ===

// 监听文件变动，同步 fileList
const handleFileChange = (uploadFile, uploadFiles) => {
    fileList.value = uploadFiles
}

// 关闭弹窗时重置
const handleUploadClose = () => {
    fileList.value = []
    uploadVisible.value = false
}

// 提交上传
const submitUpload = async () => {
    if (fileList.value.length === 0) {
        ElMessage.warning('请先选择文件')
        return
    }

    try {
        uploading.value = true

        // 调用 API 上传
        // fileList 是 Element Plus 包装对象，API 内部会处理 .raw 取出真实文件
        const res = await uploadKnowledgeFiles(fileList.value)

        // request.js 拦截器会根据 code===200 自动显示 message
        if (res.code === 200) {
            uploadVisible.value = false
            fileList.value = [] // 清空列表
            fetchKnowledgeFiles() // 刷新主列表
        }
    } catch (error) {
        console.error('上传流程异常:', error)
        // 错误提示由 request.js 拦截器处理
    } finally {
        uploading.value = false
    }
}

// === 方法：列表与操作 ===

// 获取文件列表
const fetchKnowledgeFiles = async () => {
    try {
        loading.value = true
        const response = await queryKnowledgeFiles()
        if (response.code === 200) {
            knowledgeFiles.value = response.data || []
        } else {
            // 这里的 else 其实很少走到，因为非 200 通常被拦截器捕获了，但在业务层保留逻辑更稳健
            ElMessage.error(response.message || '获取知识库文件失败')
        }
    } catch (error) {
        // 拦截器已处理错误提示，此处仅记录日志
        console.error('获取知识库列表失败:', error)
    } finally {
        loading.value = false
    }
}

// 删除文件
const handleDelete = async (fileId, fileName) => {
    try {
        await ElMessageBox.confirm(
            `确定要删除文件 "${fileName}" 吗？该操作不可逆，且会移除相关的向量数据。`,
            '警告',
            {
                confirmButtonText: '确定删除',
                cancelButtonText: '取消',
                type: 'warning',
                confirmButtonClass: 'el-button--danger'
            }
        )

        const response = await deleteKnowledgeFile(fileId)
        if (response.code === 200) {
            // 成功提示由 request.js 处理 (showSuccessMessage: true)
            await fetchKnowledgeFiles()
        }
    } catch (error) {
        if (error !== 'cancel') {
            console.error('删除操作异常:', error)
        }
    }
}

// === 工具函数 ===

// 格式化文件大小
const formatFileSize = (bytes) => {
    if (bytes === 0) return '0 B'
    const k = 1024
    const sizes = ['B', 'KB', 'MB', 'GB']
    const i = Math.floor(Math.log(bytes) / Math.log(k))
    return Math.round(bytes / Math.pow(k, i) * 100) / 100 + ' ' + sizes[i]
}

// 获取状态样式类
const getStatusType = (status) => {
    switch (status) {
        case 'PROCESSING': return 'status-processing'
        case 'FINISHED': return 'status-success'
        case 'FAILED': return 'status-error'
        default: return 'status-default'
    }
}

// 获取状态文本
const getStatusText = (status) => {
    switch (status) {
        case 'PROCESSING': return '解析中'
        case 'FINISHED': return '已就绪'
        case 'FAILED': return '解析失败'
        default: return status
    }
}

// 初始化
onMounted(() => {
    fetchKnowledgeFiles()
})
</script>

<style scoped>
/* 整体背景布局 */
.app-container {
    padding: 24px;
    background-color: #f0f2f5;
    min-height: 100vh;
    box-sizing: border-box;
}

/* 核心白色卡片 */
.main-card {
    border-radius: 8px;
    border: none;
    min-height: calc(100vh - 48px);
    display: flex;
    flex-direction: column;
}

/* 头部样式 */
.header-section {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 24px;
    padding-bottom: 16px;
    border-bottom: 1px solid #ebeef5;
}

.title-wrapper {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 8px;
}

.header-section h2 {
    font-size: 20px;
    font-weight: 600;
    color: #1f2f3d;
    margin: 0;
}

.sub-title {
    font-size: 13px;
    color: #909399;
    margin: 0;
}

/* 工具栏样式 */
.toolbar-section {
    display: flex;
    justify-content: space-between;
    margin-bottom: 20px;
}

/* 表格内容样式 */
.file-info {
    display: flex;
    align-items: center;
}

.file-icon-box {
    width: 32px;
    height: 32px;
    background-color: #ecf5ff;
    color: #409eff;
    border-radius: 6px;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-right: 12px;
    font-size: 16px;
}

.file-name {
    font-weight: 500;
    color: #303133;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
}

.text-secondary {
    color: #909399;
    font-size: 13px;
}

/* 状态圆点样式 */
.status-wrapper {
    display: flex;
    align-items: center;
    font-size: 13px;
}

.status-dot {
    width: 8px;
    height: 8px;
    border-radius: 50%;
    margin-right: 8px;
}

.status-processing {
    background-color: #e6a23c;
    box-shadow: 0 0 4px rgba(230, 162, 60, 0.4);
}

.status-success {
    background-color: #67c23a;
    box-shadow: 0 0 4px rgba(103, 194, 58, 0.4);
}

.status-error {
    background-color: #f56c6c;
    box-shadow: 0 0 4px rgba(245, 108, 108, 0.4);
}

.status-default {
    background-color: #909399;
}

/* 深度选择器微调 Element 样式 */
:deep(.el-card__body) {
    padding: 24px;
    height: 100%;
    box-sizing: border-box;
}

:deep(.el-table__inner-wrapper::before) {
    display: none;
}
</style>