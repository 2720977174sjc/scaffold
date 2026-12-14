// 集中式路由表配置
const routes = [
  {
    path: "/",
    name: "Login",
    component: () => import("@/views/login.vue"),
    meta: {
      title: "登录"
    }
  },
  {
    path: "/adminhome",
    name: "AdminHome",
    component: () => import("@/views/admin/home.vue"),
    meta: {
      requiresAuth: true,
      requiredRole: "ADMIN", // 只有管理员角色才能访问
      title: "管理员首页"
    }
  },
  {
    path: "/userhome",
    name: "UserHome",
    component: () => import("@/views/user/home.vue"),
    meta: {
      requiresAuth: true,
      requiredRole: "USER", // 只有用户角色才能访问
      title: "用户首页"
    }
  },

  {
    path: "/no-permission",
    name: "NoPermission",
    component: () => import("@/views/admin/NoPermission.vue"),
    meta: {
      title: "无权限访问"
    }
  }

];

export default routes;