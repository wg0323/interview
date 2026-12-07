<template>
  <div>
    <ListLayout
      title="评论审核"
      description="机审通过直接发布，命中敏感词或异常转待审；支持通过与风险标记。"
      :columns="columns"
      :rows="rows"
      :total="total"
      :searchable="false"
      :status-options="statusOptions"
      :action-width="240"
      :loading="loading"
      :mock-hint="false"
      :page-no="query.pageNo"
      :page-size="query.pageSize"
      @search="onSearch"
      @page-change="onPageChange"
    >
      <template #filters>
        <el-select
          v-model="targetType"
          placeholder="全部目标"
          clearable
          style="width: 160px"
          @change="onTargetChange"
        >
          <el-option label="题目" :value="1" />
          <el-option label="面经" :value="2" />
        </el-select>
      </template>
      <template #cell-type="{ row }">
        <el-tag :type="typeTag(row)" size="small">{{ typeLabel(row) }}</el-tag>
      </template>
      <template #cell-target="{ row }">
        {{ row.targetType === 2 ? "面经" : "题目" }} #{{ row.targetId }}
      </template>
      <template #cell-status="{ row }">
        <el-tag :type="statusTagType(row.status)" size="small">
          {{ statusLabel(row.status) }}
        </el-tag>
      </template>
      <template #cell-risk="{ row }">
        <el-tag v-if="row.risk" type="danger" size="small">风险</el-tag>
        <span v-else>—</span>
      </template>
      <template #actions-cell="{ row }">
        <template v-if="row.status === 0">
          <el-button link type="success" size="small" @click="approve(row)">
            通过
          </el-button>
          <el-button link type="warning" size="small" @click="markRisk(row)">
            风险
          </el-button>
        </template>
        <el-button
          v-if="row.status !== 2"
          link
          type="danger"
          size="small"
          @click="remove(row)"
        >
          删除
        </el-button>
      </template>
    </ListLayout>
  </div>
</template>

<script setup lang="ts">
import { moderateComment, pageComments } from "@/api/interview";
import type { AdminCommentItem } from "@/api/interview";
import { ElMessage, ElMessageBox } from "element-plus";
import { onMounted, reactive, ref } from "vue";
import ListLayout from "../components/ListLayout.vue";

const columns = [
  { prop: "authorName", label: "作者", width: 110 },
  { prop: "content", label: "内容", minWidth: 200 },
  { prop: "type", label: "类型", width: 110 },
  { prop: "target", label: "目标", minWidth: 150 },
  { prop: "status", label: "状态", width: 90 },
  { prop: "risk", label: "风险", width: 80 },
  { prop: "createTime", label: "时间", width: 170 }
];

const statusOptions = [
  { label: "待审", value: 0 },
  { label: "已发布", value: 1 },
  { label: "已删除", value: 2 }
];

const correctionTypes: Record<number, string> = {
  1: "答案错误",
  2: "内容过时",
  3: "补充",
  4: "其他"
};

const rows = ref<AdminCommentItem[]>([]);
const total = ref(0);
const loading = ref(false);
const targetType = ref<number | undefined>();
const query = reactive({
  status: undefined as number | undefined,
  targetType: undefined as number | undefined,
  pageNo: 1,
  pageSize: 10
});

async function load() {
  loading.value = true;
  try {
    const res = await pageComments({ ...query });
    rows.value = res.data.records;
    total.value = res.data.total;
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : "加载失败");
  } finally {
    loading.value = false;
  }
}

function onSearch(payload: { status?: number }) {
  query.status = payload.status;
  query.pageNo = 1;
  load();
}

function onTargetChange(value?: number) {
  query.targetType = value;
  query.pageNo = 1;
  load();
}

function onPageChange(page: number) {
  query.pageNo = page;
  load();
}

async function approve(row: AdminCommentItem) {
  try {
    await ElMessageBox.confirm("确认通过该评论？", "评论审核", { type: "warning" });
    await moderateComment(row.id, "approve");
    ElMessage.success("已通过");
    load();
  } catch (error) {
    reportError(error);
  }
}

async function markRisk(row: AdminCommentItem) {
  try {
    await ElMessageBox.confirm(
      "将通过该评论并展示风险提示，确认？",
      "标记风险",
      { type: "warning" }
    );
    await moderateComment(row.id, "risk");
    ElMessage.success("已标记风险");
    load();
  } catch (error) {
    reportError(error);
  }
}

async function remove(row: AdminCommentItem) {
  try {
    await ElMessageBox.confirm("删除后小程序不可见，确认删除？", "删除评论", {
      type: "warning"
    });
    await moderateComment(row.id, "delete");
    ElMessage.success("已删除");
    load();
  } catch (error) {
    reportError(error);
  }
}

function reportError(error: unknown) {
  if (error !== "cancel") {
    ElMessage.error(error instanceof Error ? error.message : "操作失败");
  }
}

function typeLabel(row: AdminCommentItem) {
  if (row.correctionType) {
    return `纠错·${correctionTypes[row.correctionType] ?? "其他"}`;
  }
  return row.targetType === 2 ? "面经评论" : "题目评论";
}

type TagType = "primary" | "success" | "warning" | "danger" | "info";

function typeTag(row: AdminCommentItem): TagType {
  if (row.correctionType) return "warning";
  return row.targetType === 2 ? "info" : "primary";
}

function statusLabel(status: number) {
  return statusOptions.find(item => item.value === status)?.label ?? "未知";
}

function statusTagType(status: number): TagType {
  const map: Record<number, TagType> = {
    0: "warning",
    1: "success",
    2: "danger"
  };
  return map[status] ?? "info";
}

onMounted(load);
</script>
