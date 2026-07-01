import { createRouter, createWebHistory } from 'vue-router'
// 不要在router里直接import axios！改成全局调用$axios
import Chat from '../views/Chat.vue'
import History from '../views/History.vue'
import Login from '../views/Login.vue'
import Register from '../views/Register.vue'

const routes = [
    {path:'/',redirect:'/login'},
    {path:'/login',component:Login},
    {path:'/register',component:Register},
    {path:'/chat',component:Chat},
    {path:'/history',component:History}
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

// 改造守卫：使用全局axios，延后执行
router.beforeEach((to, from, next) => {
    if (to.path === '/login' || to.path === '/register') {
        next()
        return
    }
    // 改用window.$axios，等待app挂载完成
    window.$axios.post('/api/user/checkLogin').then(res => {
        if (res.data === 'yes') next()
        else next('/login')
    })
})

export default router