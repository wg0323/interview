<template>
  <view v-if="loading" class="page state-text">加载中…</view>
  <view v-else-if="missing" class="page">
    <EmptyState
      title="面经不存在或已下架"
      description="该面经可能已被删除或下架。"
      action-text="返回面经列表"
      @action="backToList"
    />
  </view>
  <view v-else-if="error" class="page">
    <EmptyState
      title="面经加载失败"
      :description="error"
      action-text="重新加载"
      @action="load"
    />
  </view>
  <view v-else-if="detail" class="page">
    <view class="card">
      <view class="head">
        <image
          class="head__avatar"
          :src="detail.avatarUrl || '/static/avatar-default.png'"
          mode="aspectFill"
        />
        <text class="head__name">{{ detail.authorName }}</text>
        <text class="head__meta">{{ detail.interviewDate }} · {{ detail.round }}</text>
        <text class="tag" :class="resultClass">{{ detail.result }}</text>
      </view>
      <text class="company">{{ detail.company }} · {{ detail.role }}</text>
      <text class="content">{{ detail.content }}</text>
      <view v-if="detail.tags.length" class="tag-row">
        <text v-for="tag in detail.tags" :key="tag.id" class="tag tag--soft">{{ tag.name }}</text>
      </view>
    </view>

    <view v-if="detail.questions.length" class="card mt-16">
      <text class="section-title">引用题目</text>
      <view
        v-for="question in detail.questions"
        :key="question.questionId || question.supplementId"
        class="q-row"
        @tap="openQuestion(question)"
      >
        <text class="q-row__title">{{ question.title }}</text>
        <text v-if="question.pending" class="badge">待入库</text>
        <up-icon name="arrow-right" size="14" color="#9aabae" />
      </view>
    </view>

    <view class="section mt-16">
      <CommentSection :target-type="2" :target-id="experienceId" />
    </view>

    <view class="actions mt-16">
      <button
        class="action-btn"
        :class="{ 'action-btn--active': detail.liked }"
        :disabled="liking"
        @tap="toggleLike"
      >
        赞 {{ detail.likeCount }}
      </button>
      <button class="action-btn" open-type="share">分享</button>
      <button v-if="!detail.own" class="action-btn" @tap="showReport = true">举报</button>
      <button v-if="detail.own" class="action-btn action-btn--danger" @tap="remove">
        删除
      </button>
    </view>
    <text class="note">已发布面经不可编辑，删除后可重新发布。</text>

    <ReportModal
      v-model:visible="showReport"
      :target-type="1"
      :target-id="experienceId"
    />
  </view>
</template>

<script setup lang="ts">
import { deleteExperience, getExperienceDetail, likeExperience, unlikeExperience } from '@/api/experience.api'
import CommentSection from '@/components/CommentSection/CommentSection.vue'
import EmptyState from '@/components/EmptyState/EmptyState.vue'
import ReportModal from '@/components/ReportModal/ReportModal.vue'
import type { ExperienceDetail, ExperienceQuestion } from '@/types/api'
import { ensureLogin } from '@/utils/auth'
import { ApiError } from '@/utils/request'
import { back, navigate, switchTab, toast } from '@/utils/uni'
import { onLoad, onShareAppMessage } from '@dcloudio/uni-app'
import { computed, ref } from 'vue'

const experienceId = ref('')
const detail = ref<ExperienceDetail | null>(null)
const loading = ref(true)
const missing = ref(false)
const error = ref('')
const liking = ref(false)
const showReport = ref(false)

const resultClass = computed(() => {
  if (detail.value?.result === '通过') {
    return 'tag--success'
  }
  if (detail.value?.result === '未通过') {
    return 'tag--danger'
  }
  return 'tag--warn'
})

async function load(): Promise<void> {
  if (!experienceId.value) {
    error.value = '缺少面经 ID'
    loading.value = false
    return
  }
  loading.value = true
  error.value = ''
  missing.value = false
  try {
    detail.value = await getExperienceDetail(experienceId.value)
  } catch (exception) {
    if (exception instanceof ApiError && exception.code === 40400) {
      missing.value = true
    } else {
      error.value = exception instanceof Error ? exception.message : '面经加载失败'
    }
  } finally {
    loading.value = false
  }
}

