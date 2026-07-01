<template>
  <div class="chat-box card" :style="bgStyle">
    <!-- 标题栏 + 换背景按钮 -->
    <div class="header">
      <h2>AI对话助手</h2>
      <button class="btn-bg" @click="showBgPanel = !showBgPanel">🖼️ 换背景</button>
    </div>

    <!-- 背景选择面板 -->
    <div v-if="showBgPanel" class="bg-panel">
      <div class="bg-options">
        <div
            v-for="(bg, index) in bgList"
            :key="index"
            class="bg-option"
            :style="{ backgroundImage: `url(${bg})` }"
            @click="setBg(bg)"
        ></div>
        <label class="bg-option upload-label">
          <input type="file" accept="image/*" @change="uploadBg" />
          <span>➕</span>
        </label>
      </div>
      <button class="btn-reset" @click="resetBg">恢复默认</button>
    </div>

    <!-- 消息区域 -->
    <div class="message-area" ref="messageAreaRef">
      <div
          v-for="item in msgList"
          :key="item.id"
          :class="['msg-item', item.type]"
      >
        <!-- 注意：仍使用 v-html，但 formatText 已转义 HTML 实体 -->
        <div class="bubble" v-html="formatText(item.text)"></div>
      </div>
    </div>

    <!-- 输入区 -->
    <div class="input-row">
      <input
          class="input"
          v-model="inputText"
          placeholder="输入你的问题，回车发送"
          @keyup.enter="sendMsg"
      />
      <button class="btn btn-primary" @click="sendMsg">发送消息</button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import axios from 'axios'

// --- 核心逻辑 ---
const inputText = ref('')
const msgList = ref([])
const messageAreaRef = ref(null)
let id = 1

// ★ 改动点1：formatText 函数增加 HTML 实体转义
const formatText = (str) => {
  if (!str) return ''
  // 1. 转义 HTML 特殊字符，防止被浏览器解析
  const escaped = str
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;')
      .replace(/'/g, '&#039;')
  // 2. 将换行符转为 <br>
  return escaped.replaceAll('\n', '<br>')
}

const sendMsg = async () => {
  const text = inputText.value.trim()
  if (!text) return
  msgList.value.push({ id: id++, type: 'user', text: text })
  inputText.value = ''
  scrollToBottom()
  try {
    const res = await axios.post(
        '/api/dialog/send',
        { question: text },
        { withCredentials: true }
    )
    msgList.value.push({ id: id++, type: 'ai', text: res.data })
  } catch (err) {
    console.error(err)
    msgList.value.push({ id: id++, type: 'ai', text: '❌ 请求失败，请稍后重试' })
  }
  scrollToBottom()
}

const scrollToBottom = () => {
  setTimeout(() => {
    if (messageAreaRef.value) {
      messageAreaRef.value.scrollTop = messageAreaRef.value.scrollHeight
    }
  }, 0)
}

// --- 背景切换功能（不变） ---
const defaultBg = 'https://img.picui.cn/free/2024/07/01/66825c9b1f8e2.jpg'
const bgList = [
  'https://img.picui.cn/free/2024/07/01/66825c9b1f8e2.jpg',
  'https://img.picui.cn/free/2024/07/01/66825ca1b1f8e3.jpg',
  'https://img.picui.cn/free/2024/07/01/66825caab1f8e4.jpg',
  'https://img.picui.cn/free/2024/07/01/66825cb4b1f8e5.jpg',
]
const currentBg = ref(localStorage.getItem('chatBg') || defaultBg)
const showBgPanel = ref(false)
const bgStyle = computed(() => ({
  backgroundImage: `url(${currentBg.value})`,
  backgroundSize: 'cover',
  backgroundPosition: 'center',
}))
const setBg = (url) => {
  currentBg.value = url
  localStorage.setItem('chatBg', url)
  showBgPanel.value = false
}
const uploadBg = (event) => {
  const file = event.target.files[0]
  if (!file) return
  const reader = new FileReader()
  reader.onload = (e) => {
    currentBg.value = e.target.result
    localStorage.setItem('chatBg', e.target.result)
    showBgPanel.value = false
  }
  reader.readAsDataURL(file)
  event.target.value = ''
}
const resetBg = () => {
  currentBg.value = defaultBg
  localStorage.setItem('chatBg', defaultBg)
  showBgPanel.value = false
}
onMounted(() => {
  const saved = localStorage.getItem('chatBg')
  if (saved) currentBg.value = saved
})
</script>

<style scoped>
/* ===== 整体容器 ===== */
.chat-box {
  width: 100%;
  max-width: 800px;
  margin: 0 auto;
  padding: 24px;
  border-radius: 16px;
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.12);
  position: relative;
}

