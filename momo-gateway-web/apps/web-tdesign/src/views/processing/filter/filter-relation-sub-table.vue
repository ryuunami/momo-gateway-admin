<script lang="ts" setup>
import type { FilterItem, FilterRelationItem } from '#/api/gateway/model/ConfFilterModel';

import { onMounted, ref, watch } from 'vue';

import { IconifyIcon } from '@vben/icons';

import { Button, Link, Popconfirm, Space, Table } from 'tdesign-vue-next';

import { message } from '#/adapter/tdesign';
import {
  deleteFilterRelation,
  listFilterRelations,
} from '#/api/gateway/conf-filter';

defineOptions({
  name: 'FilterRelationSubTable',
});

const props = defineProps<{
  filterItem: FilterItem;
}>();

const emit = defineEmits<{
  (e: 'add-relation', filterItem: FilterItem): void;
  (e: 'edit-relation', relationItem: FilterRelationItem): void;
  (e: 'refresh-parent'): void;
}>();

const loading = ref(false);
const relationList = ref<FilterRelationItem[]>([]);

async function loadRelations() {
  if (!props.filterItem.filterId) return;
  loading.value = true;
  try {
    const res = await listFilterRelations(props.filterItem.filterId);
    relationList.value = res.content || [];
  } catch (error) {
    console.error('加载关联数据失败:', error);
  } finally {
    loading.value = false;
  }
}

watch(
  () => props.filterItem.relations,
  (val) => {
    relationList.value = val ? [...val] : [];
  },
  { immediate: true },
);

onMounted(() => {
  if (!props.filterItem.relations || props.filterItem.relations.length === 0) {
    loadRelations();
  }
});

function handleAdd() {
  emit('add-relation', props.filterItem);
}

function handleEdit(row: FilterRelationItem) {
  emit('edit-relation', {
    ...row,
    filterId: props.filterItem.filterId,
  });
}

async function handleDelete(row: FilterRelationItem) {
  if (!row.filterRelationId) return;
  try {
    await deleteFilterRelation(row.filterRelationId);
    message.success('删除关联项成功！');
    await loadRelations();
    emit('refresh-parent');
  } catch (error) {
    console.error('删除关联项失败:', error);
  }
}

defineExpose({
  loadRelations,
});
</script>

<template>
  <div class="rounded-md border border-neutral-200 bg-neutral-50/50 p-4 dark:border-neutral-700 dark:bg-neutral-900/50">
    <div class="mb-3 flex items-center justify-between">
      <div class="flex items-center space-x-2">
        <span class="font-medium text-sm text-neutral-700 dark:text-neutral-200">
          关联数据列表
        </span>
        <span class="text-xs text-neutral-400">
          (当前机构: {{ filterItem.orgId }})
        </span>
      </div>
      <Button size="small" theme="primary" variant="outline" @click="handleAdd">
        <template #icon><IconifyIcon class="mr-1" icon="mdi:plus" /></template>
        新增关联项
      </Button>
    </div>

    <Table
      :columns="[
        { colKey: 'seq', title: '序号', width: 60 },
        { colKey: 'relationId', title: '关联ID', minWidth: 200 },
        { colKey: 'relationDesc', title: '说明描述', minWidth: 260 },
        { colKey: 'action', title: '操作', width: 140, fixed: 'right' },
      ]"
      :data="relationList"
      :empty="'暂无关联数据，可点击右上角新增'"
      :loading="loading"
      row-key="filterRelationId"
      size="small"
      stripe
    >
      <template #seq="{ rowIndex }">
        {{ rowIndex + 1 }}
      </template>

      <template #action="{ row }">
        <Space>
          <Link theme="primary" @click="handleEdit(row)">编辑</Link>
          <Popconfirm
            content="确认删除此关联项吗？"
            @confirm="handleDelete(row)"
          >
            <Link theme="danger">删除</Link>
          </Popconfirm>
        </Space>
      </template>
    </Table>
  </div>
</template>
