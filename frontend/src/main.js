/**
 * 前端应用入口文件
 * 负责创建和配置 Vue 应用实例
 */
import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import router from './router'
import './styles/main.css'
import { useThemeStore } from './stores/themeStore'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import 'element-plus/theme-chalk/dark/css-vars.css'
import lazyLoad from './directives/lazyLoad'

// 创建 Pinia 实例
const pinia = createPinia()

// 创建应用实例
const app = createApp(App)

// 使用插件
app.use(pinia)
app.use(router)
app.use(ElementPlus)

// 注册全局指令
app.directive('lazy', lazyLoad)

// 初始化主题
const themeStore = useThemeStore()
themeStore.initTheme()

// 挂载应用
app.mount('#app')