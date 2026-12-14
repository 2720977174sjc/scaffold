<template>
    <div class="login-container">
        <div class="login-box">
            <div class="login-left">
                <div class="login-left-content">
                    <div class="brand">
                        <div class="logo-circle">
                            <el-icon>
                                <ElementPlus />
                            </el-icon>
                        </div>
                        <span class="brand-text">DevFramework Pro</span>
                    </div>

                    <h1 class="welcome-title">企业级开发管理平台</h1>
                    <p class="subtitle">基于 SpringBoot3 + Vue3 + ElementPlus 的标准化架构</p>

                    <div class="features">
                        <div class="feature-item">
                            <el-icon>
                                <Lightning />
                            </el-icon>
                            <span>开箱即用，由繁入简</span>
                        </div>
                        <div class="feature-item">
                            <el-icon>
                                <SetUp />
                            </el-icon>
                            <span>灵活扩展，高效二开</span>
                        </div>
                        <div class="feature-item">
                            <el-icon>
                                <Connection />
                            </el-icon>
                            <span>前后端分离，性能卓越</span>
                        </div>
                    </div>

                    <div class="copyright">© 2025 Aurora. All Rights Reserved.</div>
                </div>
                <div class="decoration-circle"></div>
            </div>

            <div class="login-right">
                <div class="form-wrapper">
                    <div class="form-header">
                        <h2>欢迎回来</h2>
                        <p>请登录您的账号以继续管理项目</p>
                    </div>

                    <el-form ref="formRef" :model="loginForm" :rules="rules" class="login-form" size="large">
                        <el-form-item prop="phone">
                            <el-input v-model="loginForm.phone" placeholder="请输入手机号码" :prefix-icon="Iphone"
                                class="custom-input" />
                        </el-form-item>

                        <el-form-item prop="password">
                            <el-input v-model="loginForm.password" type="password" placeholder="请输入密码" show-password
                                :prefix-icon="Lock" class="custom-input" />
                        </el-form-item>

                        <el-form-item prop="captcha">
                            <div class="captcha-container">
                                <el-input v-model="loginForm.captcha" placeholder="请输入验证码" :prefix-icon="Paperclip"
                                    class="custom-input captcha-input" />
                                <div class="captcha-image-wrapper">
                                    <img :src="captchaUrl" alt="验证码" class="captcha-image" @click="loadCaptcha" />
                                </div>
                            </div>
                        </el-form-item>

                        <div class="form-options">
                            <el-checkbox v-model="loginForm.remember">记住我</el-checkbox>
                            <el-link type="primary" :underline="false">忘记密码？</el-link>
                        </div>

                        <el-form-item>
                            <el-button type="primary" class="login-btn" :loading="loading" @click="handleLogin">
                                {{ loading ? '正在验证...' : '立 即 登 录' }}
                                <el-icon class="el-icon--right">
                                    <ArrowRight />
                                </el-icon>
                            </el-button>
                        </el-form-item>
                    </el-form>

                    <div class="dev-tip">
                        <el-tag type="info" size="small" effect="plain">开发环境: v1.0.0</el-tag>
                    </div>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { Iphone, Lock, ElementPlus, Lightning, SetUp, Connection, ArrowRight, Paperclip } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'
import { login } from '@/api/user.js'
import { getCaptcha } from '@/api/captcha.js'

import { userStore } from '@/stores/user.js'

const router = useRouter()
const userState = userStore()
const loginForm = reactive({ phone: '', password: '', captcha: '', remember: false })
const loading = ref(false)
const formRef = ref()
const captchaUrl = ref('')
const captchaId = ref('')

