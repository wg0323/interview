<template>
  <view class="markdown">
    <view v-for="(section, index) in sections" :key="`${section.title}-${index}`" class="md-section">
      <view v-if="showSectionHead" class="md-section__head" @tap="toggle(index)">
        <text class="md-section__title">{{ section.title }}</text>
        <text v-if="index > 0" class="md-section__action">
          {{ isExpanded(index) ? '收起' : '展开' }}
        </text>
      </view>
      <view v-if="isExpanded(index)" class="md-section__body">
        <template v-for="(block, blockIndex) in section.blocks" :key="blockIndex">
          <CodeBlock
            v-if="block.type === 'code'"
            :code="block.content"
            :language="block.language"
          />
          <mpHtml
            v-else
            :content="block.html || ''"
            :tag-style="tagStyle"
            :copy-link="false"
            preview-img
            lazy-load
            scroll-table
            selectable
            @linktap="onLinkTap"
          />
        </template>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import mpHtml from 'mp-html/dist/uni-app/components/mp-html/mp-html'
import { computed, ref } from 'vue'
import { splitAnswerSections, splitCodeBlocks, renderMarkdown } from '@/utils/markdown'
import { toast } from '@/utils/uni'
import CodeBlock from './CodeBlock.vue'

interface RenderedBlock {
  type: 'markdown' | 'code'
  content: string
  html?: string
  language?: string
}

interface RenderedSection {
  title: string
  blocks: RenderedBlock[]
}

const props = withDefaults(
  defineProps<{
    markdown: string
    firstScreenOnly?: boolean
  }>(),
  {
    firstScreenOnly: true,
  },
)

const expanded = ref<Record<number, boolean>>({})

const sections = computed<RenderedSection[]>(() =>
  splitAnswerSections(props.markdown || '').map((section) => ({
    title: section.title,
    blocks: splitCodeBlocks(section.markdown).map((block) => {
      if (block.type === 'code') {
        return block
      }
      return {
        ...block,
        html: renderMarkdown(block.content),
      }
    }),
  })),
)

const showSectionHead = computed(() => sections.value.length > 1)

const tagStyle = {
  p: 'font-size:28rpx;line-height:1.8;color:#1f2d30;margin:12rpx 0;',
  h3: 'font-size:32rpx;line-height:1.5;color:#1f2d30;margin:20rpx 0 8rpx;',
  h4: 'font-size:30rpx;line-height:1.5;color:#1f2d30;margin:18rpx 0 8rpx;',
  h5: 'font-size:28rpx;line-height:1.5;color:#1f2d30;margin:16rpx 0 8rpx;',
  ul: 'padding-left:34rpx;margin:12rpx 0;',
  ol: 'padding-left:34rpx;margin:12rpx 0;',
  li: 'font-size:28rpx;line-height:1.8;margin:6rpx 0;',
  blockquote: 'margin:14rpx 0;padding:12rpx 18rpx;border-left:6rpx solid #cfe0e2;background:#f6f9f9;color:#5e7075;font-size:26rpx;',
  code: 'font-family:monospace;font-size:26rpx;background:#f1f3f3;border-radius:6rpx;padding:2rpx 8rpx;',
  img: 'max-width:100%;height:auto;display:block;margin:12rpx 0;border-radius:12rpx;',
  table: 'width:100%;border-collapse:collapse;font-size:26rpx;margin:12rpx 0;',
  th: 'border:1rpx solid #e6ecec;padding:10rpx 12rpx;background:#f6f9f9;text-align:left;',
  td: 'border:1rpx solid #e6ecec;padding:10rpx 12rpx;',
  a: 'color:#0f5d6b;',
}

function isExpanded(index: number): boolean {
  if (!props.firstScreenOnly || index === 0) {
    return true
  }
  return Boolean(expanded.value[index])
}

function toggle(index: number): void {
  if (index === 0) {
    return
  }
  expanded.value = {
    ...expanded.value,
    [index]: !expanded.value[index],
  }
}

function onLinkTap(): void {
  toast('站外链接已屏蔽')
}
</script>

<style scoped lang="scss">
.markdown {
  font-size: 28rpx;
  line-height: 1.8;
  color: $app-text;
}

.md-section + .md-section {
  margin-top: 20rpx;
}

.md-section__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 18rpx 22rpx;
  border-radius: 14rpx;
  background: #f3f8f8;
  border: 1rpx solid #e0ecec;
}

.md-section__title {
  font-size: 30rpx;
  font-weight: 600;
  color: $app-primary;
}

.md-section__action {
  color: $app-muted;
  font-size: 22rpx;
}

.md-section__body {
  padding-top: 10rpx;
}
</style>
