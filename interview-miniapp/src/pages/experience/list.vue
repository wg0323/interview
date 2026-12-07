<template>
  <view class="page page--tab">
    <view class="hero">
      <text class="hero__title">真实面经，持续回流题库</text>
      <text class="hero__subtitle">结构化记录公司、轮次与问题。</text>
    </view>

    <view class="section-head mt-24">
      <text class="section-title">面经</text>
      <view class="tabs">
        <text class="tab" :class="{ 'tab--active': sort === 'latest' }" @tap="switchSort('latest')">
          最新
        </text>
        <text class="tab" :class="{ 'tab--active': sort === 'hot' }" @tap="switchSort('hot')">
          热门
        </text>
      </view>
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
      description="成为第一个分享面经的人。"
      action-text="发布面经"
      @action="goPublish"
    />
    <view v-else class="list">
      <ExperienceCard
        v-for="item in items"
        :key="item.id"
        :item="item"
        @tap="openDetail"
      />
      <text v-if="loadingMore" class="state-text">加载中…</text>
      <text v-else-if="finished" class="state-text">没有更多了</text>
    </view>

    <view class="fab" @tap="goPublish">
      <text class="fab__plus">+</text>
    </view>

    <view v-if="showBackTop" class="back-top" @tap="scrollToTop">
      <up-icon name="arrow-upward" size="20" color="#0f5d6b" />
    </view>
  </view>
</template>

<script setup lang="ts">
import { listExperiences } from '@/api/experience.api'
import EmptyState from '@/components/EmptyState/EmptyState.vue'
import ExperienceCard from '@/components/ExperienceCard/ExperienceCard.vue'
import type { ExperienceCardItem } from '@/types/api'
import { navigate, toast } from '@/utils/uni'
import { onLoad, onPageScroll, onPullDownRefresh, onReachBottom, onShow } from '@dcloudio/uni-app'
import { ref } from 'vue'

const BACK_TOP_THRESHOLD = 120

const sort = ref<'latest' | 'hot'>('latest')
const items = ref<ExperienceCardItem[]>([])
const pageNo = ref(1)
const pageSize = 10
const loading = ref(false)
const loadingMore = ref(false)
const finished = ref(false)
const error = ref('')
const showBackTop = ref(false)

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
    const page = await listExperiences({
      sort: sort.value,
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

function switchSort(value: 'latest' | 'hot'): void {
  if (sort.value === value) {
    return
  }
  sort.value = value
  items.value = []
  load(true)
}

function openDetail(item: ExperienceCardItem): void {
  navigate(`/pages/experience/detail?id=${encodeURIComponent(item.id)}`)
}

function goPublish(): void {
  navigate('/pages/experience/publish')
}

function scrollToTop(): void {
  uni.pageScrollTo({ scrollTop: 0, duration: 300 })
}

function syncBackTop(): void {
  uni
    .createSelectorQuery()
    .selectViewport()
    .scrollOffset((result) => {
      const info = result as { scrollTop?: number }
      showBackTop.value = (info.scrollTop ?? 0) > BACK_TOP_THRESHOLD
    })
    .exec()
}

onLoad(() => {
  load(true)
})

onShow(() => {
  syncBackTop()
})

onPageScroll(({ scrollTop }) => {
  const visible = scrollTop > BACK_TOP_THRESHOLD
  if (visible !== showBackTop.value) {
    showBackTop.value = visible
  }
})

onReachBottom(() => {
  if (!finished.value) {
    load()
  }
})

onPullDownRefresh(() => {
  load(true).finally(() => uni.stopPullDownRefresh())
})
</script>

<style scoped lang="scss">
.hero {
  padding: 34rpx 32rpx;
  border-radius: 26rpx;
  background: linear-gradient(135deg, #0f5d6b 0%, #177d8c 100%);
  color: #ffffff;
}

.hero__title {
  display: block;
  font-size: 38rpx;
  font-weight: 700;
}

.hero__subtitle {
  display: block;
  margin-top: 8rpx;
  font-size: 24rpx;
  opacity: 0.82;
}

.section-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.section-title {
  font-size: 34rpx;
  font-weight: 600;
}

.tabs {
  display: flex;
  align-items: center;
}

.tab {
  padding: 8rpx 18rpx;
  border-radius: 999rpx;
  color: $app-muted;
  font-size: 24rpx;
}

.tab + .tab {
  margin-left: 8rpx;
}

.tab--active {
  background: $app-primary-soft;
  color: $app-primary;
  font-weight: 600;
}

.list {
  margin-top: 16rpx;
}

.state-text {
  padding: 48rpx 0;
  text-align: center;
  color: $app-muted;
  font-size: 24rpx;
}

.fab {
  position: fixed;
  right: 34rpx;
  bottom: calc(150rpx + env(safe-area-inset-bottom));
  width: 104rpx;
  height: 104rpx;
  border-radius: 50%;
  background: $app-primary;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 12rpx 28rpx rgba(15, 93, 107, 0.28);
}

.fab__plus {
  color: #ffffff;
  font-size: 56rpx;
  line-height: 1;
  margin-top: -4rpx;
}

.back-top {
  position: fixed;
  right: 46rpx;
  bottom: calc(278rpx + env(safe-area-inset-bottom));
  width: 80rpx;
  height: 80rpx;
  border-radius: 50%;
  background: #ffffff;
  border: 1rpx solid $app-border;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 8rpx 20rpx rgba(15, 93, 107, 0.12);
}
</style>
