import request from '@/api/request.js'

// 获取验证码
export function getCaptcha() {
    return request({
        url: '/captcha',
        method: 'get',
        responseType: 'blob', // 重要：设置响应类型为blob以接收图片
        showSuccessMessage: false
    })
}