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

export function back(): void {
  uni.navigateBack({ delta: 1 })
}

export function copyText(text: string, successText = '已复制'): void {
  uni.setClipboardData({
    data: text,
    success: () => toast(successText, 'success'),
  })
}
