<script lang="ts" setup>
import type { VxeGridProps } from '#/adapter/vxe-table';
import type { FilterItem, FilterRelationItem } from '#/api/gateway/model/ConfFilterModel';

import { onMounted, ref } from 'vue';

import { Page, useVbenModal } from '@vben/common-ui';
import { IconifyIcon } from '@vben/icons';

import { Button, Link, Popconfirm, Space, Switch, Tag } from 'tdesign-vue-next';

import { message } from '#/adapter/tdesign';
import { useVbenVxeGrid } from '#/adapter/vxe-table';
import { getCodeDataByType } from '#/api/gateway/conf-code';
import {
  changeFilterEnable,
  deleteAllFilterRelations,
  deleteFilter,
  pageFilter,
} from '#/api/gateway/conf-filter';
import { CodeTypeEnum } from '#/api/gateway/model/ConfCodeModel';

import FilterForm from './filter-form.vue';
import FilterRelationModal from './filter-relation-modal.vue';
import FilterRelationSubTable from './filter-relation-sub-table.vue';

defineOptions({
  name: 'FilterManagement',
});

const filterTypeOptions = ref<{ label: string; value: string }[]>([]);

function getFilterTypeName(val?: string) {
  if (!val) return '-';
  const found = filterTypeOptions.value.find((i) => i.value === val);
  return found ? found.label : val;
}

const gridOptions: VxeGridProps<FilterItem> = {
  columns: [
    { type: 'expand', width: 50, slots: { content: 'expand_content' } },
    { title: '序号', type: 'seq', width: 60 },
    { align: 'left', field: 'orgId', minWidth: 160, title: '机构ID' },
    {
      field: 'filterType',
      minWidth: 150,
      slots: { default: 'filter_type' },
      title: '过滤类型',
    },
    {
      field: 'relationCount',
      slots: { default: 'relation_count' },
      title: '关联项数',
      width: 100,
    },
    {
      field: 'enable',
      minWidth: 100,
      slots: { default: 'enable_status' },
      title: '状态',
    },
    { field: 'createTime', minWidth: 170, title: '创建时间' },
    { field: 'updateTime', minWidth: 170, title: '更新时间' },
    {
      field: 'action',
      fixed: 'right',
      slots: { default: 'action' },
      title: '操作',
      width: 240,
    },
  ],
  expandConfig: {
    accordion: false,
    trigger: 'row',
  },
  exportConfig: {},
  height: 'auto',
  keepSource: true,
  pagerConfig: {
    pageSize: 20,
    pageSizes: [10, 20, 30, 50, 100],
  },
  proxyConfig: {
    ajax: {
      query: async ({ page }, formValues) => {
        return await pageFilter({
          enable: formValues?.enable || undefined,
          filterType: formValues?.filterType || undefined,
          orgId: formValues?.orgId || undefined,
          page: page.currentPage,
          pageSize: page.pageSize,
        });
      },
    },
  },
  toolbarConfig: {
    custom: true,
    export: true,
    refresh: { code: 'query' },
    zoom: true,
  },
};

const [Grid, gridApi] = useVbenVxeGrid({
  formOptions: {
    collapsed: false,
    schema: [
      {
        component: 'Input',
        componentProps: {
          clearable: true,
          placeholder: '请输入机构ID',
        },
        fieldName: 'orgId',
        label: '机构ID',
      },
      {
        component: 'Select',
        componentProps: {
          clearable: true,
          options: [],
          placeholder: '请选择过滤类型',
        },
        fieldName: 'filterType',
        label: '过滤类型',
      },
      {
        component: 'Select',
        componentProps: {
          clearable: true,
          options: [
            { label: '全部', value: '' },
            { label: '启用', value: '1' },
            { label: '禁用', value: '0' },
          ],
          placeholder: '请选择状态',
        },
        fieldName: 'enable',
        label: '状态',
      },
    ],
  },
  gridOptions,
});

async function loadDicts() {
  try {
    const list = await getCodeDataByType(CodeTypeEnum.FILTER_TYPE);
    filterTypeOptions.value = list || [];
    gridApi.formApi.updateSchema([
      {
        componentProps: {
          clearable: true,
          options: filterTypeOptions.value,
        },
        fieldName: 'filterType',
      },
    ]);
  } catch (e) {
    console.error('加载过滤类型字典失败:', e);
  }
}