const rules = {
    phone: [
        { required: true, message: '请输入手机号码', trigger: 'blur' },
        { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
    ],
    password: [
        { required: true, message: '请输入密码', trigger: 'blur' },
        { min: 6, message: '密码长度至少6位', trigger: 'blur' }
    ],
    captcha: [
        { required: true, message: '请输入验证码', trigger: 'blur' },
        { min: 4, max: 4, message: '验证码长度为4位', trigger: 'blur' }
    ]
}

const loadCaptcha = async () => {
    try {
        const response = await getCaptcha()
        // 从响应头获取captchaId
        captchaId.value = response.headers['captcha-id']
        // 将blob转换为base64
        const blob = new Blob([response.data], { type: 'image/png' })
        captchaUrl.value = URL.createObjectURL(blob)
    } catch (error) {
        console.error('获取验证码失败:', error)
    }
}

const handleLogin = async () => {
    await formRef.value.validate(async (valid) => {
        if (valid) {
            try {
                loading.value = true
                const result = await login({
                    phone: loginForm.phone,
                    passWord: loginForm.password,
                    captcha: loginForm.captcha,
                    captchaId: captchaId.value
                })

                userState.login(result.data?.token || '', result.data?.userInfo || {})

                if (loginForm.remember) {
                    localStorage.setItem('rememberedPhone', loginForm.phone)
                } else {
                    localStorage.removeItem('rememberedPhone')
                }

                // 根据用户角色跳转到不同页面
                setTimeout(() => {
                    const userInfo = result.data?.userInfo || {}
                    const userRoles = userInfo.roles || []
                    if (userRoles.includes('ADMIN')) {
                        router.push({ name: 'AdminHome' })
                    } else if (userRoles.includes('USER')) {
                        router.push({ name: 'UserHome' })
                    } else {
                        router.push({ name: 'NoPermission' })
                    }
                }, 500)

            } catch (error) {
                console.error('登录失败:', error)
                // 登录失败后重新加载验证码
                loadCaptcha()
            } finally {
                loading.value = false
            }
        }
    })
}

onMounted(() => {
    const rememberedPhone = localStorage.getItem('rememberedPhone')
    if (rememberedPhone) {
        loginForm.phone = rememberedPhone
        loginForm.remember = true
    }
    // 加载验证码
    loadCaptcha()
})
</script>

<style scoped>
/* 容器：全屏浅色科技背景 */
.login-container {
    height: 100vh;
    width: 100%;
    display: flex;
    justify-content: center;
    align-items: center;
    background: linear-gradient(135deg, #f5f7fa 0%, #e4e7f1 100%);
    background-size: cover;
}

/* 登录盒子：左右分栏，阴影，圆角 */
.login-box {
    width: 1000px;
    height: 580px;
    background: rgba(255, 255, 255, 0.95);
    backdrop-filter: blur(10px);
    border-radius: 16px;
    box-shadow: 0 20px 50px rgba(0, 0, 0, 0.1);
    display: flex;
    overflow: hidden;
    animation: slideUp 0.6s ease-out;
}

/* 左侧：品牌区域 */
.login-left {
    flex: 1;
    background: linear-gradient(135deg, #4e73df 0%, #6f42c1 100%);
    padding: 60px 40px;
    position: relative;
    display: flex;
    flex-direction: column;
    justify-content: space-between;
    color: #fff;
    overflow: hidden;
}

/* 装饰背景圆 */
.decoration-circle {
    position: absolute;
    top: -50px;
    right: -50px;
    width: 200px;
    height: 200px;
    background: rgba(255, 255, 255, 0.15);
    border-radius: 50%;
    z-index: 0;
}

.login-left-content {
    position: relative;
    z-index: 1;
    height: 100%;
    display: flex;
    flex-direction: column;
}

/* 品牌Logo */
.brand {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 40px;
}

.logo-circle {
    width: 40px;
    height: 40px;
    background: rgba(255, 255, 255, 0.3);
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 20px;
}

.brand-text {
    font-size: 22px;
    font-weight: bold;
    letter-spacing: 1px;
}

/* 标题与Slogan */
.welcome-title {
    font-size: 32px;
    font-weight: 600;
    margin-bottom: 15px;
    line-height: 1.2;
}

.subtitle {
    font-size: 14px;
    opacity: 0.85;
    margin-bottom: 50px;
    line-height: 1.6;
}

/* 特性列表 */
.features {
    display: flex;
    flex-direction: column;
    gap: 20px;
    margin-bottom: auto;
    /* 推到中间位置 */
}

.feature-item {
    display: flex;
    align-items: center;
    gap: 12px;
    font-size: 15px;
    opacity: 0.9;
}

.feature-item .el-icon {
    font-size: 18px;
    background: rgba(255, 255, 255, 0.2);
    padding: 5px;
    border-radius: 4px;
}

.copyright {
    font-size: 12px;
    opacity: 0.6;
}

/* 右侧：表单区域 */
.login-right {
    flex: 1;
    display: flex;
    align-items: center;
    justify-content: center;
    background-color: transparent;
    padding: 40px;
}

.form-wrapper {
    width: 100%;
    max-width: 360px;
}

.form-header {
    margin-bottom: 35px;
}

.form-header h2 {
    font-size: 26px;
    color: #333;
    margin-bottom: 8px;
}

.form-header p {
    color: #999;
    font-size: 14px;
}

/* 深度定制 Element Plus 输入框 */
:deep(.custom-input .el-input__wrapper) {
    padding: 12px 15px;
    background-color: #f8f9fc;
    box-shadow: none !important;
    /* 移除默认边框 */
    border: 1px solid transparent;
    transition: all 0.3s;
    border-radius: 8px;
}

:deep(.custom-input .el-input__wrapper:hover) {
    background-color: #eef2f7;
}

:deep(.custom-input .el-input__wrapper.is-focus) {
    background-color: #fff;
    border-color: #4e73df;
    box-shadow: 0 0 0 2px rgba(78, 115, 223, 0.1) !important;
}

:deep(.el-input__prefix-inner) {
    font-size: 18px;
    color: #909399;
}

/* 验证码样式 */
.captcha-container {
    display: flex;
    align-items: center;
    gap: 12px;
}

.captcha-input {
    flex: 1;
}

.captcha-image-wrapper {
    display: flex;
    align-items: center;
}

.captcha-image {
    width: 130px;
    height: 48px;
    border-radius: 8px;
    cursor: pointer;
    transition: opacity 0.2s;
}

.captcha-image:hover {
    opacity: 0.9;
}

/* 按钮样式 */
.login-btn {
    width: 100%;
    padding: 22px 0;
    font-size: 16px;
    letter-spacing: 2px;
    border-radius: 8px;
    background: linear-gradient(90deg, #4e73df 0%, #6f42c1 100%);
    border: none;
    transition: transform 0.1s;
    box-shadow: 0 4px 15px rgba(111, 66, 193, 0.3);
}

.login-btn:active {
    transform: scale(0.98);
}

.form-options {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 30px;
}

.dev-tip {
    text-align: center;
    margin-top: 30px;
}

/* 动画定义 */
@keyframes slideUp {
    from {
        opacity: 0;
        transform: translateY(20px);
    }

    to {
        opacity: 1;
        transform: translateY(0);
    }
}

/* 响应式适配 */
@media (max-width: 900px) {
    .login-box {
        width: 90%;
        height: auto;
        flex-direction: column;
    }

    .login-left {
        padding: 30px;
        flex: none;
        min-height: 180px;
    }

    .features,
    .copyright,
    .subtitle,
    .decoration-circle {
        display: none;
    }

    .welcome-title {
        font-size: 24px;
        margin-bottom: 0;
    }

    .login-right {
        padding: 40px 20px;
    }
}
</style>