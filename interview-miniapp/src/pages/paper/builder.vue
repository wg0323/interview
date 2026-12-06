<template>
  <view class="page">
    <text class="tag tag--primary">面试官工具</text>
    <text class="q-title">选分类，抽一份题单</text>
    <text class="meta-line">生成需微信登录（无需绑定手机号）；生成后可分享给微信好友，或复制为文本。</text>

    <view v-if="loading" class="state-text">加载中…</view>
    <EmptyState
      v-else-if="error"
      title="分类加载失败"
      :description="error"
      action-text="重新加载"
      @action="load"
    />
    <template v-else-if="onlineCategories.length === 0">
      <EmptyState title="暂无可选分类" description="分类上线后可在此生成题单。" />
    </template>
    <template v-else>
      <view class="section">
        <view class="section-head">
          <text class="section-title">分类</text>
          <text class="muted">已选 {{ selectedIds.length }}/{{ onlineCategories.length }}</text>
        </view>
        <view class="row between">
          <text class="hint">多选，默认全选</text>
          <view class="row">
            <text class="link-more" @tap="selectAll">全选</text>
            <text class="link-more link-more--gap" @tap="clearAll">清空</text>
          </view>
        </view>
        <view class="chip-wrap mt-16">
          <view
            v-for="item in onlineCategories"
            :key="item.id"
            class="chip"
            :class="{ 'chip--active': selectedIds.includes(item.id) }"
            @tap="toggleCategory(item.id)"
          >
            {{ item.name }}
          </view>
        </view>
      </view>

      <view class="section">
        <text class="section-title">数量</text>
        <view class="segmented mt-16">
          <view
            v-for="value in counts"
            :key="value"
            class="seg"
            :class="{ 'seg--active': count === value }"
            @tap="count = value"
          >
            {{ value }} 题
          </view>
        </view>
      </view>

      <view class="card mt-24">
        <text class="summary">预计 {{ count }} 题 · 题单内不重复</text>
        <text class="hint">数量 ≥ 分类数时每类至少 1 题；题量不足时取全部可用题目并提示。</text>
      </view>

      <button class="primary-btn mt-24" :disabled="submitting" @tap="generate">
        {{ submitting ? '生成中…' : '生成题单' }}
      </button>
      <text class="hint mt-8">题单生成后可分享，分享卡片无需登录即可打开。</text>
    </template>
  </view>
</template>

<script setup lang="ts">
import { listCategories } from '@/api/category.api'
import { generatePaper } from '@/api/paper.api'
import EmptyState from '@/components/EmptyState/EmptyState.vue'
import type { CategoryItem } from '@/types/api'
import { ensureLogin } from '@/utils/auth'
import { toast } from '@/utils/uni'
import { onLoad } from '@dcloudio/uni-app'
import { computed, ref } from 'vue'

const categories = ref<CategoryItem[]>([])
const selectedIds = ref<string[]>([])
const count = ref(10)
const counts = [5, 10, 20]
const loading = ref(true)
const submitting = ref(false)
const error = ref('')

const onlineCategories = computed(() => categories.value.filter((item) => item.status === 1))

async function load(): Promise<void> {
  loading.value = true
  error.value = ''
  try {
    categories.value = await listCategories('all')
    selectedIds.value = onlineCategories.value.map((item) => item.id)
  } catch (exception) {
    error.value = exception instanceof Error ? exception.message : '分类加载失败'
  } finally {
    loading.value = false
  }
}

function toggleCategory(id: string): void {
  if (selectedIds.value.includes(id)) {
    selectedIds.value = selectedIds.value.filter((item) => item !== id)
    return
  }
  selectedIds.value = [...selectedIds.value, id]
}

function selectAll(): void {
  selectedIds.value = onlineCategories.value.map((item) => item.id)
}

function clearAll(): void {
  selectedIds.value = []
}

async function generate(): Promise<void> {
  if (selectedIds.value.length === 0) {
    toast('请至少选择一个分类')
    return
  }
  if (submitting.value) {
    return
  }
  submitting.value = true
  try {
    await ensureLogin()
    const paper = await generatePaper(selectedIds.value, count.value)
    if (paper.shortage) {
      toast('题量不足，已尽量生成')
    } else if (paper.hasFullCategoryCoverage === false) {
      toast('本次未覆盖全部分类')
    }
    uni.redirectTo({ url: `/pages/paper/detail?id=${encodeURIComponent(paper.id)}` })
  } catch (exception) {
    toast(exception instanceof Error ? exception.message : '生成失败')
  } finally {
    submitting.value = false
  }
}

onLoad(load)
</script>

<style scoped lang="scss">
.q-title {
  display: block;
  margin-top: 12rpx;
  font-size: 38rpx;
  font-weight: 700;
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

.hint {
  display: block;
  color: $app-muted;
  font-size: 24rpx;
}

.link-more--gap {
  margin-left: 22rpx;
}

.chip-wrap {
  display: flex;
  flex-wrap: wrap;
}

.chip-wrap .chip {
  margin: 0 12rpx 12rpx 0;
}

.segmented {
  display: flex;
  padding: 6rpx;
  border-radius: 999rpx;
  background: #eef2f2;
}

.seg {
  flex: 1;
  height: 68rpx;
  line-height: 68rpx;
  text-align: center;
  border-radius: 999rpx;
  color: $app-muted;
  font-size: 26rpx;
}

.seg--active {
  background: #ffffff;
  color: $app-primary;
  font-weight: 600;
}

.summary {
  display: block;
  font-size: 30rpx;
  font-weight: 600;
}

.card .hint {
  margin-top: 8rpx;
}

.primary-btn {
  width: 100%;
  height: 88rpx;
  line-height: 88rpx;
  border-radius: 999rpx;
  background: $app-primary;
  color: #ffffff;
  font-size: 30rpx;
}

.primary-btn[disabled] {
  opacity: 0.6;
}
</style>
