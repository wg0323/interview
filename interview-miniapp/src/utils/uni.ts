export function toast(title: string, icon: 'none' | 'success' = 'none'): void {
  uni.showToast({
    title,
    icon,
    duration: 2000,
  })
}

export function navigate(url: string): void {
  uni.navigateTo({ url })
}

export function switchTab(url: string): void {
  uni.switchTab({ url })
}

const TAB_QUERY_PREFIX = 'tab-query:'

/** tabBar 页不支持带参 navigateTo：先暂存参数，再由目标页 onShow 读取 */
export function switchTabWithQuery(path: string, query: Record<string, string>): void {
  uni.setStorageSync(`${TAB_QUERY_PREFIX}${path}`, query)
  uni.switchTab({ url: path })
}

export function takeTabQuery(path: string): Record<string, string> {
  const key = `${TAB_QUERY_PREFIX}${path}`
  const query = uni.getStorageSync(key) as Record<string, string> | undefined
  if (query) {
    uni.removeStorageSync(key)
  }
  return query ?? {}
}

export function back(): void {
  uni.navigateBack({ delta: 1 })
}

export function copyText(text: string, successText = '已复制'): void {
  uni.setClipboardData({
    data: text,
    success: () => toast(successText, 'success'),
  })
}
