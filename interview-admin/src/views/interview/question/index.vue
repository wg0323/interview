<template>
  <div>
    <ListLayout
      title="题目管理"
      description="答案支持 Markdown；下架后小程序与搜索均不可见，并同步 ES 索引。"
      :columns="columns"
      :rows="rows"
      :total="total"
      search-placeholder="标题前缀搜索（不支持 % 与 _）"
      :status-options="statusOptions"
      :action-width="260"
      :loading="loading"
      :mock-hint="false"
      :page-no="query.pageNo"
      :page-size="query.pageSize"
      @search="onSearch"
      @page-change="onPageChange"
    >
      <template #filters>
        <el-select
          v-model="query.categoryId"
          placeholder="全部分类"
          clearable
          filterable
          style="width: 150px"
          @change="onFilterChange"
        >
          <el-option
            v-for="item in categories"
            :key="item.id"
            :label="item.name"
            :value="item.id"
          />
        </el-select>
        <el-select
          v-model="query.difficulty"
          placeholder="全部难度"
          clearable
          style="width: 120px"
          @change="onFilterChange"
        >
          <el-option label="简单" :value="1" />
          <el-option label="中等" :value="2" />
          <el-option label="困难" :value="3" />
        </el-select>
        <el-select
          v-model="query.type"
          placeholder="全部题型"
          clearable
          style="width: 120px"
          @change="onFilterChange"
        >
          <el-option label="基础题" :value="1" />
          <el-option label="场景题" :value="2" />
          <el-option label="排查题" :value="3" />
        </el-select>
        <el-select
          v-model="query.answerSourceType"
          placeholder="全部来源"
          clearable
          style="width: 120px"
          @change="onFilterChange"
        >
          <el-option label="原文" :value="0" />
          <el-option label="改写" :value="1" />
          <el-option label="AI 补写" :value="2" />
        </el-select>
        <el-select
          v-model="query.reviewStatus"
          placeholder="全部校对"
          clearable
          style="width: 120px"
          @change="onFilterChange"
        >
          <el-option label="未校对" :value="0" />
          <el-option label="通过" :value="1" />
          <el-option label="存疑" :value="2" />
        </el-select>
      </template>
      <template #toolbar>
        <el-button type="primary" @click="openCreate">新增题目</el-button>
      </template>
      <template #cell-difficulty="{ row }">
        <el-tag :type="difficultyTagType(row.difficulty)" size="small">
          {{ difficultyLabel(row.difficulty) }}
        </el-tag>
      </template>
      <template #cell-type="{ row }">
        {{ typeLabel(row.type) }}
      </template>
      <template #cell-answerSourceType="{ row }">
        <el-tag :type="sourceTagType(row.answerSourceType)" size="small">
          {{ sourceLabel(row.answerSourceType) }}
        </el-tag>
      </template>
      <template #cell-reviewStatus="{ row }">
        <el-tag :type="reviewTagType(row.reviewStatus)" size="small">
          {{ reviewLabel(row.reviewStatus) }}
        </el-tag>
      </template>
      <template #cell-status="{ row }">
        <el-tag :type="statusTagType(row.status)" size="small">
          {{ statusLabel(row.status) }}
        </el-tag>
      </template>
      <template #actions-cell="{ row }">
        <el-button link type="primary" size="small" @click="openEdit(row.id)">
          编辑
        </el-button>
        <el-button link type="primary" size="small" @click="openReview(row.id)">
          校对
        </el-button>
        <el-button
          v-if="row.status === 1"
          link
          type="warning"
          size="small"
          @click="togglePublish(row, 2)"
        >
          下架
        </el-button>
        <el-button
          v-else
          link
          type="success"
          size="small"
          @click="togglePublish(row, 1)"
        >
          发布
        </el-button>
        <el-button link type="danger" size="small" @click="remove(row)">
          删除
        </el-button>
      </template>
    </ListLayout>

    <el-dialog
      v-model="dialogVisible"
      :title="editingId ? '编辑题目' : '新增题目'"
      fullscreen
    >
      <el-form label-width="90px" class="question-form">
        <el-form-item label="题目">
          <el-input v-model="form.title" maxlength="255" show-word-limit />
        </el-form-item>
        <el-row :gutter="12">
          <el-col :span="8">
            <el-form-item label="分类">
              <el-select v-model="form.categoryId" filterable>
                <el-option
                  v-for="item in categories"
                  :key="item.id"
                  :label="item.name"
                  :value="item.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="难度">
              <el-select v-model="form.difficulty">
                <el-option label="简单" :value="1" />
                <el-option label="中等" :value="2" />
                <el-option label="困难" :value="3" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="题型">
              <el-select v-model="form.type">
                <el-option label="基础题" :value="1" />
                <el-option label="场景题" :value="2" />
                <el-option label="排查题" :value="3" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="标签">
          <el-select
            v-model="form.tagIds"
            multiple
            filterable
            :multiple-limit="3"
            placeholder="最多 3 个"
          >
            <el-option
              v-for="item in tags"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="答案" class="answer-form-item">
          <MdEditor
            v-model="form.answerMd"
            language="zh-CN"
            preview-theme="github"
            class="answer-editor"
            @onUploadImg="onUploadImg"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status">
            <el-option label="草稿" :value="0" />
            <el-option label="已发布" :value="1" />
            <el-option label="已下架" :value="2" />
          </el-select>
        </el-form-item>
        <el-row :gutter="12">
          <el-col :span="8">
            <el-form-item label="来源公司">
              <el-input v-model="form.sourceCompany" maxlength="64" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="来源岗位">
              <el-input v-model="form.sourceRole" maxlength="64" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="来源年份">
              <el-input-number
                v-model="form.sourceYear"
                :min="1900"
                :max="2100"
                controls-position="right"
              />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="save">
          保存
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="reviewVisible" title="内容校对" width="760px">
      <div v-if="reviewDetail">
        <h4 class="review-title">{{ reviewDetail.title }}</h4>
        <MdPreview
          :model-value="reviewDetail.answerMd"
          preview-theme="github"
          class="review-preview"
        />
        <el-input
          v-model="reviewNote"
          class="mt-3"
          type="textarea"
          :rows="2"
          maxlength="255"
          show-word-limit
          placeholder="校对备注（可选）"
        />
      </div>
      <template #footer>
        <el-button @click="reviewVisible = false">取消</el-button>
        <el-button type="warning" :loading="reviewing" @click="submitReview(2)">
          存疑
        </el-button>
        <el-button type="success" :loading="reviewing" @click="submitReview(1)">
          通过
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import {
  createQuestion,
  deleteQuestion,
  getAdminQuestion,
  listCategories,
  listTags,
  pageQuestions,
  presignImage,
  reviewQuestion,
  updateQuestion
} from "@/api/interview";
import type {
  AdminCategory,
  AdminQuestionDetail,
  AdminQuestionItem,
  AdminTag,
  QuestionPayload
} from "@/api/interview";
import { ElMessage, ElMessageBox } from "element-plus";
import { MdEditor, MdPreview } from "md-editor-v3";
import "md-editor-v3/lib/style.css";
import { onMounted, reactive, ref } from "vue";
import ListLayout from "../components/ListLayout.vue";

