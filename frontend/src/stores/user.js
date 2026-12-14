import { defineStore } from 'pinia';

export const userStore = defineStore('user', {
    state: () => ({
        token: null,
        userInfo: null
    }),
    actions: {
        login(token, userInfo) {
            this.token = token;
            this.userInfo = userInfo;
        },
        logout() {
            this.token = null;
            this.userInfo = null;
        },
        //获取用户信息
        getUserInfo() {
            return this.userInfo;
        }
    },
    persist: {
        // 存储方式，可选 localStorage、sessionStorage 等
        storage: localStorage,
        // 存储的键名
        key: 'loginInfo',
        // 可以指定要持久化的状态
        paths: ['token', 'userInfo']
    }
});