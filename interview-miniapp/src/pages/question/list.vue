<template>
  <view class="page page--tab">
    <view class="searchbar" @tap="goSearch">
      <up-icon name="search" size="18" color="#7a8f94" />
      <text class="searchbar__label">搜题目、答案或面经</text>
    </view>

    <scroll-view scroll-x class="chip-scroll mt-16" :show-scrollbar="false" enable-flex>
      <view class="chip-row">
        <view class="chip" :class="{ 'chip--active': activeCategoryId === '' }" @tap="selectCategory('')">
          全部
        </view>
        <view
          v-for="item in categories"
          :key="item.id"
          class="chip"
          :class="{ 'chip--active': activeCategoryId === item.id }"
          @tap="selectCategory(item.id)"
        >
          {{ item.name }}
        </view>
      </view>
    </scroll-view>

    <view class="filter-line mt-16">
      <view class="chip" :class="{ 'chip--active': hasFilter }" @tap="openFilter">
        筛选 · 难度 / 题型
      </view>
      <text class="sort-text" @tap="toggleSort">
        {{ sort === 'default' ? '默认排序' : '最新更新' }}
      </text>
    </view>

    <view v-if="loading" class="state-text">加载中…</view>
    <EmptyState
      v-else-if="error"
      title="题库加载失败"
      :description="error"
      action-text="重新加载"
      @action="loadQuestions(true)"
    />
    <EmptyState
      v-else-if="questions.length === 0"
      title="没有找到题目"
      :description="hasFilter ? '当前筛选条件下暂无题目，试试放宽条件。' : '当前分类暂无题目。'"
      :action-text="hasFilter ? '清空筛选' : ''"
      @action="clearFilter"
    />
    <view v-else class="q-list">
      <QuestionCard
        v-for="(item, index) in questions"
        :key="item.id"
        :item="item"
        :index="index"
        @tap="goDetail"
      />
    </view>

    <view v-if="loadMoreText" class="load-more">{{ loadMoreText }}</view>

    <view v-if="showBackTop" class="back-top" @tap="scrollToTop">
      <up-icon name="arrow-upward" size="20" color="#0f5d6b" />
    </view>

    <view v-if="showFilter" class="sheet" @tap="showFilter = false">
      <view class="sheet__panel" @tap.stop>
        <view class="sheet__handle"></view>
        <text class="sheet__title">筛选</text>

        <text class="sheet__label">难度</text>
        <view class="sheet__chips">
          <view class="chip" :class="{ 'chip--active': draftDifficulty === undefined }" @tap="draftDifficulty = undefined">
            全部
          </view>
          <view class="chip" :class="{ 'chip--active': draftDifficulty === 1 }" @tap="draftDifficulty = 1">简单</view>
          <view class="chip" :class="{ 'chip--active': draftDifficulty === 2 }" @tap="draftDifficulty = 2">中等</view>
          <view class="chip" :class="{ 'chip--active': draftDifficulty === 3 }" @tap="draftDifficulty = 3">困难</view>
        </view>

        <text class="sheet__label">题型</text>
        <view class="sheet__chips">
          <view class="chip" :class="{ 'chip--active': draftType === undefined }" @tap="draftType = undefined">
            全部
          </view>
          <view class="chip" :class="{ 'chip--active': draftType === 1 }" @tap="draftType = 1">基础题</view>
          <view class="chip" :class="{ 'chip--active': draftType === 2 }" @tap="draftType = 2">场景题</view>
          <view class="chip" :class="{ 'chip--active': draftType === 3 }" @tap="draftType = 3">排查题</view>
        </view>

        <view class="sheet__actions">
          <button class="sheet__ghost" @tap="clearFilter">重置</button>
          <button class="sheet__primary" @tap="applyFilter">应用筛选</button>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { listCategories } from '@/api/category.api'
import { pageQuestions } from '@/api/question.api'
import EmptyState from '@/components/EmptyState/EmptyState.vue'
import QuestionCard from '@/components/QuestionCard/QuestionCard.vue'
import { APP_CONFIG } from '@/config'
import type { CategoryItem, QuestionListItem } from '@/types/api'
import { navigate, takeTabQuery, toast } from '@/utils/uni'
import { onLoad, onPageScroll, onPullDownRefresh, onReachBottom, onShow } from '@dcloudio/uni-app'
import { computed, ref } from 'vue'

const BACK_TOP_THRESHOLD = 120

const categories = ref<CategoryItem[]>([])
const questions = ref<QuestionListItem[]>([])
const activeCategoryId = ref('')
const difficulty = ref<number | undefined>()
const type = ref<number | undefined>()
const sort = ref<'default' | 'latest'>('default')
const pageNo = ref(1)
const total = ref(0)
const loading = ref(false)
const loadingMore = ref(false)
const finished = ref(false)
const error = ref('')
const showFilter = ref(false)
const draftDifficulty = ref<number | undefined>()
const draftType = ref<number | undefined>()
const showBackTop = ref(false)

const hasFilter = computed(() => difficulty.value !== undefined || type.value !== undefined)
const loadMoreText = computed(() => {
  if (loadingMore.value) {
    return '加载中…'
  }
  if (finished.value && questions.value.length > 0) {
    return '没有更多了'
  }
  return ''
})

