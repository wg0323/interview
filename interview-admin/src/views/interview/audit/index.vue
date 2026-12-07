<template>
  <div>
    <ListLayout
      title="操作日志"
      description="审核、处置、处罚与词库变更均留痕，可按动作、目标类型筛选。"
      :columns="columns"
      :rows="rows"
      :total="total"
      :searchable="false"
      :action-width="100"
      :loading="loading"
      :mock-hint="false"
      :page-no="pageNo"
      :page-size="pageSize"
      @search="onSearch"
      @page-change="onPageChange"
    >
      <template #filters>
        <el-input
          v-model="action"
          placeholder="动作，如 user.punish"
          clearable
          style="width: 200px"
        />
        <el-select
          v-model="targetType"
          placeholder="全部目标"
          clearable
          style="width: 130px"
        >
          <el-option label="题目" :value="1" />
          <el-option label="面经" :value="2" />
          <el-option label="评论" :value="3" />
          <el-option label="用户" :value="4" />
          <el-option label="举报" :value="5" />
        </el-select>
      </template>
      <template #actions>
        <el-button size="small" @click="load">刷新</el-button>
      </template>
      <template #cell-targetType="{ row }">
        {{ targetTypeLabel(row.targetType) }}
      </template>
      <template #actions-cell="{ row }">
        <el-button link type="primary" size="small" @click="openDetail(row)">
          详情
        </el-button>
      </template>
    </ListLayout>

    <el-dialog v-model="detailVisible" title="日志详情" width="560px">
      <el-descriptions v-if="current" :column="2" border>
        <el-descriptions-item label="管理员">
          {{ current.adminName || current.adminId }}
        </el-descriptions-item>
        <el-descriptions-item label="动作">{{ current.action }}</el-descriptions-item>
        <el-descriptions-item label="目标类型">
          {{ targetTypeLabel(current.targetType) }}
        </el-descriptions-item>
        <el-descriptions-item label="目标 ID">{{ current.targetId }}</el-descriptions-item>
        <el-descriptions-item label="IP">{{ current.ip }}</el-descriptions-item>
        <el-descriptions-item label="时间">
          {{ current.createTime }}
        </el-descriptions-item>
      </el-descriptions>
      <pre class="detail">{{ detailText }}</pre>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { pageAuditLogs } from "@/api/interview";
import type { AuditLogItem } from "@/api/interview";
import { ElMessage } from "element-plus";
import { onMounted, ref } from "vue";
import ListLayout from "../components/ListLayout.vue";

const columns = [
  { prop: "adminName", label: "管理员", width: 110 },
  { prop: "action", label: "动作", width: 190 },
  { prop: "targetType", label: "目标类型", width: 110 },
  { prop: "targetId", label: "目标 ID", width: 200 },
  { prop: "ip", label: "IP", width: 130 },
  { prop: "createTime", label: "时间", width: 170 }
];

const targetTypes: Record<number, string> = {
  0: "无",
  1: "题目",
  2: "面经",
  3: "评论",
  4: "用户",
  5: "举报"
};

const rows = ref<AuditLogItem[]>([]);
const total = ref(0);
const loading = ref(false);
const pageNo = ref(1);
const pageSize = 10;
const action = ref("");
const targetType = ref<number | undefined>();

const detailVisible = ref(false);
const current = ref<AuditLogItem | null>(null);
const detailText = ref("");

async function load() {
  loading.value = true;
  try {
    const res = await pageAuditLogs({
      action: action.value.trim() || undefined,
      targetType: targetType.value,
      pageNo: pageNo.value,
      pageSize
    });
    rows.value = res.data.records;
    total.value = res.data.total;
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : "加载失败");
  } finally {
    loading.value = false;
  }
}

function onSearch() {
  pageNo.value = 1;
  load();
}

function onPageChange(page: number) {
  pageNo.value = page;
  load();
}

function openDetail(row: AuditLogItem) {
  current.value = row;
  try {
    detailText.value = JSON.stringify(JSON.parse(row.detail || "{}"), null, 2);
  } catch {
    detailText.value = row.detail;
  }
  detailVisible.value = true;
}

function targetTypeLabel(type: number) {
  return targetTypes[type] ?? `未知(${type})`;
}

onMounted(load);
</script>

<style lang="scss" scoped>
.detail {
  margin: 12px 0 0;
  padding: 12px;
  border-radius: 8px;
  background: var(--el-fill-color-light);
  font-size: 12px;
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-all;
}
</style>
