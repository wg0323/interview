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
      <view v-if="experienceLoading" class="state-text">加载中…</view>
      <view v-else-if="experiences.length" class="home-exp">
        <view
          v-for="item in experiences"
          :key="item.id"
          class="home-exp__item"
          hover-class="home-exp__item--hover"
          @tap="goExperience(item)"
        >
          <view class="home-exp__head">
            <text class="home-exp__company">{{ item.company }}</text>
            <text class="tag" :class="resultClass(item.result)">{{ item.result }}</text>
          </view>
          <text class="home-exp__meta">{{ item.role }} · {{ item.round }} · {{ item.interviewDate }}</text>
          <text class="home-exp__excerpt">{{ item.excerpt }}</text>
          <text class="home-exp__counts">赞 {{ item.likeCount }} · 评论 {{ item.commentCount }}</text>
        </view>
      </view>
      <EmptyState v-else title="暂无面经" />
    </view>
  </view>
</template>

<script setup lang="ts">
import { listCategories } from '@/api/category.api'
import { listExperiences } from '@/api/experience.api'
import EmptyState from '@/components/EmptyState/EmptyState.vue'
import type { CategoryItem, ExperienceCardItem } from '@/types/api'
import { resolveCategoryImage } from '@/utils/category-image'
import { navigate, switchTab, switchTabWithQuery } from '@/utils/uni'
import { onLoad, onPullDownRefresh, onShareAppMessage } from '@dcloudio/uni-app'
import { ref } from 'vue'

const categories = ref<CategoryItem[]>([])
const experiences = ref<ExperienceCardItem[]>([])
const loading = ref(true)
const experienceLoading = ref(true)
const error = ref('')

async function load(): Promise<void> {
  loading.value = true
  error.value = ''
  try {
    const [categoryResult, experienceResult] = await Promise.all([
      listCategories('home'),
      listExperiences({ pageNo: 1, pageSize: 3 }),
    ])
    categories.value = categoryResult
    experiences.value = experienceResult.records
  } catch (exception) {
    error.value = exception instanceof Error ? exception.message : '分类加载失败'
  } finally {
    loading.value = false
    experienceLoading.value = false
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
  switchTabWithQuery('/pages/question/list', { categoryId: item.id })
}

function goExperience(item: ExperienceCardItem): void {
  navigate(`/pages/experience/detail?id=${encodeURIComponent(item.id)}`)
}

function resultClass(result: string): string {
  if (result === '通过') return 'tag--success'
  if (result === '未通过') return 'tag--danger'
  return 'tag--neutral'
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

.home-exp {
  margin-top: 8rpx;
}

.home-exp__item {
  padding: 22rpx 0;
  border-bottom: 1rpx solid $app-border;
}

.home-exp__item--hover {
  background: #fafcfc;
}

.home-exp__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.home-exp__company {
  color: $app-text;
  font-size: 30rpx;
  font-weight: 600;
}

.home-exp__meta {
  display: block;
  margin-top: 6rpx;
  color: $app-muted;
  font-size: 24rpx;
}

.home-exp__excerpt {
  display: -webkit-box;
  margin-top: 8rpx;
  overflow: hidden;
  color: #5e7075;
  font-size: 25rpx;
  line-height: 1.6;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}

.home-exp__counts {
  display: block;
  margin-top: 8rpx;
  color: #9aabae;
  font-size: 22rpx;
}
</style>
