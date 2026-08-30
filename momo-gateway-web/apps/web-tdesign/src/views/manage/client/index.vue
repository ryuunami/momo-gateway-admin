<script lang="ts" setup>
import type { VxeGridProps } from '#/adapter/vxe-table';
import type { ClientManageItem } from '#/api/manager/model/ClientManageModel';

import { Page, useVbenModal } from '@vben/common-ui';
import { IconifyIcon } from '@vben/icons';
import { Button, Link, Popconfirm, Space, Tag } from 'tdesign-vue-next';

import { message } from '#/adapter/tdesign';
import { useVbenVxeGrid } from '#/adapter/vxe-table';
import {
  changePublishStatus,
  deleteClientManage,
  pageClientManage,
} from '#/api/manager/client-manage';

import ClientForm from './client-form.vue';

const gridOptions: VxeGridProps<ClientManageItem> = {
  columns: [
    { title: '序号', type: 'seq', width: 60 },
    { align: 'left', field: 'clientName', minWidth: 140, title: '客户端名称' },
    { field: 'clientId', minWidth: 140, title: '客户端ID' },
    {
      field: 'publish',
      minWidth: 110,
      slots: { default: 'publish' },
      title: '是否已发布',
    },
    { field: 'companyName', minWidth: 140, title: '所属公司' },
    { field: 'contactName', minWidth: 100, title: '联系人' },
    { field: 'contactPhone', minWidth: 120, title: '联系电话' },
    { field: 'authorizationGrantTypes', minWidth: 180, title: '授权模式' },
    { field: 'accessTokenValidity', minWidth: 120, title: 'Token时效(秒)' },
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
    pageSize: 20,
    pageSizes: [10, 20, 30, 50, 100],
  },
  proxyConfig: {
    ajax: {
      query: async ({ page }, formValues) => {
        return await pageClientManage({
          clientId: formValues?.clientId || undefined,
          clientName: formValues?.clientName || undefined,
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
          placeholder: '请输入客户端ID',
        },
        fieldName: 'clientId',
        label: '客户端ID',
      },
      {
        component: 'Input',
        componentProps: {
          clearable: true,
          placeholder: '请输入客户端名称',
        },
        fieldName: 'clientName',
        label: '客户端名称',
      },
    ],
  },
  gridOptions,
});

const [ClientModal, clientModalApi] = useVbenModal({
  connectedComponent: ClientForm,
});

function handleAdd() {
  clientModalApi.setData({ values: {} });
  clientModalApi.open();
}

function handleEdit(row: ClientManageItem) {
  clientModalApi.setData({
    values: { clientManageId: row.clientManageId },
  });
  clientModalApi.open();
}

async function handleTogglePublish(row: ClientManageItem) {
  if (!row.clientManageId) return;
  const enable = row.publish ? 0 : 1;
  try {
    await changePublishStatus(row.clientManageId, enable);
    message.success(enable === 1 ? '发布成功' : '取消发布成功');
    gridApi.reload();
  } catch (error) {
    console.error(error);
  }
}

async function handleDelete(row: ClientManageItem) {
  if (!row.clientManageId) return;
  try {
    await deleteClientManage(row.clientManageId);
    message.success('删除成功');
    gridApi.reload();
  } catch (error) {
    console.error(error);
  }
}
</script>

<template>
  <Page auto-content-height>
    <ClientModal @success="gridApi.reload()" />

    <Grid table-title="客户端列表" table-title-help="管理系统OAuth2接入客户端">
      <template #toolbar-tools>
        <Button theme="primary" @click="handleAdd">
          <template #icon><IconifyIcon class="mr-1 text-sm" icon="mdi:plus" /></template>
          新增客户端
        </Button>
      </template>

      <template #publish="{ row }">
        <Tag v-if="row.publish" theme="success" variant="light">是</Tag>
        <Tag v-else theme="default" variant="light">否</Tag>
      </template>

      <template #action="{ row }">
        <Space>
          <Popconfirm
            :content="row.publish ? '确认要取消发布该客户端吗?' : '确认要发布该客户端吗?'"
            @confirm="handleTogglePublish(row)"
          >
            <Link :theme="row.publish ? 'warning' : 'primary'">
              {{ row.publish ? '取消发布' : '发布' }}
            </Link>
          </Popconfirm>
          <Link theme="primary" @click="handleEdit(row)">编辑</Link>
          <Popconfirm content="确认要删除该客户端吗?" @confirm="handleDelete(row)">
            <Link theme="danger">删除</Link>
          </Popconfirm>
        </Space>
      </template>
    </Grid>
  </Page>
</template>
