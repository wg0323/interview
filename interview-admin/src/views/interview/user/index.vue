<template>
  <ListLayout
    title="用户管理"
    description="按昵称或手机号后四位检索；处罚结果影响发布与登录。"
    :columns="columns"
    :rows="rows"
    :total="rows.length"
    search-placeholder="昵称或手机号后四位"
    :status-options="statusOptions"
    :action-width="280"
  >
    <template #cell-status="{ row }">
      <el-tag :type="row.statusType" size="small">{{ row.status }}</el-tag>
    </template>
    <template #actions-cell="{ row }">
      <el-button link type="primary" size="small">详情</el-button>
      <el-button link type="warning" size="small">禁言 7 天</el-button>
      <el-button link type="danger" size="small">封禁</el-button>
      <el-button link type="info" size="small">解封</el-button>
    </template>
  </ListLayout>
</template>

<script setup lang="ts">
import ListLayout from "../components/ListLayout.vue";

const columns = [
  { prop: "nickname", label: "昵称", minWidth: 130 },
  { prop: "phone", label: "手机号", width: 130 },
  { prop: "status", label: "状态", width: 90 },
  { prop: "experienceCount", label: "面经", width: 80 },
  { prop: "commentCount", label: "评论", width: 80 },
  { prop: "createTime", label: "注册时间", width: 170 }
];

const statusOptions = [
  { label: "正常", value: 0 },
  { label: "禁言", value: 1 },
  { label: "封禁", value: 2 }
];

const rows = [
  {
    nickname: "用户8f3a2c",
    phone: "****1234",
    status: "正常",
    statusType: "success",
    experienceCount: 3,
    commentCount: 12,
    createTime: "2026-11-20 10:12"
  },
  {
    nickname: "用户c21b7d",
    phone: "****5678",
    status: "禁言",
    statusType: "warning",
    experienceCount: 1,
    commentCount: 8,
    createTime: "2026-11-22 15:40"
  },
  {
    nickname: "用户9a0e11",
    phone: "****9001",
    status: "封禁",
    statusType: "danger",
    experienceCount: 0,
    commentCount: 21,
    createTime: "2026-11-25 09:08"
  },
  {
    nickname: "用户4d7f90",
    phone: "未绑定",
    status: "正常",
    statusType: "success",
    experienceCount: 0,
    commentCount: 0,
    createTime: "2026-12-01 21:36"
  }
];
</script>
