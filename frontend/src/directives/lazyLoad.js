// 图片懒加载指令
// 使用 Intersection Observer API 实现

// 存储 Intersection Observer 实例
const observers = new Map()

// 创建 Intersection Observer
const createObserver = (container) => {
  if (observers.has(container)) return observers.get(container)

  const observer = new IntersectionObserver((entries) => {
    entries.forEach(entry => {
      if (entry.isIntersecting) {
        const img = entry.target
        loadImage(img)
        observer.unobserve(img)
      }
    })
  }, {
    root: null,
    rootMargin: '100px 0px', // 提前 100px 开始加载
    threshold: 0
  })

  observers.set(container, observer)
  return observer
}

// 加载图片
const loadImage = (img) => {
  const src = img.dataset.src
  if (!src) return

  // 如果已经加载过，不再重复加载
  if (img.classList.contains('lazy-loaded')) return

  // 创建临时图片对象预加载
  const tempImg = new Image()

  tempImg.onload = () => {
    img.src = src
    img.classList.add('lazy-loaded')
    img.classList.remove('lazy-loading')
    img.removeAttribute('data-src')
  }

  tempImg.onerror = () => {
    img.classList.add('lazy-error')
    img.classList.remove('lazy-loading')
    console.error('图片加载失败:', src)
  }

  img.classList.add('lazy-loading')
  tempImg.src = src
}

// 默认占位图
const DEFAULT_PLACEHOLDER = 'data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 80 80"%3E%3Crect width="80" height="80" fill="%23f0f0f0"/%3E%3Ctext x="50%25" y="50%25" font-size="12" fill="%23999" text-anchor="middle" dy=".3em"%3E加载中...%3C/text%3E%3C/svg%3E'

// 懒加载指令
const lazyLoad = {
  mounted(el, binding) {
    // 获取绑定的图片地址
    const src = binding.value
    if (!src || typeof src !== 'string') {
      console.warn('v-lazy 指令需要传入有效的图片地址')
      return
    }

    // 设置 data-src 和占位图
    el.dataset.src = src
    el.src = DEFAULT_PLACEHOLDER
    el.classList.add('lazy-image')

    // 创建 observer 并开始观察
    const observer = createObserver(null)
    observer.observe(el)
  },

  updated(el, binding) {
    const newSrc = binding.value
    const oldSrc = el.dataset.src

    // 如果 src 发生变化，重新设置懒加载
    if (newSrc && newSrc !== oldSrc) {
      el.dataset.src = newSrc
      el.src = DEFAULT_PLACEHOLDER
      el.classList.remove('lazy-loaded', 'lazy-error', 'lazy-loading')
      el.classList.add('lazy-image')

      const observer = createObserver(null)
      observer.observe(el)
    }
  },

  unmounted(el) {
    // 清理所有 observer
    observers.forEach(observer => {
      observer.unobserve(el)
    })
  }
}

export default lazyLoad
