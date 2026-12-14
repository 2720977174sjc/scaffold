<template>
    <el-container class="main-container">
        <el-aside width="220px" class="sidebar">
            <div class="logo-container">
                <div class="logo-circle">
                    <el-icon>
                        <ElementPlus />
                    </el-icon>
                </div>
                <span class="logo-text">DevFramework</span>
            </div>

            <el-menu :default-active="activeMenu" class="el-menu-vertical" @select="handleMenuSelect">
                <el-menu-item index="dashboard" class="menu-item">
                    <el-icon class="menu-icon">
                        <ElementPlus />
                    </el-icon>
                    <span class="menu-title">系统介绍</span>
                </el-menu-item>
                <el-menu-item index="user-management" class="menu-item">
                    <el-icon class="menu-icon">
                        <User />
                    </el-icon>
                    <span class="menu-title">用户管理</span>
                </el-menu-item>

                <el-menu-item index="role-management" class="menu-item">
                    <el-icon class="menu-icon">
                        <Avatar />
                    </el-icon>
                    <span class="menu-title">角色管理</span>
                </el-menu-item>

                <el-menu-item index="permission-management" class="menu-item">
                    <el-icon class="menu-icon">
                        <Lock />
                    </el-icon>
                    <span class="menu-title">权限管理</span>
                </el-menu-item>
            </el-menu>

            <div class="decoration-circle top-circle"></div>
            <div class="decoration-circle bottom-circle"></div>

            <div class="sidebar-footer" @click="handleUserClick">
                <el-avatar :size="36" :src="userAvatar" class="sidebar-avatar" />
                <div class="sidebar-user-info">
                    <div class="user-name">系统管理员</div>
                    <div class="user-role">超级权限</div>
                </div>
            </div>
        </el-aside>

        <el-container class="content-container">
            <el-header class="header">
                <div class="header-left">
                    <el-breadcrumb separator="/" class="breadcrumb">
                        <el-breadcrumb-item :to="{ path: '/' }">登录页</el-breadcrumb-item>
                        <el-breadcrumb-item>{{ currentMenuName }}</el-breadcrumb-item>
                    </el-breadcrumb>
                </div>
                <div class="header-right">
                    <div class="action-icons">
                        <div class="icon-btn"><el-icon>
                                <Bell />
                            </el-icon></div>
                        <div class="icon-btn"><el-icon>
                                <FullScreen />
                            </el-icon></div>
                    </div>
                    <el-dropdown trigger="click">
                        <div class="header-user">
                            <el-avatar :size="32" :src="userAvatar" class="header-avatar" />
                            <span class="user-name">{{ userInfo?.userName || 'Admin' }}</span>
                            <el-icon class="user-dropdown-icon">
                                <ArrowDown />
                            </el-icon>
                        </div>
                        <template #dropdown>
                            <el-dropdown-menu class="user-dropdown-menu">
                                <el-dropdown-item @click="handleProfileClick"><el-icon>
                                        <User />
                                    </el-icon>个人中心</el-dropdown-item>
                                <el-dropdown-item divided @click="handleLogout"><el-icon>
                                        <SwitchButton />
                                    </el-icon>退出登录</el-dropdown-item>
                            </el-dropdown-menu>
                        </template>
                    </el-dropdown>
                </div>
            </el-header>

            <el-main class="main-content">
                <transition name="fade-slide" mode="out-in">
                    <keep-alive>
                        <component :is="currentComponent" class="page-component" />
                    </keep-alive>
                </transition>
            </el-main>

            <el-footer class="footer">
                <div class="copyright">© 2025 DevFramework Pro — Designed by Aurora</div>
            </el-footer>
        </el-container>
    </el-container>

    <!-- 个人中心弹框 -->
    <el-dialog v-model="profileDialogVisible" title="个人中心" width="500px" class="profile-dialog"
        :before-close="closeProfileDialog">
        <div class="profile-header">
            <el-avatar :size="80" :src="userAvatar" class="profile-avatar" />
            <div class="profile-name">{{ userInfo?.userName || 'Admin' }}</div>
        </div>

        <div class="profile-info">
            <div class="info-item">
                <div class="info-label">用户ID:</div>
                <div class="info-value">{{ userInfo?.userId || '-' }}</div>
            </div>
            <div class="info-item">
                <div class="info-label">用户名:</div>
                <div class="info-value">{{ userInfo?.userName || '-' }}</div>
            </div>
            <div class="info-item">
                <div class="info-label">邮箱:</div>
                <div class="info-value">{{ userInfo?.email || '-' }}</div>
            </div>
            <div class="info-item">
                <div class="info-label">手机号:</div>
                <div class="info-value">{{ userInfo?.phone || '-' }}</div>
            </div>
        </div>

        <template #footer>
            <div style="text-align: right">
                <el-button @click="closeProfileDialog">关闭</el-button>
            </div>
        </template>
    </el-dialog>
</template>