const columns = [
  { prop: "title", label: "题目", minWidth: 320 },
  { prop: "categoryName", label: "分类", width: 110 },
  { prop: "difficulty", label: "难度", width: 90 },
  { prop: "type", label: "题型", width: 90 },
  { prop: "answerSourceType", label: "来源", width: 90 },
  { prop: "reviewStatus", label: "校对", width: 90 },
  { prop: "status", label: "状态", width: 90 },
  { prop: "updateTime", label: "更新时间", width: 170 }
];

const statusOptions = [
  { label: "草稿", value: 0 },
  { label: "已发布", value: 1 },
  { label: "已下架", value: 2 }
];

const difficultyLabels: Record<number, string> = {
  1: "简单",
  2: "中等",
  3: "困难"
};

const typeLabels: Record<number, string> = {
  1: "基础题",
  2: "场景题",
  3: "排查题"
};

const rows = ref<AdminQuestionItem[]>([]);
const total = ref(0);
const loading = ref(false);
const categories = ref<AdminCategory[]>([]);
const tags = ref<AdminTag[]>([]);
const query = reactive({
  keyword: "",
  categoryId: undefined as string | undefined,
  difficulty: undefined as number | undefined,
  type: undefined as number | undefined,
  answerSourceType: undefined as number | undefined,
  reviewStatus: undefined as number | undefined,
  status: undefined as number | undefined,
  pageNo: 1,
  pageSize: 10
});

const dialogVisible = ref(false);
const submitting = ref(false);
const editingId = ref("");
const form = reactive({
  title: "",
  categoryId: "",
  difficulty: 2,
  type: 1,
  tagIds: [] as string[],
  answerMd: "",
  status: 0,
  sourceCompany: "",
  sourceRole: "",
  sourceYear: undefined as number | undefined
});

