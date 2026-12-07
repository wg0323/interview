<template>
  <div>
    <ListLayout
      title="面经审核"
      description="先审后发；通过后进入面经列表与搜索索引，驳回原因会通知作者。"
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
      <template #actions>
        <el-button size="small" @click="load">刷新队列</el-button>
      </template>
      <template #cell-company="{ row }">
        <span>{{ row.company }}</span>
        <el-tag v-if="row.companyAnonymous" size="small" type="info" class="ml-1">
          匿名
        </el-tag>
      </template>
      <template #cell-result="{ row }">
        <el-tag :type="resultTagType(row.result)" size="small">
          {{ row.result }}
        </el-tag>
      </template>
      <template #cell-status="{ row }">
        <el-tag :type="statusTagType(row.status)" size="small">
          {{ statusLabel(row.status) }}
        </el-tag>
      </template>
      <template #actions-cell="{ row }">
        <el-button link type="primary" size="small" @click="openDetail(row)">
          详情
        </el-button>
        <template v-if="row.status === 0">
          <el-button link type="success" size="small" @click="approve(row)">
            通过
          </el-button>
          <el-button link type="danger" size="small" @click="reject(row)">
            驳回
          </el-button>
        </template>
        <el-button
          v-if="row.status === 1"
          link
          type="warning"
          size="small"
          @click="offline(row)"
        >
          下架
        </el-button>
      </template>
    </ListLayout>

    <el-drawer
      v-model="detailVisible"
      title="面经详情"
      direction="rtl"
      size="720px"
      :destroy-on-close="true"
    >
      <div v-loading="detailLoading">
        <el-descriptions v-if="current" :column="2" border>
          <el-descriptions-item label="公司">
            {{ current.company }}
            <el-tag v-if="current.companyAnonymous" size="small" type="info">
              匿名
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="岗位">{{ current.role }}</el-descriptions-item>
          <el-descriptions-item label="面试日期">
            {{ current.interviewDate }}
          </el-descriptions-item>
          <el-descriptions-item label="轮次">{{ current.round }}</el-descriptions-item>
          <el-descriptions-item label="结果">{{ current.result }}</el-descriptions-item>
          <el-descriptions-item label="作者">{{ current.authorName }}</el-descriptions-item>
          <el-descriptions-item label="手机号">
            {{ current.phoneLast4 ? `****${current.phoneLast4}` : "未绑定" }}
          </el-descriptions-item>
          <el-descriptions-item label="状态">
            {{ statusLabel(current.status) }}
          </el-descriptions-item>
          <el-descriptions-item label="提交时间">
            {{ current.createTime }}
          </el-descriptions-item>
          <el-descriptions-item label="点赞/评论">
            {{ current.likeCount }} / {{ current.commentCount }}
          </el-descriptions-item>
        </el-descriptions>

        <template v-if="current">
          <h4 class="detail-title">正文</h4>
          <pre class="detail-content">{{ current.content }}</pre>

          <template v-if="current.questions?.length">
            <h4 class="detail-title">引用题目</h4>
            <ul class="detail-list">
              <li v-for="(item, index) in current.questions" :key="index">
                {{ item.title }}
                <el-tag v-if="item.pending" size="small" type="warning">待审</el-tag>
              </li>
            </ul>
          </template>

          <template v-if="current.supplements?.length">
            <h4 class="detail-title">补充题目</h4>
            <ul class="detail-list">
              <li v-for="item in current.supplements" :key="item.id">
                {{ item.title }}
              </li>
            </ul>
          </template>

          <el-alert
            v-if="current.rejectReason"
            class="mt-3"
            type="error"
            :closable="false"
            :title="`驳回原因：${current.rejectReason}`"
          />
        </template>
      </div>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import {
  approveExperience,
  getAdminExperienceDetail,
  offlineExperience,
  pageExperiences,
  rejectExperience
} from "@/api/interview";
import type { AdminExperienceDetail, AdminExperienceItem } from "@/api/interview";
import { ElMessage, ElMessageBox } from "element-plus";
import { onMounted, reactive, ref } from "vue";
import ListLayout from "../components/ListLayout.vue";

