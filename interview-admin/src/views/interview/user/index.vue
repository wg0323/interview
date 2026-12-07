<template>
  <div>
    <ListLayout
      title="用户管理"
      description="按昵称或手机号后四位检索；处罚结果影响发布与登录。"
      :columns="columns"
      :rows="rows"
      :total="total"
      search-placeholder="昵称或手机号后四位"
      :status-options="statusOptions"
      :action-width="200"
      :loading="loading"
      :mock-hint="false"
      :page-no="query.pageNo"
      :page-size="query.pageSize"
      @search="onSearch"
      @page-change="onPageChange"
    >
      <template #cell-phone="{ row }">
        {{ row.phoneLast4 ? `****${row.phoneLast4}` : "未绑定" }}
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
        <el-button link type="warning" size="small" @click="openPunish(row)">
          处罚
        </el-button>
      </template>
    </ListLayout>

    <el-dialog v-model="detailVisible" title="用户详情" width="560px">
      <el-descriptions v-if="detail" :column="2" border>
        <el-descriptions-item label="昵称">
          {{ detail.nickname }}
        </el-descriptions-item>
        <el-descriptions-item label="用户 ID">
          {{ detail.id }}
        </el-descriptions-item>
        <el-descriptions-item label="手机号">
          {{ detail.phoneLast4 ? `****${detail.phoneLast4}` : "未绑定" }}
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          {{ statusLabel(detail.status) }}
        </el-descriptions-item>
        <el-descriptions-item label="面经数">
          {{ detail.experienceCount }}
        </el-descriptions-item>
        <el-descriptions-item label="评论数">
          {{ detail.commentCount }}
        </el-descriptions-item>
        <el-descriptions-item label="禁言到期">
          {{ detail.muteUntil || "—" }}
        </el-descriptions-item>
        <el-descriptions-item label="最近登录">
          {{ detail.lastLoginTime || "—" }}
        </el-descriptions-item>
        <el-descriptions-item label="注册时间">
          {{ detail.createTime }}
        </el-descriptions-item>
      </el-descriptions>
      <el-empty v-else description="加载中…" />
    </el-dialog>

    <el-dialog v-model="punishVisible" title="用户处罚" width="480px">
      <el-form label-width="80px">
        <el-form-item label="处罚类型">
          <el-select v-model="punishForm.type" placeholder="请选择">
            <el-option label="警告" value="warn" />
            <el-option label="禁言 7 天" value="mute7" />
            <el-option label="禁言 30 天" value="mute30" />
            <el-option label="永久禁言" value="muteForever" />
            <el-option label="封禁" value="ban" />
            <el-option label="解除处罚" value="unban" />
          </el-select>
        </el-form-item>
        <el-form-item label="处罚说明">
          <el-input
            v-model="punishForm.reason"
            type="textarea"
            :rows="3"
            maxlength="255"
            show-word-limit
            placeholder="选填，最多 255 字"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="punishVisible = false">取消</el-button>
        <el-button
          type="primary"
          :loading="submitting"
          :disabled="!punishForm.type"
          @click="submitPunish"
        >
          提交
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { getUserDetail, pageUsers, punishUser } from "@/api/interview";
import type { AdminAppUserDetail, AdminAppUserItem } from "@/api/interview";
import { ElMessage } from "element-plus";
import { onMounted, reactive, ref } from "vue";
import ListLayout from "../components/ListLayout.vue";

const columns = [
  { prop: "nickname", label: "昵称", minWidth: 130 },
  { prop: "phone", label: "手机号", width: 130 },
  { prop: "status", label: "状态", width: 90 },
  { prop: "lastLoginTime", label: "最近登录", width: 170 },
  { prop: "createTime", label: "注册时间", width: 170 }
];

const statusOptions = [
  { label: "正常", value: 0 },
  { label: "禁言", value: 1 },
  { label: "封禁", value: 2 }
];

const rows = ref<AdminAppUserItem[]>([]);
const total = ref(0);
const loading = ref(false);
const query = reactive({
  keyword: "",
  status: undefined as number | undefined,
  pageNo: 1,
  pageSize: 10
});

const detailVisible = ref(false);
const detail = ref<AdminAppUserDetail | null>(null);
const punishVisible = ref(false);
const submitting = ref(false);
const current = ref<AdminAppUserItem | null>(null);
const punishForm = reactive({ type: "", reason: "" });

async function load() {
  loading.value = true;
  try {
    const res = await pageUsers({ ...query });
    rows.value = res.data.records;
    total.value = res.data.total;
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : "加载失败");
  } finally {
    loading.value = false;
  }
}

function onSearch(payload: { keyword: string; status?: number }) {
  query.keyword = payload.keyword;
  query.status = payload.status;
  query.pageNo = 1;
  load();
}

function onPageChange(page: number) {
  query.pageNo = page;
  load();
}

async function openDetail(row: AdminAppUserItem) {
  current.value = row;
  detail.value = null;
  detailVisible.value = true;
  try {
    const res = await getUserDetail(row.id);
    detail.value = res.data;
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : "详情加载失败");
  }
}

function openPunish(row: AdminAppUserItem) {
  current.value = row;
  punishForm.type = "";
  punishForm.reason = "";
  punishVisible.value = true;
}

async function submitPunish() {
  if (!current.value || !punishForm.type) return;
  submitting.value = true;
  try {
    await punishUser(current.value.id, {
      type: punishForm.type,
      ...(punishForm.reason.trim() ? { reason: punishForm.reason.trim() } : {})
    });
    ElMessage.success("已提交处罚");
    punishVisible.value = false;
    load();
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : "操作失败");
  } finally {
    submitting.value = false;
  }
}

function statusLabel(status: number) {
  return statusOptions.find(item => item.value === status)?.label ?? "未知";
}

type TagType = "primary" | "success" | "warning" | "danger" | "info";

function statusTagType(status: number): TagType {
  const map: Record<number, TagType> = {
    0: "success",
    1: "warning",
    2: "danger"
  };
  return map[status] ?? "info";
}

onMounted(load);
</script>
