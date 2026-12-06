<template>
  <view class="page">
    <EmptyState
      title="题单功能将在 M3 开放"
      description="生成、分享与换一批会在 M3 上线；当前只保留页面入口。"
      action-text="返回生成题单"
      @action="goBuilder"
    />
  </view>
</template>

<script setup lang="ts">
import EmptyState from '@/components/EmptyState/EmptyState.vue'
import { navigate } from '@/utils/uni'

function goBuilder(): void {
  navigate('/pages/paper/builder')
}
</script>
