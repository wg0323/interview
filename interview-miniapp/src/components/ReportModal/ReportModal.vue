<template>
  <view v-if="visible" class="modal" @tap="close">
    <view class="modal__panel" @tap.stop>
      <view class="modal__handle"></view>
      <text class="modal__title">举报</text>
      <text class="modal__text">请选择举报类型，我们会尽快核实处理。</text>

      <view class="reasons">
        <text
          v-for="item in reasons"
          :key="item.value"
          class="reason"
          :class="{ 'reason--active': reasonType === item.value }"
          @tap="reasonType = item.value"
        >
          {{ item.label }}
        </text>
      </view>

      <textarea
        v-model="reasonText"
        class="modal__input"
        maxlength="500"
        placeholder="补充说明（可选）"
        placeholder-class="modal__placeholder"
      />

      <button class="modal__primary" :disabled="submitting" @tap="submit">
        {{ submitting ? '提交中…' : '提交举报' }}
      </button>
      <button class="modal__cancel" @tap="close">取消</button>
    </view>
  </view>
</template>

<script setup lang="ts">
import { createReport } from '@/api/report.api'
import { ensureLogin } from '@/utils/auth'
import { toast } from '@/utils/uni'
import { ref, watch } from 'vue'

const reasons = [
  { value: 1, label: '广告引流' },
  { value: 2, label: '辱骂攻击' },
  { value: 3, label: '侵犯隐私' },
  { value: 4, label: '内容不实' },
  { value: 5, label: '其他' },
  { value: 6, label: '违法违规（立即隐藏）' },
]

const props = withDefaults(
  defineProps<{
    visible: boolean
    targetType: number
    targetId: string
  }>(),
  {
    visible: false,
    targetType: 1,
    targetId: '',
  },
)

const emit = defineEmits<{
  'update:visible': [visible: boolean]
  submitted: []
}>()

const reasonType = ref(2)
const reasonText = ref('')
const submitting = ref(false)

watch(
  () => props.visible,
  (visible) => {
    if (visible) {
      reasonType.value = 2
      reasonText.value = ''
    }
  },
)

function close(): void {
  emit('update:visible', false)
}

async function submit(): Promise<void> {
  if (submitting.value) {
    return
  }
  try {
    await ensureLogin()
  } catch {
    toast('请先登录')
    return
  }
  submitting.value = true
  try {
    await createReport({
      targetType: props.targetType,
      targetId: props.targetId,
      reasonType: reasonType.value,
      ...(reasonText.value.trim() ? { reasonText: reasonText.value.trim() } : {}),
    })
    toast('举报已提交', 'success')
    emit('submitted')
    close()
  } catch (exception) {
    toast(exception instanceof Error ? exception.message : '举报失败')
  } finally {
    submitting.value = false
  }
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
}

.reasons {
  display: flex;
  flex-wrap: wrap;
  margin-top: 16rpx;
}

.reason {
  margin: 0 12rpx 12rpx 0;
  padding: 10rpx 22rpx;
  border-radius: 999rpx;
  background: #f4f7f7;
  color: $app-muted;
  font-size: 24rpx;
}

.reason--active {
  background: $app-primary-soft;
  color: $app-primary;
  font-weight: 600;
}

.modal__input {
  width: 100%;
  height: 140rpx;
  margin-top: 8rpx;
  padding: 16rpx 18rpx;
  border-radius: 14rpx;
  background: #f7f9f9;
  border: 1rpx solid $app-border;
  font-size: 26rpx;
  line-height: 1.6;
}

.modal__placeholder {
  color: #9aabae;
}

.modal__primary,
.modal__cancel {
  width: 100%;
  height: 84rpx;
  line-height: 84rpx;
  border-radius: 999rpx;
  font-size: 28rpx;
  margin-top: 20rpx;
}

.modal__primary {
  background: $app-primary;
  color: #ffffff;
}

.modal__primary[disabled] {
  opacity: 0.6;
}

.modal__cancel {
  background: #f4f6f6;
  color: $app-muted;
}
</style>
