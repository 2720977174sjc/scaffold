<template>
    <el-container class="main-container">
        <el-aside width="240px" class="sidebar">
            <div class="logo-container">
                <div class="logo-circle">
                    <el-icon>
                        <ElementPlus />
                    </el-icon>
                </div>
                <span class="logo-text">AI Assistant</span>
            </div>

            <el-menu :default-active="activeMenu" class="el-menu-vertical" @select="handleMenuSelect">
                <el-menu-item index="chat" class="menu-item">
                    <el-icon class="menu-icon">
                        <ChatDotRound />
                    </el-icon>
                    <span class="menu-title">智能对话</span>
                </el-menu-item>

                <el-menu-item index="knowledge-base" class="menu-item">
                    <el-icon class="menu-icon">
                        <Collection />
                    </el-icon>
                    <span class="menu-title">知识库管理</span>
                </el-menu-item>
            </el-menu>


            <div class="sidebar-footer" @click="handleProfileClick">
                <el-avatar :size="36" :src="userAvatar" class="sidebar-avatar" />
                <div class="sidebar-user-info">
                    <div class="user-name">{{ userInfo?.userName || 'User' }}</div>
                    <div class="user-role">标准版用户</div>
                </div>
                <el-icon class="footer-arrow">
                    <Setting />
                </el-icon>
            </div>
        </el-aside>

        <el-container class="content-container">
            <el-header class="header">
                <div class="header-left">
                    <el-breadcrumb separator="/" class="breadcrumb">
                        <el-breadcrumb-item>首页</el-breadcrumb-item>
                        <el-breadcrumb-item>{{ currentMenuName }}</el-breadcrumb-item>
                    </el-breadcrumb>
                </div>
                <div class="header-right">
                    <div class="action-icons">
                        <el-tooltip content="新建对话" placement="bottom">
                            <div class="icon-btn highlight-btn">
                                <el-icon>
                                    <Plus />
                                </el-icon>
                            </div>
                        </el-tooltip>
                        <div class="icon-btn">
                            <el-icon>
                                <Bell />
                            </el-icon>
                        </div>
                    </div>

                    <el-divider direction="vertical" class="header-divider" />

                    <el-dropdown trigger="click">
                        <div class="header-user">
                            <el-avatar :size="32" :src="userAvatar" class="header-avatar" />
                            <span class="user-name">{{ userInfo?.userName || 'User' }}</span>
                            <el-icon class="user-dropdown-icon">
                                <ArrowDown />
                            </el-icon>
                        </div>
                        <template #dropdown>
                            <el-dropdown-menu class="user-dropdown-menu">
                                <el-dropdown-item @click="handleProfileClick">
                                    <el-icon>
                                        <User />
                                    </el-icon>个人中心
                                </el-dropdown-item>
                                <el-dropdown-item divided @click="handleLogout">
                                    <el-icon>
                                        <SwitchButton />
                                    </el-icon>退出登录
                                </el-dropdown-item>
                            </el-dropdown-menu>
                        </template>
                    </el-dropdown>
                </div>
            </el-header>

            <el-main class="main-content">
                <transition name="fade-slide" mode="out-in">
                    <keep-alive include="ChatView">
                        <component :is="currentComponent" class="page-component" />
                    </keep-alive>
                </transition>
            </el-main>
        </el-container>
    </el-container>

    <el-dialog v-model="profileDialogVisible" title="账户信息" width="480px" class="profile-dialog"
        :before-close="closeProfileDialog" center align-center>
        <div class="profile-header">
            <div class="avatar-wrapper">
                <el-avatar :size="80" :src="userAvatar" class="profile-avatar" />
                <div class="status-dot"></div>
            </div>
            <div class="profile-name">{{ userInfo?.userName || 'User' }}</div>
            <div class="profile-email">{{ userInfo?.email || 'user@example.com' }}</div>
        </div>

        <div class="profile-info-card">
            <div class="info-row">
                <span class="label">账号 ID</span>
                <span class="value">{{ userInfo?.userId || '8848' }}</span>
            </div>
            <div class="info-row">
                <span class="label">手机号码</span>
                <span class="value">{{ userInfo?.phone || '未绑定' }}</span>
            </div>
        </div>
    </el-dialog>
</template>