async function load() {
  loading.value = true;
  try {
    const res = await pageQuestions({ ...query });
    rows.value = res.data.records;
    total.value = res.data.total;
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : "加载失败");
  } finally {
    loading.value = false;
  }
}

async function loadOptions() {
  try {
    const [categoryRes, tagRes] = await Promise.all([
      listCategories(),
      listTags()
    ]);
    categories.value = categoryRes.data;
    tags.value = tagRes.data;
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : "选项加载失败");
  }
}

function onSearch(payload: { keyword: string; status?: number }) {
  query.keyword = payload.keyword;
  query.status = payload.status;
  query.pageNo = 1;
  load();
}

function onFilterChange() {
  query.pageNo = 1;
  load();
}

function onPageChange(page: number) {
  query.pageNo = page;
  load();
}

function openCreate() {
  editingId.value = "";
  form.title = "";
  form.categoryId = categories.value[0]?.id ?? "";
  form.difficulty = 2;
  form.type = 1;
  form.tagIds = [];
  form.answerMd = "";
  form.status = 0;
  form.sourceCompany = "";
  form.sourceRole = "";
  form.sourceYear = undefined;
  dialogVisible.value = true;
}

async function openEdit(id: string) {
  try {
    const res = await getAdminQuestion(id);
    const detail = res.data;
    editingId.value = id;
    form.title = detail.title;
    form.categoryId = detail.categoryId;
    form.difficulty = detail.difficulty;
    form.type = detail.type;
    form.tagIds = detail.tags.map(tag => tag.id);
    form.answerMd = detail.answerMd;
    form.status = detail.status;
    form.sourceCompany = detail.sourceCompany ?? "";
    form.sourceRole = detail.sourceRole ?? "";
    form.sourceYear = detail.sourceYear;
    dialogVisible.value = true;
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : "详情加载失败");
  }
}

function buildPayload(status = form.status): QuestionPayload {
  return {
    categoryId: form.categoryId,
    title: form.title.trim(),
    difficulty: form.difficulty,
    type: form.type,
    tagIds: form.tagIds,
    answerMd: form.answerMd,
    status,
    ...(form.sourceCompany.trim() ? { sourceCompany: form.sourceCompany.trim() } : {}),
    ...(form.sourceRole.trim() ? { sourceRole: form.sourceRole.trim() } : {}),
    ...(form.sourceYear ? { sourceYear: form.sourceYear } : {})
  };
}

async function save() {
  if (!form.title.trim()) {
    ElMessage.warning("请输入题目");
    return;
  }
  if (!form.categoryId) {
    ElMessage.warning("请选择分类");
    return;
  }
  if (form.tagIds.length === 0) {
    ElMessage.warning("至少选择一个标签");
    return;
  }
  if (!form.answerMd.trim()) {
    ElMessage.warning("请输入答案");
    return;
  }
  submitting.value = true;
  try {
    if (editingId.value) {
      await updateQuestion(editingId.value, buildPayload());
      ElMessage.success("已更新");
    } else {
      await createQuestion(buildPayload());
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

async function togglePublish(row: AdminQuestionItem, status: 1 | 2) {
  try {
    const action = status === 1 ? "发布" : "下架";
    await ElMessageBox.confirm(
      `${action}后${status === 1 ? "小程序可见并写入搜索索引" : "小程序与搜索均不可见"}，确认？`,
      `${action}题目`,
      { type: "warning" }
    );
    const res = await getAdminQuestion(row.id);
    const detail: AdminQuestionDetail = res.data;
    await updateQuestion(row.id, {
      categoryId: detail.categoryId,
      title: detail.title,
      difficulty: detail.difficulty,
      type: detail.type,
      tagIds: detail.tags.map(tag => tag.id),
      answerMd: detail.answerMd,
      status,
      ...(detail.sourceCompany ? { sourceCompany: detail.sourceCompany } : {}),
      ...(detail.sourceRole ? { sourceRole: detail.sourceRole } : {}),
      ...(detail.sourceYear ? { sourceYear: detail.sourceYear } : {})
    });
    ElMessage.success(status === 1 ? "已发布" : "已下架");
    load();
  } catch (error) {
    if (error !== "cancel") {
      ElMessage.error(error instanceof Error ? error.message : "操作失败");
    }
  }
}

async function onUploadImg(
  files: File[],
  callback: (urls: string[]) => void
) {
  try {
    const urls: string[] = [];
    for (const file of files) {
      const res = await presignImage(file.type);
      const upload = await fetch(res.data.uploadUrl, {
        method: "PUT",
        headers: { "Content-Type": file.type },
        body: file
      });
      if (!upload.ok) {
        throw new Error("图片上传失败");
      }
      urls.push(res.data.publicUrl);
    }
    callback(urls);
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : "图片上传失败");
    callback([]);
  }
}

const reviewVisible = ref(false);
const reviewing = ref(false);
const reviewDetail = ref<AdminQuestionDetail | null>(null);
const reviewNote = ref("");
const reviewingId = ref("");

async function openReview(id: string) {
  try {
    const res = await getAdminQuestion(id);
    reviewingId.value = id;
    reviewDetail.value = res.data;
    reviewNote.value = res.data.reviewNote ?? "";
    reviewVisible.value = true;
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : "详情加载失败");
  }
}

async function submitReview(status: 1 | 2) {
  if (!reviewingId.value) return;
  reviewing.value = true;
  try {
    await reviewQuestion(reviewingId.value, {
      status,
      ...(reviewNote.value.trim() ? { note: reviewNote.value.trim() } : {})
    });
    ElMessage.success(status === 1 ? "已标记通过" : "已标记存疑");
    reviewVisible.value = false;
    load();
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : "操作失败");
  } finally {
    reviewing.value = false;
  }
}

