<template>
  <ListLayout
    title="敏感词"
    description="命中敏感词的内容转人工待审；改动词库后立即刷新内存快照。"
    :columns="columns"
    :rows="rows"
    :total="rows.length"
    search-placeholder="搜索敏感词"
    :status-options="statusOptions"
    :action-width="160"
  >
    <template #toolbar>
      <el-button type="primary">新增敏感词</el-button>
    </template>
    <template #cell-status="{ row }">
      <el-tag :type="row.statusType" size="small">{{ row.status }}</el-tag>
    </template>
    <template #actions-cell>
      <el-button link type="primary" size="small">编辑</el-button>
      <el-button link type="danger" size="small">删除</el-button>
    </template>
  </ListLayout>
</template>

<script setup lang="ts">
import ListLayout from "../components/ListLayout.vue";

const columns = [
  { prop: "word", label: "敏感词", minWidth: 220 },
  { prop: "status", label: "状态", width: 100 },
  { prop: "creator", label: "创建人", width: 120 },
  { prop: "createTime", label: "创建时间", width: 170 }
];

const statusOptions = [
  { label: "停用", value: 0 },
  { label: "启用", value: 1 }
];

const rows = [
  {
    word: "违规词示例一",
    status: "启用",
    statusType: "success",
    creator: "admin",
    createTime: "2026-12-06 09:55"
  },
  {
    word: "违规词示例二",
    status: "启用",
    statusType: "success",
    creator: "admin",
    createTime: "2026-12-05 16:20"
  },
  {
    word: "待停用词",
    status: "停用",
    statusType: "info",
    creator: "admin",
    createTime: "2026-12-04 11:08"
  }
];
</script>
