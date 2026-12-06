<template>
  <view class="q-card" hover-class="q-card--hover" @tap="emit('tap', item)">
    <view class="q-card__index">{{ indexText }}</view>
    <view class="q-card__body">
      <text class="q-card__title">{{ item.title }}</text>
      <view class="q-card__meta">
        <text class="tag tag--primary">{{ item.categoryName }}</text>
        <text v-for="tag in visibleTags" :key="tag.id" class="tag tag--neutral">{{ tag.name }}</text>
        <text class="tag" :class="difficultyClass(item.difficulty)">{{ difficultyLabel(item.difficulty) }}</text>
        <text class="tag tag--neutral">{{ typeLabel(item.type) }}</text>
        <text class="q-card__date">{{ shortDate(item.updateTime) }}</text>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import type { QuestionListItem } from '@/types/api'
import { computed } from 'vue'
import { difficultyClass, difficultyLabel, shortDate, typeLabel } from '@/utils/format'

const props = withDefaults(
  defineProps<{
    item: QuestionListItem
    index?: number
  }>(),
  {
    index: 0,
  },
)

const emit = defineEmits<{
  tap: [item: QuestionListItem]
}>()

const indexText = computed(() => String(props.index + 1).padStart(2, '0'))
const visibleTags = computed(() => props.item.tags.slice(0, 2))
</script>

<style scoped lang="scss">
.q-card {
  display: flex;
  align-items: flex-start;
  background: #ffffff;
  border-radius: 20rpx;
  padding: 24rpx;
  border: 1rpx solid $app-border;
}

.q-card + .q-card {
  margin-top: 16rpx;
}

.q-card--hover {
  background: #fafcfc;
}

.q-card__index {
  width: 62rpx;
  flex-shrink: 0;
  color: #b9c7ca;
  font-size: 26rpx;
  font-weight: 600;
  padding-top: 4rpx;
}

.q-card__body {
  flex: 1;
  min-width: 0;
}

.q-card__title {
  display: block;
  font-size: 30rpx;
  line-height: 1.5;
  font-weight: 600;
  color: $app-text;
}

.q-card__meta {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  margin-top: 14rpx;
}

.q-card__meta .tag {
  margin-bottom: 6rpx;
}

.q-card__date {
  margin-left: auto;
  color: $app-muted;
  font-size: 22rpx;
}
</style>
