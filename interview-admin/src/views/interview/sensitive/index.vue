<template>
  <div>
    <ListLayout
      title="敏感词"
      description="命中敏感词的内容转人工待审；改动词库后立即刷新内存快照。"
      :columns="columns"
      :rows="rows"
      :total="total"
      search-placeholder="搜索敏感词"
      :status-options="statusOptions"
      :action-width="160"
      :loading="loading"
      :mock-hint="false"
      :page-no="query.pageNo"
      :page-size="query.pageSize"
      @search="onSearch"
      @page-change="onPageChange"
    >
      <template #toolbar>
        <el-button type="primary" @click="openCreate">新增敏感词</el-button>
      </template>
      <template #cell-status="{ row }">
        <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
          {{ row.status === 1 ? "启用" : "停用" }}
        </el-tag>
      </template>
      <template #actions-cell="{ row }">
        <el-button link type="primary" size="small" @click="openEdit(row)">
          编辑
        </el-button>
        <el-button link type="danger" size="small" @click="remove(row)">
          删除
        </el-button>
      </template>
    </ListLayout>

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑敏感词' : '新增敏感词'" width="460px">
      <el-form label-width="80px">
        <el-form-item label="敏感词">
          <el-input
            v-model="form.word"
            maxlength="64"
            show-word-limit
            placeholder="最多 64 个字"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status">
            <el-option label="启用" :value="1" />
            <el-option label="停用" :value="0" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submit">
          保存
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import {
  createSensitiveWord,
  deleteSensitiveWord,
  pageSensitiveWords,
  updateSensitiveWord
} from "@/api/interview";
import type { SensitiveWordItem } from "@/api/interview";
import { ElMessage, ElMessageBox } from "element-plus";
import { onMounted, reactive, ref } from "vue";
import ListLayout from "../components/ListLayout.vue";

const columns = [
  { prop: "word", label: "敏感词", minWidth: 220 },
  { prop: "status", label: "状态", width: 100 },
  { prop: "createTime", label: "创建时间", width: 170 }
];

const statusOptions = [
  { label: "停用", value: 0 },
  { label: "启用", value: 1 }
];

const rows = ref<SensitiveWordItem[]>([]);
const total = ref(0);
const loading = ref(false);
const query = reactive({
  keyword: "",
  status: undefined as number | undefined,
  pageNo: 1,
  pageSize: 10
});

const dialogVisible = ref(false);
const submitting = ref(false);
const editingId = ref("");
const form = reactive({ word: "", status: 1 });

async function load() {
  loading.value = true;
  try {
    const res = await pageSensitiveWords({ ...query });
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

function openCreate() {
  editingId.value = "";
  form.word = "";
  form.status = 1;
  dialogVisible.value = true;
}

function openEdit(row: SensitiveWordItem) {
  editingId.value = row.id;
  form.word = row.word;
  form.status = row.status;
  dialogVisible.value = true;
}

async function submit() {
  const word = form.word.trim();
  if (!word) {
    ElMessage.warning("请输入敏感词");
    return;
  }
  submitting.value = true;
  try {
    if (editingId.value) {
      await updateSensitiveWord(editingId.value, { word, status: form.status });
      ElMessage.success("已更新");
    } else {
      await createSensitiveWord({ word, status: form.status });
      ElMessage.success("已新增");
    }
    dialogVisible.value = false;
    load();
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : "保存失败");
  } finally {
    submitting.value = false;
  }
}

async function remove(row: SensitiveWordItem) {
  try {
    await ElMessageBox.confirm(`删除敏感词「${row.word}」？`, "删除敏感词", {
      type: "warning"
    });
    await deleteSensitiveWord(row.id);
    ElMessage.success("已删除");
    load();
  } catch (error) {
    if (error !== "cancel") {
      ElMessage.error(error instanceof Error ? error.message : "删除失败");
    }
  }
}

onMounted(load);
</script>
