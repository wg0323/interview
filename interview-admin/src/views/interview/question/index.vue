<template>
  <ListLayout
    title="题目管理"
    description="答案支持 Markdown；下架后小程序与搜索均不可见，并同步 ES 索引。"
    :columns="columns"
    :rows="rows"
    :total="rows.length"
    search-placeholder="搜索题目或答案关键词"
    :status-options="statusOptions"
    :action-width="190"
  >
    <template #toolbar>
      <el-button type="primary">新增题目</el-button>
    </template>
    <template #cell-difficulty="{ row }">
      <el-tag :type="row.difficultyType" size="small">{{ row.difficulty }}</el-tag>
    </template>
    <template #cell-status="{ row }">
      <el-tag :type="row.statusType" size="small">{{ row.status }}</el-tag>
    </template>
    <template #actions-cell="{ row }">
      <el-button link type="primary" size="small">编辑</el-button>
      <el-button
        v-if="row.status === '已发布'"
        link
        type="warning"
        size="small"
      >
        下架
      </el-button>
      <el-button v-else link type="success" size="small">发布</el-button>
    </template>
  </ListLayout>
</template>

<script setup lang="ts">
import ListLayout from "../components/ListLayout.vue";

const columns = [
  { prop: "title", label: "题目", minWidth: 320 },
  { prop: "categoryName", label: "分类", width: 110 },
  { prop: "difficulty", label: "难度", width: 90 },
  { prop: "status", label: "状态", width: 90 },
  { prop: "updateTime", label: "更新时间", width: 170 }
];

const statusOptions = [
  { label: "草稿", value: 0 },
  { label: "已发布", value: 1 },
  { label: "已下架", value: 2 }
];

const rows = [
  {
    title: "HashMap 的扩容机制",
    categoryName: "集合",
    difficulty: "中等",
    difficultyType: "warning",
    status: "已发布",
    statusType: "success",
    updateTime: "2026-12-06 09:10"
  },
  {
    title: "Synchronized 锁升级过程",
    categoryName: "并发",
    difficulty: "中等",
    difficultyType: "warning",
    status: "已发布",
    statusType: "success",
    updateTime: "2026-12-05 18:22"
  },
  {
    title: "G1 与 CMS 的回收差异",
    categoryName: "JVM",
    difficulty: "困难",
    difficultyType: "danger",
    status: "已发布",
    statusType: "success",
    updateTime: "2026-12-05 15:40"
  },
  {
    title: "线程池核心参数与拒绝策略",
    categoryName: "并发",
    difficulty: "简单",
    difficultyType: "success",
    status: "草稿",
    statusType: "info",
    updateTime: "2026-12-04 20:05"
  },
  {
    title: "MySQL 索引失效的常见场景",
    categoryName: "MySQL",
    difficulty: "中等",
    difficultyType: "warning",
    status: "已下架",
    statusType: "danger",
    updateTime: "2026-12-03 11:50"
  }
];
</script>