async function toggleLike(): Promise<void> {
  if (!detail.value || liking.value) {
    return
  }
  try {
    await ensureLogin()
  } catch {
    toast('请先登录')
    return
  }
  liking.value = true
  try {
    const result = detail.value.liked
      ? await unlikeExperience(experienceId.value)
      : await likeExperience(experienceId.value)
    detail.value.liked = result.liked
    detail.value.likeCount = result.likeCount
  } catch (exception) {
    toast(exception instanceof Error ? exception.message : '操作失败')
  } finally {
    liking.value = false
  }
}

function openQuestion(question: ExperienceQuestion): void {
  if (question.pending || !question.questionId) {
    toast('该题尚未入库，暂不可查看')
    return
  }
  navigate(`/pages/question/detail?id=${encodeURIComponent(question.questionId)}`)
}

function remove(): void {
  uni.showModal({
    title: '删除面经',
    content: '删除后不可恢复，评论与点赞一并隐藏。',
    success: (result) => {
      if (result.confirm) {
        confirmRemove()
      }
    },
  })
}

async function confirmRemove(): Promise<void> {
  try {
    await deleteExperience(experienceId.value)
    toast('已删除', 'success')
    setTimeout(back, 400)
  } catch (exception) {
    toast(exception instanceof Error ? exception.message : '删除失败')
  }
}

function backToList(): void {
  switchTab('/pages/experience/list')
}

onLoad((query) => {
  experienceId.value = typeof query?.id === 'string' ? query.id : ''
  load()
})

onShareAppMessage(() => ({
  title: detail.value ? `${detail.value.company} · ${detail.value.role} 面经` : 'Java 面试面经',
  path: `/pages/experience/detail?id=${encodeURIComponent(experienceId.value)}`,
}))
</script>

<style scoped lang="scss">
.state-text {
  padding: 64rpx 0;
  text-align: center;
  color: $app-muted;
  font-size: 26rpx;
}

.head {
  display: flex;
  align-items: center;
}

.head__avatar {
  width: 72rpx;
  height: 72rpx;
  border-radius: 50%;
  margin-right: 16rpx;
  background: #eef2f2;
}

.head__name {
  font-size: 28rpx;
  font-weight: 600;
  color: $app-text;
}

.head__meta {
  margin-left: 12rpx;
  color: $app-muted;
  font-size: 22rpx;
}

.head .tag {
  margin-left: auto;
}

.company {
  display: block;
  margin-top: 20rpx;
  font-size: 32rpx;
  font-weight: 600;
}

.content {
  display: block;
  margin-top: 12rpx;
  color: $app-text;
  font-size: 28rpx;
  line-height: 1.8;
  white-space: pre-wrap;
}

.tag-row {
  display: flex;
  flex-wrap: wrap;
  margin-top: 16rpx;
}

.tag-row .tag {
  margin: 0 12rpx 12rpx 0;
}

.tag--soft {
  background: #eef6f6;
  color: $app-primary;
}

.section-title {
  display: block;
  font-size: 30rpx;
  font-weight: 600;
}

.q-row {
  display: flex;
  align-items: center;
  padding: 20rpx 0;
}

.q-row + .q-row {
  border-top: 1rpx solid $app-border;
}

.q-row__title {
  flex: 1;
  color: $app-text;
  font-size: 26rpx;
  line-height: 1.5;
  margin-right: 12rpx;
}

.badge {
  margin-right: 8rpx;
  padding: 2rpx 12rpx;
  border-radius: 999rpx;
  background: #f6ebe7;
  color: $app-accent;
  font-size: 20rpx;
}

.actions {
  display: flex;
}

.action-btn {
  flex: 1;
  height: 84rpx;
  line-height: 84rpx;
  padding: 0;
  margin: 0;
  border-radius: 999rpx;
  background: #ffffff;
  color: $app-primary;
  font-size: 26rpx;
  border: 1rpx solid $app-border;
}

.action-btn + .action-btn {
  margin-left: 16rpx;
}

.action-btn--active {
  background: $app-primary-soft;
  border-color: $app-primary;
}

.action-btn--danger {
  color: $app-accent;
  border-color: #f0d4cb;
}

.note {
  display: block;
  margin-top: 20rpx;
  color: $app-muted;
  font-size: 22rpx;
  line-height: 1.6;
}
</style>
