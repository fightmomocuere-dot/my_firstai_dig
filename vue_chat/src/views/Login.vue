<template>
  <div class="login-box card">
    <h2>用户登录</h2>
    <div class="form-item">
      <label>账号</label>
      <input class="input" v-model="username" placeholder="请输入账号">
    </div>
    <div class="form-item">
      <label>密码</label>
      <input class="input" v-model="password" type="password" placeholder="请输入密码">
    </div>
    <button class="btn btn-primary submit-btn" @click="doLogin">登录</button>
    <div class="tip">没有账号？<router-link to="/register">前往注册</router-link></div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
const router = useRouter()
const username = ref('')
const password = ref('')

const doLogin = async () => {
  if (!username.value || !password.value) {
    alert('账号密码不能为空')
    return
  }
  try {
    const res = await axios.post(
        '/api/user/login',
        {
          username: username.value,
          password: password.value
        },
        { withCredentials: true }
    )
    if (res.data === 'ok') {
      alert('登录成功')
      await router.push('/chat')
    } else {
      alert('账号或密码错误')
    }
  } catch (error) {
    console.error('登录请求失败:', error)
    alert('请求失败，请查看控制台错误')
  }
}
</script>

<style scoped>
.login-box {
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