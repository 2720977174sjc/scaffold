import { createRouter, createWebHistory } from "vue-router"
import { ElMessage } from 'element-plus'
import routes from './routes'

const router = createRouter({
    history: createWebHistory(),
    routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
    // 检查路由是否需要认证
    if (to.matched.some(record => record.meta.requiresAuth)) {
        // 获取登录信息（包括token和用户角色）
        const loginInfo = JSON.parse(localStorage.getItem('loginInfo'));

        // 如果没有登录信息，重定向到登录页
        if (!loginInfo || !loginInfo.token) {
            // 提示用户登录
            ElMessage.error({
                message: '请先登录',
                duration: 1000
            });
            setTimeout(() => {
                next("/")
            }, 1000);
        } else {
            // 检查是否需要特定角色权限
            const requiredRole = to.meta.requiredRole;
            if (requiredRole) {
                // 检查用户是否有相应角色
                if (loginInfo.userInfo.roles && loginInfo.userInfo.roles.includes(requiredRole)) {
                    next();
                } else {
                    next({ name: 'NoPermission' });
                }
            } else {
                next();
            }
        }
    } else {
        // 不需要认证的路由，直接访问
        next()
    }
})

export default router