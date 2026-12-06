<template>
  <view class="page page--tab">
    <view class="profile card">
      <ImageUpload :model-value="userStore.user?.avatarUrl || ''" />
      <view class="profile__main">
        <text class="profile__name">{{ userStore.user?.nickname || '未登录' }}</text>
        <text class="profile__phone">
          {{ userStore.user ? (userStore.user.phoneBound ? '已绑定手机号' : '未绑定手机号') : '登录后可绑定手机号' }}
        </text>
      </view>
      <button v-if="userStore.user" class="profile__action" @tap="showBind = true">
        {{ userStore.user.phoneBound ? '换绑' : '绑定' }}
      </button>
      <button v-else class="profile__action" @tap="retryLogin">登录</button>
    </view>

    <view class="card mt-24 grid">
      <view v-for="item in navs" :key="item.label" class="grid__item" hover-class="grid__item--hover" @tap="go(item.url)">
        <view class="grid__icon">{{ item.short }}</view>
        <text class="grid__label">{{ item.label }}</text>
      </view>
    </view>

    <view class="card mt-24">
      <view v-for="item in settings" :key="item.label" class="cell" @tap="onSetting(item)">
        <text class="cell__main">{{ item.label }}</text>
        <text class="cell__value">{{ item.value }}</text>
        <up-icon name="arrow-right" size="16" color="#9aabae" />
      </view>
    </view>

    <text class="note">产品永久免费，无会员、无广告；手机号仅用于账号绑定与内容发布。</text>
    <button class="danger-btn" @tap="showCancel = true">注销账号</button>

    <BindPhoneModal v-model:visible="showBind" />

    <view v-if="showCancel" class="modal" @tap="showCancel = false">
      <view class="modal__panel" @tap.stop>
        <view class="modal__handle"></view>
        <text class="modal__title">注销账号</text>
        <text class="modal__text">注销后，你的面经与评论将删除或匿名化，手机号解绑；备份数据将在 30 天内轮转清除。</text>
        <view class="modal__check" @tap="confirmed = !confirmed">
          <view class="modal__box" :class="{ 'modal__box--on': confirmed }"></view>
          <text>我已了解上述影响，并确认注销。</text>
        </view>
        <view class="modal__actions">
          <button class="modal__ghost" @tap="showCancel = false">再想想</button>
          <button class="modal__danger" @tap="cancelAccount">确认注销</button>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import BindPhoneModal from '@/components/BindPhoneModal/BindPhoneModal.vue'
import ImageUpload from '@/components/ImageUpload/ImageUpload.vue'
import { useUserStore } from '@/store/user'
import { ensureLogin } from '@/utils/auth'
import { navigate, toast } from '@/utils/uni'
import { onPullDownRefresh } from '@dcloudio/uni-app'
import { ref } from 'vue'

const userStore = useUserStore()
const showBind = ref(false)
const showCancel = ref(false)
const confirmed = ref(false)

const navs = [
  { label: '我的面经', short: '经', url: '/pages/me/experiences' },
  { label: '我的评论', short: '评', url: '/pages/me/comments' },
  { label: '我的消息', short: '信', url: '/pages/me/messages' },
  { label: '生成题单', short: '单', url: '/pages/paper/builder' },
]

const settings = [
  { label: '用户协议', value: 'M3 开放' },
  { label: '隐私政策', value: 'M3 开放' },
  { label: '侵权投诉', value: '上线前配置' },
  { label: '关于', value: 'v0.1.0 · 公益免费' },
]

function retryLogin(): void {
  ensureLogin()
    .then(() => toast('登录成功', 'success'))
    .catch((error: unknown) => toast(error instanceof Error ? error.message : '登录失败'))
}

function go(url: string): void {
  navigate(url)
}

function onSetting(item: { label: string; value: string }): void {
  if (item.label === '关于') {
    uni.showModal({
      title: 'Java 面试题库',
      content: '公益免费的 Java 面试题库工具；当前为 M2 开发版本。',
      showCancel: false,
    })
    return
  }
  uni.showModal({
    title: item.label,
    content: '该内容将在上线前补充。',
    showCancel: false,
  })
}

function cancelAccount(): void {
  if (!confirmed.value) {
    toast('请先确认已了解注销影响')
    return
  }
  toast('注销账号将在 M3 开放')
  showCancel.value = false
}

onPullDownRefresh(() => {
  userStore.restore()
  if (!userStore.user) {
    ensureLogin()
      .catch(() => undefined)
      .finally(() => uni.stopPullDownRefresh())
    return
  }
  uni.stopPullDownRefresh()
})
</script>

<style scoped lang="scss">
.profile {
  display: flex;
  align-items: center;
}

.profile__main {
  flex: 1;
  min-width: 0;
  margin-left: 22rpx;
}

.profile__name {
  display: block;
  font-size: 34rpx;
  font-weight: 700;
  color: $app-text;
}

.profile__phone {
  display: block;
  margin-top: 6rpx;
  color: $app-muted;
  font-size: 24rpx;
}

.profile__action {
  padding: 0 26rpx;
  height: 62rpx;
  line-height: 62rpx;
  border-radius: 999rpx;
  background: $app-primary-soft;
  color: $app-primary;
  font-size: 24rpx;
}

.grid {
  display: flex;
  flex-wrap: wrap;
  padding: 8rpx;
}

.grid__item {
  width: 25%;
  padding: 18rpx 0;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.grid__item--hover {
  opacity: 0.82;
}

.grid__icon {
  width: 76rpx;
  height: 76rpx;
  border-radius: 22rpx;
  background: #eef6f6;
  color: $app-primary;
  font-size: 30rpx;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
}

.grid__label {
  margin-top: 10rpx;
  color: $app-text;
  font-size: 24rpx;
}

.cell {
  display: flex;
  align-items: center;
  padding: 24rpx 0;
}

.cell + .cell {
  border-top: 1rpx solid $app-border;
}

.cell__main {
  flex: 1;
  font-size: 28rpx;
  color: $app-text;
}

.cell__value {
  color: $app-muted;
  font-size: 24rpx;
  margin-right: 8rpx;
}

.note {
  display: block;
  margin-top: 24rpx;
  color: $app-muted;
  font-size: 22rpx;
  line-height: 1.6;
}

.danger-btn {
  width: 100%;
  height: 82rpx;
  line-height: 82rpx;
  margin-top: 20rpx;
  border-radius: 999rpx;
  background: #ffffff;
  color: $app-accent;
  font-size: 28rpx;
  border: 1rpx solid #f0d4cb;
}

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

.modal__check {
  display: flex;
  align-items: center;
  margin-top: 24rpx;
  color: $app-text;
  font-size: 24rpx;
}

.modal__box {
  width: 30rpx;
  height: 30rpx;
  border-radius: 8rpx;
  border: 2rpx solid #c3d2d5;
  margin-right: 12rpx;
}

.modal__box--on {
  background: $app-primary;
  border-color: $app-primary;
}

.modal__actions {
  display: flex;
  margin-top: 28rpx;
}

.modal__ghost,
.modal__danger {
  flex: 1;
  height: 84rpx;
  line-height: 84rpx;
  border-radius: 999rpx;
  font-size: 28rpx;
}

.modal__ghost {
  background: #f4f6f6;
  color: $app-muted;
  margin-right: 16rpx;
}

.modal__danger {
  background: $app-accent;
  color: #ffffff;
}
</style>
