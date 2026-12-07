<template>
  <div>
    <ListLayout
      title="分类管理"
      description="分类状态与排序影响小程序筛选；下线分类不可再用于生成题单。"
      :columns="columns"
      :rows="filteredRows"
      :total="filteredRows.length"
      search-placeholder="搜索分类名称"
      :status-options="statusOptions"
      :action-width="160"
      :loading="loading"
      :mock-hint="false"
      :page-size="Math.max(filteredRows.length, 10)"
      @search="onSearch"
    >
      <template #toolbar>
        <el-button type="primary" @click="openCreate">新增分类</el-button>
      </template>
      <template #cell-status="{ row }">
        <el-tag :type="statusTagType(row.status)" size="small">
          {{ statusLabel(row.status) }}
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

    <el-dialog
      v-model="dialogVisible"
      :title="editingId ? '编辑分类' : '新增分类'"
      width="520px"
    >
      <el-form label-width="90px">
        <el-form-item label="名称">
          <el-input v-model="form.name" maxlength="32" show-word-limit />
        </el-form-item>
        <el-form-item label="说明">
          <el-input v-model="form.description" maxlength="128" show-word-limit />
        </el-form-item>
        <el-form-item label="分类图">
          <div class="category-image-field">
            <el-upload
              v-loading="uploading"
              class="category-image-upload"
              :show-file-list="false"
              :disabled="uploading"
              :before-upload="beforeCategoryImageUpload"
              :http-request="uploadCategoryImage"
              accept="image/png,image/jpeg,image/webp"
            >
              <img
                v-if="form.imageUrl"
                :src="form.imageUrl"
                class="category-image"
                alt="分类图"
              />
              <span v-else class="category-image-empty">点击上传</span>
            </el-upload>
            <el-button
              v-if="form.imageUrl"
              link
              type="danger"
              size="small"
              @click="form.imageUrl = ''"
            >
              移除
            </el-button>
          </div>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" :max="9999" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status">
            <el-option label="上线" :value="1" />
            <el-option label="即将上线" :value="2" />
            <el-option label="下线" :value="0" />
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
  createCategory,
  deleteCategory,
  listCategories,
  presignCategoryImage,
  updateCategory
} from "@/api/interview";
import type { AdminCategory } from "@/api/interview";
import { ElMessage, ElMessageBox } from "element-plus";
import type { UploadRequestOptions } from "element-plus";
import { computed, onMounted, reactive, ref } from "vue";
import ListLayout from "../components/ListLayout.vue";

const columns = [
  { prop: "name", label: "分类名称", minWidth: 160 },
  { prop: "description", label: "说明", minWidth: 200 },
  { prop: "questionCount", label: "题目数", width: 100 },
  { prop: "sort", label: "排序", width: 90 },
  { prop: "status", label: "状态", width: 100 },
  { prop: "updateTime", label: "更新时间", width: 170 }
];

const statusOptions = [
  { label: "上线", value: 1 },
  { label: "即将上线", value: 2 },
  { label: "下线", value: 0 }
];

const allRows = ref<AdminCategory[]>([]);
const loading = ref(false);
const keyword = ref("");
const statusFilter = ref<number | undefined>();

const filteredRows = computed(() =>
  allRows.value.filter(row => {
    const matchKeyword =
      !keyword.value || row.name.includes(keyword.value.trim());
    const matchStatus =
      statusFilter.value === undefined || row.status === statusFilter.value;
    return matchKeyword && matchStatus;
  })
);

const dialogVisible = ref(false);
const submitting = ref(false);
const uploading = ref(false);
const editingId = ref("");
const form = reactive({
  name: "",
  description: "",
  imageUrl: "",
  sort: 0,
  status: 1
});

async function load() {
  loading.value = true;
  try {
    const res = await listCategories();
    allRows.value = res.data;
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : "加载失败");
  } finally {
    loading.value = false;
  }
}

function onSearch(payload: { keyword: string; status?: number }) {
  keyword.value = payload.keyword;
  statusFilter.value = payload.status;
}

function openCreate() {
  editingId.value = "";
  form.name = "";
  form.description = "";
  form.imageUrl = "";
  form.sort = (allRows.value.at(-1)?.sort ?? 0) + 1;
  form.status = 1;
  dialogVisible.value = true;
}

function openEdit(row: AdminCategory) {
  editingId.value = row.id;
  form.name = row.name;
  form.description = row.description ?? "";
  form.imageUrl = row.imageUrl ?? "";
  form.sort = row.sort;
  form.status = row.status;
  dialogVisible.value = true;
}

function beforeCategoryImageUpload(file: File) {
  if (!["image/png", "image/jpeg", "image/webp"].includes(file.type)) {
    ElMessage.warning("仅支持 JPG/PNG/WEBP 图片");
    return false;
  }
  return true;
}

async function uploadCategoryImage(options: UploadRequestOptions) {
  uploading.value = true;
  try {
    const file = options.file;
    const res = await presignCategoryImage(file.type);
    const upload = await fetch(res.data.uploadUrl, {
      method: "PUT",
      headers: { "Content-Type": file.type },
      body: file
    });
    if (!upload.ok) {
      throw new Error("图片上传失败");
    }
    form.imageUrl = res.data.publicUrl;
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : "图片上传失败");
  } finally {
    uploading.value = false;
  }
}

async function submit() {
  if (!form.name.trim()) {
    ElMessage.warning("请输入分类名称");
    return;
  }
  submitting.value = true;
  try {
    const payload = {
      name: form.name.trim(),
      description: form.description.trim() || undefined,
      imageUrl: form.imageUrl.trim() || undefined,
      sort: form.sort,
      status: form.status
    };
    if (editingId.value) {
      await updateCategory(editingId.value, payload);
      ElMessage.success("已更新");
    } else {
      await createCategory(payload);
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

async function remove(row: AdminCategory) {
  try {
    await ElMessageBox.confirm(`删除分类「${row.name}」？`, "删除分类", {
      type: "warning"
    });
    await deleteCategory(row.id);
    ElMessage.success("已删除");
    load();
  } catch (error) {
    if (error !== "cancel") {
      ElMessage.error(error instanceof Error ? error.message : "删除失败");
    }
  }
}

function statusLabel(status: number) {
  return statusOptions.find(item => item.value === status)?.label ?? "未知";
}

type TagType = "primary" | "success" | "warning" | "danger" | "info";

function statusTagType(status: number): TagType {
  const map: Record<number, TagType> = {
    0: "info",
    1: "success",
    2: "warning"
  };
  return map[status] ?? "info";
}

onMounted(load);
</script>

<style lang="scss" scoped>
.category-image-field {
  display: flex;
  align-items: center;
  gap: 8px;
}

.category-image-upload {
  :deep(.el-upload) {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 88px;
    height: 88px;
    overflow: hidden;
    border: 1px dashed var(--el-border-color);
    border-radius: 8px;
    cursor: pointer;
    transition: border-color 0.2s;

    &:hover {
      border-color: var(--el-color-primary);
    }
  }
}

.category-image {
  display: block;
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.category-image-empty {
  font-size: 12px;
  color: var(--el-text-color-secondary);
}
</style>
