<template>
  <view class="exp-card" hover-class="exp-card--hover" @tap="emit('tap', item)">
    <view class="exp-card__head">
      <image class="exp-card__avatar" :src="item.avatarUrl || '/static/avatar-default.png'" mode="aspectFill" />
      <text class="exp-card__name">{{ item.authorName }}</text>
      <text class="exp-card__meta">{{ item.interviewDate }} · {{ item.round }}</text>
      <text class="tag" :class="resultClass">{{ item.result }}</text>
    </view>
    <text class="exp-card__title">{{ item.company }} · {{ item.role }}</text>
    <text class="exp-card__excerpt">{{ item.excerpt }}</text>
    <view class="exp-card__foot">
      <text>引用 {{ formatCount(item.questionCount) }} 题</text>
      <text>赞 {{ formatCount(item.likeCount) }}</text>
      <text>评论 {{ formatCount(item.commentCount) }}</text>
    </view>
  </view>
</template>

<script setup lang="ts">
import type { ExperienceCardItem } from '@/types/api'
import { computed } from 'vue'
import { formatCount } from '@/utils/format'

const props = defineProps<{
  item: ExperienceCardItem
}>()

const emit = defineEmits<{
  tap: [item: ExperienceCardItem]
}>()

const resultClass = computed(() => {
  if (props.item.result === '通过') {
    return 'tag--success'
  }
  if (props.item.result === '未通过') {
    return 'tag--danger'
  }
  return 'tag--warn'
})
</script>

<style scoped lang="scss">
.exp-card {
  background: #ffffff;
  border-radius: 20rpx;
  padding: 24rpx;
  border: 1rpx solid $app-border;
}

.exp-card + .exp-card {
  margin-top: 16rpx;
}

.exp-card--hover {
  background: #fafcfc;
}

.exp-card__head {
  display: flex;
  align-items: center;
}

.exp-card__avatar {
  width: 52rpx;
  height: 52rpx;
  border-radius: 50%;
  background: #eef2f2;
}

.exp-card__name {
  margin-left: 12rpx;
  font-size: 26rpx;
  font-weight: 600;
}

.exp-card__meta {
  margin-left: 12rpx;
  color: $app-muted;
  font-size: 22rpx;
}

.exp-card__head .tag {
  margin-left: auto;
}

.exp-card__title {
  display: block;
  margin-top: 16rpx;
  font-size: 30rpx;
  font-weight: 600;
  color: $app-text;
}

.exp-card__excerpt {
  display: block;
  margin-top: 8rpx;
  color: #5e7075;
  font-size: 26rpx;
  line-height: 1.6;
}

.exp-card__foot {
  display: flex;
  margin-top: 16rpx;
  color: $app-muted;
  font-size: 22rpx;
}

.exp-card__foot text + text {
  margin-left: 24rpx;
}
</style>
