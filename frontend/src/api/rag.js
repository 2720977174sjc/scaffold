import request from '@/api/request.js'
/**
 * 知识库对话接口 (适配 SSE 格式)
 * @param {string} question - 用户的问题
 * @param {function} onMessage - 接收流式消息的回调函数
 * @param {function} onComplete - 完成回调函数
 * @param {function} onError - 错误回调函数
 * @returns {function} - 取消请求的函数
 */
export function chatStream(question, onMessage, onComplete, onError) {
    const loginInfo = JSON.parse(localStorage.getItem('loginInfo'));
    const token = loginInfo?.token || '';
    const baseURL = import.meta.env.VITE_API_URL || '';
    const url = `${baseURL}/rag/chat?question=${encodeURIComponent(question)}`;

    const controller = new AbortController();
    const signal = controller.signal;

    fetch(url, {
        method: 'GET',
        headers: {
            'Accept': 'text/event-stream',
            'X-Requested-With': 'XMLHttpRequest',
            'X-Client-Type': 'web',
            'X-Timestamp': Date.now().toString(),
            'satoken': token
        },
        signal
    })
        .then(async response => {
            if (!response.ok) {
                // 处理 HTTP 层面错误 (如 404, 500)
                const errorText = await response.text();
                throw new Error(`HTTP error! status: ${response.status}, message: ${errorText}`);
            }

            const reader = response.body.getReader();
            const decoder = new TextDecoder();

            let buffer = '';
            let currentEventData = ''; // 暂存当前事件的数据
            let currentEventName = ''; // 【新增】暂存当前事件名称

            while (true) {
                const { done, value } = await reader.read();
                if (done) {
                    if (currentEventData) {
                        onMessage && onMessage(currentEventData);
                    }
                    onComplete && onComplete();
                    break;
                }

                const chunk = decoder.decode(value, { stream: true });
                buffer += chunk;

                const lines = buffer.split('\n');
                buffer = lines.pop();

                for (const line of lines) {
                    // 1. 如果是空行，说明一个 SSE 事件结束了
                    if (line.trim() === '') {
                        if (currentEventData) {
                            // 【新增】逻辑判断：是普通消息还是鉴权错误？
                            if (currentEventName === 'auth_error') {
                                try {
                                    const res = JSON.parse(currentEventData);
                                    // 调用 onError，传递带有特殊 type 的对象
                                    onError && onError({
                                        type: 'auth_error',
                                        code: res.code,
                                        message: res.message
                                    });
                                } catch (e) {
                                    onError && onError(new Error("鉴权数据解析失败"));
                                }
                                // 遇到鉴权错误，直接终止流
                                controller.abort();
                                return;
                            } else {
                                // 正常消息，回调给界面
                                onMessage && onMessage(currentEventData);
                            }

                            // 重置
                            currentEventData = '';
                            currentEventName = '';
                        }
                        continue;
                    }

                    // 2. 【新增】处理 event: 行
                    if (line.startsWith('event:')) {
                        currentEventName = line.replace(/^event:\s?/, '').trim();
                    }

                    // 3. 处理 data: 行
                    else if (line.startsWith('data:')) {
                        const content = line.replace(/^data:\s?/, '');
                        if (currentEventData) {
                            currentEventData += '\n';
                        }
                        currentEventData += content;
                    }
                }
            }
        })
        .catch(error => {
            if (error.name === 'AbortError') {
                console.log('用户取消了请求');
            } else {
                console.error('Stream Error:', error);
                onError && onError(error);
            }
        });

    return () => controller.abort();
}


/**
 * 上传文件到知识库
 * @param {Array} fileList - Element Plus 的文件列表 或 原生 File 数组
 * @returns {Promise}
 */
export function uploadKnowledgeFiles(fileList) {
    const formData = new FormData();

    // 遍历文件数组，将每个文件 append 到 'files' 字段
    fileList.forEach(file => {
        formData.append('files', file.raw || file);
    });

    return request({
        url: '/rag/upload', // 假设你的 Controller 路径前缀是 /rag
        method: 'post',
        data: formData,
        showSuccessMessage: true, // 让 request.js 处理成功提示
        headers: {
            'Content-Type': 'multipart/form-data'
        },
        timeout: 60000 // 上传和解析通常比较慢，建议延长超时时间
    })
}



/**
 * 查询知识库文件
 * @returns {Promise} - 知识库文件列表
 */
export function queryKnowledgeFiles() {
    return request({
        url: '/rag/get',
        method: 'get',
        showSuccessMessage: false
    })
}

/**
 * 删除知识库文件
 * @param {string} fileId - 知识库文件ID
 * @returns {Promise} - 删除结果
 */
export function deleteKnowledgeFile(fileId) {
    return request({
        url: '/rag/delete',
        method: 'post',
        params: { fileId },
        showSuccessMessage: true
    })
}
