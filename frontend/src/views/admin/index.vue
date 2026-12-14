<template>
    <div class="home-container">
        <div class="bg-pattern"></div>
        <div class="bg-glow"></div>

        <header class="welcome-section">
            <div class="welcome-content animate-up">
                <div class="brand-badge">
                    <span class="badge-dot"></span> v1.0 Preview
                </div>
                <h1>DevFramework <span class="text-gradient">Pro</span></h1>
                <p class="subtitle">
                    欢迎回来，管理员。这是一个基于 <strong>SpringBoot 3</strong> + <strong>Vue 3</strong> + <strong>Sa-Token</strong>
                    构建的高性能二次开发底座，专为企业级应用设计。
                </p>
            </div>
            <div class="status-card animate-up delay-1">
                <div class="status-header">
                    <span class="pulse-ring"></span>
                    <span class="status-label">系统运行中</span>
                </div>
                <div class="status-info">CPU 负载 <span class="highlight">12%</span> / 内存 <span
                        class="highlight">24%</span></div>
            </div>
        </header>

        <section class="features-overview animate-up delay-2">
            <div class="section-title">核心优势</div>
            <div class="feature-grid">
                <div class="feature-card">
                    <div class="icon-box blue">
                        <i class="ri-rocket-2-fill"></i>
                    </div>
                    <div class="card-text">
                        <h4>开箱即用</h4>
                        <p>内置权限、日志、代码生成，削减 80% 重复工作量，助力极速开发。</p>
                    </div>
                </div>
                <div class="feature-card">
                    <div class="icon-box green">
                        <i class="ri-shield-check-fill"></i>
                    </div>
                    <div class="card-text">
                        <h4>极致安全</h4>
                        <p>Sa-Token 全栈拦截，XSS/SQL 注入防御，无缝对接多种登录策略。</p>
                    </div>
                </div>
                <div class="feature-card">
                    <div class="icon-box purple">
                        <i class="ri-equalizer-fill"></i>
                    </div>
                    <div class="card-text">
                        <h4>灵活配置</h4>
                        <p>前后端彻底分离，模块高度解耦，遵循高内聚低耦合设计原则。</p>
                    </div>
                </div>
            </div>
        </section>

        <section class="system-intro animate-up delay-3">
            <div class="intro-card">
                <div class="intro-header">
                    <i class="ri-macbook-line"></i>
                    <h3>平台架构概览</h3>
                </div>
                <div class="intro-body">
                    <p>本系统是一个功能完备的企业级开发平台，采用现代化的技术栈和架构设计。系统集成了完整的权限管理体系（RBAC），支持细粒度的权限控制。</p>
                    <p>同时提供了丰富的安全防护机制，包括接口限流、幂等性保护、恶意登录拦截等。平台设计注重扩展性和可维护性，采用模块化架构，便于企业根据自身需求进行定制。</p>
                </div>
            </div>
        </section>

        <section class="tech-stack-section animate-up delay-4">
            <div class="section-title">技术底座</div>
            <div class="tech-grid">
                <div class="tech-card">
                    <div class="tech-header">
                        <i class="ri-server-line"></i> 后端架构
                    </div>
                    <div class="tech-tags">
                        <span class="tag">SpringBoot 3</span>
                        <span class="tag">MyBatis Flex</span>
                        <span class="tag">Sa-Token</span>
                        <span class="tag">Redis</span>
                        <span class="tag">PostgreSQL</span>
                    </div>
                </div>
                <div class="tech-card">
                    <div class="tech-header">
                        <i class="ri-html5-line"></i> 前端交互
                    </div>
                    <div class="tech-tags">
                        <span class="tag">Vue 3 (Setup)</span>
                        <span class="tag">Element Plus</span>
                        <span class="tag">Vite</span>
                        <span class="tag">Pinia</span>
                        <span class="tag">Axios</span>
                    </div>
                </div>
                <div class="tech-card">
                    <div class="tech-header">
                        <i class="ri-shield-keyhole-line"></i> 安全机制
                    </div>
                    <div class="tech-tags">
                        <span class="tag">接口限流</span>
                        <span class="tag">幂等性设计</span>
                        <span class="tag">BCrypt 加密</span>
                        <span class="tag">XSS 防护</span>
                        <span class="tag">操作审计</span>
                    </div>
                </div>
            </div>
        </section>

        <section class="features-detail animate-up delay-5">
            <div class="section-title">功能特性详解</div>
            <div class="features-detail-grid">
                <div class="detail-item" v-for="(item, index) in featureDetails" :key="index">
                    <i :class="item.icon"></i>
                    <div class="detail-content">
                        <h4>{{ item.title }}</h4>
                        <p>{{ item.desc }}</p>
                    </div>
                </div>
            </div>
        </section>
    </div>
</template>

<script setup>
import { ref } from 'vue';

