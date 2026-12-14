<template>
    <div class="main-layout">
        <div class="chat-content">
            <header class="chat-header">
                <div class="header-inner">
                    <div class="logo-box">
                        <el-icon size="20">
                            <Cpu />
                        </el-icon>
                    </div>
                    <div class="title-box">
                        <h2>知识库 AI 助手</h2>
                    </div>
                </div>
            </header>

            <div class="chat-viewport">
                <el-scrollbar ref="scrollbarRef" class="scroll-area">
                    <div class="message-container" ref="innerRef">
                        <div v-if="messageList.length === 0" class="empty-state">
                            <el-icon size="60" class="empty-icon">
                                <Service />
                            </el-icon>
                            <h3>有什么我可以帮您的？</h3>
                            <p>基于 RAG 知识库为您解答专业问题</p>
                        </div>

                        <div class="message-list">
                            <div v-for="(msg, index) in messageList" :key="index" :class="['message-row', msg.role]">
                                <div class="avatar-col">
                                    <el-avatar v-if="msg.role === 'assistant'" :size="36" class="avatar ai">
                                        <el-icon>
                                            <Cpu />
                                        </el-icon>
                                    </el-avatar>
                                    <el-avatar v-else :size="36" class="avatar user">
                                        <el-icon>
                                            <UserFilled />
                                        </el-icon>
                                    </el-avatar>
                                </div>

                                <div class="content-col">
                                    <div class="sender-name">{{ msg.role === 'assistant' ? 'AI Assistant' : 'You' }}
                                    </div>

                                    <div class="bubble">
                                        <div v-if="msg.loading && !msg.content" class="loading-dots">
                                            <span></span><span></span><span></span>
                                        </div>

                                        <div v-else class="markdown-body" v-html="renderMarkdown(msg.content)"></div>

                                        <span v-if="msg.loading && msg.content" class="cursor-blink">|</span>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                </el-scrollbar>
            </div>

            <footer class="chat-footer">
                <div class="input-wrapper">
                    <el-input v-model="inputMsg" type="textarea" :autosize="{ minRows: 1, maxRows: 4 }"
                        placeholder="请输入您的问题..." class="custom-input" resize="none" @keydown.enter.prevent="handleEnter"
                        :disabled="isGenerating" />

                    <div class="btn-box">
                        <el-button v-if="isGenerating" type="danger" circle class="action-btn" @click="handleStop">
                            <el-icon>
                                <VideoPause />
                            </el-icon>
                        </el-button>

                        <el-button v-else type="primary" circle class="action-btn" :disabled="!inputMsg.trim()"
                            @click="handleSend">
                            <el-icon>
                                <Promotion />
                            </el-icon>
                        </el-button>
                    </div>
                </div>
                <div class="footer-note">AI 生成内容仅供参考</div>
            </footer>
        </div>
    </div>
</template>

<script setup>
import { ref, nextTick, reactive } from 'vue';
import { UserFilled, Service, Promotion, VideoPause, Cpu } from '@element-plus/icons-vue';
import { ElMessage } from 'element-plus';
import MarkdownIt from 'markdown-it';
// 确保路径正确，如果不正确请修改为您的实际路径
import { useRouter } from 'vue-router';
import { chatStream } from '@/api/rag.js';
const router = useRouter();
// Markdown 配置
const md = new MarkdownIt({
    html: true,
    linkify: true,
    breaks: true
});


// 状态
const inputMsg = ref('');
const messageList = ref([]); // 初始化为空，显示欢迎页
const isGenerating = ref(false);
const scrollbarRef = ref(null);
const innerRef = ref(null);
let abortController = null;

// 发送快速问题
const sendQuickQuestion = (question) => {
    inputMsg.value = question;
    handleSend();
};

// 回车发送
const handleEnter = (e) => {
    if (e.shiftKey) return;
    handleSend();
};

