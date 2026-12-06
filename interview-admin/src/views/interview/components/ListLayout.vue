<template>
  <div class="admin-page">
    <div class="admin-page__head">
      <div>
        <h2 class="admin-page__title">{{ title }}</h2>
        <p class="admin-page__desc">{{ description }}</p>
      </div>
      <div class="admin-page__actions">
        <slot name="actions" />
      </div>
    </div>

    <el-card shadow="never">
      <div class="admin-page__toolbar">
        <el-input
          v-model="keyword"
          :placeholder="searchPlaceholder"
          clearable
          class="admin-page__search"
        />
        <el-select
          v-if="statusOptions.length"
          v-model="status"
          placeholder="全部状态"
          clearable
          class="admin-page__select"
        >
          <el-option
            v-for="item in statusOptions"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
        <el-button type="primary">查询</el-button>
        <el-button>重置</el-button>
        <span class="admin-page__spacer"></span>
        <span class="admin-page__mock">静态稿 · 示例数据</span>
        <slot name="toolbar" />
      </div>

      <el-table :data="rows" border stripe>
        <el-table-column
          v-for="column in columns"
          :key="column.prop"
          :prop="column.prop"
          :label="column.label"
          :min-width="column.minWidth ?? column.width"
          show-overflow-tooltip
        >
          <template #default="{ row }">
            <slot :name="`cell-${column.prop}`" :row="row">
              {{ row[column.prop] }}
            </slot>
          </template>
        </el-table-column>
        <el-table-column
          v-if="hasActions"
          label="操作"
          :width="actionWidth"
        >
          <template #default="{ row }">
            <div class="admin-page__action-cell">
              <slot name="actions-cell" :row="row" />
            </div>
          </template>
        </el-table-column>
      </el-table>

      <div class="admin-page__pager">
        <el-pagination
          background
          layout="total, prev, pager, next"
          :total="total"
          :page-size="10"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, useSlots } from "vue";

interface Column {
  prop: string;
  label: string;
  width?: number;
  minWidth?: number;
}

withDefaults(
  defineProps<{
    title: string;
    description?: string;
    columns: Column[];
    rows: Record<string, any>[];
    total?: number;
    searchPlaceholder?: string;
    statusOptions?: { label: string; value: number }[];
    actionWidth?: number;
  }>(),
  {
    description: "",
    total: 0,
    searchPlaceholder: "输入关键词搜索",
    statusOptions: () => [],
    actionWidth: 260
  }
);

const slots = useSlots();
const hasActions = Boolean(slots["actions-cell"]);
const keyword = ref("");
const status = ref<number | undefined>();
</script>

<style lang="scss" scoped>
.admin-page {
  &__head {
    display: flex;
    align-items: flex-start;
    justify-content: space-between;
    margin-bottom: 16px;
  }

  &__title {
    margin: 0;
    font-size: 20px;
    font-weight: 600;
    color: var(--el-text-color-primary);
  }

  &__desc {
    margin: 6px 0 0;
    font-size: 13px;
    color: var(--el-text-color-secondary);
  }

  &__toolbar {
    display: flex;
    align-items: center;
    gap: 10px;
    margin-bottom: 14px;
  }

  &__search {
    width: 260px;
  }

  &__select {
    width: 160px;
  }

  &__spacer {
    flex: 1;
  }

  &__mock {
    padding: 2px 10px;
    border-radius: 10px;
    background: var(--el-color-warning-light-9);
    color: var(--el-color-warning);
    font-size: 12px;
  }

  &__pager {
    display: flex;
    justify-content: flex-end;
    margin-top: 14px;
  }

  &__action-cell {
    display: flex;
    flex-wrap: nowrap;
    align-items: center;
    white-space: nowrap;
  }
}
</style>