// 保持原有逻辑，数据结构稍作整理以便循环渲染
const featureDetails = ref([
    { title: '完善的权限管理', desc: '基于Sa-Token实现的全栈权限管理，支持角色、权限的灵活配置，提供细粒度的接口权限控制。', icon: 'ri-admin-line' },
    { title: '接口限流保护', desc: '对系统接口进行智能限流，防止恶意请求和流量攻击，保障系统稳定运行。', icon: 'ri-speed-up-line' },
    { title: '幂等性设计', desc: '通过幂等性注解，确保接口在重复调用时不会产生不一致的结果，提高系统可靠性。', icon: 'ri-loop-left-line' },
    { title: '登录安全防护', desc: '对登录接口进行多重保护，限制恶意多次登录，防止暴力破解，保障账户安全。', icon: 'ri-shield-user-line' },
    { title: '高效数据访问', desc: '基于MyBatis Flex和Redis，实现高效的数据访问和缓存策略，提升系统性能。', icon: 'ri-database-2-line' },
    { title: '代码生成工具', desc: '内置代码生成功能，根据数据库表结构一键生成前后端代码，提高开发效率。', icon: 'ri-code-s-slash-line' }
]);
</script>

<style scoped>
@import url('https://cdn.jsdelivr.net/npm/remixicon@3.5.0/fonts/remixicon.css');
@import url('https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap');

/* 全局容器与背景 */
.home-container {
    padding: 3rem 4rem;
    min-height: 100vh;
    background-color: #f8fafc;
    color: #334155;
    font-family: 'Inter', system-ui, -apple-system, sans-serif;
    position: relative;
    overflow-x: hidden;
}

/* 科技感背景纹理 */
.bg-pattern {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background-image: radial-gradient(#cbd5e1 1px, transparent 1px);
    background-size: 24px 24px;
    opacity: 0.4;
    z-index: 0;
    pointer-events: none;
}

.bg-glow {
    position: absolute;
    top: -100px;
    right: -100px;
    width: 600px;
    height: 600px;
    background: radial-gradient(circle, rgba(99, 102, 241, 0.15) 0%, rgba(255, 255, 255, 0) 70%);
    z-index: 0;
    pointer-events: none;
}

/* 通用动画类 */
.animate-up {
    animation: slideUpFade 0.8s cubic-bezier(0.2, 0.8, 0.2, 1) forwards;
    opacity: 0;
    transform: translateY(20px);
}

.delay-1 {
    animation-delay: 0.1s;
}

.delay-2 {
    animation-delay: 0.2s;
}

.delay-3 {
    animation-delay: 0.3s;
}

.delay-4 {
    animation-delay: 0.4s;
}

.delay-5 {
    animation-delay: 0.5s;
}

@keyframes slideUpFade {
    to {
        opacity: 1;
        transform: translateY(0);
    }
}

/* 头部样式 */
.welcome-section {
    position: relative;
    z-index: 1;
    display: flex;
    justify-content: space-between;
    align-items: flex-end;
    margin-bottom: 4rem;
}

.brand-badge {
    display: inline-flex;
    align-items: center;
    gap: 6px;
    padding: 6px 12px;
    background: rgba(99, 102, 241, 0.1);
    color: #6366f1;
    border-radius: 20px;
    font-size: 0.8rem;
    font-weight: 600;
    margin-bottom: 1.5rem;
}

.badge-dot {
    width: 6px;
    height: 6px;
    background: #6366f1;
    border-radius: 50%;
}

h1 {
    font-size: 3rem;
    font-weight: 800;
    line-height: 1.1;
    margin: 0 0 1rem 0;
    color: #0f172a;
    letter-spacing: -0.02em;
}

.text-gradient {
    background: linear-gradient(135deg, #6366f1 0%, #a855f7 100%);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
}

.subtitle {
    font-size: 1.1rem;
    color: #64748b;
    max-width: 600px;
    line-height: 1.7;
    margin: 0;
}

.subtitle strong {
    color: #334155;
    font-weight: 600;
}

.status-card {
    background: white;
    padding: 1rem 1.5rem;
    border-radius: 16px;
    box-shadow: 0 4px 20px -5px rgba(0, 0, 0, 0.05);
    border: 1px solid rgba(226, 232, 240, 0.8);
    min-width: 220px;
}

.status-header {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 0.5rem;
}

.pulse-ring {
    width: 8px;
    height: 8px;
    background: #10b981;
    border-radius: 50%;
    box-shadow: 0 0 0 4px rgba(16, 185, 129, 0.2);
    animation: pulse 2s infinite;
}

.status-label {
    font-size: 0.85rem;
    font-weight: 600;
    color: #10b981;
}

.status-info {
    font-size: 0.8rem;
    color: #94a3b8;
}

.status-info .highlight {
    color: #334155;
    font-weight: 600;
}

/* 标题样式 */
.section-title {
    font-size: 0.9rem;
    font-weight: 700;
    text-transform: uppercase;
    letter-spacing: 0.05em;
    color: #94a3b8;
    margin-bottom: 1.5rem;
    display: flex;
    align-items: center;
    gap: 8px;
}

.section-title::before {
    content: '';
    width: 20px;
    height: 2px;
    background: #cbd5e1;
}

/* 核心优势卡片 */
.feature-grid {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 1.5rem;
    margin-bottom: 3.5rem;
}

.feature-card {
    background: white;
    padding: 2rem;
    border-radius: 20px;
    border: 1px solid #f1f5f9;
    transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
    position: relative;
    overflow: hidden;
    box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.02);
}

.feature-card:hover {
    transform: translateY(-5px);
    box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.05);
    border-color: #e2e8f0;
}