async function remove(row: AdminQuestionItem) {
  try {
    await ElMessageBox.confirm(`删除题目「${row.title}」？`, "删除题目", {
      type: "warning"
    });
    await deleteQuestion(row.id);
    ElMessage.success("已删除");
    load();
  } catch (error) {
    if (error !== "cancel") {
      ElMessage.error(error instanceof Error ? error.message : "删除失败");
    }
  }
}

function difficultyLabel(value: number) {
  return difficultyLabels[value] ?? "未知";
}

function typeLabel(value: number) {
  return typeLabels[value] ?? "未知";
}

function statusLabel(status: number) {
  return statusOptions.find(item => item.value === status)?.label ?? "未知";
}

type TagType = "primary" | "success" | "warning" | "danger" | "info";

function difficultyTagType(value: number): TagType {
  const map: Record<number, TagType> = {
    1: "success",
    2: "warning",
    3: "danger"
  };
  return map[value] ?? "info";
}

function statusTagType(status: number): TagType {
  const map: Record<number, TagType> = {
    0: "info",
    1: "success",
    2: "danger"
  };
  return map[status] ?? "info";
}

const sourceLabels: Record<number, string> = {
  0: "原文",
  1: "改写",
  2: "AI 补写"
};

const reviewLabels: Record<number, string> = {
  0: "未校对",
  1: "通过",
  2: "存疑"
};

function sourceLabel(type?: number) {
  return sourceLabels[type ?? -1] ?? "—";
}

function reviewLabel(status?: number) {
  return reviewLabels[status ?? -1] ?? "未校对";
}

function sourceTagType(type?: number): TagType {
  return type === 2 ? "warning" : type === 1 ? "info" : "success";
}

function reviewTagType(status?: number): TagType {
  if (status === 1) return "success";
  if (status === 2) return "danger";
  return "info";
}

onMounted(() => {
  loadOptions();
  load();
});
</script>

<style lang="scss" scoped>
/* 全屏弹窗只在右侧内容区展开：遮罩改为跟随内容列定位，而不是铺满整个浏览器窗口 */
:deep(.el-overlay),
:deep(.el-overlay-dialog) {
  position: absolute;
}

:deep(.el-dialog.is-fullscreen) {
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

:deep(.el-dialog.is-fullscreen .el-dialog__body) {
  flex: 1;
  overflow: hidden auto;
}

.review-title {
  margin: 0 0 12px;
  font-size: 15px;
  line-height: 1.5;
}

.review-preview {
  height: 380px;
  overflow: auto;
  padding: 12px;
  border: 1px solid var(--el-border-color-light);
  border-radius: 8px;
}

/* 表单撑满弹窗主体，答案编辑区吸收剩余高度 */
.question-form {
  box-sizing: border-box;
  display: flex;
  flex-direction: column;
  height: 100%;
  min-height: 560px;
}

.answer-form-item {
  flex: 1;
  min-height: 440px;

  :deep(.el-form-item__content) {
    display: flex;
    flex-direction: column;
    min-height: 0;
  }
}

.answer-editor {
  flex: 1;
  width: 100%;
  height: 100%;
  min-height: 0;

  :deep(.md-editor-footer) {
    height: 32px;
    padding-bottom: 8px;
  }
}
</style>
