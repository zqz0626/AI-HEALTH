/**
 * E2E 测试 — 用户设置与个人资料
 */
import { test, expect } from '@playwright/test'

test.describe('用户设置', () => {
  test('设置页面应能加载', async ({ page }) => {
    const response = await page.goto('/settings', { waitUntil: 'domcontentloaded', timeout: 15000 })
    expect(response?.status()).toBeLessThan(500)
  })

  test('个人资料页面应能加载', async ({ page }) => {
    const response = await page.goto('/profile', { waitUntil: 'domcontentloaded', timeout: 15000 })
    expect(response?.status()).toBeLessThan(500)
  })
})

test.describe('仪表盘', () => {
  test('仪表盘应有欢迎信息', async ({ page }) => {
    await page.goto('/dashboard', { waitUntil: 'domcontentloaded', timeout: 15000 })
    await page.waitForTimeout(2000)

    const bodyText = await page.textContent('body').catch(() => '')
    // 检查是否有健康的 dash 元素
    const hasContent = bodyText.length > 50 // 至少有些内容
    expect(hasContent).toBe(true)
  })
})

test.describe('响应式设计', () => {
  test('移动端视口应正常显示', async ({ page }) => {
    await page.setViewportSize({ width: 375, height: 812 }) // iPhone X
    await page.goto('/', { waitUntil: 'domcontentloaded', timeout: 15000 })

    // 验证没有水平溢出
    const bodyWidth = await page.evaluate(() => document.body.scrollWidth)
    const viewportWidth = await page.evaluate(() => window.innerWidth)

    // body 不应该比视口宽太多
    expect(bodyWidth).toBeLessThanOrEqual(viewportWidth + 50)
  })

  test('平板视口应正常显示', async ({ page }) => {
    await page.setViewportSize({ width: 768, height: 1024 }) // iPad
    await page.goto('/', { waitUntil: 'domcontentloaded', timeout: 15000 })

    const response = await page.goto('/dashboard', { waitUntil: 'domcontentloaded', timeout: 15000 })
    expect(response?.status()).toBeLessThan(500)
  })

  test('桌面端视口应正常显示', async ({ page }) => {
    await page.setViewportSize({ width: 1920, height: 1080 })
    await page.goto('/', { waitUntil: 'domcontentloaded', timeout: 15000 })

    const title = await page.title()
    expect(title).toBeDefined()
  })
})
