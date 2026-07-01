<template>
  <div class="app-wrapper">
    <!-- 背景 Canvas（粒子层） -->
    <canvas ref="canvasRef" class="bg-canvas"></canvas>

    <!-- 原有内容 -->
    <div class="container">
      <nav class="nav-bar card">
        <div class="nav-left">
          <router-link class="router-link" to="/chat">聊天页面</router-link>
          <router-link class="router-link" to="/history">历史记录</router-link>
        </div>
        <div class="nav-right">
          <button class="btn btn-outline" @click="showBgPanel = !showBgPanel">更换背景</button>
          <button class="btn btn-danger" @click="logout">退出登录</button>
        </div>
      </nav>

      <!-- 背景设置弹窗 -->
      <div v-if="showBgPanel" class="bg-set-panel card">
        <h3>自定义页面背景</h3>
        <div class="bg-item">
          <label>输入图片链接：</label>
          <input class="input" v-model="bgUrl" placeholder="粘贴网络图片地址" />
          <button class="btn btn-primary" @click="setBgUrl">使用链接</button>
        </div>
        <div class="bg-item">
          <label>上传本地图片：</label>
          <input type="file" accept="image/*" @change="uploadLocalImg" />
        </div>
        <div class="bg-item">
          <button class="btn btn-outline" @click="resetBg">恢复默认背景</button>
        </div>
        <button class="close-btn" @click="showBgPanel = false">✕</button>
      </div>

      <router-view />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'

const router = useRouter()
const showBgPanel = ref(false)
const bgUrl = ref('')
const canvasRef = ref(null)

// --- 默认背景图 ---
const DEFAULT_BG = 'https://img.picui.cn/free/2024/07/01/66825c9b1f8e2.jpg'

// --- 背景图设置（原有） ---
const setAppBg = (url) => {
  const app = document.getElementById('app')
  if (app) {
    app.style.backgroundImage = `url(${url})`
    app.style.backgroundSize = 'cover'
    app.style.backgroundAttachment = 'fixed'
    app.style.backgroundPosition = 'center'
  }
  localStorage.setItem('appBg', url)
}

const loadBg = () => {
  const saved = localStorage.getItem('appBg')
  if (saved) setAppBg(saved)
  else setAppBg(DEFAULT_BG)
}

const setBgUrl = () => {
  if (!bgUrl.value.trim()) return alert('请输入图片地址')
  setAppBg(bgUrl.value.trim())
  showBgPanel.value = false
  bgUrl.value = ''
}

const uploadLocalImg = (e) => {
  const file = e.target.files[0]
  if (!file) return
  const reader = new FileReader()
  reader.onload = (ev) => {
    setAppBg(ev.target.result)
    showBgPanel.value = false
  }
  reader.readAsDataURL(file)
  e.target.value = ''
}

const resetBg = () => {
  localStorage.removeItem('appBg')
  setAppBg(DEFAULT_BG)
  showBgPanel.value = false
}

// --- 退出登录 ---
const logout = async () => {
  try {
    await axios.post('/api/user/logout', {}, { withCredentials: true })
    alert('已退出登录')
    router.push('/login')
  } catch (err) {
    console.error(err)
    alert('退出失败')
  }
}

// ============================================================
// 🌟 流星粒子效果（Canvas）
// ============================================================
let animationId = null
let mouseX = -1000
let mouseY = -1000
let particles = []
const PARTICLE_COUNT = 150

class Particle {
  constructor(canvasWidth, canvasHeight) {
    this.x = Math.random() * canvasWidth
    this.y = Math.random() * canvasHeight
    this.size = Math.random() * 3 + 1
    this.speedX = (Math.random() - 0.5) * 0.8
    this.speedY = (Math.random() - 0.5) * 0.8
    this.color = `hsl(${Math.random() * 60 + 200}, 80%, 60%)` // 蓝色调
    this.life = 0.8 + Math.random() * 0.2
    this.decay = 0.002 + Math.random() * 0.005
  }

  update(canvasWidth, canvasHeight) {
    // 向鼠标方向移动（形成吸引效果）
    const dx = mouseX - this.x
    const dy = mouseY - this.y
    const dist = Math.sqrt(dx * dx + dy * dy)
    if (dist < 200) {
      const force = 0.02
      this.speedX += (dx / dist) * force
      this.speedY += (dy / dist) * force
    }
    // 限制最大速度
    const maxSpeed = 2
    const spd = Math.sqrt(this.speedX * this.speedX + this.speedY * this.speedY)
    if (spd > maxSpeed) {
      this.speedX = (this.speedX / spd) * maxSpeed
      this.speedY = (this.speedY / spd) * maxSpeed
    }
    // 更新位置
    this.x += this.speedX
    this.y += this.speedY
    // 边界重置
    if (this.x < 0 || this.x > canvasWidth || this.y < 0 || this.y > canvasHeight) {
      this.reset(canvasWidth, canvasHeight)
    }
    // 生命衰减
    this.life -= this.decay
    if (this.life < 0.2) {
      this.reset(canvasWidth, canvasHeight)
    }
  }

  reset(canvasWidth, canvasHeight) {
    this.x = Math.random() * canvasWidth
    this.y = Math.random() * canvasHeight
    this.size = Math.random() * 3 + 1
    this.speedX = (Math.random() - 0.5) * 0.8
    this.speedY = (Math.random() - 0.5) * 0.8
    this.life = 0.8 + Math.random() * 0.2
    this.decay = 0.002 + Math.random() * 0.005
    this.color = `hsl(${Math.random() * 60 + 200}, 80%, 60%)`
  }

