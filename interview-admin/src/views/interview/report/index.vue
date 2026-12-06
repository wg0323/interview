<template>
  <ListLayout
    title="举报处置"
    description="举报快照已固化；可同时隐藏内容、处罚作者并通知举报人。"
    :columns="columns"
    :rows="rows"
    :total="rows.length"
    search-placeholder="搜索举报内容或举报人"
    :status-options="statusOptions"
    :action-width="220"
  >
    <template #cell-reason="{ row }">
      <el-tag :type="row.reasonType" size="small">{{ row.reason }}</el-tag>
    </template>
    <template #cell-status="{ row }">
      <el-tag :type="row.statusType" size="small">{{ row.status }}</el-tag>
    </template>
    <template #actions-cell="{ row }">
      <template v-if="row.status === '待处理'">
        <el-button link type="danger" size="small">处置</el-button>
        <el-button link type="info" size="small">驳回</el-button>
      </template>
      <el-button link type="primary" size="small">快照</el-button>
    </template>
  </ListLayout>
</template>

<script setup lang="ts">
import ListLayout from "../components/ListLayout.vue";

const columns = [
  { prop: "reporter", label: "举报人", width: 110 },
  { prop: "targetType", label: "目标", width: 90 },
  { prop: "reason", label: "类型", width: 110 },
  { prop: "reasonText", label: "说明", minWidth: 240 },
  { prop: "status", label: "状态", width: 90 },
  { prop: "createTime", label: "提交时间", width: 170 }
];

const statusOptions = [
  { label: "待处理", value: 0 },
  { label: "已处置", value: 1 },
  { label: "驳回", value: 2 }
];

const rows = [
  {
    reporter: "用户8f3a2c",
    targetType: "评论",
    reason: "辱骂攻击",
    reasonType: "danger",
    reasonText: "评论中包含人身攻击",
    status: "待处理",
    statusType: "warning",
    createTime: "2026-12-06 11:20"
  },
  {
    reporter: "用户c21b7d",
    targetType: "面经",
    reason: "违法违规",
    reasonType: "danger",
    reasonText: "提交即隐藏，等待复核",
    status: "待处理",
    statusType: "warning",
    createTime: "2026-12-06 10:05"
  },
  {
    reporter: "用户9a0e11",
    targetType: "评论",
    reason: "广告引流",
    reasonType: "warning",
    reasonText: "评论中留微信号",
    status: "已处置",
    statusType: "success",
    createTime: "2026-12-05 18:44"
  },
  {
    reporter: "用户4d7f90",
    targetType: "面经",
    reason: "内容不实",
    reasonType: "info",
    reasonText: "经历与事实不符",
    status: "驳回",
    statusType: "info",
    createTime: "2026-12-05 09:32"
  }
];
</script>
