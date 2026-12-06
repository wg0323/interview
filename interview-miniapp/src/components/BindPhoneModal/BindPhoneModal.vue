<template>
  <view v-if="visible" class="modal" @tap="close">
    <view class="modal__panel" @tap.stop>
      <view class="modal__handle"></view>
      <text class="modal__title">绑定手机号</text>
      <text class="modal__text">发布面经、评论或纠错前需绑定手机号；浏览题库与生成题单不受影响。</text>
      <button class="modal__primary" open-type="getPhoneNumber" @getphonenumber="onGetPhone">
        微信手机号快捷验证
      </button>
      <button class="modal__cancel" @tap="close">暂不绑定</button>
    </view>
  </view>
</template>

<script setup lang="ts">
import { toast } from '@/utils/uni'

interface PhoneNumberEvent {
  detail?: {
    code?: string
    errMsg?: string
  }
}

const props = withDefaults(
  defineProps<{
    visible: boolean
  }>(),
  {
    visible: false,
  },
)

const emit = defineEmits<{
  'update:visible': [visible: boolean]
  bound: []
}>()

function close(): void {
  emit('update:visible', false)
}

function onGetPhone(event: PhoneNumberEvent): void {
  if (!props.visible) {
    return
  }
  const code = event?.detail?.code
  if (!code) {
    toast('未获取到手机号授权')
    return
  }
  toast('手机号绑定将在 M3 开放')
  emit('bound')
  close()
}
</script>

<style scoped lang="scss">
.modal {
  position: fixed;
  inset: 0;
  z-index: 99;
  background: rgba(20, 34, 38, 0.46);
  display: flex;
  align-items: flex-end;
}

.modal__panel {
  width: 100%;
  background: #ffffff;
  border-radius: 28rpx 28rpx 0 0;
  padding: 20rpx 32rpx calc(32rpx + env(safe-area-inset-bottom));
}

.modal__handle {
  width: 72rpx;
  height: 8rpx;
  border-radius: 8rpx;
  background: #d8e1e2;
  margin: 0 auto 24rpx;
}

.modal__title {
  display: block;
  font-size: 34rpx;
  font-weight: 600;
}

.modal__text {
  display: block;
  margin-top: 12rpx;
  color: $app-muted;
  font-size: 26rpx;
  line-height: 1.7;
}

.modal__primary,
.modal__cancel {
  width: 100%;
  height: 84rpx;
  line-height: 84rpx;
  border-radius: 999rpx;
  font-size: 28rpx;
  margin-top: 24rpx;
}

.modal__primary {
  background: $app-primary;
  color: #ffffff;
}

.modal__cancel {
  background: #f4f6f6;
  color: $app-muted;
}
</style>
