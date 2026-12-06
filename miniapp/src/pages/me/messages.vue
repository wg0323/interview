<template>
  <view class="page">
    <view class="row between">
      <text class="hint">评论、审核与纠错通知</text>
      <text class="link-more" @tap="readAll">全部已读</text>
    </view>
    <EmptyState
      title="暂无消息"
      description="评论回复、面经审核、纠错状态与举报结果会在 M3 站内展示。"
    />
  </view>
</template>

<script setup lang="ts">
import EmptyState from '@/components/EmptyState/EmptyState.vue'
import { toast } from '@/utils/uni'

function readAll(): void {
  toast('消息全部已读将在 M3 开放')
}
</script>

<style scoped lang="scss">
.hint {
  color: $app-muted;
  font-size: 24rpx;
}
</style>