/* 半透明遮罩 */
.chat-box::before {
  content: '';
  position: absolute;
  inset: 0;
  background: rgba(255, 255, 255, 0.7);
  backdrop-filter: blur(2px);
  border-radius: 16px;
  z-index: 0;
}
.chat-box > * {
  position: relative;
  z-index: 1;
}

/* ===== 标题栏 ===== */
.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}
.header h2 {
  margin: 0;
}
.btn-bg {
  padding: 6px 16px;
  background: rgba(64, 158, 255, 0.8);
  color: #fff;
  border: none;
  border-radius: 20px;
  cursor: pointer;
  font-size: 14px;
  transition: 0.2s;
}
.btn-bg:hover {
  background: #409EFF;
}

/* ===== 背景选择面板 ===== */
.bg-panel {
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(6px);
  padding: 16px;
  border-radius: 12px;
  margin-bottom: 16px;
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}
.bg-options {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  flex: 1;
}
.bg-option {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  background-size: cover;
  background-position: center;
  cursor: pointer;
  border: 2px solid transparent;
  transition: border-color 0.2s, transform 0.1s;
  flex-shrink: 0;
}
.bg-option:hover {
  border-color: #409EFF;
  transform: scale(1.05);
}
.upload-label {
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f0f0f0;
  font-size: 28px;
  color: #999;
  cursor: pointer;
  border: 2px dashed #ccc;
  position: relative;
  overflow: hidden;
}
.upload-label input {
  position: absolute;
  width: 100%;
  height: 100%;
  opacity: 0;
  cursor: pointer;
}
.upload-label:hover {
  border-color: #409EFF;
}
.btn-reset {
  padding: 6px 16px;
  background: #e0e0e0;
  border: none;
  border-radius: 20px;
  cursor: pointer;
  font-size: 13px;
}
.btn-reset:hover {
  background: #d0d0d0;
}

/* ===== 消息区域 ===== */
.message-area {
  height: 480px;
  overflow-y: auto;
  padding: 16px;
  margin-bottom: 24px;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.5);
  backdrop-filter: blur(4px);
  display: flex;
  flex-direction: column;
}
.msg-item {
  display: flex;
  margin-bottom: 12px;
  max-width: 80%;
  animation: fadeInUp 0.25s ease;
}
.msg-item.user {
  align-self: flex-end;
}
.msg-item.ai {
  align-self: flex-start;
}

/* ★ 改动点2：气泡样式增加 word-break: break-all; */
.bubble {
  padding: 12px 18px;
  border-radius: 18px;
  word-wrap: break-word;
  word-break: break-all;       /* 新增，防止长字符串溢出 */
  line-height: 1.6;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  font-size: 15px;
}
.msg-item.user .bubble {
  background: linear-gradient(135deg, #409EFF, #2d7fd3);
  color: #fff;
  border-bottom-right-radius: 4px;
}
.msg-item.ai .bubble {
  background: #ffffff;
  color: #333;
  border-bottom-left-radius: 4px;
  border: 1px solid #e8e8e8;
}

/* ===== 输入区 ===== */
.input-row {
  display: flex;
  gap: 14px;
  align-items: center;
  background: rgba(255, 255, 255, 0.7);
  backdrop-filter: blur(4px);
  padding: 10px 16px;
  border-radius: 40px;
  border: 1px solid #e0e0e0;
}
.input-row .input {
  flex: 1;
  border: none;
  background: transparent;
  padding: 10px 0;
  font-size: 15px;
  outline: none;
}
.input-row .input::placeholder {
  color: #999;
}
.input-row .btn {
  padding: 10px 28px;
  background: #409EFF;
  color: #fff;
  border: none;
  border-radius: 40px;
  font-size: 15px;
  cursor: pointer;
  transition: background 0.2s, transform 0.1s;
}
.input-row .btn:hover {
  background: #66b1ff;
}
.input-row .btn:active {
  transform: scale(0.96);
}

/* ===== 动画 ===== */
@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>