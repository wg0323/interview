<template>
  <view class="page page--tab">
    <view class="hero">
      <text class="hero__title">Java 面试题库</text>
      <text class="hero__subtitle">面试题，查得到、用得上</text>
    </view>

    <view class="searchbar mt-24" @tap="goSearch">
      <up-icon name="search" size="18" color="#7a8f94" />
      <text class="searchbar__label">搜题目、答案或面经</text>
    </view>

    <view class="section">
      <view class="section-head">
        <text class="section-title">题库分类</text>
        <text class="link-more" @tap="goCategories">更多</text>
      </view>
      <view v-if="loading" class="state-text">加载中…</view>
      <EmptyState
        v-else-if="error"
        title="分类加载失败"
        :description="error"
        action-text="重新加载"
        @action="load"
      />
      <view v-else class="cat-grid">
        <view
          v-for="item in categories"
          :key="item.id"
          class="cat-item"
          hover-class="cat-item--hover"
          @tap="goCategory(item)"
        >
          <image class="cat-item__image" :src="resolveCategoryImage(item)" mode="aspectFill" />
          <text class="cat-item__name">{{ item.name }}</text>
        </view>
      </view>
    </view>

    <view class="section">
      <view class="section-head">
        <text class="section-title">面经</text>
        <text class="link-more" @tap="goExperiences">更多</text>
      </view>
      <EmptyState
        title="暂无面经"
        description="面经发布与浏览将在 M3 开放，先按分类刷题吧。"
        action-text="去题库"
        @action="goQuestions"
      />
    </view>
  </view>
</template>

<script setup lang="ts">
import { listCategories } from '@/api/category.api'
import EmptyState from '@/components/EmptyState/EmptyState.vue'
import type { CategoryItem } from '@/types/api'
import { resolveCategoryImage } from '@/utils/category-image'
import { navigate, switchTab } from '@/utils/uni'
import { onLoad, onPullDownRefresh, onShareAppMessage } from '@dcloudio/uni-app'
import { ref } from 'vue'

const categories = ref<CategoryItem[]>([])
const loading = ref(true)
const error = ref('')

async function load(): Promise<void> {
  loading.value = true
  error.value = ''
  try {
    categories.value = await listCategories('home')
  } catch (exception) {
    error.value = exception instanceof Error ? exception.message : '分类加载失败'
  } finally {
    loading.value = false
    uni.stopPullDownRefresh()
  }
}

function goSearch(): void {
  navigate('/pages/search/index')
}

function goCategories(): void {
  navigate('/pages/category/detail')
}

function goCategory(item: CategoryItem): void {
  navigate(`/pages/question/list?categoryId=${encodeURIComponent(item.id)}`)
}

function goQuestions(): void {
  switchTab('/pages/question/list')
}

function goExperiences(): void {
  switchTab('/pages/experience/list')
}

onLoad(load)
onPullDownRefresh(load)
onShareAppMessage(() => ({
  title: 'Java 面试题库 · 公益免费',
  path: '/pages/index/index',
}))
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
  font-size: 42rpx;
  font-weight: 700;
  letter-spacing: 1rpx;
}

.hero__subtitle {
  display: block;
  margin-top: 8rpx;
  font-size: 24rpx;
  opacity: 0.82;
}

.searchbar__label {
  margin-left: 12rpx;
  color: $app-muted;
  font-size: 26rpx;
}

.state-text {
  padding: 48rpx 0;
  text-align: center;
  color: $app-muted;
  font-size: 26rpx;
}

.cat-grid {
  display: flex;
  flex-wrap: wrap;
  margin: -6rpx;
}

.cat-item {
  width: calc(33.333% - 12rpx);
  margin: 6rpx;
  padding: 22rpx 12rpx 18rpx;
  border-radius: 20rpx;
  background: #ffffff;
  border: 1rpx solid $app-border;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.cat-item--hover {
  background: #fafcfc;
}

.cat-item__image {
  width: 88rpx;
  height: 88rpx;
  border-radius: 18rpx;
}

.cat-item__name {
  margin-top: 12rpx;
  font-size: 24rpx;
  color: $app-text;
  text-align: center;
}
</style>