<script setup>
import { ref, computed, shallowRef } from 'vue'
import { storeToRefs } from 'pinia'
import {
    User, ArrowDown, SwitchButton, ElementPlus, Bell,
    ChatDotRound, Collection, Plus, Setting // 引入新图标
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus';
import { useRouter } from 'vue-router'
import ChatView from '@/views/user/chat.vue'
import KnowledgeBaseView from '@/views/user/KnowledgeBase.vue'

// 引入 Store
import { userStore } from '@/stores/user.js'
import { logout } from '@/api/user.js'

const router = useRouter()
const store = userStore()
const { userInfo } = storeToRefs(store)

const userAvatar = ref('https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png')
const activeMenu = ref('chat') // 默认选中对话
const currentComponent = shallowRef(ChatView) // 默认显示对话组件

// 个人中心弹框
const profileDialogVisible = ref(false)

const menuNames = {
    'chat': '智能对话',
    'knowledge-base': '知识库管理'
}

const componentsMap = {
    'chat': ChatView,
    'knowledge-base': KnowledgeBaseView
}

const currentMenuName = computed(() => menuNames[activeMenu.value] || '')

const handleMenuSelect = (index) => {
    activeMenu.value = index
    currentComponent.value = componentsMap[index]
}

const handleProfileClick = () => {
    profileDialogVisible.value = true
}

const closeProfileDialog = () => {
    profileDialogVisible.value = false
}

const handleLogout = async () => {
    try {
        const result = await logout()
        if (result.code === 200) {
            ElMessage.success('已安全退出')
            setTimeout(() => {
                router.push({ name: 'Login' })
            }, 500)
        } else {
            // 即使后端报错，前端也强制跳转登录页较为安全
            router.push({ name: 'Login' })
        }
    } catch (error) {
        router.push({ name: 'Login' })
    }
}
</script>

<style scoped lang="scss">
/* 1. 全局与基础布局 */
:global(body) {
    margin: 0;
    font-family: 'PingFang SC', 'Inter', system-ui, sans-serif;
    background-color: #f5f7fa;
}

.main-container {
    height: 100vh;
    background: #f5f7fa;
    /* 整体背景色调浅 */
    overflow: hidden;
}

/* 2. 侧边栏 - Light Theme */
.sidebar {
    background: #ffffff;
    /* 纯白背景 */
    border-right: 1px solid #eef0f3;
    /* 极淡的边框 */
    display: flex;
    flex-direction: column;
    position: relative;
    z-index: 10;
    box-shadow: 2px 0 8px rgba(0, 0, 0, 0.02);
    /* 极轻的阴影 */

    .logo-container {
        height: 64px;
        display: flex;
        align-items: center;
        padding-left: 24px;
        border-bottom: 1px solid transparent;

        .logo-circle {
            width: 32px;
            height: 32px;
            background: linear-gradient(135deg, #409eff 0%, #3a8ee6 100%);
            border-radius: 8px;
            display: flex;
            align-items: center;
            justify-content: center;
            margin-right: 12px;
            color: white;
            font-size: 18px;
            box-shadow: 0 4px 10px rgba(64, 158, 255, 0.3);
        }

        .logo-text {
            color: #303133;
            /* 深色文字 */
            font-weight: 700;
            font-size: 18px;
            letter-spacing: 0.5px;
        }
    }

    .el-menu-vertical {
        border-right: none;
        background: transparent;
        padding: 16px 12px;
        flex: 1;

        .menu-item {
            height: 48px;
            margin-bottom: 8px;
            border-radius: 8px;
            color: #606266;
            /* 默认灰色文字 */
            transition: all 0.2s ease;
            font-size: 14px;

            &:hover {
                background: #f5f7fa;
                /* 悬停极浅灰 */
                color: #303133;
            }

            &.is-active {
                background: #ecf5ff;
                /* 激活态浅蓝背景 */
                color: #409eff;
                /* 激活态蓝色文字 */
                font-weight: 500;

                .menu-icon {
                    color: #409eff;
                }
            }

            .menu-icon {
                font-size: 18px;
                margin-right: 10px;
                color: #909399;
                transition: color 0.2s;
            }
        }
    }

    /* 装饰背景圆 - 调淡以适应白色背景 */
    .decoration-circle {
        position: absolute;
        border-radius: 50%;
        filter: blur(50px);
        opacity: 0.08;
        /* 非常淡 */
        pointer-events: none;
        z-index: 0;

        &.top-circle {
            top: 5%;
            left: -30%;
            width: 150px;
            height: 150px;
            background: #409eff;
        }

        &.bottom-circle {
            bottom: 5%;
            right: -30%;
            width: 120px;
            height: 120px;
            background: #36cfc9;
            /* 改为清新的青色 */
        }
    }

    .sidebar-footer {
        margin: 16px;
        padding: 12px;
        background: #f8f9fb;
        /* 浅灰底 */
        border-radius: 12px;
        display: flex;
        align-items: center;
        cursor: pointer;
        transition: all 0.3s;
        border: 1px solid transparent;

        &:hover {
            background: #ffffff;
            box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
            border-color: #ebeef5;

            .footer-arrow {
                opacity: 1;
                transform: rotate(90deg);
            }
        }

        .sidebar-avatar {
            border: 1px solid #fff;
            box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
        }

        .sidebar-user-info {
            margin-left: 10px;
            flex: 1;
            overflow: hidden;

            .user-name {
                color: #303133;
                font-size: 14px;
                font-weight: 600;
            }

            .user-role {
                color: #909399;
                font-size: 12px;
                margin-top: 2px;
            }
        }

        .footer-arrow {
            font-size: 14px;
            color: #c0c4cc;
            opacity: 0;
            transition: all 0.3s;
        }
    }
}

/* 3. 顶部 Header - 简约风格 */
.header {
    height: 60px;
    background: rgba(255, 255, 255, 0.85);
    /* 保持毛玻璃 */
    backdrop-filter: blur(12px);
    border-bottom: 1px solid #ebeef5;
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 0 24px;

    .header-right {
        display: flex;
        align-items: center;

        .header-divider {
            margin: 0 20px;
            height: 20px;
            border-color: #dcdfe6;
        }

        .action-icons {
            display: flex;
            gap: 8px;

            .icon-btn {
                width: 34px;
                height: 34px;
                display: flex;
                align-items: center;
                justify-content: center;
                border-radius: 8px;
                color: #606266;
                cursor: pointer;
                transition: all 0.2s;

                &:hover {
                    background: #f2f3f5;
                    color: #409eff;
                }

                /* 新建对话按钮的高亮样式 */
                &.highlight-btn {
                    background: #ecf5ff;
                    color: #409eff;

                    &:hover {
                        background: #409eff;
                        color: #fff;
                    }
                }
            }
        }

        .header-user {
            display: flex;
            align-items: center;
            cursor: pointer;
            padding: 4px;
            border-radius: 20px;

            &:hover {
                background: #f5f7fa;
            }

            .user-name {
                margin: 0 8px;
                font-size: 14px;
                color: #606266;
            }

            .user-dropdown-icon {
                font-size: 12px;
                color: #909399;
            }
        }
    }
}

/* 4. 内容区 */
.main-content {
    flex: 1;
    padding: 20px;
    position: relative;
    /* 给内容区加一个隐形的纹理或保持纯净 */
}

/* 动画优化 */
.fade-slide-enter-active,
.fade-slide-leave-active {
    transition: all 0.25s cubic-bezier(0.4, 0, 0.2, 1);
}

.fade-slide-enter-from {
    opacity: 0;
    transform: translateY(10px);
    /* 改为垂直位移，更自然 */
}

.fade-slide-leave-to {
    opacity: 0;
    transform: translateY(-10px);
}

/* 5. 个人中心弹框美化 */
.profile-dialog {
    border-radius: 12px;

    :deep(.el-dialog__header) {
        margin-right: 0;
        border-bottom: 1px solid #f0f2f5;
        padding-bottom: 20px;
    }

    .profile-header {
        display: flex;
        flex-direction: column;
        align-items: center;
        padding: 10px 0 20px;

        .avatar-wrapper {
            position: relative;
            margin-bottom: 12px;

            .profile-avatar {
                border: 4px solid #f0f2f5;
            }

            .status-dot {
                position: absolute;
                bottom: 5px;
                right: 5px;
                width: 14px;
                height: 14px;
                background: #67c23a;
                border: 2px solid #fff;
                border-radius: 50%;
            }
        }

        .profile-name {
            font-size: 18px;
            font-weight: 600;
            color: #303133;
        }

        .profile-email {
            font-size: 13px;
            color: #909399;
            margin-top: 4px;
        }
    }

    .profile-info-card {
        background: #f9fafc;
        border-radius: 8px;
        padding: 16px;
        margin-top: 10px;

        .info-row {
            display: flex;
            justify-content: space-between;
            padding: 12px 0;
            border-bottom: 1px dashed #ebeef5;

            &:last-child {
                border-bottom: none;
            }

            .label {
                color: #606266;
                font-size: 14px;
            }

            .value {
                color: #303133;
                font-weight: 500;
                font-size: 14px;
            }
        }
    }
}
</style>