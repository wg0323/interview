<template>
  <view class="page">
    <text class="q-title">按知识点找题</text>
    <text class="meta-line">15 个分类已全部上线；分类图与说明由管理后台维护。</text>

    <view v-if="loading" class="state-text">加载中…</view>
    <EmptyState
      v-else-if="error"
      title="分类加载失败"
      :description="error"
      action-text="重新加载"
      @action="load"
    />
    <view v-else class="cat-list mt-24">
      <view
        v-for="item in categories"
        :key="item.id"
        class="cat-row"
        hover-class="cat-row--hover"
        @tap="goQuestions(item)"
      >
        <image class="cat-row__image" :src="resolveCategoryImage(item)" mode="aspectFill" />
        <view class="cat-row__main">
          <view class="cat-row__title-row">
            <text class="cat-row__name">{{ item.name }}</text>
            <text v-if="item.status === 2" class="tag tag--warn">即将上线</text>
          </view>
          <text class="cat-row__desc">{{ item.description }}</text>
        </view>
        <up-icon name="arrow-right" size="16" color="#9aabae" />
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { listCategories } from '@/api/category.api'
import EmptyState from '@/components/EmptyState/EmptyState.vue'
import type { CategoryItem } from '@/types/api'
import { resolveCategoryImage } from '@/utils/category-image'
import { switchTabWithQuery } from '@/utils/uni'
import { onLoad } from '@dcloudio/uni-app'
import { ref } from 'vue'

const categories = ref<CategoryItem[]>([])
const loading = ref(true)
const error = ref('')

async function load(): Promise<void> {
  loading.value = true
  error.value = ''
  try {
    categories.value = await listCategories('all')
  } catch (exception) {
    error.value = exception instanceof Error ? exception.message : '分类加载失败'
  } finally {
    loading.value = false
  }
}

function goQuestions(item: CategoryItem): void {
  if (item.status === 2) {
    uni.showToast({ title: '该分类即将上线', icon: 'none' })
    return
  }
  switchTabWithQuery('/pages/question/list', { categoryId: item.id })
}

onLoad(load)
</script>

<style scoped lang="scss">
.q-title {
  display: block;
  font-size: 38rpx;
  font-weight: 700;
  color: $app-text;
}

.meta-line {
  display: block;
  margin-top: 8rpx;
  color: $app-muted;
  font-size: 24rpx;
}

.state-text {
  padding: 64rpx 0;
  text-align: center;
  color: $app-muted;
  font-size: 26rpx;
}

.cat-row {
  display: flex;
  align-items: center;
  padding: 20rpx;
  background: #ffffff;
  border-radius: 20rpx;
  border: 1rpx solid $app-border;
}

.cat-row + .cat-row {
  margin-top: 14rpx;
}

.cat-row--hover {
  background: #fafcfc;
}

.cat-row__image {
  width: 88rpx;
  height: 88rpx;
  border-radius: 18rpx;
  flex-shrink: 0;
}

.cat-row__main {
  flex: 1;
  min-width: 0;
  margin-left: 18rpx;
}

.cat-row__title-row {
  display: flex;
  align-items: center;
}

.cat-row__name {
  font-size: 30rpx;
  font-weight: 600;
  color: $app-text;
}

.cat-row__title-row .tag {
  margin-left: 10rpx;
}

.cat-row__desc {
  display: block;
  margin-top: 6rpx;
  color: $app-muted;
  font-size: 24rpx;
  line-height: 1.5;
}
</style>
