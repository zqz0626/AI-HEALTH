import { defineConfig, devices } from '@playwright/test'

/**
 * Playwright E2E 测试配置
 * 针对 AI-HEALTH 前端应用的端到端测试。
 */
export default defineConfig({
  // 测试文件目录
  testDir: './e2e',

  // 每个测试的超时时间
  timeout: 30000,

  // 期望断言的超时
  expect: {
    timeout: 10000,
  },

  // 失败时重试次数
  retries: process.env.CI ? 2 : 0,

  // 并行执行的 worker 数
  workers: process.env.CI ? 2 : 1,

  // 报告器
  reporter: [
    ['html', { outputFolder: './playwright-report' }],
    ['list'],
    ['json', { outputFile: './test-results.json' }],
  ],

  use: {
    // 基础 URL（前端开发服务器）
    baseURL: process.env.BASE_URL || 'http://localhost:5173',

    // 截图：仅在失败时
    screenshot: 'only-on-failure',

    // 视频：仅在失败时保留
    video: 'retain-on-failure',

    // 跟踪：仅在首次重试时
    trace: 'on-first-retry',

    // 默认超时
    actionTimeout: 10000,
    navigationTimeout: 15000,
  },

  // 多浏览器/设备配置
  projects: [
    {
      name: 'chromium',
      use: {
        ...devices['Desktop Chrome'],
        viewport: { width: 1440, height: 900 },
      },
    },
    {
      name: 'firefox',
      use: {
        ...devices['Desktop Firefox'],
        viewport: { width: 1440, height: 900 },
      },
    },
    // 移动端测试
    {
      name: 'mobile-chrome',
      use: {
        ...devices['Pixel 5'],
        viewport: { width: 393, height: 851 },
      },
    },
  ],

  // Web 服务器配置（自动启动前端）
  webServer: {
    command: 'npm run dev -- --port 5173',
    port: 5173,
    reuseExistingServer: !process.env.CI,
    timeout: 30000,
  },
})