// 发送逻辑
const handleSend = async () => {
    const text = inputMsg.value.trim();
    if (!text || isGenerating.value) return;

    messageList.value.push({ role: 'user', content: text, loading: false });
    inputMsg.value = '';
    await scrollToBottom();

    const aiMsgIndex = messageList.value.length;
    const aiMsg = reactive({ role: 'assistant', content: '', loading: true });
    messageList.value.push(aiMsg);
    isGenerating.value = true;
    await scrollToBottom();

    console.log('开始请求流式接口...');
    try {
        abortController = chatStream(
            text,
            (chunk) => {
                if (chunk) {
                    aiMsg.content += chunk;
                    scrollToBottom();
                }
            },
            () => {
                console.log('流式传输完成');
                isGenerating.value = false;
                aiMsg.loading = false;
                abortController = null;
            },
            (err) => {
                console.error('流式传输错误:', err);
                isGenerating.value = false;
                aiMsg.loading = false;

                // 1. 判断是否是鉴权错误
                if (err.type === 'auth_error') {
                    // 显示后端返回的具体错误信息 (如"登录过期")
                    ElMessage.error(err.message || '登录已过期，请重新登录');

                    // 移除最后一条 AI 的空消息或错误消息，避免界面难看(可选)
                    if (!aiMsg.content) {
                        messageList.value.pop();
                    }

                    // 2. 跳转到登录页
                    router.push({ name: 'Login' });
                } else {
                    // 普通网络错误
                    aiMsg.content += '\n\n[网络请求错误或连接中断]';
                    ElMessage.error('请求发生错误');
                }
            }
        );
    } catch (e) {
        console.error('调用接口失败:', e);
        isGenerating.value = false;
        aiMsg.loading = false;
    }
};

// 停止生成
const handleStop = () => {
    if (abortController) {
        abortController();
        abortController = null;
    }
    isGenerating.value = false;
    // 找到最后一条消息停止 loading
    if (messageList.value.length > 0) {
        messageList.value[messageList.value.length - 1].loading = false;
    }
};

// 滚动到底部
const scrollToBottom = async () => {
    await nextTick();
    if (scrollbarRef.value && innerRef.value) {
        // 增加一点偏移量确保看到最新内容
        const height = innerRef.value.clientHeight;
        scrollbarRef.value.setScrollTop(height + 50);
    }
};

// 渲染 Markdown
const renderMarkdown = (text) => {
    if (!text) return '';
    return md.render(text);
};
</script>

<style scoped>
/* --- 布局框架 --- */
.main-layout {
    display: flex;
    flex-direction: column;
    height: 100%;
    background: #f5f7fa;
    font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
    color: #333;
    box-sizing: border-box;
}

.chat-content {
    background: #ffffff;
    border-radius: 12px;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
    height: 100%;
    display: flex;
    flex-direction: column;
    overflow: hidden;
}

/* 1. 顶部 Header */
.chat-header {
    height: 64px;
    flex-shrink: 0;
    background: #ffffff;
    border-bottom: 1px solid #eef0f5;
    display: flex;
    justify-content: center;
    align-items: center;
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.02);
    z-index: 10;
    border-top-left-radius: 12px;
    border-top-right-radius: 12px;
}

.header-inner {
    display: flex;
    align-items: center;
    gap: 15px;
}

