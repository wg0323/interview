<template>
  <div class="import-page">
    <div class="import-page__head">
      <div>
        <h2 class="import-page__title">题库导入</h2>
        <p class="import-page__desc">
          Markdown 解析后按 source_question_id 幂等导入；分类必须已存在，答案内本地图片引用需先转为 URL。
        </p>
      </div>
    </div>

    <el-card shadow="never">
      <el-upload
        drag
        :auto-upload="false"
        :limit="1"
        accept=".md"
        :file-list="fileList"
        :on-change="onChange"
        :on-remove="onRemove"
      >
        <div class="upload-tip">
          <p>把题库 Markdown 拖到这里，或点击选择</p>
          <p class="upload-hint">仅支持 .md，单文件不超过 5MB</p>
        </div>
      </el-upload>

      <div class="import-page__ops">
        <el-button :disabled="!file" :loading="previewing" @click="preview">
          预览
        </el-button>
        <el-button
          type="primary"
          :disabled="!canCommit"
          :loading="committing"
          @click="commit"
        >
          提交导入
        </el-button>
      </div>

      <el-descriptions v-if="previewData" :column="2" border class="mt-4">
        <el-descriptions-item label="文件">
          {{ previewData.fileName }}
        </el-descriptions-item>
        <el-descriptions-item label="题库">
          {{ previewData.bankName }}
        </el-descriptions-item>
        <el-descriptions-item label="分类">
          {{ previewData.categoryName }}
          <el-tag
            size="small"
            :type="previewData.categoryExists ? 'success' : 'danger'"
          >
            {{ previewData.categoryExists ? "存在" : "不存在" }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="题目数">
          {{ previewData.total }}
        </el-descriptions-item>
        <el-descriptions-item label="已存在">
          {{ previewData.existingCount }}
        </el-descriptions-item>
        <el-descriptions-item label="本地图片引用">
          {{ previewData.relativeImageCount }}
        </el-descriptions-item>
      </el-descriptions>

      <el-alert
        v-if="previewData && !previewData.categoryExists"
        class="mt-3"
        type="error"
        :closable="false"
        title="分类不存在，请先在分类管理创建同名分类"
      />
      <el-alert
        v-if="previewData && previewData.relativeImageCount > 0"
        class="mt-3"
        type="warning"
        :closable="false"
        :title="`答案包含 ${previewData.relativeImageCount} 处本地图片引用，提交会被拒绝；请改用图片 URL 或走导入脚本`"
      />
      <el-alert
        v-if="previewData && previewData.samples.length"
        class="mt-3"
        type="info"
        :closable="false"
        :title="`示例题目：${previewData.samples.join('；')}`"
      />

      <el-result
        v-if="commitResult"
        class="mt-4"
        icon="success"
        title="导入完成"
        :sub-title="`${commitResult.categoryName}：共 ${commitResult.total} 题，成功 ${commitResult.success}，失败 ${commitResult.failed}，重复组 ${commitResult.duplicateGroups}`"
      />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { commitImport, previewImport } from "@/api/interview";
import type { ImportCommit, ImportPreview } from "@/api/interview";
import { ElMessage, ElMessageBox } from "element-plus";
import type { UploadFile, UploadUserFile } from "element-plus";
import { computed, ref } from "vue";

const fileList = ref<UploadUserFile[]>([]);
const file = ref<File | null>(null);
const previewing = ref(false);
const committing = ref(false);
const previewData = ref<ImportPreview | null>(null);
const commitResult = ref<ImportCommit | null>(null);

const canCommit = computed(
  () =>
    !!previewData.value &&
    previewData.value.categoryExists &&
    previewData.value.relativeImageCount === 0 &&
    previewData.value.total > 0
);

function onChange(uploadFile: UploadFile) {
  file.value = uploadFile.raw ?? null;
  previewData.value = null;
  commitResult.value = null;
}

function onRemove() {
  file.value = null;
  previewData.value = null;
  commitResult.value = null;
}

async function preview() {
  if (!file.value) return;
  previewing.value = true;
  try {
    const res = await previewImport(file.value);
    previewData.value = res.data;
    commitResult.value = null;
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : "预览失败");
  } finally {
    previewing.value = false;
  }
}

async function commit() {
  if (!file.value || !previewData.value) return;
  try {
    await ElMessageBox.confirm(
      `将导入 ${previewData.value.total} 道题到「${previewData.value.categoryName}」，已存在题目会覆盖更新，确认？`,
      "提交导入",
      { type: "warning" }
    );
  } catch {
    return;
  }
  committing.value = true;
  try {
    const res = await commitImport(file.value);
    commitResult.value = res.data;
    ElMessage.success("导入完成");
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : "导入失败");
  } finally {
    committing.value = false;
  }
}
</script>

<style lang="scss" scoped>
.import-page {
  &__head {
    margin-bottom: 16px;
  }

  &__title {
    margin: 0;
    font-size: 20px;
    font-weight: 600;
  }

  &__desc {
    margin: 6px 0 0;
    font-size: 13px;
    color: var(--el-text-color-secondary);
  }

  &__ops {
    display: flex;
    gap: 10px;
    margin-top: 16px;
  }
}

.upload-tip {
  p {
    margin: 4px 0;
    color: var(--el-text-color-regular);
  }

  .upload-hint {
    font-size: 12px;
    color: var(--el-text-color-secondary);
  }
}
</style>
