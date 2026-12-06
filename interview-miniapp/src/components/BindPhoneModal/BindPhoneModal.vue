<template>
  <view v-if="visible" class="modal" @tap="close">
    <view class="modal__panel" @tap.stop>
      <view class="modal__handle"></view>
      <text class="modal__title">{{ rebind ? '换绑手机号' : '绑定手机号' }}</text>
      <text class="modal__text">
        {{
          rebind
            ? '换绑需验证新手机号；一个手机号只能绑定一个账号。'
            : '发布面经、评论或纠错前需绑定手机号；浏览题库与生成题单不受影响。'
        }}
      </text>

      <template v-if="rebind">
        <input
          v-model="phone"
          class="modal__input"
          type="number"
          maxlength="11"
          placeholder="请输入新手机号"
          placeholder-class="modal__placeholder"
        />
        <view class="modal__row">
          <input
            v-model="code"
            class="modal__input modal__input--code"
            type="number"
            maxlength="6"
            placeholder="6 位验证码"
            placeholder-class="modal__placeholder"
          />
          <button class="modal__code" :disabled="countdown > 0" @tap="onSendCode">
            {{ countdown > 0 ? `${countdown}s` : '发送验证码' }}
          </button>
        </view>
        <button class="modal__primary" :disabled="!canSubmit || submitting" @tap="onSubmitRebind">
          {{ submitting ? '提交中…' : '确认换绑' }}
        </button>
      </template>

      <button
        v-else
        class="modal__primary"
        open-type="getPhoneNumber"
        :disabled="submitting"
        @getphonenumber="onGetPhone"
      >
        {{ submitting ? '绑定中…' : '微信手机号快捷验证' }}
      </button>

      <button class="modal__cancel" @tap="close">暂不绑定</button>
    </view>
  </view>
</template>

<script setup lang="ts">
import { bindWechatPhone, rebindPhone, sendPhoneCode } from '@/api/user.api'
import { toast } from '@/utils/uni'
import { computed, onUnmounted, ref, watch } from 'vue'

interface PhoneNumberEvent {
  detail?: {
    code?: string
    errMsg?: string
  }
}

const props = withDefaults(
  defineProps<{
    visible: boolean
    rebind?: boolean
  }>(),
  {
    visible: false,
    rebind: false,
  },
)

const emit = defineEmits<{
  'update:visible': [visible: boolean]
  bound: []
}>()

const phone = ref('')
const code = ref('')
const submitting = ref(false)
const countdown = ref(0)
let timer: ReturnType<typeof setInterval> | null = null

const canSubmit = computed(
  () => /^1[3-9]\d{9}$/.test(phone.value) && /^\d{6}$/.test(code.value),
)

watch(
  () => props.visible,
  (visible) => {
    if (!visible) {
      reset()
    }
  },
)

onUnmounted(stopCountdown)

function close(): void {
  emit('update:visible', false)
}

function reset(): void {
  phone.value = ''
  code.value = ''
  countdown.value = 0
  stopCountdown()
}

function stopCountdown(): void {
  if (timer) {
    clearInterval(timer)
    timer = null
  }
}

function startCountdown(): void {
  countdown.value = 60
  stopCountdown()
  timer = setInterval(() => {
    countdown.value -= 1
    if (countdown.value <= 0) {
      stopCountdown()
    }
  }, 1000)
}

async function onSendCode(): Promise<void> {
  if (!/^1[3-9]\d{9}$/.test(phone.value)) {
    toast('请输入正确的手机号')
    return
  }
  try {
    await sendPhoneCode(phone.value)
    toast('验证码已发送', 'success')
    startCountdown()
  } catch (error) {
    toast(error instanceof Error ? error.message : '验证码发送失败')
  }
}

async function onSubmitRebind(): Promise<void> {
  if (!canSubmit.value || submitting.value) {
    return
  }
  submitting.value = true
  try {
    await rebindPhone(phone.value, code.value)
    toast('换绑成功', 'success')
    emit('bound')
    close()
  } catch (error) {
    toast(error instanceof Error ? error.message : '换绑失败')
  } finally {
    submitting.value = false
  }
}

async function onGetPhone(event: PhoneNumberEvent): Promise<void> {
  if (!props.visible || submitting.value) {
    return
  }
  const phoneCode = event?.detail?.code
  if (!phoneCode) {
    toast('未获取到手机号授权')
    return
  }
  submitting.value = true
  try {
    await bindWechatPhone(phoneCode)
    toast('绑定成功', 'success')
    emit('bound')
    close()
  } catch (error) {
    toast(error instanceof Error ? error.message : '绑定失败')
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
  line-height: 1.7;
}

.modal__input {
  width: 100%;
  height: 84rpx;
  margin-top: 20rpx;
  padding: 0 24rpx;
  border-radius: 16rpx;
  background: #f4f7f7;
  font-size: 28rpx;
}

.modal__row {
  display: flex;
  align-items: center;
  margin-top: 16rpx;
}

.modal__input--code {
  flex: 1;
  margin-top: 0;
  margin-right: 16rpx;
}

.modal__placeholder {
  color: #9aabae;
}

.modal__code {
  width: 200rpx;
  height: 84rpx;
  line-height: 84rpx;
  border-radius: 16rpx;
  background: $app-primary-soft;
  color: $app-primary;
  font-size: 24rpx;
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

.modal__primary[disabled] {
  opacity: 0.6;
}

.modal__cancel {
  background: #f4f6f6;
  color: $app-muted;
}
</style>
