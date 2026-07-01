<template>
  <div class="reg-box card">
    <h2>账号注册</h2>
    <div class="form-item">
      <label>账号</label>
      <input class="input" v-model="username" placeholder="输入账号" />
    </div>
    <div class="form-item">
      <label>密码</label>
      <input class="input" v-model="password" type="password" placeholder="输入密码" />
    </div>
    <button class="btn btn-primary submit-btn" @click="doReg" :disabled="loading">
      {{ loading ? '注册中...' : '完成注册' }}
    </button>
    <div class="tip">已有账号？<router-link to="/login">去登录</router-link></div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
const router = useRouter()
const username = ref('')
const password = ref('')
const loading = ref(false)

const doReg = async () => {
  if (!username.value || !password.value) {
    alert('账号密码不能为空')
    return
  }
  loading.value = true
  try {
    const res = await axios.post('/api/user/register', {
      username: username.value,
      password: password.value
    })
    if (res.data === 'ok') {
      alert('注册成功，请登录')
      await router.push('/login')
    } else if (res.data === 'exist') {
      alert('账号已存在，换一个')
    } else {
      alert('注册失败：' + (res.data?.message || '未知错误'))
    }
  } catch (error) {
    console.error('注册请求失败：', error)
    if (error.response) {
      alert(`请求失败（${error.response.status}）：${error.response.data?.message || error.response.statusText}`)
    } else if (error.request) {
      alert('网络请求超时，请检查后端服务是否启动，或代理配置是否正确')
    } else {
      alert('请求配置错误：' + error.message)
    }
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.reg-box {
  width: 420px;
  margin: 60px auto;
}
.form-item {
  margin-bottom: 22px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.form-item label {
  font-size: 14px;
  color: var(--text-sub);
}
.submit-btn {
  width: 100%;
  margin-top: 8px;
}
.tip {
  text-align: center;
  margin-top: 20px;
}
.tip a {
  color: var(--primary);
  text-decoration: none;
}
</style>