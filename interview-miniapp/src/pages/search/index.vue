<template>
  <view class="page">
    <view class="search-head">
      <view class="search-box">
        <up-icon name="search" size="18" color="#7a8f94" />
        <input
          v-model="keyword"
          class="search-box__input"
          type="text"
          confirm-type="search"
          placeholder="搜题目、答案或面经"
          placeholder-class="search-box__placeholder"
          @confirm="onSearch()"
        />
        <text v-if="keyword" class="search-box__clear" @tap="keyword = ''">×</text>
      </view>
      <text class="search-head__cancel" @tap="cancel">{{ searched ? '重置' : '取消' }}</text>
    </view>

    <view v-if="searched" class="tabs">
      <view class="tab" :class="{ 'tab--active': activeTab === 'question' }" @tap="switchTab('question')">
        <text>题目</text>
        <text class="tab__count">{{ questionState.total }}</text>
      </view>
      <view class="tab" :class="{ 'tab--active': activeTab === 'experience' }" @tap="switchTab('experience')">
        <text>面经</text>
        <text class="tab__count">{{ experienceState.total }}</text>
      </view>
    </view>

    <view v-if="!searched" class="section">
      <text class="section-title">试试搜索</text>
      <view class="chip-row mt-16">
        <view v-for="item in recommended" :key="item" class="chip" @tap="onSearch(item)">
          {{ item }}
        </view>
      </view>
      <text class="hint mt-16">支持题目、参考答案与面经；命中内容会高亮显示。</text>
    </view>

    <view v-else-if="loading" class="state-text">搜索中…</view>
    <EmptyState
      v-else-if="error"
      title="搜索暂不可用"
      :description="error"
      action-text="重新搜索"
      @action="onSearch()"
    />
    <EmptyState
      v-else-if="currentTotal === 0"
      title="没有找到相关结果"
      description="换个关键词试试，或浏览题库分类。"
      action-text="浏览题库"
      @action="goQuestions"
    />

    <view v-else class="results">
      <template v-if="activeTab === 'question'">
        <view
          v-for="item in questionState.records"
          :key="item.id"
          class="result"
          hover-class="result--hover"
          @tap="goQuestion(item)"
        >
          <text class="result__title">
            <HighlightText :text="item.highlightTitle || item.title" />
          </text>
          <text v-if="item.snippet" class="result__snippet">
            <HighlightText :text="item.snippet" />
          </text>
          <view class="result__meta">
            <text class="tag tag--primary">{{ item.categoryName }}</text>
            <text v-for="tag in item.tags.slice(0, 2)" :key="tag" class="tag tag--neutral">
              {{ tag }}
            </text>
            <text class="tag" :class="difficultyClass(item.difficulty)">
              {{ difficultyLabel(item.difficulty) }}
            </text>
          </view>
        </view>
      </template>

      <template v-else>
        <EmptyState
          v-if="experienceState.records.length === 0"
          title="暂无面经结果"
          description="面经内容将在 M3 开放；当前可先搜索题目。"
          action-text="看题目结果"
          @action="switchTab('question')"
        />
        <view
          v-for="item in experienceState.records"
          :key="item.id"
          class="result"
          hover-class="result--hover"
          @tap="goExperience(item)"
        >
          <text class="result__title">
            <HighlightText :text="item.highlightTitle || item.title" />
          </text>
          <text v-if="item.snippet" class="result__snippet">
            <HighlightText :text="item.snippet" />
          </text>
          <view class="result__meta">
            <text class="tag tag--primary">{{ item.company }}</text>
            <text class="tag tag--neutral">{{ item.role }}</text>
            <text class="tag tag--warn">{{ item.result }}</text>
          </view>
        </view>
      </template>
    </view>

    <view v-if="searched && !loading && loadMoreText" class="load-more">{{ loadMoreText }}</view>
  </view>
</template>

<script setup lang="ts">
import { searchExperiences, searchQuestions } from '@/api/search.api'
import EmptyState from '@/components/EmptyState/EmptyState.vue'
import HighlightText from '@/components/MarkdownRenderer/HighlightText.vue'
import { APP_CONFIG } from '@/config'
import type { SearchExperienceItem, SearchQuestionItem } from '@/types/api'
import { difficultyClass, difficultyLabel } from '@/utils/format'
import { navigate, switchTab as switchTabPage, toast } from '@/utils/uni'
import { onReachBottom } from '@dcloudio/uni-app'
import { computed, reactive, ref } from 'vue'

type TabKey = 'question' | 'experience'

interface TabState<T> {
  total: number
  pageNo: number
  records: T[]
  finished: boolean
}

const keyword = ref('')
const submittedKeyword = ref('')
const activeTab = ref<TabKey>('question')
const loading = ref(false)
const loadingMore = ref(false)
const error = ref('')
const searched = ref(false)
const recommended = ['线程池', 'JVM', 'MySQL', 'Redis', 'Spring']

const questionState = reactive<TabState<SearchQuestionItem>>({
  total: 0,
  pageNo: 1,
  records: [],
  finished: false,
})

const experienceState = reactive<TabState<SearchExperienceItem>>({
  total: 0,
  pageNo: 1,
  records: [],
  finished: false,
})

const currentTotal = computed(() =>
  activeTab.value === 'question' ? questionState.total : experienceState.total,
)

const loadMoreText = computed(() => {
  if (loadingMore.value) {
    return '加载中…'
  }
  if (activeTab.value === 'question' && questionState.finished && questionState.records.length > 0) {
    return '没有更多了'
  }
  if (
    activeTab.value === 'experience' &&
    experienceState.finished &&
    experienceState.records.length > 0
  ) {
    return '没有更多了'
  }
  return ''
})