onMounted(() => {
  loadDicts();
});

const [FilterModal, filterModalApi] = useVbenModal({
  connectedComponent: FilterForm,
});

const [RelationModal, relationModalApi] = useVbenModal({
  connectedComponent: FilterRelationModal,
});

function handleAdd() {
  filterModalApi.setData({ values: {} });
  filterModalApi.open();
}

function handleEdit(row: FilterItem) {
  filterModalApi.setData({
    values: { filterId: row.filterId },
  });
  filterModalApi.open();
}

function handleAddRelation(row: FilterItem) {
  relationModalApi.setData({
    values: { filterId: row.filterId },
  });
  relationModalApi.open();
}

function handleEditRelation(relation: FilterRelationItem) {
  relationModalApi.setData({
    values: {
      filterId: relation.filterId,
      filterRelationId: relation.filterRelationId,
      relationDesc: relation.relationDesc,
      relationId: relation.relationId,
    },
  });
  relationModalApi.open();
}

async function handleEnableChange(row: FilterItem) {
  if (!row.filterId) return false;
  const targetEnable = row.enable === '1' ? '0' : '1';
  try {
    await changeFilterEnable(row.filterId, targetEnable);
    row.enable = targetEnable;
    message.success(targetEnable === '1' ? '已启用过滤配置' : '已禁用过滤配置');
    return true;
  } catch (error) {
    console.error('修改启用状态失败:', error);
    return false;
  }
}

async function handleDeleteFilter(row: FilterItem) {
  if (!row.filterId) return;
  try {
    await deleteFilter(row.filterId);
    message.success('删除过滤配置成功！');
    gridApi.reload();
  } catch (error) {
    console.error('删除过滤配置失败:', error);
  }
}

async function handleDeleteAllRelations(row: FilterItem) {
  if (!row.filterId) return;
  try {
    await deleteAllFilterRelations(row.filterId);
    message.success('已清空该过滤配置下的所有关联数据！');
    gridApi.reload();
  } catch (error) {
    console.error('删除关联数据失败:', error);
  }
}
</script>

<template>
  <Page auto-content-height>
    <FilterModal @success="gridApi.reload()" />
    <RelationModal @success="gridApi.reload()" />

    <Grid
      table-title="数据过滤配置"
      table-title-help="管理数据权限过滤配置及其下属关联关系列表。可点击行展开查看子表格数据。"
    >
      <template #toolbar-tools>
        <Button theme="primary" @click="handleAdd">
          <template #icon><IconifyIcon class="mr-1 text-sm" icon="mdi:plus" /></template>
          新增过滤配置
        </Button>
      </template>

      <!-- 展开行子表格 -->
      <template #expand_content="{ row }">
        <FilterRelationSubTable
          :filter-item="row"
          @add-relation="handleAddRelation"
          @edit-relation="handleEditRelation"
          @refresh-parent="gridApi.reload()"
        />
      </template>

      <!-- 过滤类型渲染 -->
      <template #filter_type="{ row }">
        <Tag shape="round" theme="primary" variant="light">
          {{ getFilterTypeName(row.filterType) }}
        </Tag>
      </template>

      <!-- 关联项数渲染 -->
      <template #relation_count="{ row }">
        <Tag shape="round" theme="default" variant="outline">
          {{ row.relations?.length || 0 }} 项
        </Tag>
      </template>

      <!-- 状态开关渲染 -->
      <template #enable_status="{ row }">
        <Switch
          :value="row.enable"
          :custom-value="['1', '0']"
          :before-change="() => handleEnableChange(row)"
        />
      </template>

      <!-- 操作列 -->
      <template #action="{ row }">
        <Space>
          <Link theme="primary" @click="handleEdit(row)">编辑配置</Link>
          <Popconfirm
            content="确认删除此配置下的全部关联数据吗？"
            @confirm="handleDeleteAllRelations(row)"
          >
            <Link theme="warning">删除全部关联</Link>
          </Popconfirm>
          <Popconfirm
            content="确认删除此过滤配置吗？"
            @confirm="handleDeleteFilter(row)"
          >
            <Link theme="danger">删除</Link>
          </Popconfirm>
        </Space>
      </template>
    </Grid>
  </Page>
</template>