.logo-box {
    width: 32px;
    height: 32px;
    background: linear-gradient(135deg, #409eff 0%, #3a8ee6 100%);
    color: #fff;
    border-radius: 8px;
    display: flex;
    align-items: center;
    justify-content: center;
    box-shadow: 0 4px 10px rgba(64, 158, 255, 0.3);
}

.title-box h2 {
    font-size: 16px;
    margin: 0;
    font-weight: 600;
    color: #303133;
}



/* 2. 中间滚动区 */
.chat-viewport {
    flex: 1;
    overflow: hidden;
    position: relative;
    padding: 0 10px;
}

.scroll-area {
    height: 100%;
}

.message-container {
    max-width: 900px;
    margin: 0 auto;
    padding: 20px 15px 40px 15px;
}

/* 空状态 */
.empty-state {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding-top: 5vh;
    /* 减少顶部间距 */
    color: #606266;
    text-align: center;
}

.empty-icon {
    margin-bottom: 15px;
    color: #a0cfff;
}

.empty-state h3 {
    font-size: 20px;
    margin: 0 0 8px 0;
    color: #303133;
}

.empty-state p {
    font-size: 14px;
    color: #909399;
    margin: 0 0 20px 0;
}



/* 消息行 */
.message-list {
    display: flex;
    flex-direction: column;
    gap: 18px;
}

.message-row {
    display: flex;
    gap: 12px;
    align-items: flex-start;
}

.message-row.user {
    flex-direction: row-reverse;
}

/* 头像 */
.avatar-col {
    flex-shrink: 0;
    margin-top: 2px;
}

.avatar {
    background: #fff;
    border: 1px solid #ebeef5;
    box-shadow: 0 2px 5px rgba(0, 0, 0, 0.05);
}

.avatar.ai {
    color: #409eff;
    background: #ecf5ff;
}

.avatar.user {
    color: #67c23a;
    background: #f0f9eb;
}

/* 内容气泡 */
.content-col {
    max-width: 75%;
    display: flex;
    flex-direction: column;
}

.message-row.user .content-col {
    align-items: flex-end;
}

.sender-name {
    font-size: 12px;
    color: #909399;
    margin-bottom: 4px;
    font-weight: 500;
}

.bubble {
    padding: 12px 16px;
    border-radius: 16px;
    font-size: 14px;
    line-height: 1.6;
    position: relative;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
    word-wrap: break-word;
    max-width: 100%;
}


/* 用户气泡样式 */
.message-row.user .bubble {
    background: linear-gradient(135deg, #409eff 0%, #3a8ee6 100%);
    color: #fff;
    border-top-right-radius: 6px;
}

/* AI 气泡样式 */
.message-row.assistant .bubble {
    background-color: #ffffff;
    color: #333;
    border-top-left-radius: 6px;
    border: 1px solid #f0f2f5;
}

/* 3. 底部 Footer */
.chat-footer {
    flex-shrink: 0;
    background: #ffffff;
    border-top: 1px solid #eef0f5;
    padding: 15px 20px 20px 20px;
    z-index: 20;
    border-bottom-left-radius: 12px;
    border-bottom-right-radius: 12px;
}

.input-wrapper {
    max-width: 900px;
    margin: 0 auto;
    position: relative;
    display: flex;
    align-items: flex-end;
    background: #f8f9fb;
    border-radius: 12px;
    border: 1px solid #ebeef5;
    transition: all 0.3s;
}

.input-wrapper:focus-within {
    border-color: #409eff;
    box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.1);
}

/* 覆盖 el-input 样式 */
:deep(.custom-input .el-textarea__inner) {
    background: transparent !important;
    box-shadow: none !important;
    border: none !important;
    padding: 10px 50px 10px 16px;
    font-size: 14px;
    color: #333;
    resize: none;
    min-height: 20px !important;
    max-height: 140px !important;
}

.btn-box {
    position: absolute;
    right: 6px;
    bottom: 6px;
}

.action-btn {
    width: 32px;
    height: 32px;
    display: flex;
    align-items: center;
    justify-content: center;
}

.footer-note {
    text-align: center;
    font-size: 12px;
    color: #c0c4cc;
    margin-top: 8px;
}

/* 动画效果 */
.loading-dots span {
    display: inline-block;
    width: 6px;
    height: 6px;
    background: #909399;
    border-radius: 50%;
    margin: 0 2px;
    animation: typing 1.4s infinite ease-in-out both;
}

.loading-dots span:nth-child(1) {
    animation-delay: -0.32s;
}

.loading-dots span:nth-child(2) {
    animation-delay: -0.16s;
}

@keyframes typing {

    0%,
    80%,
    100% {
        transform: scale(0);
    }

    40% {
        transform: scale(1);
    }
}

.cursor-blink {
    display: inline-block;
    margin-left: 2px;
    animation: blink 1s step-end infinite;
    color: #409eff;
    font-weight: bold;
}

@keyframes blink {
    50% {
        opacity: 0;
    }
}

/* Markdown 样式覆盖 */
:deep(.markdown-body) {
    font-family: inherit;
}

:deep(.markdown-body p) {
    margin: 0;
    line-height: 1.6;
}

:deep(.markdown-body p:last-child) {
    margin-bottom: 0;
}

:deep(.markdown-body pre) {
    background: #282c34;
    color: #abb2bf;
    padding: 10px;
    border-radius: 4px;
    overflow-x: auto;
    margin: 10px 0;
}

:deep(.markdown-body code) {
    font-family: Consolas, Monaco, monospace;
    background: #f8f9fa;
    padding: 2px 6px;
    border-radius: 4px;
    color: #e96900;
}

:deep(.markdown-body pre code) {
    background: none;
    padding: 0;
    color: inherit;
}

:deep(.markdown-body blockquote) {
    border-left: 4px solid #409eff;
    padding-left: 16px;
    margin: 10px 0;
    color: #606266;
}

:deep(.markdown-body ul),
:deep(.markdown-body ol) {
    padding-left: 20px;
    margin: 10px 0;
}

:deep(.markdown-body li) {
    margin: 5px 0;
}

:deep(.markdown-body h1),
:deep(.markdown-body h2),
:deep(.markdown-body h3),
:deep(.markdown-body h4),
:deep(.markdown-body h5),
:deep(.markdown-body h6) {
    margin: 16px 0 10px 0;
    color: #303133;
}

/* 用户气泡内的 Markdown 颜色强制改为白色 */
.message-row.user :deep(.markdown-body) {
    color: #fff;
}

.message-row.user :deep(.markdown-body blockquote) {
    border-left: 4px solid rgba(255, 255, 255, 0.5);
    color: rgba(255, 255, 255, 0.9);
}

.message-row.user :deep(.markdown-body code) {
    background: rgba(255, 255, 255, 0.2);
    color: #fff;
}
</style>