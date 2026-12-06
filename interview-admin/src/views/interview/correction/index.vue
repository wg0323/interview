<template>
  <ListLayout
    title="纠错处理"
    description="按题目聚合待处理纠错，处理结果会通知提交人。"
    :columns="columns"
    :rows="rows"
    :total="rows.length"
    search-placeholder="搜索题目标题"
  >
    <template #cell-pendingCount="{ row }">
      <el-tag :type="row.pendingCount >= 3 ? 'danger' : 'warning'" size="small">
        {{ row.pendingCount }} 条
      </el-tag>
    </template>
    <template #actions-cell="{ row }">
      <el-button link type="primary" size="small">查看纠错</el-button>
      <el-button link type="success" size="small">标记已修正</el-button>
      <el-button link type="info" size="small">不采纳</el-button>
    </template>
  </ListLayout>
</template>

<script setup lang="ts">
import ListLayout from "../components/ListLayout.vue";

const columns = [
  { prop: "questionTitle", label: "题目标题", minWidth: 300 },
  { prop: "pendingCount", label: "待处理", width: 110 },
  { prop: "categories", label: "涉及类型", minWidth: 160 },
  { prop: "latestTime", label: "最近提交", width: 170 }
];

const rows = [
  {
    questionTitle: "HashMap 的扩容机制",
    pendingCount: 4,
    categories: "答案错误 / 补充",
    latestTime: "2026-12-06 11:02"
  },
  {
    questionTitle: "Synchronized 锁升级过程",
    pendingCount: 2,
    categories: "内容过时",
    latestTime: "2026-12-05 20:16"
  },
  {
    questionTitle: "线程池核心参数与拒绝策略",
    pendingCount: 1,
    categories: "补充",
    latestTime: "2026-12-05 16:40"
  },
  {
    questionTitle: "MySQL 索引失效的常见场景",
    pendingCount: 1,
    categories: "答案错误",
    latestTime: "2026-12-04 09:22"
  }
];
</script>
