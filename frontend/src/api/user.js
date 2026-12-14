import request from '@/api/request.js'

// 用户登录
export function login(loginDTO) {
    return request({
        url: '/user/login',
        method: 'post',
        data: loginDTO,
        showSuccessMessage: true
    })
}



// 用户登出
export function logout() {
    return request({
        url: '/user/logout',
        method: 'post',
        showSuccessMessage: true
    })
}
