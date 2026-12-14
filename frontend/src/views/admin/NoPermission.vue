<template>
  <div class="no-permission-container">
    <div class="content">
      <div class="bg-circle"></div>

      <div class="icon-wrapper">
        <el-icon class="lock-icon" :size="50">
          <Lock />
        </el-icon>
      </div>

      <h1 class="title">访问受限</h1>
      <p class="description">抱歉，您当前的账号权限不足，无法访问此页面。</p>

      <div class="action-area">
        <el-button type="primary" size="large" @click="goHome" class="home-btn" round>
          返回登录页
        </el-button>
        <el-button size="large" @click="goBack" round>
          返回上一页
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { Lock } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'

const router = useRouter()

const goHome = () => {
  router.push({ name: 'Login' })
}

const goBack = () => {
  router.back()
}
</script>

<style scoped lang="scss">
.no-permission-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  // 使用细腻的渐变背景
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e7eb 100%);
  overflow: hidden;

  .content {
    position: relative;
    text-align: center;
    padding: 60px 40px;
    background: rgba(255, 255, 255, 0.9);
    backdrop-filter: blur(10px); // 磨砂玻璃效果
    border-radius: 16px;
    box-shadow: 0 10px 30px rgba(0, 0, 0, 0.08); // 更柔和的投影
    max-width: 480px;
    width: 90%;
    animation: slideUp 0.6s ease-out; // 入场动画

    // 装饰背景大圆
    .bg-circle {
      position: absolute;
      top: -60px;
      right: -60px;
      width: 150px;
      height: 150px;
      background: linear-gradient(135deg, rgba(245, 108, 108, 0.1) 0%, rgba(245, 108, 108, 0) 100%);
      border-radius: 50%;
      z-index: 0;
    }

    .icon-wrapper {
      position: relative;
      display: inline-flex;
      justify-content: center;
      align-items: center;
      width: 100px;
      height: 100px;
      background: #fef0f0; // Element Plus Danger Light Color
      border-radius: 50%;
      margin-bottom: 24px;
      z-index: 1;

      .lock-icon {
        color: #f56c6c;
        animation: float 3s ease-in-out infinite; // 悬浮动画
      }
    }

    .title {
      font-size: 28px;
      font-weight: 600;
      color: #303133;
      margin: 0 0 12px;
      position: relative;
      z-index: 1;
    }

    .description {
      font-size: 16px;
      color: #909399;
      line-height: 1.6;
      margin: 0 0 40px;
      padding: 0 20px;
      position: relative;
      z-index: 1;
    }

    .action-area {
      display: flex;
      justify-content: center;
      gap: 16px;
      position: relative;
      z-index: 1;

      .home-btn {
        padding: 12px 30px;
        transition: transform 0.2s;

        &:hover {
          transform: translateY(-2px);
          box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
        }
      }
    }
  }
}

// 动画定义
@keyframes float {

  0%,
  100% {
    transform: translateY(0);
  }

  50% {
    transform: translateY(-8px);
  }
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }

  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>