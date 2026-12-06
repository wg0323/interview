<template>
  <view v-if="loading" class="page">
    <text class="state-text">加载中…</text>
  </view>

  <EmptyState
    v-else-if="error"
    title="题目加载失败"
    :description="error"
    action-text="重新加载"
    @action="load"
  />

  <view v-else-if="detail" class="page">
    <view class="q-meta">
      <text class="tag tag--primary">{{ detail.categoryName }}</text>
      <text v-for="tag in detail.tags" :key="tag.id" class="tag tag--neutral">{{ tag.name }}</text>
      <text class="tag" :class="difficultyClass(detail.difficulty)">
        {{ difficultyLabel(detail.difficulty) }}
      </text>
      <text class="tag tag--neutral">{{ typeLabel(detail.type) }}</text>
    </view>

    <text class="q-title">{{ detail.title }}</text>
    <text class="meta-line">更新于 {{ detail.updateTime }} · 答案可纠错</text>

    <view class="section">
      <view class="section-head">
        <text class="section-title">参考答案</text>
        <text class="tag tag--neutral">非唯一标准答案</text>
      </view>
      <MarkdownRenderer :markdown="detail.answerMd" :first-screen-only="true" />
    </view>

    <view class="row mt-24">
      <button class="action-btn" @tap="scrollToComments">纠错 / 补充</button>
      <button class="action-btn" open-type="share">分享题目</button>
    </view>

    <view id="comments" class="section">
      <view class="section-head">
        <text class="section-title">纠错 / 补充</text>
      </view>
      <EmptyState
        title="纠错与评论将在 M3 开放"
        description="当前可查看参考答案；纠错、补充与评论会在 M3 上线。"
      />
    </view>

    <text class="footnote">答案来自公开题库整理，仅用于非商业公益展示，仅供参考。</text>
  </view>
</template>

<script setup lang="ts">
import { getQuestionDetail } from '@/api/question.api'
import EmptyState from '@/components/EmptyState/EmptyState.vue'
import MarkdownRenderer from '@/components/MarkdownRenderer/MarkdownRenderer.vue'
import type { QuestionDetail } from '@/types/api'
import { difficultyClass, difficultyLabel, typeLabel } from '@/utils/format'
import { onLoad, onShareAppMessage } from '@dcloudio/uni-app'
import { ref } from 'vue'

const detail = ref<QuestionDetail | null>(null)
const loading = ref(true)
const error = ref('')
const questionId = ref('')

async function load(): Promise<void> {
  if (!questionId.value) {
    error.value = '缺少题目 ID'
    loading.value = false
    return
  }
  loading.value = true
  error.value = ''
  try {
    detail.value = await getQuestionDetail(questionId.value)
  } catch (exception) {
    error.value = exception instanceof Error ? exception.message : '题目加载失败'
  } finally {
    loading.value = false
  }
}

function scrollToComments(): void {
  uni.pageScrollTo({
    selector: '#comments',
    duration: 300,
  })
}

onLoad((query) => {
  questionId.value = (query?.id as string | undefined) ?? ''
  load()
})

onShareAppMessage(() => ({
  title: detail.value?.title ?? 'Java 面试题库',
  path: `/pages/question/detail?id=${encodeURIComponent(questionId.value)}`,
}))
</script>

<style scoped lang="scss">
.state-text {
  padding: 96rpx 0;
  text-align: center;
  color: $app-muted;
  font-size: 26rpx;
}

.q-meta {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
}

.q-meta .tag {
  margin-bottom: 8rpx;
}

.q-title {
  display: block;
  margin-top: 14rpx;
  font-size: 40rpx;
  line-height: 1.45;
  font-weight: 700;
  color: $app-text;
}

.meta-line {
  display: block;
  margin-top: 8rpx;
  color: $app-muted;
  font-size: 24rpx;
}

.action-btn {
  flex: 1;
  height: 76rpx;
  line-height: 76rpx;
  border-radius: 999rpx;
  background: #ffffff;
  color: $app-primary;
  font-size: 26rpx;
  border: 1rpx solid $app-border;
}

.action-btn + .action-btn {
  margin-left: 16rpx;
}

.footnote {
  display: block;
  margin-top: 24rpx;
  color: #9aabae;
  font-size: 22rpx;
  line-height: 1.6;
}
</style>
