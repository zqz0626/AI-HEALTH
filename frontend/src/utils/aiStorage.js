// AI 助手 IndexedDB 存储工具（替代 localStorage，存储空间更大）

const DB_NAME = 'aiAssistantDB'
const DB_VERSION = 1
const STORE_NAME = 'aiData'

// 打开数据库
const openDB = () => {
  return new Promise((resolve, reject) => {
    const request = indexedDB.open(DB_NAME, DB_VERSION)

    request.onupgradeneeded = (event) => {
      const db = event.target.result
      if (!db.objectStoreNames.contains(STORE_NAME)) {
        db.createObjectStore(STORE_NAME)
      }
    }

    request.onsuccess = (event) => {
      resolve(event.target.result)
    }

    request.onerror = (event) => {
      reject(event.target.error)
    }
  })
}

// 存储数据
export const aiStorageSet = async (key, value) => {
  try {
    // 将 Vue 响应式对象转换为普通对象，避免 IndexedDB 克隆失败
    const clonedValue = typeof value === 'string' ? value : JSON.parse(JSON.stringify(value))
    
    const db = await openDB()
    return new Promise((resolve, reject) => {
      const transaction = db.transaction(STORE_NAME, 'readwrite')
      const store = transaction.objectStore(STORE_NAME)
      const request = store.put(clonedValue, key)

      request.onsuccess = () => {
        db.close()
        resolve()
      }
      request.onerror = () => {
        db.close()
        reject(request.error)
      }
    })
  } catch (e) {
    console.warn('IndexedDB 存储失败，回退到 localStorage:', e)
    // 回退到 localStorage
    try {
      localStorage.setItem(key, typeof value === 'string' ? value : JSON.stringify(value))
    } catch (e2) {
      console.warn('localStorage 也存储失败:', e2)
    }
  }
}

// 读取数据
export const aiStorageGet = async (key) => {
  try {
    const db = await openDB()
    return new Promise((resolve, reject) => {
      const transaction = db.transaction(STORE_NAME, 'readonly')
      const store = transaction.objectStore(STORE_NAME)
      const request = store.get(key)

      request.onsuccess = () => {
        db.close()
        resolve(request.result ?? null)
      }
      request.onerror = () => {
        db.close()
        reject(request.error)
      }
    })
  } catch (e) {
    console.warn('IndexedDB 读取失败，回退到 localStorage:', e)
    // 回退到 localStorage
    const val = localStorage.getItem(key)
    if (val === null) return null
    try {
      return JSON.parse(val)
    } catch {
      return val
    }
  }
}

// 删除数据
export const aiStorageRemove = async (key) => {
  try {
    const db = await openDB()
    return new Promise((resolve, reject) => {
      const transaction = db.transaction(STORE_NAME, 'readwrite')
      const store = transaction.objectStore(STORE_NAME)
      const request = store.delete(key)

      request.onsuccess = () => {
        db.close()
        resolve()
      }
      request.onerror = () => {
        db.close()
        reject(request.error)
      }
    })
  } catch (e) {
    // 回退到 localStorage
    localStorage.removeItem(key)
  }
}

// 批量删除指定前缀的 key
export const aiStorageClearByPrefix = async (prefix) => {
  try {
    const db = await openDB()
    return new Promise((resolve, reject) => {
      const transaction = db.transaction(STORE_NAME, 'readwrite')
      const store = transaction.objectStore(STORE_NAME)
      const request = store.openCursor()

      request.onsuccess = (event) => {
        const cursor = event.target.result
        if (cursor) {
          if (typeof cursor.key === 'string' && cursor.key.startsWith(prefix)) {
            cursor.delete()
          }
          cursor.continue()
        } else {
          db.close()
          resolve()
        }
      }
      request.onerror = () => {
        db.close()
        reject(request.error)
      }
    })
  } catch (e) {
    // 回退到 localStorage
    const keys = Object.keys(localStorage)
    keys.forEach(k => {
      if (k.startsWith(prefix)) {
        localStorage.removeItem(k)
      }
    })
  }
}