async function loadCategories(): Promise<void> {
  try {
    categories.value = await listCategories('all')
  } catch {
    categories.value = []
  }
}

async function loadQuestions(reset: boolean): Promise<void> {
  if (reset) {
    pageNo.value = 1
    finished.value = false
    loading.value = true
    error.value = ''
  } else {
    if (finished.value || loadingMore.value) {
      return
    }
    loadingMore.value = true
  }
  try {
    const result = await pageQuestions({
      pageNo: pageNo.value,
      pageSize: APP_CONFIG.pageSize,
      categoryId: activeCategoryId.value || undefined,
      difficulty: difficulty.value,
      type: type.value,
      sort: sort.value,
    })
    questions.value = reset ? result.records : [...questions.value, ...result.records]
    total.value = result.total
    pageNo.value += 1
    finished.value = questions.value.length >= result.total || result.records.length === 0
  } catch (exception) {
    if (reset) {
      error.value = exception instanceof Error ? exception.message : '题库加载失败'
    } else {
      toast(exception instanceof Error ? exception.message : '加载更多失败')
    }
  } finally {
    loading.value = false
    loadingMore.value = false
    uni.stopPullDownRefresh()
  }
}

function selectCategory(categoryId: string): void {
  if (activeCategoryId.value === categoryId) {
    return
  }
  activeCategoryId.value = categoryId
  loadQuestions(true)
}

function openFilter(): void {
  draftDifficulty.value = difficulty.value
  draftType.value = type.value
  showFilter.value = true
}

function applyFilter(): void {
  difficulty.value = draftDifficulty.value
  type.value = draftType.value
  showFilter.value = false
  loadQuestions(true)
}

function clearFilter(): void {
  difficulty.value = undefined
  type.value = undefined
  draftDifficulty.value = undefined
  draftType.value = undefined
  showFilter.value = false
  loadQuestions(true)
}

function toggleSort(): void {
  sort.value = sort.value === 'default' ? 'latest' : 'default'
  loadQuestions(true)
}

function goSearch(): void {
  navigate('/pages/search/index')
}

function goDetail(item: QuestionListItem): void {
  navigate(`/pages/question/detail?id=${encodeURIComponent(item.id)}`)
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

onLoad((query) => {
  const categoryId = (query?.categoryId as string | undefined) ?? ''
  activeCategoryId.value = categoryId
  loadCategories()
  loadQuestions(true)
})

onShow(() => {
  const pending = takeTabQuery('/pages/question/list')
  if (pending.categoryId && pending.categoryId !== activeCategoryId.value) {
    activeCategoryId.value = pending.categoryId
    loadQuestions(true)
  }
  syncBackTop()
})
onPageScroll(({ scrollTop }) => {
  const visible = scrollTop > BACK_TOP_THRESHOLD
  if (visible !== showBackTop.value) {
    showBackTop.value = visible
  }
})
onPullDownRefresh(() => loadQuestions(true))
onReachBottom(() => loadQuestions(false))
</script>

<style scoped lang="scss">
.searchbar__label {
  margin-left: 12rpx;
  color: $app-muted;
  font-size: 26rpx;
}

.chip-scroll {
  width: 100%;
}

.chip-row {
  display: inline-flex;
  align-items: center;
  padding-bottom: 8rpx;
}

.filter-line {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.sort-text {
  color: $app-primary;
  font-size: 24rpx;
}

.state-text {
  padding: 64rpx 0;
  text-align: center;
  color: $app-muted;
  font-size: 26rpx;
}

.q-list {
  margin-top: 18rpx;
}

.load-more {
  padding: 28rpx 0 12rpx;
  text-align: center;
  color: $app-muted;
  font-size: 24rpx;
}

.back-top {
  position: fixed;
  right: 34rpx;
  bottom: calc(150rpx + env(safe-area-inset-bottom));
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

.sheet {
  position: fixed;
  inset: 0;
  z-index: 90;
  background: rgba(20, 34, 38, 0.46);
  display: flex;
  align-items: flex-end;
}

.sheet__panel {
  width: 100%;
  background: #ffffff;
  border-radius: 28rpx 28rpx 0 0;
  padding: 20rpx 32rpx calc(32rpx + env(safe-area-inset-bottom));
}

.sheet__handle {
  width: 72rpx;
  height: 8rpx;
  border-radius: 8rpx;
  background: #d8e1e2;
  margin: 0 auto 24rpx;
}

.sheet__title {
  display: block;
  font-size: 34rpx;
  font-weight: 600;
}

.sheet__label {
  display: block;
  margin-top: 26rpx;
  color: $app-muted;
  font-size: 24rpx;
}

.sheet__chips {
  display: flex;
  flex-wrap: wrap;
  margin-top: 12rpx;
}

.sheet__chips .chip {
  margin: 0 12rpx 12rpx 0;
}

.sheet__actions {
  display: flex;
  margin-top: 28rpx;
}

.sheet__ghost,
.sheet__primary {
  flex: 1;
  height: 84rpx;
  line-height: 84rpx;
  border-radius: 999rpx;
  font-size: 28rpx;
}

.sheet__ghost {
  background: #f4f6f6;
  color: $app-muted;
  margin-right: 16rpx;
}

.sheet__primary {
  background: $app-primary;
  color: #ffffff;
}
</style>
