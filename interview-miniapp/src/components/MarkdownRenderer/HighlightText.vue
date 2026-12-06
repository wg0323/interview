<template>
  <text>
    <text
      v-for="(part, index) in parts"
      :key="index"
      :class="{ 'highlight-text__mark': part.highlight }"
    >{{ part.text }}</text>
  </text>
</template>

<script setup lang="ts">
import { computed } from 'vue'

interface TextPart {
  text: string
  highlight: boolean
}

const props = defineProps<{
  text: string
}>()

function decodeEntities(value: string): string {
  return value
    .replace(/&lt;/g, '<')
    .replace(/&gt;/g, '>')
    .replace(/&quot;/g, '"')
    .replace(/&#39;/g, "'")
    .replace(/&amp;/g, '&')
}

const parts = computed<TextPart[]>(() => {
  const source = decodeEntities(props.text || '')
  const result: TextPart[] = []
  const regex = /<mark>([\s\S]*?)<\/mark>/gi
  let lastIndex = 0
  let match = regex.exec(source)
  while (match) {
    if (match.index > lastIndex) {
      result.push({ text: source.slice(lastIndex, match.index), highlight: false })
    }
    result.push({ text: match[1], highlight: true })
    lastIndex = regex.lastIndex
    match = regex.exec(source)
  }
  if (lastIndex < source.length) {
    result.push({ text: source.slice(lastIndex), highlight: false })
  }
  return result
})
</script>

<style scoped lang="scss">
.highlight-text__mark {
  background: #fbe6d6;
  color: $app-accent;
  border-radius: 4rpx;
  padding: 0 2rpx;
}
</style>
