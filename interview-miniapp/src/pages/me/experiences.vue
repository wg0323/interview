<template>
  <view class="page">
    <view class="row between">
      <view class="chip-row">
        <view
          v-for="item in filters"
          :key="item.label"
          class="chip"
          :class="{ 'chip--active': activeStatus === item.value }"
          @tap="switchStatus(item.value)"
        >
          {{ item.label }}
        </view>
      </view>
      <text class="link-more" @tap="goPublish">发布面经</text>
    </view>

    <view v-if="loading && items.length === 0" class="state-text">加载中…</view>
    <EmptyState
      v-else-if="error"
      title="面经加载失败"
      :description="error"
      action-text="重新加载"
      @action="reload"
    />
    <EmptyState
      v-else-if="items.length === 0"
      title="暂无面经"
      description="记录一次真实面试，帮助更多人准备。"
      action-text="发布面经"
      @action="goPublish"
    />
    <view v-else>
      <view v-for="item in items" :key="item.id" class="card mt-16" @tap="openItem(item)">
        <view class="item-head">
          <text class="item-title">{{ item.company }} · {{ item.role }}</text>
          <text class="tag" :class="statusClass(item.status)">{{ statusLabel(item.status) }}</text>
        </view>
        <text class="item-meta">
          {{ item.interviewDate || '未填日期' }} · {{ item.round }} · {{ item.result }}
        </text>
        <view v-if="item.rejectReason" class="reject">
          <text class="reject__label">驳回原因</text>
          <text class="reject__text">{{ item.rejectReason }}</text>
        </view>
        <view class="item-foot">
          <text class="item-stat">赞 {{ item.likeCount }} · 评论 {{ item.commentCount }}</text>
          <text class="link-more link-more--danger" @tap.stop="removeItem(item)">删除</text>
        </view>
      </view>
      <text v-if="loadingMore" class="state-text">加载中…</text>
      <text v-else-if="finished" class="state-text">没有更多了</text>
    </view>
  </view>
</template>

<script setup lang="ts">
import { deleteExperience, listMyExperiences } from '@/api/experience.api'
import EmptyState from '@/components/EmptyState/EmptyState.vue'
import type { MyExperienceItem } from '@/types/api'
import { navigate, toast } from '@/utils/uni'
import { onReachBottom, onShow } from '@dcloudio/uni-app'
import { ref } from 'vue'

const filters = [
  { label: '全部', value: undefined as number | undefined },
  { label: '待审', value: 0 },
  { label: '已发布', value: 1 },
  { label: '已驳回', value: 2 },
  { label: '已下架', value: 3 },
]

const activeStatus = ref<number | undefined>(undefined)
const items = ref<MyExperienceItem[]>([])
const pageNo = ref(1)
const pageSize = 10
const loading = ref(false)
const loadingMore = ref(false)
const finished = ref(false)
const error = ref('')

const statusLabels: Record<number, string> = {
  0: '待审',
  1: '已发布',
  2: '已驳回',
  3: '已下架',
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
    const page = await listMyExperiences({
      status: activeStatus.value,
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
      error.value = exception instanceof Error ? exception.message : '面经加载失败'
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

function switchStatus(value: number | undefined): void {
  if (activeStatus.value === value) {
    return
  }
  activeStatus.value = value
  items.value = []
  load(true)
}

function openItem(item: MyExperienceItem): void {
  if (item.status !== 1) {
    toast('审核通过后可在面经列表查看')
    return
  }
  navigate(`/pages/experience/detail?id=${encodeURIComponent(item.id)}`)
}

function goPublish(): void {
  navigate('/pages/experience/publish')
}

function removeItem(item: MyExperienceItem): void {
  uni.showModal({
    title: '删除面经',
    content: '删除后不可恢复。',
    success: (result) => {
      if (result.confirm) {
        confirmRemove(item)
      }
    },
  })
}

async function confirmRemove(item: MyExperienceItem): Promise<void> {
  try {
    await deleteExperience(item.id)
    toast('已删除', 'success')
    load(true)
  } catch (exception) {
    toast(exception instanceof Error ? exception.message : '删除失败')
  }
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

.item-head {
  display: flex;
  align-items: center;
}

.item-title {
  flex: 1;
  color: $app-text;
  font-size: 28rpx;
  font-weight: 600;
  margin-right: 12rpx;
}

.item-meta {
  display: block;
  margin-top: 8rpx;
  color: $app-muted;
  font-size: 24rpx;
}

.reject {
  margin-top: 12rpx;
  padding: 12rpx 16rpx;
  border-radius: 12rpx;
  background: #fbf5f3;
}

.reject__label {
  color: $app-accent;
  font-size: 22rpx;
}

.reject__text {
  display: block;
  margin-top: 4rpx;
  color: $app-text;
  font-size: 24rpx;
  line-height: 1.6;
}

.item-foot {
  display: flex;
  align-items: center;
  margin-top: 12rpx;
}

.item-stat {
  flex: 1;
  color: $app-muted;
  font-size: 22rpx;
}

.link-more {
  color: $app-primary;
  font-size: 24rpx;
}

.link-more--danger {
  color: $app-accent;
}

.state-text {
  padding: 48rpx 0;
  text-align: center;
  color: $app-muted;
  font-size: 24rpx;
}
</style>
