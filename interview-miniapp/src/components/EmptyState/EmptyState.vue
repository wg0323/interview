<template>
  <view class="empty-state">
    <view class="empty-illustration">
      <view class="empty-ring"></view>
      <view class="empty-line"></view>
    </view>
    <text class="empty-title">{{ title }}</text>
    <text v-if="description" class="empty-desc">{{ description }}</text>
    <button v-if="actionText" class="empty-action" hover-class="empty-action--hover" @tap="emit('action')">
      {{ actionText }}
    </button>
  </view>
</template>

<script setup lang="ts">
withDefaults(
  defineProps<{
    title: string
    description?: string
    actionText?: string
  }>(),
  {
    description: '',
    actionText: '',
  },
)

const emit = defineEmits<{
  action: []
}>()
</script>

<style scoped lang="scss">
.empty-illustration {
  position: relative;
  width: 132rpx;
  height: 132rpx;
  border-radius: 50%;
  background: #eef2f2;
  display: flex;
  align-items: center;
  justify-content: center;
}

.empty-ring {
  width: 64rpx;
  height: 64rpx;
  border-radius: 50%;
  border: 4rpx solid #c3d2d5;
}

.empty-line {
  position: absolute;
  right: 34rpx;
  bottom: 40rpx;
  width: 34rpx;
  height: 6rpx;
  border-radius: 6rpx;
  background: #c3d2d5;
  transform: rotate(45deg);
}

.empty-action {
  margin-top: 28rpx;
  padding: 0 36rpx;
  height: 72rpx;
  line-height: 72rpx;
  border-radius: 999rpx;
  background: $app-primary;
  color: #ffffff;
  font-size: 26rpx;
}

.empty-action--hover {
  opacity: 0.86;
}
</style>
