<template>
  <view class="page">
    <EmptyState
      title="面经详情将在 M3 开放"
      description="面经正文、引用题目、点赞与评论会在 M3 上线。"
      action-text="返回面经列表"
      @action="backToList"
    />
  </view>
</template>

<script setup lang="ts">
import EmptyState from '@/components/EmptyState/EmptyState.vue'
import { switchTab } from '@/utils/uni'

function backToList(): void {
  switchTab('/pages/experience/list')
}
</script>
