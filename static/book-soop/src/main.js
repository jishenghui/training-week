import './assets/main.css'

import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import message from './utils/message.js'

// 创建 Vue 应用实例
const app = createApp(App)

// 注册路由
app.use(router)

// 挂载全局消息提示对象
app.config.globalProperties.$message = message

// 挂载应用
app.mount('#app')
