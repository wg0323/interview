<template>
  <view class="page page--tab">
    <view class="hero">
      <text class="hero__title">真实面经，持续回流题库</text>
      <text class="hero__subtitle">结构化记录公司、轮次与问题。</text>
    </view>

    <view class="section-head mt-24">
      <text class="section-title">面经</text>
      <view class="tabs">
        <text class="tab" :class="{ 'tab--active': activeSort === 'latest' }" @tap="switchSort('latest')">
          最新
        </text>
        <text class="tab" :class="{ 'tab--active': activeSort === 'hot' }" @tap="switchSort('hot')">
          热门
        </text>
      </view>
    </view>

    <EmptyState
      title="暂无面经"
      description="面经发布与浏览将在 M3 开放；你可以先浏览题库。"
      action-text="去题库"
      @action="goQuestions"
    />

    <view class="fab" @tap="goPublish">
      <text class="fab__plus">+</text>
    </view>
  </view>
</template>

<script setup lang="ts">
import EmptyState from '@/components/EmptyState/EmptyState.vue'
import { navigate, switchTab } from '@/utils/uni'
import { ref } from 'vue'

const activeSort = ref<'latest' | 'hot'>('latest')

function switchSort(value: 'latest' | 'hot'): void {
  activeSort.value = value
}

function goQuestions(): void {
  switchTab('/pages/question/list')
}

function goPublish(): void {
  navigate('/pages/experience/publish')
}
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
</style>