<script setup>
import { ref, computed, shallowRef } from 'vue'
import { storeToRefs } from 'pinia'
import {
    User, Avatar, Lock, ArrowDown, SwitchButton, ElementPlus, Bell, FullScreen
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus';
import UserManagement from '@/views/admin/UserManagement.vue'
import RoleManagement from '@/views/admin/RoleManagement.vue'
import PermissionManagement from '@/views/admin/PermissionManagement.vue'
import Index from '@/views/admin/index.vue'
import { logout } from '@/api/user.js'
import router from '@/router/index.js'
import { userStore } from '@/stores/user.js'



// 模拟导入组件，实际使用时请保持你的 import 路径

// 初始化用户store
const store = userStore()
const { userInfo } = storeToRefs(store)

const userAvatar = ref('https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png')
const activeMenu = ref('dashboard')
const currentComponent = shallowRef(Index)

// 个人中心弹框相关
const profileDialogVisible = ref(false)

// 处理个人中心点击事件
const handleProfileClick = () => {
    profileDialogVisible.value = true
}

const menuNames = {
    'dashboard': '系统介绍',
    'user-management': '用户管理',
    'role-management': '角色管理',
    'permission-management': '权限管理'
}

const componentsMap = {
    'dashboard': Index,
    'user-management': UserManagement,
    'role-management': RoleManagement,
    'permission-management': PermissionManagement
}

const currentMenuName = computed(() => menuNames[activeMenu.value] || '')

const handleMenuSelect = (index) => {
    activeMenu.value = index
    currentComponent.value = componentsMap[index]
}

const handleUserClick = () => {
}

const handleLogout = async () => {
    try {
        const result = await logout()
        if (result.code === 200) {
            setTimeout(() => {
                router.push({ name: 'Login' })
            }, 500)
        } else {
            ElMessage.error(result.message || '退出失败')
        }
    } catch (error) {
        ElMessage.error(error.message || '退出失败')
    }
}

// 关闭个人中心弹框
const closeProfileDialog = () => {
    profileDialogVisible.value = false
}
</script>

<style scoped lang="scss">
/* 1. 全局字体与滚动条美化 */
:global(body) {
    margin: 0;
    padding: 0;
    font-family: 'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
    -webkit-font-smoothing: antialiased;
}

/* 自定义滚动条 */
::-webkit-scrollbar {
    width: 6px;
    height: 6px;
}

::-webkit-scrollbar-track {
    background: transparent;
}

::-webkit-scrollbar-thumb {
    background: rgba(144, 147, 153, 0.3);
    border-radius: 3px;

    &:hover {
        background: rgba(144, 147, 153, 0.5);
    }
}

.main-container {
    height: 100vh;
    background: #f0f2f5;
    /* 更干净的背景色 */
    overflow: hidden;
}

/* 2. 侧边栏深度美化 */
.sidebar {
    background: linear-gradient(180deg, #304156 0%, #1f2d3d 100%);
    /* 深色专业风格，比原来的蓝紫色更耐看 */
    /* 如果你喜欢原来的紫色风格，可以用: background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); */
    box-shadow: 4px 0 10px rgba(0, 0, 0, 0.05);
    display: flex;
    flex-direction: column;
    position: relative;
    z-index: 10;
    transition: width 0.3s;
    overflow: hidden;

    .logo-container {
        height: 64px;
        display: flex;
        align-items: center;
        justify-content: center;
        background: rgba(255, 255, 255, 0.05);
        backdrop-filter: blur(5px);
        border-bottom: 1px solid rgba(255, 255, 255, 0.05);

        .logo-circle {
            width: 32px;
            height: 32px;
            background: linear-gradient(135deg, #00c6fb 0%, #005bea 100%);
            border-radius: 8px;
            /* 圆角矩形比圆形更现代 */
            display: flex;
            align-items: center;
            justify-content: center;
            margin-right: 10px;
            color: white;
            font-size: 20px;
            box-shadow: 0 0 10px rgba(0, 198, 251, 0.5);
        }

        .logo-text {
            color: #fff;
            font-weight: 700;
            font-size: 18px;
            letter-spacing: 0.5px;
        }
    }

    .el-menu-vertical {
        border-right: none;
        background: transparent;
        padding-top: 10px;
        flex: 1;

        .menu-item {
            height: 50px;
            margin: 4px 12px;
            border-radius: 8px;
            color: #bfcbd9;
            transition: all 0.3s ease;
            border: 1px solid transparent;

            &:hover {
                background: rgba(255, 255, 255, 0.05);
                color: #fff;
                transform: translateX(4px);
            }

            &.is-active {
                background: linear-gradient(90deg, #409eff 0%, #3a8ee6 100%);
                color: #fff;
                box-shadow: 0 4px 12px rgba(64, 158, 255, 0.4);

                .menu-icon {
                    color: #fff;
                }
            }

            .menu-icon {
                font-size: 18px;
                margin-right: 12px;
                transition: color 0.3s;
            }

            .menu-title {
                font-weight: 500;
            }
        }
    }

    /* 装饰背景圆 */
    .decoration-circle {
        position: absolute;
        border-radius: 50%;
        filter: blur(60px);
        opacity: 0.1;
        z-index: 0;
        pointer-events: none;

        &.top-circle {
            top: -10%;
            left: -50%;
            width: 200px;
            height: 200px;
            background: #409eff;
        }

        &.bottom-circle {
            bottom: -10%;
            right: -50%;
            width: 150px;
            height: 150px;
            background: #f56c6c;
        }
    }

    .sidebar-footer {
        margin: 16px;
        padding: 12px;
        background: rgba(0, 0, 0, 0.2);
        border-radius: 12px;
        display: flex;
        align-items: center;
        cursor: pointer;
        transition: all 0.3s;
        border: 1px solid rgba(255, 255, 255, 0.05);

        &:hover {
            background: rgba(0, 0, 0, 0.3);
            border-color: rgba(255, 255, 255, 0.1);
        }

        .sidebar-avatar {
            border: 2px solid rgba(255, 255, 255, 0.2);
        }

        .sidebar-user-info {
            margin-left: 10px;
            overflow: hidden;

            .user-name {
                color: #fff;
                font-size: 14px;
                font-weight: 600;
                white-space: nowrap;
            }

            .user-role {
                color: #909399;
                font-size: 12px;
                margin-top: 2px;
            }
        }
    }
}

/* 3. 内容区与头部美化 */
.content-container {
    display: flex;
    flex-direction: column;
    height: 100vh;
    overflow: hidden;
}

.header {
    height: 60px;
    background: rgba(255, 255, 255, 0.8);
    backdrop-filter: blur(20px);
    border-bottom: 1px solid rgba(0, 0, 0, 0.05);
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 0 24px;
    box-shadow: 0 1px 4px rgba(0, 21, 41, 0.04);
    z-index: 9;

    .header-left {
        .breadcrumb {
            :deep(.el-breadcrumb__inner) {
                color: #606266;
                font-weight: normal;

                &.is-link:hover {
                    color: #409eff;
                }
            }

            :deep(.el-breadcrumb__item:last-child .el-breadcrumb__inner) {
                color: #303133;
                font-weight: 600;
            }
        }
    }

    .header-right {
        display: flex;
        align-items: center;
        gap: 20px;

        .action-icons {
            display: flex;
            gap: 12px;

            .icon-btn {
                width: 32px;
                height: 32px;
                display: flex;
                align-items: center;
                justify-content: center;
                border-radius: 50%;
                color: #606266;
                cursor: pointer;
                transition: all 0.3s;

                &:hover {
                    background: #f2f3f5;
                    color: #409eff;
                }
            }
        }

        .header-user {
            display: flex;
            align-items: center;
            cursor: pointer;
            padding: 4px 8px;
            border-radius: 20px;
            transition: background 0.3s;

            &:hover {
                background: #f2f3f5;
            }

            .header-avatar {
                border: 2px solid #fff;
                box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
            }

            .user-name {
                margin: 0 8px;
                font-size: 14px;
                color: #333;
                font-weight: 500;
            }

            .user-dropdown-icon {
                font-size: 12px;
                color: #909399;
            }
        }
    }
}

/* 4. 主内容区与动画 */
.main-content {
    flex: 1;
    padding: 20px;
    overflow-y: auto;
    /* 内容滚动，header不动 */
    position: relative;

    /* 隐藏主内容区的横向滚动条 */
    &::-webkit-scrollbar-track {
        background: transparent;
    }
}

/* 过渡动画 - 平滑位移淡入淡出 */
.fade-slide-enter-active,
.fade-slide-leave-active {
    transition: all 0.3s ease-in-out;
}

.fade-slide-enter-from {
    opacity: 0;
    transform: translateX(20px);
}

.fade-slide-leave-to {
    opacity: 0;
    transform: translateX(-20px);
}

.footer {
    height: 40px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 12px;
    color: #909399;
    background: transparent;
}

/* 个人中心弹框样式 */
.profile-dialog {
    .profile-header {
        text-align: center;
        margin-bottom: 20px;

        .profile-avatar {
            width: 80px;
            height: 80px;
            border-radius: 50%;
            border: 3px solid #409eff;
            box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
        }

        .profile-name {
            font-size: 20px;
            font-weight: 600;
            margin-top: 12px;
            color: #303133;
        }
    }

    .profile-info {
        .info-item {
            display: flex;
            padding: 12px 0;
            border-bottom: 1px solid #eee;

            .info-label {
                width: 80px;
                color: #909399;
                font-size: 14px;
            }

            .info-value {
                flex: 1;
                color: #303133;
                font-size: 14px;
            }
        }

        .info-item:last-child {
            border-bottom: none;
        }
    }
}
</style>