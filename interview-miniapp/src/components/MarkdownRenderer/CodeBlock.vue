<template>
  <view class="code-block">
    <view class="code-block__head">
      <text class="code-block__lang">{{ languageLabel }}</text>
      <text class="code-block__copy" @tap="copy">复制</text>
    </view>
    <scroll-view scroll-x class="code-block__scroll">
      <text class="code-block__code" selectable>{{ code }}</text>
    </scroll-view>
  </view>
</template>

<script setup lang="ts">
import { copyText } from '@/utils/uni'
import { computed } from 'vue'

const props = withDefaults(
  defineProps<{
    code: string
    language?: string
  }>(),
  {
    language: '',
  },
)

const languageLabel = computed(() => (props.language ? props.language.toUpperCase() : 'CODE'))

function copy(): void {
  copyText(props.code, '代码已复制')
}
</script>

<style scoped lang="scss">
.code-block {
  margin: 18rpx 0;
  border-radius: 14rpx;
  background: #f4f6f6;
  border: 1rpx solid $app-border;
  overflow: hidden;
}

.code-block__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10rpx 18rpx;
  background: #edf2f2;
}

.code-block__lang {
  color: $app-muted;
  font-size: 20rpx;
  letter-spacing: 1rpx;
}

.code-block__copy {
  color: $app-primary;
  font-size: 22rpx;
  padding: 4rpx 8rpx;
}

.code-block__scroll {
  width: 100%;
}

.code-block__code {
  display: block;
  padding: 18rpx;
  font-family: 'SFMono-Regular', Consolas, 'Liberation Mono', Menlo, monospace;
  font-size: 24rpx;
  line-height: 1.7;
  color: #24373a;
  white-space: pre;
}
</style>
