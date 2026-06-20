import { defineStore } from 'pinia'

export const useThemeStore = defineStore('theme', {
  state: () => ({
    theme: localStorage.getItem('theme') || 'light',
    themeColor: localStorage.getItem('theme-color') || '#0288D1'
  }),
  
  getters: {
    isDarkTheme: (state) => state.theme === 'night',
    currentTheme: (state) => state.theme,
    currentThemeColor: (state) => state.themeColor
  },
  
  actions: {
    // 切换主题
    toggleTheme() {
      this.theme = this.theme === 'light' ? 'night' : 'light'
      localStorage.setItem('theme', this.theme)
      this.applyTheme()
    },
    
    // 设置主题
    setTheme(theme) {
      this.theme = theme
      localStorage.setItem('theme', theme)
      this.applyTheme()
    },
    
    // 设置主题颜色
    setThemeColor(color) {
      this.themeColor = color
      localStorage.setItem('theme-color', color)
      this.applyThemeColor()
    },
    
    // 应用主题
    applyTheme() {
      document.documentElement.setAttribute('data-theme', this.theme)
    },
    
    // 应用主题颜色
    applyThemeColor() {
      // 计算主题颜色的变体
      const lightColor = `${this.themeColor}20`
      const darkColor = this.themeColor.replace('#', '#').replace(/^#/, '#').replace(/^#(\w{2})(\w{2})(\w{2})$/, (_, r, g, b) => {
        r = parseInt(r, 16) - 48
        g = parseInt(g, 16) - 48
        b = parseInt(b, 16) - 48
        r = Math.max(0, r)
        g = Math.max(0, g)
        b = Math.max(0, b)
        return `#${r.toString(16).padStart(2, '0')}${g.toString(16).padStart(2, '0')}${b.toString(16).padStart(2, '0')}`
      })
      
      // 设置 CSS 变量
      document.documentElement.style.setProperty('--theme-color', this.themeColor)
      document.documentElement.style.setProperty('--theme-light', lightColor)
      document.documentElement.style.setProperty('--theme-dark', darkColor)
      document.documentElement.style.setProperty('--theme-color-rgb', this.themeColor.replace('#', '').match(/.{2}/g).map(hex => parseInt(hex, 16)).join(','))
      document.documentElement.style.setProperty('--theme-text-color', '#ffffff')
    },
    
    // 初始化主题
    initTheme() {
      this.applyTheme()
      this.applyThemeColor()
    }
  }
})