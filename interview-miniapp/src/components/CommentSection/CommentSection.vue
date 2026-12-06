<template>
  <view class="comment-section">
    <view class="section-head">
      <text class="section-title">{{ showCorrection ? '纠错 / 补充' : '评论' }}</text>
      <text class="hint">{{ total }} 条</text>
    </view>

    <text v-if="loading" class="hint">加载中…</text>
    <text v-else-if="error" class="hint">{{ error }}</text>
    <text v-else-if="comments.length === 0" class="hint">
      {{ showCorrection ? '还没有纠错或补充，来写下第一条。' : '还没有评论，来聊两句。' }}
    </text>
    <view v-else class="comment-list">
      <view v-for="item in comments" :key="item.id" class="comment">
        <view class="comment__head">
          <image
            class="comment__avatar"
            :src="item.avatarUrl || '/static/avatar-default.png'"
            mode="aspectFill"
          />
          <text class="comment__name">{{ item.authorName }}</text>
          <text class="comment__time">{{ item.createTime }}</text>
        </view>
        <view class="comment__tags">
          <text v-if="showCorrection && item.correctionType" class="tag tag--neutral">
            {{ correctionLabel(item.correctionType) }}
          </text>
          <text v-if="showCorrection && item.correctionStatus === 1" class="tag tag--success">
            已修正
          </text>
          <text v-else-if="showCorrection && item.correctionStatus === 2" class="tag tag--danger">
            不采纳
          </text>
          <text v-if="item.risk" class="tag tag--danger">风险提示</text>
        </view>
        <text class="comment__content">{{ item.content }}</text>
        <view class="comment__ops">
          <text class="link-more" @tap="startReply(item)">回复</text>
          <text v-if="!isOwn(item)" class="link-more" @tap="openReport(item)">举报</text>
          <text v-if="isOwn(item)" class="link-more link-more--danger" @tap="removeComment(item)">
            删除
          </text>
        </view>

        <view v-if="item.replies.length" class="reply-list">
          <view v-for="reply in item.replies" :key="reply.id" class="reply">
            <text class="reply__name">{{ reply.authorName }}：</text>
            <text class="reply__content">{{ reply.content }}</text>
            <text v-if="isOwn(reply)" class="link-more link-more--danger" @tap="removeComment(reply)">
              删除
            </text>
          </view>
        </view>
      </view>
    </view>

    <view class="comment-form">
      <view v-if="replyTo" class="reply-hint">
        <text>回复 {{ replyTo.name }}</text>
        <text class="link-more" @tap="cancelReply">取消</text>
      </view>
      <view v-else-if="showCorrection" class="type-row">
        <text class="type-label">纠错类型</text>
        <view class="chip-row">
          <text
            v-for="item in correctionTypes"
            :key="item.value"
            class="chip"
            :class="{ 'chip--active': correctionType === item.value }"
            @tap="correctionType = item.value"
          >
            {{ item.label }}
          </text>
        </view>
      </view>
      <textarea
        v-model="text"
        class="comment-input"
        maxlength="1000"
        :placeholder="replyTo ? '写下你的回复…' : placeholder"
      />
      <button class="primary-btn" :disabled="submitting" @tap="submit">
        {{ submitting ? '提交中…' : replyTo ? '发布回复' : '发布' }}
      </button>
    </view>

    <BindPhoneModal v-model:visible="showBind" @bound="onBound" />
    <ReportModal
      v-model:visible="reportVisible"
      :target-type="2"
      :target-id="reportTargetId"
    />
  </view>
</template>

<script setup lang="ts">
import { createComment, deleteComment, listComments } from '@/api/comment.api'
import { getProfile } from '@/api/user.api'
import BindPhoneModal from '@/components/BindPhoneModal/BindPhoneModal.vue'
import ReportModal from '@/components/ReportModal/ReportModal.vue'
import { useUserStore } from '@/store/user'
import type { CommentItem } from '@/types/api'
import { ensureLogin } from '@/utils/auth'
import { toast } from '@/utils/uni'
import { ref, watch } from 'vue'

const correctionTypes = [
  { value: 1, label: '答案错误' },
  { value: 2, label: '内容过时' },
  { value: 3, label: '补充' },
  { value: 4, label: '其他' },
]

const props = withDefaults(
  defineProps<{
    targetType: number
    targetId: string
    showCorrection?: boolean
  }>(),
  {
    showCorrection: false,
  },
)

const userStore = useUserStore()
const comments = ref<CommentItem[]>([])
const total = ref(0)
const loading = ref(true)
const error = ref('')
const text = ref('')
const correctionType = ref(1)
const replyTo = ref<{ id: string; name: string } | null>(null)
const submitting = ref(false)
const showBind = ref(false)
const pendingSubmit = ref(false)
const reportVisible = ref(false)
const reportTargetId = ref('')

const placeholder = props.showCorrection
  ? '写下你的纠错、补充或评论…'
  : '写下你的评论…'

watch(
  () => props.targetId,
  () => {
    load()
  },
  { immediate: true },
)

async function load(): Promise<void> {
  if (!props.targetId) {
    loading.value = false
    return
  }
  loading.value = true
  error.value = ''
  try {
    const page = await listComments(props.targetType, props.targetId, 1, 50)
    comments.value = page.records
    total.value = page.total
  } catch (exception) {
    error.value = exception instanceof Error ? exception.message : '评论加载失败'
  } finally {
    loading.value = false
  }
}

