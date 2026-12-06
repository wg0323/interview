<template>
  <ListLayout
    title="面经审核"
    description="先审后发；通过后进入面经列表与搜索索引，驳回原因会通知作者。"
    :columns="columns"
    :rows="rows"
    :total="rows.length"
    search-placeholder="搜索公司、岗位或作者"
    :status-options="statusOptions"
    :action-width="240"
  >
    <template #actions>
      <el-button size="small">刷新队列</el-button>
    </template>
    <template #cell-result="{ row }">
      <el-tag :type="row.resultType" size="small">{{ row.result }}</el-tag>
    </template>
    <template #cell-status="{ row }">
      <el-tag :type="row.statusType" size="small">{{ row.status }}</el-tag>
    </template>
    <template #actions-cell="{ row }">
      <el-button link type="primary" size="small">详情</el-button>
      <template v-if="row.status === '待审'">
        <el-button link type="success" size="small">通过</el-button>
        <el-button link type="danger" size="small">驳回</el-button>
      </template>
      <el-button
        v-if="row.status === '已发布'"
        link
        type="warning"
        size="small"
      >
        下架
      </el-button>
    </template>
  </ListLayout>
</template>

<script setup lang="ts">
import ListLayout from "../components/ListLayout.vue";

const columns = [
  { prop: "company", label: "公司", minWidth: 140 },
  { prop: "role", label: "岗位", minWidth: 130 },
  { prop: "round", label: "轮次", width: 90 },
  { prop: "result", label: "结果", width: 90 },
  { prop: "author", label: "作者", width: 110 },
  { prop: "status", label: "状态", width: 90 },
  { prop: "createTime", label: "提交时间", width: 170 }
];

const statusOptions = [
  { label: "待审", value: 0 },
  { label: "已发布", value: 1 },
  { label: "已驳回", value: 2 },
  { label: "已下架", value: 3 }
];

const rows = [
  {
    company: "某互联网公司",
    role: "Java 后端开发",
    round: "二面",
    result: "通过",
    resultType: "success",
    author: "用户8f3a2c",
    status: "待审",
    statusType: "warning",
    createTime: "2026-12-06 10:20"
  },
  {
    company: "匿名",
    role: "后端工程师",
    round: "一面",
    result: "待定",
    resultType: "info",
    author: "匿名用户",
    status: "待审",
    statusType: "warning",
    createTime: "2026-12-06 09:48"
  },
  {
    company: "某电商平台",
    role: "Java 开发",
    round: "HR 面",
    result: "未通过",
    resultType: "danger",
    author: "用户c21b7d",
    status: "已发布",
    statusType: "success",
    createTime: "2026-12-05 21:10"
  },
  {
    company: "某金融科技",
    role: "中间件开发",
    round: "三面",
    result: "通过",
    resultType: "success",
    author: "用户9a0e11",
    status: "已驳回",
    statusType: "danger",
    createTime: "2026-12-05 18:02"
  },
  {
    company: "某云计算厂商",
    role: "Java 后端",
    round: "一面",
    result: "待定",
    resultType: "info",
    author: "用户4d7f90",
    status: "已下架",
    statusType: "info",
    createTime: "2026-12-04 14:35"
  }
];
</script>
