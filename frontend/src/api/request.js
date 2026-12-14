// src/api/request.js
import router from '@/router';
import axios from 'axios';
import { ElMessage } from 'element-plus'

// 创建 axios 实例
const service = axios.create({
    baseURL: import.meta.env.VITE_API_URL || '',
    timeout: 10000,// 请求超时时间: 10s
    headers: {
        'Content-Type': 'application/json',
    },
});

// 拦截器配置
const interceptorOptions = {
    enableCommonHeaders: true,
    enableTimestamp: true,
    loginInfo: 'loginInfo',
    tokenHeaderName: 'satoken',
    loginPath: '/'
};

// 防止多次重复跳转登录页
let isRedirectingToLogin = false;

// 请求拦截器
service.interceptors.request.use(
    (config) => {
        // 通用头部
        if (interceptorOptions.enableCommonHeaders) {
            config.headers['X-Requested-With'] = 'XMLHttpRequest';
            config.headers['X-Client-Type'] = 'web';
        }

        // 时间戳
        if (interceptorOptions.enableTimestamp) {
            config.headers['X-Timestamp'] = Date.now().toString();
        }

        // Token
        const token = JSON.parse(localStorage.getItem(interceptorOptions.loginInfo))?.token;
        if (token) {
            config.headers[interceptorOptions.tokenHeaderName] = token;
        }

        // 合并自定义 headers
        if (config.customHeaders) {
            Object.assign(config.headers, config.customHeaders);
            delete config.customHeaders;
        }

        return config;
    },
    (error) => {
        console.error('请求拦截器错误:', error);
        return Promise.reject(error);
    }
);

// 响应拦截器
service.interceptors.response.use(
    (response) => {
        console.log('✅ 响应成功：', response);

        // 文件下载直接返回
        if (response.config.responseType === 'blob') {
            return response;
        }

        const data = response.data;
        const config = response.config;

        // 处理业务层面的错误状态码（如未登录）
        if (data?.code === 1005 || data?.code === 1006 || data?.code === 1008 || data?.code === 1009) {
            if (!isRedirectingToLogin) {
                isRedirectingToLogin = true; // 防止多次触发
                ElMessage.error({
                    message: data.message || '未登录',
                    duration: 1000
                });
                localStorage.removeItem(interceptorOptions.loginInfo);
                setTimeout(() => {
                    router.push(interceptorOptions.loginPath);
                    isRedirectingToLogin = false;
                }, 1000);
            }

            // 标记为已处理，防止 error 分支重复提示
            return Promise.reject({ ...data, handled: true });
        } else if (data?.code !== 200) {
            console.error('❌ 业务错误：', data);
            ElMessage.error({
                message: data.message || '操作失败',
                duration: 1000
            });
            return Promise.reject({ ...data, handled: true });
        }


        if (config?.showSuccessMessage && data?.code === 200) {
            ElMessage?.success({
                message: data.message || '操作成功',
                duration: 500
            });
        }

        return data;
    },
    (error) => {
        console.error('❌ 响应错误：', error);

        // 已在上面处理过的错误，不再重复提示
        if (error?.handled) {
            return Promise.reject(error);
        }

        let errorMessage = '未知错误';
        let shouldShowError = true; // 默认显示错误弹窗

        if (error.response) {
            const { data } = error.response;
            errorMessage = data?.message || '操作失败';

            // 文件下载错误直接返回
            if (error.config?.responseType === 'blob') {
                return Promise.reject(error);
            }

            // 读取用户配置：是否显示错误
            const config = error.config || {};
            shouldShowError = config.showErrorMessage !== false; // 默认 true
        } else if (error.request) {
            errorMessage = '网络错误，请检查网络连接';
        } else {
            errorMessage = error.message || '请求配置错误';
        }

        // === 统一错误提示 ===
        if (shouldShowError && ElMessage) {
            ElMessage.error({
                message: errorMessage,
                duration: 1000
            });
        }

        error.message = errorMessage;
        return Promise.reject(error);
    }
);

export default service;
