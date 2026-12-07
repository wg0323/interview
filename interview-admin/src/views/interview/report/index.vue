<template>
  <div>
    <ListLayout
      title="举报处置"
      description="举报快照已固化；可同时隐藏内容、处罚作者并通知举报人。"
      :columns="columns"
      :rows="rows"
      :total="total"
      :searchable="false"
      :status-options="statusOptions"
      :action-width="220"
      :loading="loading"
      :mock-hint="false"
      :page-no="pageNo"
      :page-size="pageSize"
      @search="onSearch"
      @page-change="onPageChange"
    >
      <template #cell-targetType="{ row }">
        {{ targetLabel(row.targetType) }}
      </template>
      <template #cell-reasonType="{ row }">
        <el-tag :type="reasonTagType(row.reasonType)" size="small">
          {{ reasonLabel(row.reasonType) }}
        </el-tag>
      </template>
      <template #cell-status="{ row }">
        <el-tag :type="statusTagType(row.status)" size="small">
          {{ statusLabel(row.status) }}
        </el-tag>
      </template>
      <template #actions-cell="{ row }">
        <template v-if="row.status === 0">
          <el-button link type="danger" size="small" @click="openHandle(row)">
            处置
          </el-button>
          <el-button link type="info" size="small" @click="reject(row)">
            驳回
          </el-button>
        </template>
        <el-button link type="primary" size="small" @click="openSnapshot(row)">
          快照
        </el-button>
      </template>
    </ListLayout>

    <el-dialog v-model="handleVisible" title="举报处置" width="520px">
      <el-form label-width="90px">
        <el-form-item label="处理结果">
          <el-radio-group v-model="form.action">
            <el-radio value="dispose">处置</el-radio>
            <el-radio value="reject">驳回</el-radio>
          </el-radio-group>
        </el-form-item>
        <template v-if="form.action === 'dispose'">
          <el-form-item label="隐藏内容">
            <el-checkbox v-model="form.hideTarget">同时隐藏被举报内容</el-checkbox>
          </el-form-item>
          <el-form-item label="处罚作者">
            <el-select v-model="form.punishType" placeholder="不处罚" clearable>
              <el-option label="警告" value="warn" />
              <el-option label="禁言 7 天" value="mute7" />
              <el-option label="禁言 30 天" value="mute30" />
              <el-option label="永久禁言" value="muteForever" />
              <el-option label="封禁" value="ban" />
            </el-select>
          </el-form-item>
          <el-form-item v-if="form.punishType" label="处罚说明">
            <el-input
              v-model="form.punishReason"
              type="textarea"
              :rows="2"
              maxlength="255"
              show-word-limit
            />
          </el-form-item>
        </template>
      </el-form>
      <template #footer>
        <el-button @click="handleVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitHandle">
          提交
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="snapshotVisible" title="举报快照" width="520px">
      <pre class="snapshot">{{ snapshotText }}</pre>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { handleReport, pageReports } from "@/api/interview";
import type { ReportItem } from "@/api/interview";
import { ElMessage, ElMessageBox } from "element-plus";
import { onMounted, reactive, ref } from "vue";
import ListLayout from "../components/ListLayout.vue";

const columns = [
  { prop: "reporterName", label: "举报人", width: 110 },
  { prop: "targetType", label: "目标", width: 90 },
  { prop: "reasonType", label: "类型", width: 110 },
  { prop: "reasonText", label: "说明", minWidth: 240 },
  { prop: "status", label: "状态", width: 90 },
  { prop: "createTime", label: "提交时间", width: 170 }
];

const statusOptions = [
  { label: "待处理", value: 0 },
  { label: "已处置", value: 1 },
  { label: "驳回", value: 2 }
];

const targetTypes: Record<number, string> = {
  1: "面经",
  2: "评论",
  3: "纠错评论"
};

const reasonTypes: Record<number, string> = {
  1: "广告引流",
  2: "辱骂攻击",
  3: "侵犯隐私",
  4: "内容不实",
  5: "其他",
  6: "违法违规"
};

const rows = ref<ReportItem[]>([]);
const total = ref(0);
const loading = ref(false);
const pageNo = ref(1);
const pageSize = 10;
const query = reactive({ status: undefined as number | undefined });

const handleVisible = ref(false);
const snapshotVisible = ref(false);
const submitting = ref(false);
const snapshotText = ref("");
const current = ref<ReportItem | null>(null);
const form = reactive({
  action: "dispose" as "dispose" | "reject",
  hideTarget: true,
  punishType: "" as string,
  punishReason: ""
});

async function load() {
  loading.value = true;
  try {
    const res = await pageReports({
      status: query.status,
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

function onSearch(payload: { status?: number }) {
  query.status = payload.status;
  pageNo.value = 1;
  load();
}

function onPageChange(page: number) {
  pageNo.value = page;
  load();
}

function openHandle(row: ReportItem) {
  current.value = row;
  form.action = "dispose";
  form.hideTarget = true;
  form.punishType = "";
  form.punishReason = "";
  handleVisible.value = true;
}

function openSnapshot(row: ReportItem) {
  try {
    snapshotText.value = JSON.stringify(JSON.parse(row.snapshot), null, 2);
  } catch {
    snapshotText.value = row.snapshot;
  }
  snapshotVisible.value = true;
}

async function submitHandle() {
  if (!current.value) return;
  submitting.value = true;
  try {
    await handleReport(current.value.id, {
      action: form.action,
      ...(form.action === "dispose"
        ? {
            hideTarget: form.hideTarget,
            ...(form.punishType ? { punishType: form.punishType } : {}),
            ...(form.punishType && form.punishReason.trim()
              ? { punishReason: form.punishReason.trim() }
              : {})
          }
        : {})
    });
    ElMessage.success("已提交");
    handleVisible.value = false;
    load();
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : "操作失败");
  } finally {
    submitting.value = false;
  }
}

async function reject(row: ReportItem) {
  try {
    await ElMessageBox.confirm("确认驳回该举报？", "驳回举报", {
      type: "warning"
    });
    await handleReport(row.id, { action: "reject" });
    ElMessage.success("已驳回");
    load();
  } catch (error) {
    if (error !== "cancel") {
      ElMessage.error(error instanceof Error ? error.message : "操作失败");
    }
  }
}

function targetLabel(type: number) {
  return targetTypes[type] ?? "未知";
}

function reasonLabel(type: number) {
  return reasonTypes[type] ?? "其他";
}

type TagType = "primary" | "success" | "warning" | "danger" | "info";

function reasonTagType(type: number): TagType {
  if (type === 2 || type === 3 || type === 6) return "danger";
  if (type === 1) return "warning";
  return "info";
}

function statusLabel(status: number) {
  return statusOptions.find(item => item.value === status)?.label ?? "未知";
}

function statusTagType(status: number): TagType {
  const map: Record<number, TagType> = {
    0: "warning",
    1: "success",
    2: "info"
  };
  return map[status] ?? "info";
}

onMounted(load);
</script>

<style lang="scss" scoped>
.snapshot {
  margin: 0;
  padding: 12px;
  border-radius: 8px;
  background: var(--el-fill-color-light);
  font-size: 12px;
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-all;
}
</style>
