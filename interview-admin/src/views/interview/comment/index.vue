<template>
  <ListLayout
    title="评论审核"
    description="机审通过直接发布，命中敏感词或异常转待审；支持通过与风险标记。"
    :columns="columns"
    :rows="rows"
    :total="rows.length"
    search-placeholder="搜索评论内容或作者"
    :status-options="statusOptions"
    :action-width="240"
  >
    <template #cell-type="{ row }">
      <el-tag :type="row.typeType" size="small">{{ row.type }}</el-tag>
    </template>
    <template #cell-status="{ row }">
      <el-tag :type="row.statusType" size="small">{{ row.status }}</el-tag>
    </template>
    <template #actions-cell="{ row }">
      <el-button
        v-if="row.status === '待审'"
        link
        type="success"
        size="small"
      >
        通过
      </el-button>
      <el-button
        v-if="row.status === '待审'"
        link
        type="warning"
        size="small"
      >
        风险标记
      </el-button>
      <el-button link type="danger" size="small">删除</el-button>
    </template>
  </ListLayout>
</template>

<script setup lang="ts">
import ListLayout from "../components/ListLayout.vue";

const columns = [
  { prop: "author", label: "作者", width: 110 },
  { prop: "content", label: "内容", minWidth: 200 },
  { prop: "type", label: "类型", width: 110 },
  { prop: "target", label: "目标", minWidth: 150 },
  { prop: "status", label: "状态", width: 90 },
  { prop: "createTime", label: "时间", width: 170 }
];

const statusOptions = [
  { label: "待审", value: 0 },
  { label: "已发布", value: 1 },
  { label: "已删除", value: 2 }
];

const rows = [
  {
    author: "用户8f3a2c",
    content: "这里的扩容阈值写错了，应该是 0.75 不是 0.5。",
    type: "答案错误",
    typeType: "warning",
    target: "HashMap 的扩容机制",
    status: "待审",
    statusType: "warning",
    createTime: "2026-12-06 11:02"
  },
  {
    author: "用户c21b7d",
    content: "补充一点：JDK 8 之后链表转红黑树的阈值是 8。",
    type: "补充",
    typeType: "success",
    target: "HashMap 的扩容机制",
    status: "已发布",
    statusType: "success",
    createTime: "2026-12-06 10:40"
  },
  {
    author: "用户9a0e11",
    content: "这个面经很有帮助，谢谢分享。",
    type: "面经评论",
    typeType: "info",
    target: "某互联网公司 · Java 后端开发",
    status: "已发布",
    statusType: "success",
    createTime: "2026-12-06 09:15"
  },
  {
    author: "用户4d7f90",
    content: "加我微信领取内推名额……",
    type: "面经评论",
    typeType: "info",
    target: "某电商平台 · Java 开发",
    status: "待审",
    statusType: "warning",
    createTime: "2026-12-05 22:31"
  },
  {
    author: "用户7b2c54",
    content: "这段内容前后矛盾，建议核实。",
    type: "内容过时",
    typeType: "warning",
    target: "Synchronized 锁升级过程",
    status: "已删除",
    statusType: "danger",
    createTime: "2026-12-05 19:08"
  }
];
</script>
