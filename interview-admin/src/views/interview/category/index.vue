<template>
  <ListLayout
    title="分类管理"
    description="分类状态与排序影响小程序筛选；下线分类不可再用于生成题单。"
    :columns="columns"
    :rows="rows"
    :total="rows.length"
    search-placeholder="搜索分类名称"
    :status-options="statusOptions"
    :action-width="160"
  >
    <template #toolbar>
      <el-button type="primary">新增分类</el-button>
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
  { prop: "name", label: "分类名称", minWidth: 160 },
  { prop: "slug", label: "标识", minWidth: 140 },
  { prop: "questionCount", label: "题目数", width: 100 },
  { prop: "sort", label: "排序", width: 90 },
  { prop: "status", label: "状态", width: 100 },
  { prop: "updateTime", label: "更新时间", width: 170 }
];

const statusOptions = [
  { label: "上线", value: 1 },
  { label: "即将上线", value: 2 },
  { label: "下线", value: 0 }
];

const rows = [
  {
    name: "Java 基础",
    slug: "java-basic",
    questionCount: 42,
    sort: 1,
    status: "上线",
    statusType: "success",
    updateTime: "2026-12-01 10:00"
  },
  {
    name: "集合",
    slug: "collection",
    questionCount: 28,
    sort: 2,
    status: "上线",
    statusType: "success",
    updateTime: "2026-12-01 10:00"
  },
  {
    name: "并发",
    slug: "concurrency",
    questionCount: 35,
    sort: 3,
    status: "上线",
    statusType: "success",
    updateTime: "2026-12-02 09:20"
  },
  {
    name: "JVM",
    slug: "jvm",
    questionCount: 31,
    sort: 4,
    status: "上线",
    statusType: "success",
    updateTime: "2026-12-02 09:20"
  },
  {
    name: "分布式",
    slug: "distributed",
    questionCount: 0,
    sort: 15,
    status: "即将上线",
    statusType: "warning",
    updateTime: "2026-12-06 08:30"
  }
];
</script>
