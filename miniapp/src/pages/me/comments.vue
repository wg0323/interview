<template>
  <view class="page">
    <text class="hint">评论与纠错的处理状态会在这里更新。</text>
    <EmptyState
      title="暂无评论"
      description="面经评论与题目纠错将在 M3 上线；当前可先在题库查看参考答案。"
      action-text="去题库"
      @action="goQuestions"
    />
  </view>
</template>

<script setup lang="ts">
import EmptyState from '@/components/EmptyState/EmptyState.vue'
import { switchTab } from '@/utils/uni'

function goQuestions(): void {
  switchTab('/pages/question/list')
}
</script>

<style scoped lang="scss">
.hint {
  display: block;
  color: $app-muted;
  font-size: 24rpx;
}
</style>