const columns = [
  { prop: "company", label: "公司", minWidth: 140 },
  { prop: "role", label: "岗位", minWidth: 130 },
  { prop: "round", label: "轮次", width: 90 },
  { prop: "result", label: "结果", width: 90 },
  { prop: "authorName", label: "作者", width: 110 },
  { prop: "status", label: "状态", width: 90 },
  { prop: "createTime", label: "提交时间", width: 170 }
];

const statusOptions = [
  { label: "待审", value: 0 },
  { label: "已发布", value: 1 },
  { label: "已驳回", value: 2 },
  { label: "已下架", value: 3 }
];

const rows = ref<AdminExperienceItem[]>([]);
const total = ref(0);
const loading = ref(false);
const query = reactive({
  status: undefined as number | undefined,
  pageNo: 1,
  pageSize: 10
});

const detailVisible = ref(false);
const detailLoading = ref(false);
const current = ref<AdminExperienceDetail | null>(null);

async function load() {
  loading.value = true;
  try {
    const res = await pageExperiences({ ...query });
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

function onPageChange(page: number) {
  query.pageNo = page;
  load();
}

async function openDetail(row: AdminExperienceItem) {
  detailVisible.value = true;
  detailLoading.value = true;
  current.value = null;
  try {
    const res = await getAdminExperienceDetail(row.id);
    current.value = res.data;
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : "详情加载失败");
  } finally {
    detailLoading.value = false;
  }
}

async function approve(row: AdminExperienceItem) {
  try {
    await ElMessageBox.confirm(
      `确认通过「${row.company} · ${row.role}」？`,
      "审核通过",
      { type: "warning" }
    );
    await approveExperience(row.id);
    ElMessage.success("已通过");
    load();
  } catch (error) {
    if (error !== "cancel") {
      ElMessage.error(error instanceof Error ? error.message : "操作失败");
    }
  }
}

async function reject(row: AdminExperienceItem) {
  try {
    const { value } = await ElMessageBox.prompt("请输入驳回原因", "驳回面经", {
      inputPlaceholder: "5~200 字，将展示给作者",
      inputValidator: input =>
        (input?.trim().length ?? 0) >= 5 || "驳回原因至少 5 个字"
    });
    await rejectExperience(row.id, value.trim());
    ElMessage.success("已驳回");
    load();
  } catch (error) {
    if (error !== "cancel") {
      ElMessage.error(error instanceof Error ? error.message : "操作失败");
    }
  }
}

async function offline(row: AdminExperienceItem) {
  try {
    await ElMessageBox.confirm(
      "下架后小程序与搜索均不可见，确认下架？",
      "下架面经",
      { type: "warning" }
    );
    await offlineExperience(row.id);
    ElMessage.success("已下架");
    load();
  } catch (error) {
    if (error !== "cancel") {
      ElMessage.error(error instanceof Error ? error.message : "操作失败");
    }
  }
}

function statusLabel(status: number) {
  return statusOptions.find(item => item.value === status)?.label ?? "未知";
}

type TagType = "primary" | "success" | "warning" | "danger" | "info";

function statusTagType(status: number): TagType {
  const map: Record<number, TagType> = {
    0: "warning",
    1: "success",
    2: "danger",
    3: "info"
  };
  return map[status] ?? "info";
}

function resultTagType(result: string): TagType {
  const map: Record<string, TagType> = {
    通过: "success",
    未通过: "danger",
    待定: "info"
  };
  return map[result] ?? "info";
}

onMounted(load);
</script>

<style lang="scss" scoped>
.detail-title {
  margin: 16px 0 8px;
  font-size: 14px;
  color: var(--el-text-color-primary);
}

.detail-content {
  margin: 0;
  padding: 12px;
  border-radius: 8px;
  background: var(--el-fill-color-light);
  font-size: 13px;
  line-height: 1.7;
  white-space: pre-wrap;
  word-break: break-word;
}

.detail-list {
  margin: 0;
  padding-left: 18px;
  font-size: 13px;
  line-height: 1.9;
}
</style>
