<template>
  <view class="avatar-upload" @tap="chooseImage">
    <image class="avatar-upload__image" :src="displayUrl" mode="aspectFill" />
    <view class="avatar-upload__mask">
      <text class="avatar-upload__text">{{ uploading ? '上传中' : '更换' }}</text>
    </view>
  </view>
</template>

<script setup lang="ts">
import { bindAvatar, presignAvatar } from '@/api/storage.api'
import { useUserStore } from '@/store/user'
import { ensureLogin } from '@/utils/auth'
import { toast } from '@/utils/uni'
import { computed, ref } from 'vue'

const props = withDefaults(
  defineProps<{
    modelValue?: string
  }>(),
  {
    modelValue: '',
  },
)

const emit = defineEmits<{
  'update:modelValue': [url: string]
  success: [url: string]
}>()

const userStore = useUserStore()
const uploading = ref(false)
const MAX_SIZE = 2 * 1024 * 1024

const displayUrl = computed(
  () => props.modelValue || userStore.user?.avatarUrl || '/static/avatar-default.png',
)

function chooseImage(): void {
  if (uploading.value) {
    return
  }
  uni.chooseImage({
    count: 1,
    sizeType: ['compressed'],
    sourceType: ['album', 'camera'],
    success: (result) => {
      const filePath = result.tempFilePaths[0]
      if (filePath) {
        upload(filePath).catch((error: unknown) => {
          toast(error instanceof Error ? error.message : '上传失败')
        })
      }
    },
  })
}

async function upload(filePath: string): Promise<void> {
  uploading.value = true
  uni.showLoading({ title: '上传中', mask: true })
  try {
    await ensureLogin()
    const compressedPath = await compress(filePath)
    const buffer = await readFile(compressedPath)
    if (buffer.byteLength > MAX_SIZE) {
      throw new Error('图片不能超过 2MB')
    }
    const contentType = resolveContentType(compressedPath)
    const presign = await presignAvatar(contentType)
    await putObject(presign.uploadUrl, buffer, contentType)
    const user = await bindAvatar(presign.objectKey)
    userStore.setUser(user)
    emit('update:modelValue', user.avatarUrl)
    emit('success', user.avatarUrl)
    toast('头像已更新', 'success')
  } catch (error) {
    if (error instanceof Error && error.message.includes('40100')) {
      userStore.clear()
    }
    throw error
  } finally {
    uni.hideLoading()
    uploading.value = false
  }
}

function compress(filePath: string): Promise<string> {
  return new Promise<string>((resolve) => {
    uni.compressImage({
      src: filePath,
      quality: 80,
      success: (result) => resolve(result.tempFilePath),
      fail: () => resolve(filePath),
    })
  })
}

function readFile(filePath: string): Promise<ArrayBuffer> {
  // #ifdef MP-WEIXIN
  return new Promise<ArrayBuffer>((resolve, reject) => {
    uni.getFileSystemManager().readFile({
      filePath,
      success: (result) => resolve(result.data as ArrayBuffer),
      fail: () => reject(new Error('读取图片失败')),
    })
  })
  // #endif
  // #ifndef MP-WEIXIN
  return fetch(filePath).then((response) => response.arrayBuffer())
  // #endif
}

function resolveContentType(filePath: string): string {
  const lower = filePath.toLowerCase()
  if (lower.endsWith('.png')) {
    return 'image/png'
  }
  if (lower.endsWith('.webp')) {
    return 'image/webp'
  }
  return 'image/jpeg'
}

function putObject(url: string, data: ArrayBuffer, contentType: string): Promise<void> {
  return new Promise<void>((resolve, reject) => {
    uni.request({
      url,
      method: 'PUT',
      data,
      header: {
        'Content-Type': contentType,
      },
      success: (response) => {
        if (response.statusCode >= 200 && response.statusCode < 300) {
          resolve()
          return
        }
        reject(new Error('图片上传失败'))
      },
      fail: () => reject(new Error('图片上传失败')),
    })
  })
}
</script>

<style scoped lang="scss">
.avatar-upload {
  position: relative;
  width: 132rpx;
  height: 132rpx;
  border-radius: 50%;
  overflow: hidden;
  background: #eef2f2;
}

.avatar-upload__image {
  width: 100%;
  height: 100%;
}

.avatar-upload__mask {
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  height: 44rpx;
  background: rgba(18, 40, 45, 0.52);
  display: flex;
  align-items: center;
  justify-content: center;
}

.avatar-upload__text {
  color: #ffffff;
  font-size: 20rpx;
}
</style>