function correctionLabel(value?: number): string {
  return correctionTypes.find((item) => item.value === value)?.label ?? ''
}

function isOwn(item: CommentItem): boolean {
  return Boolean(userStore.user && userStore.user.id === item.userId)
}

function startReply(item: CommentItem): void {
  replyTo.value = { id: item.id, name: item.authorName }
}

function cancelReply(): void {
  replyTo.value = null
}

function openReport(item: CommentItem): void {
  reportTargetId.value = item.id
  reportVisible.value = true
}

async function submit(): Promise<void> {
  if (submitting.value) {
    return
  }
  const content = text.value.trim()
  if (!content) {
    toast('请输入内容')
    return
  }
  try {
    await ensureLogin()
  } catch {
    toast('登录失败，请重试')
    return
  }
  if (!userStore.user?.phoneBound) {
    pendingSubmit.value = true
    showBind.value = true
    return
  }
  submitting.value = true
  try {
    await createComment({
      targetType: props.targetType,
      targetId: props.targetId,
      content,
      ...(replyTo.value ? { parentId: replyTo.value.id } : {}),
      ...(!replyTo.value && props.showCorrection
        ? { correctionType: correctionType.value }
        : {}),
    })
    text.value = ''
    replyTo.value = null
    toast('已发布', 'success')
    await load()
  } catch (exception) {
    toast(exception instanceof Error ? exception.message : '发布失败')
  } finally {
    submitting.value = false
  }
}

async function onBound(): Promise<void> {
  pendingSubmit.value = false
  try {
    userStore.setUser(await getProfile())
  } catch {
    // 资料刷新失败时仍尝试提交
  }
  submit()
}

function removeComment(item: CommentItem): void {
  uni.showModal({
    title: '删除评论',
    content: '删除后不可恢复；删除一级评论时其下回复一并隐藏。',
    success: (result) => {
      if (result.confirm) {
        confirmRemove(item)
      }
    },
  })
}

async function confirmRemove(item: CommentItem): Promise<void> {
  try {
    await deleteComment(item.id)
    toast('已删除', 'success')
    await load()
  } catch (exception) {
    toast(exception instanceof Error ? exception.message : '删除失败')
  }
}
</script>

<style scoped lang="scss">
.comment-section {
  width: 100%;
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

.hint {
  display: block;
  color: $app-muted;
  font-size: 24rpx;
  line-height: 1.7;
}

.comment-list {
  margin-top: 8rpx;
}

.comment {
  padding: 20rpx 0;
}

.comment + .comment {
  border-top: 1rpx solid $app-border;
}

.comment__head {
  display: flex;
  align-items: center;
}

.comment__avatar {
  width: 52rpx;
  height: 52rpx;
  border-radius: 50%;
  margin-right: 12rpx;
  background: #eef2f2;
}

.comment__name {
  font-size: 26rpx;
  color: $app-text;
  font-weight: 600;
}

.comment__time {
  margin-left: auto;
  color: $app-muted;
  font-size: 22rpx;
}

.comment__tags {
  display: flex;
  flex-wrap: wrap;
  margin-top: 10rpx;
}

.comment__tags .tag {
  margin: 0 10rpx 8rpx 0;
}

.comment__content {
  display: block;
  margin-top: 8rpx;
  color: $app-text;
  font-size: 26rpx;
  line-height: 1.7;
}

.comment__ops {
  display: flex;
  margin-top: 8rpx;
}

.link-more {
  color: $app-primary;
  font-size: 24rpx;
}

.link-more + .link-more {
  margin-left: 24rpx;
}

.link-more--danger {
  color: $app-accent;
}

.reply-list {
  margin-top: 12rpx;
  padding: 12rpx 16rpx;
  border-radius: 14rpx;
  background: #f7f9f9;
}

.reply {
  font-size: 24rpx;
  color: $app-text;
  line-height: 1.6;
}

.reply + .reply {
  margin-top: 8rpx;
}

.reply__name {
  color: $app-primary;
}

.reply__content {
  color: $app-text;
}

.reply .link-more {
  margin-left: 12rpx;
  font-size: 22rpx;
}

.comment-form {
  margin-top: 16rpx;
}

.type-label {
  color: $app-muted;
  font-size: 24rpx;
}

.chip-row {
  display: flex;
  flex-wrap: wrap;
  margin-top: 8rpx;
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

.comment-input {
  width: 100%;
  height: 160rpx;
  margin-top: 12rpx;
  padding: 16rpx 18rpx;
  border-radius: 14rpx;
  background: #f7f9f9;
  border: 1rpx solid $app-border;
  font-size: 26rpx;
  line-height: 1.6;
}

.reply-hint {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12rpx 16rpx;
  border-radius: 12rpx;
  background: #eef6f6;
  color: $app-primary;
  font-size: 24rpx;
}

.primary-btn {
  width: 100%;
  height: 84rpx;
  line-height: 84rpx;
  margin-top: 16rpx;
  border-radius: 999rpx;
  background: $app-primary;
  color: #ffffff;
  font-size: 28rpx;
}

.primary-btn[disabled] {
  opacity: 0.6;
}
</style>
