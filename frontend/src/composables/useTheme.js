import { useThemeStore } from '../stores/themeStore'
import { computed } from 'vue'

export function useTheme() {
  const themeStore = useThemeStore()

  // 切换主题
  const toggleTheme = () => {
    themeStore.toggleTheme()
  }

  // 设置主题
  const setTheme = (theme) => {
    themeStore.setTheme(theme)
  }

  // 设置主题颜色
  const setThemeColor = (color) => {
    themeStore.setThemeColor(color)
  }

  // 初始化主题
  const initTheme = () => {
    themeStore.initTheme()
  }

  // 响应式计算属性
  const isDarkTheme = computed(() => themeStore.isDarkTheme)
  const currentTheme = computed(() => themeStore.currentTheme)
  const currentThemeColor = computed(() => themeStore.currentThemeColor)

  return {
    toggleTheme,
    setTheme,
    setThemeColor,
    initTheme,
    isDarkTheme,
    currentTheme,
    currentThemeColor
  }
}