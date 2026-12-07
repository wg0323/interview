<template>
  <div>
    <ListLayout
      title="纠错处理"
      description="按题目聚合待处理纠错，处理结果会通知提交人。"
      :columns="columns"
      :rows="rows"
      :total="total"
      :searchable="false"
      :action-width="120"
      :loading="loading"
      :mock-hint="false"
      :page-no="pageNo"
      :page-size="pageSize"
      @page-change="onPageChange"
    >
      <template #actions>
        <el-button size="small" @click="load">刷新</el-button>
      </template>
      <template #cell-pendingCount="{ row }">
        <el-tag :type="row.pendingCount >= 3 ? 'danger' : 'warning'" size="small">
          {{ row.pendingCount }} 条
        </el-tag>
      </template>
      <template #actions-cell="{ row }">
        <el-button link type="primary" size="small" @click="openCorrections(row)">
          查看纠错
        </el-button>
      </template>
    </ListLayout>

    <el-dialog
      v-model="dialogVisible"
      :title="`${current?.questionTitle ?? ''} · 待处理纠错`"
      width="760px"
    >
      <el-table v-loading="dialogLoading" :data="correctionRows" border>
        <el-table-column prop="authorName" label="提交人" width="110" />
        <el-table-column prop="content" label="内容" min-width="300" />
        <el-table-column prop="createTime" label="时间" width="170" />
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <el-button link type="success" size="small" @click="mark(row, 1)">
              已修正
            </el-button>
            <el-button link type="info" size="small" @click="mark(row, 2)">
              不采纳
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty
        v-if="!dialogLoading && correctionRows.length === 0"
        description="该题目暂无待处理纠错"
      />
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import {
  markCorrection,
  pageComments,
  pageCorrections
} from "@/api/interview";
import type { AdminCommentItem, CorrectionGroup } from "@/api/interview";
import { ElMessage, ElMessageBox } from "element-plus";
import { onMounted, ref } from "vue";
import ListLayout from "../components/ListLayout.vue";

const columns = [
  { prop: "questionTitle", label: "题目标题", minWidth: 300 },
  { prop: "pendingCount", label: "待处理", width: 110 },
  { prop: "latestTime", label: "最近提交", width: 170 }
];

const rows = ref<CorrectionGroup[]>([]);
const total = ref(0);
const loading = ref(false);
const pageNo = ref(1);
const pageSize = 10;

const dialogVisible = ref(false);
const dialogLoading = ref(false);
const current = ref<CorrectionGroup | null>(null);
const correctionRows = ref<AdminCommentItem[]>([]);

async function load() {
  loading.value = true;
  try {
    const res = await pageCorrections({ pageNo: pageNo.value, pageSize });
    rows.value = res.data.records;
    total.value = res.data.total;
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : "加载失败");
  } finally {
    loading.value = false;
  }
}

function onPageChange(page: number) {
  pageNo.value = page;
  load();
}

async function openCorrections(row: CorrectionGroup) {
  current.value = row;
  dialogVisible.value = true;
  await loadCorrections();
}

async function loadCorrections() {
  if (!current.value) return;
  dialogLoading.value = true;
  try {
    const res = await pageComments({
      targetType: 1,
      targetId: current.value.questionId,
      correctionStatus: 0,
      pageNo: 1,
      pageSize: 50
    });
    correctionRows.value = res.data.records;
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : "加载失败");
  } finally {
    dialogLoading.value = false;
  }
}

async function mark(row: AdminCommentItem, status: 1 | 2) {
  const action = status === 1 ? "标记为已修正" : "标记为不采纳";
  try {
    await ElMessageBox.confirm(`${action}？结果会通知提交人。`, "纠错处理", {
      type: "warning"
    });
    await markCorrection(row.id, status);
    ElMessage.success("已处理");
    await loadCorrections();
    await load();
  } catch (error) {
    if (error !== "cancel") {
      ElMessage.error(error instanceof Error ? error.message : "操作失败");
    }
  }
}

onMounted(load);
</script>
