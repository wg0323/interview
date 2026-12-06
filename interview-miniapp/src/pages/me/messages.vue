<template>
  <view class="page">
    <view class="row between">
      <view class="chip-row">
        <view
          class="chip"
          :class="{ 'chip--active': !unreadOnly }"
          @tap="switchFilter(false)"
        >
          全部
        </view>
        <view
          class="chip"
          :class="{ 'chip--active': unreadOnly }"
          @tap="switchFilter(true)"
        >
          未读
        </view>
      </view>
      <text class="link-more" @tap="readAll">全部已读</text>
    </view>

    <view v-if="loading && items.length === 0" class="state-text">加载中…</view>
    <EmptyState
      v-else-if="error"
      title="消息加载失败"
      :description="error"
      action-text="重新加载"
      @action="reload"
    />
    <EmptyState
      v-else-if="items.length === 0"
      title="暂无消息"
      description="评论回复、面经审核、纠错状态与举报结果会在这里展示。"
    />
    <view v-else class="list">
      <view
        v-for="item in items"
        :key="item.id"
        class="item card"
        :class="{ 'item--unread': !item.read }"
        @tap="openMessage(item)"
      >
        <view class="item__head">
          <text class="item__title">{{ item.title }}</text>
          <text class="item__time">{{ item.createTime }}</text>
        </view>
        <text class="item__content">{{ item.content }}</text>
      </view>
      <text v-if="loadingMore" class="state-text">加载中…</text>
      <text v-else-if="finished" class="state-text">没有更多了</text>
    </view>
  </view>
</template>

<script setup lang="ts">
import { listMessages, readAllMessages } from '@/api/notification.api'
import EmptyState from '@/components/EmptyState/EmptyState.vue'
import type { NotificationItem } from '@/types/api'
import { navigate, toast } from '@/utils/uni'
import { onReachBottom, onShow } from '@dcloudio/uni-app'
import { ref } from 'vue'

const unreadOnly = ref(false)
const items = ref<NotificationItem[]>([])
const pageNo = ref(1)
const pageSize = 10
const loading = ref(false)
const loadingMore = ref(false)
const finished = ref(false)
const error = ref('')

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
    const page = await listMessages({
      unreadOnly: unreadOnly.value,
      pageNo: pageNo.value,
      pageSize,
    })
    items.value = reset || pageNo.value === 1 ? page.records : [...items.value, ...page.records]
    finished.value = items.value.length >= page.total
    if (!finished.value) {
      pageNo.value += 1
    }
  } catch (exception) {
    if (items.value.length === 0) {
      error.value = exception instanceof Error ? exception.message : '消息加载失败'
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

function switchFilter(value: boolean): void {
  if (unreadOnly.value === value) {
    return
  }
  unreadOnly.value = value
  items.value = []
  load(true)
}

async function readAll(): Promise<void> {
  try {
    await readAllMessages()
    toast('已全部标记已读', 'success')
    load(true)
  } catch (exception) {
    toast(exception instanceof Error ? exception.message : '操作失败')
  }
}

function openMessage(item: NotificationItem): void {
  if (item.targetType === 1 && item.targetId) {
    navigate(`/pages/question/detail?id=${encodeURIComponent(item.targetId)}`)
    return
  }
  if (item.targetType === 2 && item.targetId) {
    navigate(`/pages/experience/detail?id=${encodeURIComponent(item.targetId)}`)
    return
  }
  uni.showModal({
    title: item.title,
    content: item.content,
    showCancel: false,
  })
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
.chip-row {
  flex: 1;
}

.chip {
  display: inline-block;
  margin: 0 12rpx 12rpx 0;
  padding: 8rpx 20rpx;
  border-radius: 999rpx;
  background: #f4f7f7;
  color: $app-muted;
  font-size: 24rpx;
}

.chip--active {
  background: $app-primary-soft;
  color: $app-primary;
  font-weight: 600;
}

.link-more {
  color: $app-primary;
  font-size: 24rpx;
}

.list {
  margin-top: 8rpx;
}

.item + .item {
  margin-top: 16rpx;
}

.item--unread {
  border-left: 6rpx solid $app-primary;
}

.item__head {
  display: flex;
  align-items: center;
}

.item__title {
  flex: 1;
  color: $app-text;
  font-size: 28rpx;
  font-weight: 600;
  margin-right: 12rpx;
}

.item__time {
  color: $app-muted;
  font-size: 22rpx;
}

.item__content {
  display: block;
  margin-top: 8rpx;
  color: $app-muted;
  font-size: 26rpx;
  line-height: 1.6;
}

.state-text {
  padding: 48rpx 0;
  text-align: center;
  color: $app-muted;
  font-size: 24rpx;
}
</style>