.icon-box {
    width: 56px;
    height: 56px;
    border-radius: 16px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 1.5rem;
    margin-bottom: 1.5rem;
    transition: transform 0.3s ease;
}

.feature-card:hover .icon-box {
    transform: scale(1.1) rotate(5deg);
}

.icon-box.blue {
    background: #eff6ff;
    color: #3b82f6;
}

.icon-box.green {
    background: #ecfdf5;
    color: #10b981;
}

.icon-box.purple {
    background: #f3e8ff;
    color: #a855f7;
}

.card-text h4 {
    font-size: 1.25rem;
    font-weight: 700;
    color: #1e293b;
    margin-bottom: 0.75rem;
}

.card-text p {
    font-size: 0.95rem;
    color: #64748b;
    line-height: 1.6;
    margin: 0;
}

/* 系统介绍 (宽卡片) */
.system-intro {
    margin-bottom: 3.5rem;
}

.intro-card {
    background: linear-gradient(145deg, #ffffff 0%, #f8fafc 100%);
    border: 1px solid #e2e8f0;
    border-radius: 24px;
    padding: 2.5rem;
    position: relative;
}

.intro-header {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 1.5rem;
    color: #334155;
}

.intro-header i {
    font-size: 1.5rem;
    color: #6366f1;
}

.intro-header h3 {
    margin: 0;
    font-size: 1.25rem;
    font-weight: 700;
}

.intro-body {
    column-count: 2;
    column-gap: 3rem;
}

.intro-body p {
    margin: 0 0 1rem;
    line-height: 1.8;
    color: #475569;
    font-size: 1rem;
}

/* 技术栈 (Tags风格) */
.tech-grid {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 1.5rem;
    margin-bottom: 3.5rem;
}

.tech-card {
    background: white;
    padding: 1.5rem;
    border-radius: 16px;
    border: 1px solid #f1f5f9;
}

.tech-header {
    display: flex;
    align-items: center;
    gap: 10px;
    font-weight: 600;
    color: #0f172a;
    margin-bottom: 1.25rem;
    font-size: 1rem;
}

.tech-header i {
    color: #8b5cf6;
}

.tech-tags {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
}

.tag {
    font-size: 0.8rem;
    padding: 4px 10px;
    background: #f1f5f9;
    color: #475569;
    border-radius: 6px;
    font-weight: 500;
    transition: all 0.2s;
}

.tech-card:hover .tag {
    background: #f8fafc;
    color: #6366f1;
}

/* 功能特点详情 (Grid) */
.features-detail-grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 1.5rem;
}

.detail-item {
    display: flex;
    align-items: flex-start;
    gap: 1.25rem;
    background: white;
    padding: 1.5rem;
    border-radius: 16px;
    border: 1px solid transparent;
    transition: all 0.3s;
}

.detail-item:hover {
    background: #fff;
    border-color: #e0e7ff;
    box-shadow: 0 4px 20px -2px rgba(99, 102, 241, 0.08);
}

.detail-item i {
    font-size: 1.5rem;
    color: #6366f1;
    background: rgba(99, 102, 241, 0.1);
    padding: 10px;
    border-radius: 10px;
}

.detail-content h4 {
    margin: 0 0 0.5rem;
    color: #1e293b;
    font-size: 1rem;
    font-weight: 600;
}

.detail-content p {
    margin: 0;
    font-size: 0.9rem;
    color: #64748b;
    line-height: 1.5;
}

/* 响应式适配 */
@media (max-width: 1024px) {

    .feature-grid,
    .tech-grid {
        grid-template-columns: repeat(2, 1fr);
    }

    .intro-body {
        column-count: 1;
    }
}

@media (max-width: 768px) {
    .home-container {
        padding: 2rem;
    }

    .welcome-section {
        flex-direction: column;
        align-items: flex-start;
        gap: 2rem;
    }

    .feature-grid,
    .tech-grid,
    .features-detail-grid {
        grid-template-columns: 1fr;
    }

    h1 {
        font-size: 2.25rem;
    }
}

@keyframes pulse {
    0% {
        transform: scale(1);
        opacity: 1;
    }

    50% {
        transform: scale(1.5);
        opacity: 0;
    }

    100% {
        transform: scale(1);
        opacity: 0;
    }
}
</style>