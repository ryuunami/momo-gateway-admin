<script lang="ts" setup>
import type { VxeGridProps } from '#/adapter/vxe-table';
import type { ConvertRelationItem } from '#/api/gateway/model/ConfConvertRelationModel';

import { onMounted, ref } from 'vue';

import { Page, useVbenModal } from '@vben/common-ui';
import { IconifyIcon } from '@vben/icons';

import { Button, Link, Popconfirm, Space, Switch, Tag } from 'tdesign-vue-next';

import { message } from '#/adapter/tdesign';
import { useVbenVxeGrid } from '#/adapter/vxe-table';
import { getCodeDataByType } from '#/api/gateway/conf-code';
import {
  changeConvertRelationEnable,
  deleteConvertRelation,
  pageConvertRelation,
} from '#/api/gateway/conf-convert-relation';
import { CodeTypeEnum } from '#/api/gateway/model/ConfCodeModel';

import ConvertForm from './convert-form.vue';

defineOptions({
  name: 'ConvertRelationManagement',
});

const convertTypeOptions = ref<{ label: string; value: string }[]>([]);

function getConvertTypeName(val?: string) {
  if (!val) return '-';
  const found = convertTypeOptions.value.find((i) => i.value === val);
  return found ? found.label : val;
}

const gridOptions: VxeGridProps<ConvertRelationItem> = {
  columns: [
    { title: '序号', type: 'seq', width: 60 },
    {
      field: 'convertType',
      minWidth: 150,
      slots: { default: 'convert_type' },
      title: '转换类型',
    },
    { align: 'left', field: 'sourceId', minWidth: 150, title: '原ID' },
    { align: 'left', field: 'sourceName', minWidth: 150, title: '原名称' },
    { align: 'left', field: 'targetId', minWidth: 150, title: '目标ID' },
    { align: 'left', field: 'targetName', minWidth: 150, title: '目标名称' },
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
      width: 140,
    },
  ],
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
        return await pageConvertRelation({
          convertType: formValues?.convertType || undefined,
          enable: formValues?.enable || undefined,
          page: page.currentPage,
          pageSize: page.pageSize,
          sourceId: formValues?.sourceId || undefined,
          sourceName: formValues?.sourceName || undefined,
          targetId: formValues?.targetId || undefined,
          targetName: formValues?.targetName || undefined,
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
        component: 'Select',
        componentProps: {
          clearable: true,
          options: [],
          placeholder: '请选择转换类型',
        },
        fieldName: 'convertType',
        label: '转换类型',
      },
      {
        component: 'Input',
        componentProps: {
          clearable: true,
          placeholder: '请输入原ID',
        },
        fieldName: 'sourceId',
        label: '原ID',
      },
      {
        component: 'Input',
        componentProps: {
          clearable: true,
          placeholder: '请输入原名称',
        },
        fieldName: 'sourceName',
        label: '原名称',
      },
      {
        component: 'Input',
        componentProps: {
          clearable: true,
          placeholder: '请输入目标ID',
        },
        fieldName: 'targetId',
        label: '目标ID',
      },
      {
        component: 'Input',
        componentProps: {
          clearable: true,
          placeholder: '请输入目标名称',
        },
        fieldName: 'targetName',
        label: '目标名称',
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
    const list = await getCodeDataByType(CodeTypeEnum.CONVERT_TYPE);
    convertTypeOptions.value = list || [];
    gridApi.formApi.updateSchema([
      {
        componentProps: {
          clearable: true,
          options: convertTypeOptions.value,
        },
        fieldName: 'convertType',
      },
    ]);
  } catch (e) {
    console.error('加载转换类型字典失败:', e);
  }
}

onMounted(() => {
  loadDicts();
});

const [ConvertModal, convertModalApi] = useVbenModal({
  connectedComponent: ConvertForm,
});

function handleAdd() {
  convertModalApi.setData({ values: {} });
  convertModalApi.open();
}

function handleEdit(row: ConvertRelationItem) {
  convertModalApi.setData({
    values: { convertRelationId: row.convertRelationId },
  });
  convertModalApi.open();
}

async function handleEnableChange(row: ConvertRelationItem) {
  if (!row.convertRelationId) return false;
  const targetEnable = row.enable === '1' ? '0' : '1';
  try {
    await changeConvertRelationEnable(row.convertRelationId, targetEnable);
    row.enable = targetEnable;
    message.success(targetEnable === '1' ? '已启用转换关系' : '已禁用转换关系');
    return true;
  } catch (error) {
    console.error('修改启用状态失败:', error);
    return false;
  }
}

async function handleDelete(row: ConvertRelationItem) {
  if (!row.convertRelationId) return;
  try {
    await deleteConvertRelation(row.convertRelationId);
    message.success('删除转换关系成功！');
    gridApi.reload();
  } catch (error) {
    console.error('删除转换关系失败:', error);
  }
}
</script>

<template>
  <Page auto-content-height>
    <ConvertModal @success="gridApi.reload()" />

    <Grid
      table-title="转换数据列表"
      table-title-help="管理网关请求与响应中各业务系统字段及标识转换的数据映射关系"
    >
      <template #toolbar-tools>
        <Button theme="primary" @click="handleAdd">
          <template #icon><IconifyIcon class="mr-1 text-sm" icon="mdi:plus" /></template>
          新增转换数据
        </Button>
      </template>

      <!-- 转换类型渲染 -->
      <template #convert_type="{ row }">
        <Tag shape="round" theme="primary" variant="light">
          {{ getConvertTypeName(row.convertType) }}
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
          <Link theme="primary" @click="handleEdit(row)">编辑</Link>
          <Popconfirm
            content="确认要删除此转换关系吗?"
            @confirm="handleDelete(row)"
          >
            <Link theme="danger">删除</Link>
          </Popconfirm>
        </Space>
      </template>
    </Grid>
  </Page>
</template>
