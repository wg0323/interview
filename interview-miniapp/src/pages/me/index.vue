<template>
  <view class="page page--tab">
    <view class="profile card">
      <ImageUpload :model-value="display.avatarUrl" />
      <view class="profile__main">
        <text class="profile__name" @tap="editNickname">{{ display.nickname }}</text>
        <text class="profile__phone">{{ phoneText }}</text>
      </view>
      <button v-if="userStore.user" class="profile__action" @tap="showBind = true">
        {{ display.phoneBound ? '换绑' : '绑定' }}
      </button>
      <button v-else class="profile__action" @tap="retryLogin">登录</button>
    </view>

    <view class="card mt-24 grid">
      <view v-for="item in navs" :key="item.label" class="grid__item" hover-class="grid__item--hover" @tap="go(item.url)">
        <view class="grid__icon">
          <up-icon :name="item.icon" size="22" color="#0f5d6b" />
          <text v-if="item.badge > 0" class="grid__badge">{{ item.badge > 99 ? '99+' : item.badge }}</text>
        </view>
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

    <BindPhoneModal v-model:visible="showBind" :rebind="display.phoneBound" @bound="onBound" />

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
import { deactivateAccount, getProfile, updateNickname } from '@/api/user.api'
import { useUserStore } from '@/store/user'
import type { AppProfile } from '@/types/api'
import { ensureLogin } from '@/utils/auth'
import { ApiError } from '@/utils/request'
import { navigate, toast } from '@/utils/uni'
import { onPullDownRefresh, onShow } from '@dcloudio/uni-app'
import { computed, ref } from 'vue'

const userStore = useUserStore()
const showBind = ref(false)
const showCancel = ref(false)
const confirmed = ref(false)
const profile = ref<AppProfile | null>(null)

const display = computed(() => ({
  nickname: profile.value?.nickname || userStore.user?.nickname || '未登录',
  avatarUrl: profile.value?.avatarUrl ?? userStore.user?.avatarUrl ?? '',
  phoneBound: profile.value?.phoneBound ?? userStore.user?.phoneBound ?? false,
}))

const phoneText = computed(() => {
  if (!userStore.user) {
    return '登录后可绑定手机号'
  }
  if (!display.value.phoneBound) {
    return '未绑定手机号'
  }
  return profile.value?.phoneLast4
    ? `手机号 ****${profile.value.phoneLast4}`
    : '已绑定手机号'
})

const navs = computed(() => [
  { label: '我的面经', icon: 'file-text', url: '/pages/me/experiences', badge: 0 },
  { label: '我的评论', icon: 'chat', url: '/pages/me/comments', badge: 0 },
  {
    label: '我的消息',
    icon: 'bell',
    url: '/pages/me/messages',
    badge: profile.value?.unreadMessageCount ?? 0,
  },
  { label: '生成题单', icon: 'list', url: '/pages/paper/builder', badge: 0 },
])

const settings = [
  { label: '用户协议', value: 'M3 开放' },
  { label: '隐私政策', value: 'M3 开放' },
  { label: '侵权投诉', value: '上线前配置' },
  { label: '关于', value: 'v0.1.0 · 公益免费' },
]

async function loadProfile(): Promise<void> {
  try {
    const next = await getProfile()
    profile.value = next
    userStore.setUser(next)
  } catch (error) {
    if (error instanceof ApiError && error.code === 40400) {
      profile.value = null
      userStore.clear()
    }
  }
}

function onBound(): void {
  loadProfile()
}

function editNickname(): void {
  if (!userStore.user) {
    toast('请先登录')
    return
  }
  uni.showModal({
    title: '修改昵称',
    editable: true,
    placeholderText: '2~16 个字符',
    content: display.value.nickname === '未登录' ? '' : display.value.nickname,
    success: (result) => {
      if (!result.confirm) {
        return
      }
      const nickname = ((result as unknown as { content?: string }).content ?? '').trim()
      if (nickname.length < 2 || nickname.length > 16) {
        toast('昵称需为 2~16 个字符')
        return
      }
      updateNickname(nickname)
        .then((next) => {
          profile.value = next
          userStore.setUser(next)
          toast('昵称已更新', 'success')
        })
        .catch((error: unknown) =>
          toast(error instanceof Error ? error.message : '昵称修改失败'),
        )
    },
  })
}

function retryLogin(): void {
  ensureLogin()
    .then(() => {
      toast('登录成功', 'success')
      loadProfile()
    })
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

async function cancelAccount(): Promise<void> {
  if (!confirmed.value) {
    toast('请先确认已了解注销影响')
    return
  }
  try {
    await deactivateAccount()
    profile.value = null
    userStore.clear()
    showCancel.value = false
    toast('账号已注销', 'success')
  } catch (error) {
    toast(error instanceof Error ? error.message : '注销失败')
  }
}

onShow(() => {
  userStore.restore()
  if (userStore.user) {
    loadProfile()
  }
})

onPullDownRefresh(() => {
  userStore.restore()
  if (!userStore.user) {
    ensureLogin()
      .catch(() => undefined)
      .finally(() => uni.stopPullDownRefresh())
    return
  }
  loadProfile().finally(() => uni.stopPullDownRefresh())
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
  position: relative;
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

.grid__badge {
  position: absolute;
  top: -6rpx;
  right: -10rpx;
  min-width: 30rpx;
  height: 30rpx;
  line-height: 30rpx;
  padding: 0 6rpx;
  border-radius: 999rpx;
  background: $app-accent;
  color: #ffffff;
  font-size: 20rpx;
  text-align: center;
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
