<template>
  <ListLayout
    title="操作日志"
    description="审核、处置、处罚与词库变更均留痕，可按管理员、动作与目标筛选。"
    :columns="columns"
    :rows="rows"
    :total="rows.length"
    search-placeholder="搜索管理员或目标 ID"
    :action-width="120"
  >
    <template #actions>
      <el-button size="small">导出（待接入）</el-button>
    </template>
    <template #actions-cell>
      <el-button link type="primary" size="small">详情</el-button>
    </template>
  </ListLayout>
</template>

<script setup lang="ts">
import ListLayout from "../components/ListLayout.vue";

const columns = [
  { prop: "adminName", label: "管理员", width: 110 },
  { prop: "action", label: "动作", width: 170 },
  { prop: "targetType", label: "目标类型", width: 110 },
  { prop: "targetId", label: "目标 ID", width: 200 },
  { prop: "ip", label: "IP", width: 130 },
  { prop: "createTime", label: "时间", width: 170 }
];

const rows = [
  {
    adminName: "admin",
    action: "user.punish",
    targetType: "用户",
    targetId: "2129394915893608451",
    ip: "127.0.0.1",
    createTime: "2026-12-06 11:30"
  },
  {
    adminName: "admin",
    action: "experience.approve",
    targetType: "面经",
    targetId: "2129394915893608452",
    ip: "127.0.0.1",
    createTime: "2026-12-06 11:12"
  },
  {
    adminName: "admin",
    action: "comment.correction",
    targetType: "评论",
    targetId: "2129394915893608453",
    ip: "127.0.0.1",
    createTime: "2026-12-06 10:48"
  },
  {
    adminName: "admin",
    action: "report.dispose",
    targetType: "举报",
    targetId: "2129394915893608454",
    ip: "127.0.0.1",
    createTime: "2026-12-06 10:20"
  },
  {
    adminName: "admin",
    action: "sensitive.create",
    targetType: "无",
    targetId: "2129394915893608455",
    ip: "127.0.0.1",
    createTime: "2026-12-06 09:55"
  }
];
</script>
