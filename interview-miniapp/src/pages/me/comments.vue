<template>
  <view class="page">
    <text class="hint">题目纠错与面经评论的处理状态会在这里更新。</text>

    <view v-if="loading && items.length === 0" class="state-text">加载中…</view>
    <EmptyState
      v-else-if="error"
      title="评论加载失败"
      :description="error"
      action-text="重新加载"
      @action="reload"
    />
    <EmptyState
      v-else-if="items.length === 0"
      title="暂无评论"
      description="去题库看看参考答案，或到面经下留言。"
      action-text="去题库"
      @action="goQuestions"
    />
    <view v-else class="list">
      <view v-for="item in items" :key="item.id" class="item card" @tap="openTarget(item)">
        <view class="item__head">
          <text class="item__target">{{ item.targetDeleted ? '内容已删除' : item.targetTitle }}</text>
          <text class="tag" :class="statusClass(item.status)">{{ statusLabel(item.status) }}</text>
        </view>
        <text class="item__content">{{ item.content }}</text>
        <view class="item__foot">
          <text v-if="item.targetType === 1" class="tag tag--neutral">
            {{ correctionLabel(item.correctionType) }}
          </text>
          <text v-if="item.targetType === 1 && item.correctionStatus === 1" class="tag tag--success">
            已修正
          </text>
          <text v-else-if="item.targetType === 1 && item.correctionStatus === 2"
            class="tag tag--danger">不采纳</text>
          <text class="item__time">{{ item.createTime }}</text>
        </view>
      </view>
      <text v-if="loadingMore" class="state-text">加载中…</text>
      <text v-else-if="finished" class="state-text">没有更多了</text>
    </view>
  </view>
</template>

<script setup lang="ts">
import { listMyComments } from '@/api/comment.api'
import EmptyState from '@/components/EmptyState/EmptyState.vue'
import type { MyCommentItem } from '@/types/api'
import { navigate, switchTab, toast } from '@/utils/uni'
import { onReachBottom, onShow } from '@dcloudio/uni-app'
import { ref } from 'vue'

const correctionTypes = [
  { value: 1, label: '答案错误' },
  { value: 2, label: '内容过时' },
  { value: 3, label: '补充' },
  { value: 4, label: '其他' },
]

const items = ref<MyCommentItem[]>([])
const pageNo = ref(1)
const pageSize = 10
const loading = ref(false)
const loadingMore = ref(false)
const finished = ref(false)
const error = ref('')

const statusLabels: Record<number, string> = {
  0: '待审',
  1: '已发布',
  2: '已删除',
}

function statusLabel(status: number): string {
  return statusLabels[status] ?? '未知'
}

function statusClass(status: number): string {
  if (status === 1) {
    return 'tag--success'
  }
  if (status === 2) {
    return 'tag--danger'
  }
  return 'tag--warn'
}

function correctionLabel(value?: number): string {
  return correctionTypes.find((item) => item.value === value)?.label ?? ''
}

async function load(reset = false): Promise<void> {
  if (loading.value || loadingMore.value) {
    return
  }
  if (reset) {
    pageNo.value = 1
    finished.value = false
    error.value = ''
  }
  const firstPage = items.value.length === 0 || reset
  loading.value = firstPage
  loadingMore.value = !firstPage
  try {
    const page = await listMyComments({ pageNo: pageNo.value, pageSize })
    items.value = reset || pageNo.value === 1 ? page.records : [...items.value, ...page.records]
    finished.value = items.value.length >= page.total
    if (!finished.value) {
      pageNo.value += 1
    }
  } catch (exception) {
    if (items.value.length === 0) {
      error.value = exception instanceof Error ? exception.message : '评论加载失败'
    } else {
      toast(exception instanceof Error ? exception.message : '加载失败')
    }
  } finally {
    loading.value = false
    loadingMore.value = false
  }
}

function reload(): void {
  load(true)
}

function openTarget(item: MyCommentItem): void {
  if (item.targetDeleted) {
    toast('内容已删除')
    return
  }
  if (item.targetType === 1) {
    navigate(`/pages/question/detail?id=${encodeURIComponent(item.targetId)}`)
    return
  }
  navigate(`/pages/experience/detail?id=${encodeURIComponent(item.targetId)}`)
}

function goQuestions(): void {
  switchTab('/pages/question/list')
}

onShow(() => {
  load(true)
})

onReachBottom(() => {
  if (!finished.value) {
    load()
  }
})
</script>

<style scoped lang="scss">
.hint {
  display: block;
  color: $app-muted;
  font-size: 24rpx;
}

.list {
  margin-top: 16rpx;
}

.item + .item {
  margin-top: 16rpx;
}

.item__head {
  display: flex;
  align-items: center;
}

.item__target {
  flex: 1;
  color: $app-text;
  font-size: 26rpx;
  font-weight: 600;
  margin-right: 12rpx;
}

.item__content {
  display: block;
  margin-top: 10rpx;
  color: $app-text;
  font-size: 26rpx;
  line-height: 1.6;
}

.item__foot {
  display: flex;
  align-items: center;
  margin-top: 12rpx;
}

.item__foot .tag {
  margin-right: 10rpx;
}

.item__time {
  margin-left: auto;
  color: $app-muted;
  font-size: 22rpx;
}

.state-text {
  padding: 48rpx 0;
  text-align: center;
  color: $app-muted;
  font-size: 24rpx;
}
</style>