function resetState(): void {
  questionState.total = 0
  questionState.pageNo = 1
  questionState.records = []
  questionState.finished = false
  experienceState.total = 0
  experienceState.pageNo = 1
  experienceState.records = []
  experienceState.finished = false
}

async function loadAll(): Promise<void> {
  const value = submittedKeyword.value
  loading.value = true
  error.value = ''
  resetState()
  try {
    const [questionResult, experienceResult] = await Promise.all([
      searchQuestions(value, 1, APP_CONFIG.pageSize),
      searchExperiences(value, 1, APP_CONFIG.pageSize),
    ])
    questionState.total = questionResult.total
    questionState.records = questionResult.records
    questionState.pageNo = 2
    questionState.finished = questionResult.records.length >= questionResult.total
    experienceState.total = experienceResult.total
    experienceState.records = experienceResult.records
    experienceState.pageNo = 2
    experienceState.finished = experienceResult.records.length >= experienceResult.total
  } catch (exception) {
    error.value = exception instanceof Error ? exception.message : '搜索暂不可用'
  } finally {
    loading.value = false
  }
}

function onSearch(value?: string): void {
  if (typeof value === 'string') {
    keyword.value = value
  }
  const trimmed = keyword.value.trim()
  if (!trimmed) {
    toast('请输入搜索关键词')
    return
  }
  submittedKeyword.value = trimmed
  searched.value = true
  activeTab.value = 'question'
  loadAll()
}

async function loadMore(): Promise<void> {
  if (!searched.value || loading.value || loadingMore.value) {
    return
  }
  const state = activeTab.value === 'question' ? questionState : experienceState
  if (state.finished) {
    return
  }
  loadingMore.value = true
  try {
    if (activeTab.value === 'question') {
      const result = await searchQuestions(
        submittedKeyword.value,
        questionState.pageNo,
        APP_CONFIG.pageSize,
      )
      questionState.records = [...questionState.records, ...result.records]
      questionState.total = result.total
      questionState.pageNo += 1
      questionState.finished =
        questionState.records.length >= result.total || result.records.length === 0
    } else {
      const result = await searchExperiences(
        submittedKeyword.value,
        experienceState.pageNo,
        APP_CONFIG.pageSize,
      )
      experienceState.records = [...experienceState.records, ...result.records]
      experienceState.total = result.total
      experienceState.pageNo += 1
      experienceState.finished =
        experienceState.records.length >= result.total || result.records.length === 0
    }
  } catch (exception) {
    toast(exception instanceof Error ? exception.message : '加载更多失败')
  } finally {
    loadingMore.value = false
  }
}

function switchTab(tab: TabKey): void {
  activeTab.value = tab
}

function cancel(): void {
  if (searched.value) {
    keyword.value = ''
    submittedKeyword.value = ''
    searched.value = false
    error.value = ''
    resetState()
    return
  }
  uni.navigateBack()
}

function goQuestion(item: SearchQuestionItem): void {
  navigate(`/pages/question/detail?id=${encodeURIComponent(item.id)}`)
}

function goExperience(item: SearchExperienceItem): void {
  navigate(`/pages/experience/detail?id=${encodeURIComponent(item.id)}`)
}

function goQuestions(): void {
  switchTabPage('/pages/question/list')
}

onReachBottom(loadMore)
</script>

<style scoped lang="scss">
.search-head {
  display: flex;
  align-items: center;
}

.search-box {
  flex: 1;
  display: flex;
  align-items: center;
  height: 76rpx;
  padding: 0 22rpx;
  border-radius: 999rpx;
  background: #ffffff;
  border: 1rpx solid $app-border;
}

.search-box__input {
  flex: 1;
  margin-left: 12rpx;
  font-size: 26rpx;
  color: $app-text;
}

.search-box__placeholder {
  color: #a5b3b6;
}

.search-box__clear {
  padding: 0 8rpx;
  color: $app-muted;
  font-size: 34rpx;
  line-height: 1;
}

.search-head__cancel {
  margin-left: 18rpx;
  color: $app-primary;
  font-size: 26rpx;
}

.tabs {
  display: flex;
  margin-top: 22rpx;
  border-bottom: 1rpx solid $app-border;
}

.tab {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 18rpx 0;
  color: $app-muted;
  font-size: 28rpx;
}

.tab--active {
  color: $app-primary;
  font-weight: 600;
  border-bottom: 4rpx solid $app-primary;
}

.tab__count {
  margin-left: 8rpx;
  font-size: 22rpx;
}

.section-title {
  display: block;
  font-size: 30rpx;
  font-weight: 600;
}

.hint {
  display: block;
  color: $app-muted;
  font-size: 24rpx;
}

.state-text {
  padding: 80rpx 0;
  text-align: center;
  color: $app-muted;
  font-size: 26rpx;
}

.results {
  margin-top: 10rpx;
}

.result {
  padding: 24rpx 0;
  border-bottom: 1rpx solid $app-border;
}

.result--hover {
  background: #fafcfc;
}

.result__title {
  display: block;
  font-size: 30rpx;
  font-weight: 600;
  line-height: 1.5;
  color: $app-text;
}

.result__snippet {
  display: block;
  margin-top: 8rpx;
  color: #5e7075;
  font-size: 26rpx;
  line-height: 1.6;
}

.result__meta {
  display: flex;
  flex-wrap: wrap;
  margin-top: 12rpx;
}

.result__meta .tag {
  margin-bottom: 6rpx;
}

.load-more {
  padding: 28rpx 0;
  text-align: center;
  color: $app-muted;
  font-size: 24rpx;
}
</style>
