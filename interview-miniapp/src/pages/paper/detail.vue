<template>
  <view v-if="loading" class="page state-text">加载中…</view>
  <view v-else-if="missing" class="page">
    <EmptyState
      title="题单不存在或已删除"
      description="请重新生成一份题单。"
      action-text="去生成题单"
      @action="goBuilder"
    />
  </view>
  <view v-else-if="error" class="page">
    <EmptyState
      title="题单加载失败"
      :description="error"
      action-text="重新加载"
      @action="load"
    />
  </view>
  <view v-else-if="paper" class="page">
    <view class="head card">
      <text class="head__title">{{ title }}</text>
      <text class="head__meta">{{ meta }}</text>
    </view>

    <view class="list mt-16">
      <view
        v-for="(item, index) in paper.items"
        :key="item.questionId"
        class="item card"
        :class="{ 'item--offline': item.offline }"
        hover-class="item--hover"
        @tap="openItem(item)"
      >
        <text class="item__index">{{ padded(index) }}</text>
        <view class="item__main">
          <text class="item__title">{{ item.title }}</text>
          <view class="item__meta">
            <text>{{ item.categoryName }}</text>
            <text class="dot">·</text>
            <text>{{ difficultyLabel(item.difficulty) }}</text>
            <text v-if="item.offline" class="badge">已下架</text>
          </view>
        </view>
        <up-icon name="arrow-right" size="14" color="#9aabae" />
      </view>
    </view>

    <view class="actions mt-24">
      <button class="action-btn" :disabled="replacing" @tap="refresh">
        {{ replacing ? '生成中…' : '换一批' }}
      </button>
      <button class="action-btn" open-type="share">分享</button>
      <button class="action-btn action-btn--primary" @tap="copyAll">复制题单文本</button>
    </view>
    <text class="note">题单内容为生成时快照；题目下架后标注「已下架」。</text>
  </view>
</template>

<script setup lang="ts">
import { generatePaper, getPaper } from '@/api/paper.api'
import EmptyState from '@/components/EmptyState/EmptyState.vue'
import type { PaperDetail, PaperItem } from '@/types/api'
import { difficultyLabel } from '@/utils/format'
import { ApiError } from '@/utils/request'
import { copyText, navigate, toast } from '@/utils/uni'
import { onLoad, onShareAppMessage } from '@dcloudio/uni-app'
import { computed, ref } from 'vue'

const paperId = ref('')
const paper = ref<PaperDetail | null>(null)
const loading = ref(true)
const missing = ref(false)
const error = ref('')
const replacing = ref(false)

const title = computed(() => {
  const date = paper.value?.createTime ? paper.value.createTime.slice(0, 10) : ''
  return date ? `Java 面试题单 · ${date}` : 'Java 面试题单'
})

const meta = computed(() => {
  if (!paper.value) {
    return ''
  }
  const categories = new Set(paper.value.items.map((item) => item.categoryName))
  return `${paper.value.itemCount} 题 · ${categories.size} 个分类`
})

async function load(): Promise<void> {
  if (!paperId.value) {
    error.value = '缺少题单 ID'
    loading.value = false
    return
  }
  loading.value = true
  error.value = ''
  missing.value = false
  try {
    paper.value = await getPaper(paperId.value)
  } catch (exception) {
    if (exception instanceof ApiError && exception.code === 40400) {
      missing.value = true
    } else {
      error.value = exception instanceof Error ? exception.message : '题单加载失败'
    }
  } finally {
    loading.value = false
  }
}

function padded(index: number): string {
  return String(index + 1).padStart(2, '0')
}

function openItem(item: PaperItem): void {
  if (item.offline) {
    toast('题目已下架，无法查看')
    return
  }
  navigate(`/pages/question/detail?id=${encodeURIComponent(item.questionId)}`)
}

function nextAllowedCount(itemCount: number): number {
  if (itemCount <= 5) {
    return 5
  }
  if (itemCount <= 10) {
    return 10
  }
  return 20
}

async function refresh(): Promise<void> {
  if (!paper.value || replacing.value) {
    return
  }
  const current = paper.value
  const count = nextAllowedCount(current.itemCount)
  replacing.value = true
  try {
    const next = await generatePaper(current.categoryIds, count)
    uni.redirectTo({ url: `/pages/paper/detail?id=${encodeURIComponent(next.id)}` })
  } catch (exception) {
    toast(exception instanceof Error ? exception.message : '换一批失败')
  } finally {
    replacing.value = false
  }
}

function copyAll(): void {
  if (!paper.value) {
    return
  }
  const lines = [title.value]
  paper.value.items.forEach((item, index) => {
    const metaText = [item.categoryName, difficultyLabel(item.difficulty)]
      .filter((value) => Boolean(value))
      .join(' · ')
    const suffix = item.offline ? ' [已下架]' : ''
    lines.push(`${index + 1}. ${item.title}${metaText ? `（${metaText}）` : ''}${suffix}`)
  })
  copyText(lines.join('\n'), '题单已复制')
}

function goBuilder(): void {
  navigate('/pages/paper/builder')
}

onLoad((query) => {
  paperId.value = typeof query?.id === 'string' ? query.id : ''
  load()
})

onShareAppMessage(() => ({
  title: title.value,
  path: `/pages/paper/detail?id=${encodeURIComponent(paperId.value)}`,
}))
</script>

<style scoped lang="scss">
.state-text {
  padding: 64rpx 0;
  text-align: center;
  color: $app-muted;
  font-size: 26rpx;
}

.head {
  padding: 30rpx 28rpx;
  background: linear-gradient(135deg, #0f5d6b 0%, #177d8c 100%);
  color: #ffffff;
  border-radius: 24rpx;
}

.head__title {
  display: block;
  font-size: 34rpx;
  font-weight: 700;
}

.head__meta {
  display: block;
  margin-top: 8rpx;
  font-size: 24rpx;
  opacity: 0.85;
}

.list {
  display: flex;
  flex-direction: column;
}

.item {
  display: flex;
  align-items: center;
  padding: 24rpx;
}

.item + .item {
  margin-top: 16rpx;
}

.item--hover {
  opacity: 0.86;
}

.item--offline {
  opacity: 0.6;
}

.item__index {
  width: 60rpx;
  color: $app-muted;
  font-size: 24rpx;
  font-weight: 600;
}

.item__main {
  flex: 1;
  min-width: 0;
  margin-right: 12rpx;
}

.item__title {
  display: block;
  color: $app-text;
  font-size: 28rpx;
  line-height: 1.5;
}

.item__meta {
  display: flex;
  align-items: center;
  margin-top: 8rpx;
  color: $app-muted;
  font-size: 22rpx;
}

.dot {
  margin: 0 8rpx;
}

.badge {
  margin-left: 12rpx;
  padding: 2rpx 12rpx;
  border-radius: 999rpx;
  background: #f6ebe7;
  color: $app-accent;
  font-size: 20rpx;
}

.actions {
  display: flex;
}

.action-btn {
  flex: 1;
  height: 84rpx;
  line-height: 84rpx;
  padding: 0;
  margin: 0;
  border-radius: 999rpx;
  background: #ffffff;
  color: $app-primary;
  font-size: 26rpx;
  border: 1rpx solid $app-border;
}

.action-btn + .action-btn {
  margin-left: 16rpx;
}

.action-btn--primary {
  background: $app-primary;
  color: #ffffff;
  border-color: $app-primary;
}

.action-btn[disabled] {
  opacity: 0.6;
}

.note {
  display: block;
  margin-top: 20rpx;
  color: $app-muted;
  font-size: 22rpx;
  line-height: 1.6;
}
</style>