  draw(ctx) {
    ctx.save()
    ctx.globalAlpha = this.life
    ctx.shadowBlur = 8
    ctx.shadowColor = this.color
    ctx.beginPath()
    ctx.arc(this.x, this.y, this.size, 0, Math.PI * 2)
    ctx.fillStyle = this.color
    ctx.fill()
    ctx.restore()
  }
}

const initParticles = (canvasWidth, canvasHeight) => {
  particles = []
  for (let i = 0; i < PARTICLE_COUNT; i++) {
    particles.push(new Particle(canvasWidth, canvasHeight))
  }
}

const animate = (canvas, ctx, width, height) => {
  // 清空画布（透明，透出背景）
  ctx.clearRect(0, 0, width, height)
  // 更新并绘制所有粒子
  particles.forEach(p => {
    p.update(width, height)
    p.draw(ctx)
  })
  animationId = requestAnimationFrame(() => animate(canvas, ctx, width, height))
}

const startParticles = () => {
  const canvas = canvasRef.value
  if (!canvas) return
  const ctx = canvas.getContext('2d')
  const resize = () => {
    canvas.width = window.innerWidth
    canvas.height = window.innerHeight
    // 粒子数量不变，但重设尺寸时重置粒子位置（可选）
    // 如果粒子数量少，可以重新初始化
    // 为了平滑，我们重新初始化所有粒子
    initParticles(canvas.width, canvas.height)
  }
  window.addEventListener('resize', resize)
  resize() // 初始设置

  // 鼠标追踪
  const onMouseMove = (e) => {
    mouseX = e.clientX
    mouseY = e.clientY
  }
  window.addEventListener('mousemove', onMouseMove)

  // 启动动画
  animate(canvas, ctx, canvas.width, canvas.height)

  // 清理函数存储
  const cleanup = () => {
    window.removeEventListener('resize', resize)
    window.removeEventListener('mousemove', onMouseMove)
    if (animationId) cancelAnimationFrame(animationId)
  }
  // 暴露清理给 onBeforeUnmount
  window.__particleCleanup = cleanup
}

// 生命周期
onMounted(() => {
  loadBg()
  // 等待 DOM 渲染完成，再启动粒子
  setTimeout(() => {
    startParticles()
  }, 100)
})

onBeforeUnmount(() => {
  if (window.__particleCleanup) {
    window.__particleCleanup()
    delete window.__particleCleanup
  }
})
</script>

<style>
/* ===== 全局背景（叠加在 #app 上） ===== */
#app {
  min-height: 100vh;
  background-size: cover;
  background-attachment: fixed;
  background-position: center;
  transition: background-image 0.3s ease;
}

/* 默认背景后备 */
#app:not([style*="background-image"]) {
  background-image: url('https://img.picui.cn/free/2024/07/01/66825c9b1f8e2.jpg');
}

/* ===== 应用容器（相对定位，让 Canvas 绝对定位） ===== */
.app-wrapper {
  position: relative;
  min-height: 100vh;
  width: 100%;
}

/* ===== Canvas 粒子层 ===== */
.bg-canvas {
  position: fixed;
  top: 0;
  left: 0;
  width: 100vw;
  height: 100vh;
  z-index: 1;
  pointer-events: none; /* 鼠标事件穿透，不影响操作 */
}

/* ===== 内容层（在 Canvas 之上） ===== */
.container {
  position: relative;
  z-index: 2;
  width: 720px;
  margin: 0 auto;
  padding: 40px 0;
  min-height: 100vh;
  box-sizing: border-box;
}

/* ===== 导航栏 ===== */
.nav-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  padding: 18px 24px;
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(6px);
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.06);
}

/* ===== 背景设置弹窗 ===== */
.bg-set-panel {
  position: fixed;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 460px;
  z-index: 999;
  padding: 30px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-radius: 16px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.15);
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* ===== 其他样式 ===== */
.bg-item {
  display: flex;
  flex-direction: column;
  gap: 10px;
}
.bg-item label {
  font-weight: 500;
}
.bg-item .input {
  padding: 10px 12px;
  border: 1px solid #ddd;
  border-radius: 8px;
}
.bg-item .btn {
  align-self: flex-start;
}
.close-btn {
  position: absolute;
  top: 16px;
  right: 16px;
  border: none;
  background: transparent;
  font-size: 24px;
  cursor: pointer;
  color: #999;
  transition: 0.2s;
}
.close-btn:hover {
  color: #333;
}

/* ===== 通用按钮 ===== */
.btn {
  padding: 8px 20px;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-size: 14px;
  transition: 0.2s;
}
.btn-primary {
  background: #409EFF;
  color: #fff;
}
.btn-primary:hover {
  background: #66b1ff;
}
.btn-outline {
  background: transparent;
  border: 1px solid #409EFF;
  color: #409EFF;
}
.btn-outline:hover {
  background: #409EFF;
  color: #fff;
}
.btn-danger {
  background: #f56c6c;
  color: #fff;
}
.btn-danger:hover {
  background: #f78989;
}
.router-link {
  text-decoration: none;
  color: #409EFF;
  font-weight: 500;
}
.router-link:hover {
  text-decoration: underline;
}
</style>