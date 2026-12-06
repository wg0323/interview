<template>
  <view class="page">
    <view class="row between">
      <view class="chip-row">
        <view class="chip chip--active">全部</view>
        <view class="chip">待审</view>
        <view class="chip">已发布</view>
        <view class="chip">已驳回</view>
      </view>
      <text class="link-more" @tap="goPublish">发布面经</text>
    </view>

    <EmptyState
      title="暂无面经"
      description="发布、审核与驳回状态会在 M3 上线；当前可先在题库浏览与学习。"
      action-text="发布面经（M3 开放）"
      @action="goPublish"
    />
  </view>
</template>

<script setup lang="ts">
import EmptyState from '@/components/EmptyState/EmptyState.vue'
import { navigate } from '@/utils/uni'

function goPublish(): void {
  navigate('/pages/experience/publish')
}
</script>

<style scoped lang="scss">
.chip-row {
  flex: 1;
}
</style>
