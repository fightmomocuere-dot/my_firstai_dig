import { createApp } from 'vue'
import App from './App.vue'
import axios from 'axios'
import router from './router'
const app = createApp(App)
axios.defaults.baseURL = 'http://localhost:8080'
axios.defaults.withCredentials = true
window.$axios = axios
app.config.globalProperties.$axios = axios
app.use(router)

// 初始化CSS变量用于背景
document.documentElement.style.setProperty('--bg-image', '')

app.mount('#app')