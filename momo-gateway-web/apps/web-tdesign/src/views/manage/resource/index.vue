<script lang="ts" setup>
import type { VxeGridProps } from '#/adapter/vxe-table';
import type { ResourceItem } from '#/api/manager/model/ResourceModel';

import { Page, useVbenModal } from '@vben/common-ui';
import { IconifyIcon } from '@vben/icons';
import { Button, Link, Popconfirm, Space, Tag } from 'tdesign-vue-next';

import { message } from '#/adapter/tdesign';
import { useVbenVxeGrid } from '#/adapter/vxe-table';
import { deleteResource, listResource } from '#/api/manager/resource';

import ResourceForm from './resource-form.vue';

const gridOptions: VxeGridProps<ResourceItem> = {
  columns: [
    { align: 'left', title: '序号', type: 'seq', width: 60 },
    {
      align: 'left',
      field: 'resourceName',
      minWidth: 220,
      title: '资源名称',
      treeNode: true,
    },
    {
      field: 'resourceType',
      slots: { default: 'type_slot' },
      title: '资源类型',
      width: 100,
    },
    { field: 'resourceUri', minWidth: 200, title: '路径/权限' },
    {
      field: 'resourceIcon',
      minWidth: 140,
      slots: { default: 'icon_slot' },
      title: '图标',
    },
    { field: 'orderNum', title: '排序', width: 80 },
    {
      field: 'enable',
      slots: { default: 'enable_slot' },
      title: '状态',
      width: 90,
    },
    { field: 'resourceNote', minWidth: 160, title: '描述' },
    { field: 'createTime', minWidth: 180, title: '创建时间' },
    {
      field: 'action',
      fixed: 'right',
      slots: { default: 'action' },
      title: '操作',
      width: 200,
    },
  ],
  exportConfig: {},
  height: 'auto',
  keepSource: true,
  pagerConfig: {
    enabled: false,
  },
  proxyConfig: {
    ajax: {
      query: async (_, formValues) => {
        const res = await listResource({
          resourceName: formValues?.resourceName || undefined,
        });
        const list = res.content || [];
        return list.map((item) => ({
          ...item,
          parentId: item.parentId === '0' ? null : item.parentId,
        }));
      },
    },
  },
  toolbarConfig: {
    custom: true,
    export: true,
    refresh: { code: 'query' },
    zoom: true,
  },
  treeConfig: {
    expandAll: true,
    parentField: 'parentId',
    rowField: 'resourceId',
    transform: true,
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
          placeholder: '请输入资源名称',
        },
        fieldName: 'resourceName',
        label: '资源名称',
      },
    ],
  },
  gridOptions,
});

const [ResourceModalComp, resourceModalApi] = useVbenModal({
  connectedComponent: ResourceForm,
});

function handleAdd(row?: ResourceItem) {
  resourceModalApi.setData({
    values: { parentId: row ? row.resourceId : '0' },
  });
  resourceModalApi.open();
}

function handleEdit(row: ResourceItem) {
  resourceModalApi.setData({
    values: { resourceId: row.resourceId },
  });
  resourceModalApi.open();
}

async function handleDelete(row: ResourceItem) {
  if (!row.resourceId) return;
  try {
    await deleteResource(row.resourceId);
    message.success('删除成功');
    gridApi.reload();
  } catch (error) {
    console.error(error);
  }
}
</script>

<template>
  <Page auto-content-height>
    <ResourceModalComp @success="gridApi.reload()" />

    <Grid table-title="资源列表" table-title-help="管理系统菜单、按钮及API权限资源">
      <template #toolbar-tools>
        <Button theme="primary" @click="handleAdd()">
          <template #icon><IconifyIcon class="mr-1 text-sm" icon="mdi:plus" /></template>
          新增资源
        </Button>
        <Button variant="outline" @click="gridApi.grid.setAllTreeExpand(true)">
          展开所有
        </Button>
        <Button variant="outline" @click="gridApi.grid.clearTreeExpand()">
          关闭所有
        </Button>
      </template>

      <!-- 资源类型 -->
      <template #type_slot="{ row }">
        <Tag v-if="row.resourceType === 'MENU'" theme="primary" variant="light">
          菜单
        </Tag>
        <Tag v-else-if="row.resourceType === 'BUTTON'" theme="warning" variant="light">
          按钮
        </Tag>
        <Tag v-else-if="row.resourceType === 'API'" theme="success" variant="light">
          接口
        </Tag>
        <Tag v-else theme="default" variant="light">
          {{ row.resourceType }}
        </Tag>
      </template>

      <!-- 状态列 -->
      <template #enable_slot="{ row }">
        <Tag v-if="row.enable === '0'" shape="round" theme="danger" variant="light">
          停用
        </Tag>
        <Tag v-else shape="round" theme="success" variant="light">
          正常
        </Tag>
      </template>

      <!-- 图标列 -->
      <template #icon_slot="{ row }">
        <span v-if="row.resourceIcon" class="inline-flex items-center">
          <IconifyIcon :icon="row.resourceIcon" class="mr-1 text-base" />
          <span>{{ row.resourceIcon }}</span>
        </span>
        <span v-else class="text-gray-400">-</span>
      </template>

      <!-- 操作列 -->
      <template #action="{ row }">
        <Space>
          <Link theme="primary" @click="handleAdd(row)">新增子项</Link>
          <Link theme="primary" @click="handleEdit(row)">编辑</Link>
          <Popconfirm content="确认删除该资源吗？" @confirm="handleDelete(row)">
            <Link theme="danger">删除</Link>
          </Popconfirm>
        </Space>
      </template>
    </Grid>
  </Page>
</template>
