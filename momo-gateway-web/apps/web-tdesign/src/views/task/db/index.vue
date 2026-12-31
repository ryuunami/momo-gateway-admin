<script lang="ts" setup>
import type { VxeGridProps } from '#/adapter/vxe-table';
import type { DbItem } from '#/api/task/model/DbModel';

import { Page, useVbenModal } from '@vben/common-ui';
import { IconifyIcon } from '@vben/icons';

import { Button, Link, Popconfirm, Space, Tag } from 'tdesign-vue-next';

import { message } from '#/adapter/tdesign';
import { useVbenVxeGrid } from '#/adapter/vxe-table';
import { deleteDb, pageDb } from '#/api/task/db';

import DbDetailModal from './db-detail-modal.vue';
import DbForm from './db-form.vue';

defineOptions({
  name: 'TaskDb',
});

const DB_TYPE_OPTIONS = [
  { label: 'MySQL', value: 'mysql' },
  { label: 'PostgreSQL (pgsql)', value: 'pgsql' },
];

function getDbTypeTheme(
  dbType?: string,
): 'default' | 'primary' | 'success' | 'warning' {
  switch ((dbType || '').toLowerCase()) {
    case 'mysql': {
      return 'primary';
    }
    case 'pgsql': {
      return 'success';
    }
    default: {
      return 'default';
    }
  }
}

const gridOptions: VxeGridProps<DbItem> = {
  columns: [
    { title: '序号', type: 'seq', width: 60 },
    {
      align: 'left',
      field: 'dbDescribe',
      minWidth: 160,
      showOverflow: 'tooltip',
      title: '数据库描述',
    },
    {
      field: 'dbType',
      slots: { default: 'db_type' },
      title: '数据库类型',
      width: 110,
    },
    {
      align: 'left',
      field: 'dbIp',
      minWidth: 160,
      showOverflow: 'tooltip',
      title: '数据库IP地址',
    },
    { field: 'dbPort', title: '数据库端口', width: 110 },
    {
      align: 'left',
      field: 'dbName',
      minWidth: 140,
      showOverflow: 'tooltip',
      title: '数据库名称',
    },
    {
      align: 'left',
      field: 'dbDriver',
      minWidth: 200,
      showOverflow: 'tooltip',
      title: '数据库驱动',
    },
    { field: 'updateTime', minWidth: 170, title: '更新时间' },
    {
      field: 'action',
      fixed: 'right',
      slots: { default: 'action' },
      title: '操作',
      width: 170,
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
        return await pageDb({
          convertDbId: formValues?.convertDbId || undefined,
          dbDescribe: formValues?.dbDescribe || undefined,
          dbName: formValues?.dbName || undefined,
          dbType: formValues?.dbType || undefined,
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
          placeholder: '请输入数据库ID',
        },
        fieldName: 'convertDbId',
        label: '数据库ID',
      },
      {
        component: 'Input',
        componentProps: {
          clearable: true,
          placeholder: '请输入数据库描述',
        },
        fieldName: 'dbDescribe',
        label: '数据库描述',
      },
      {
        component: 'Select',
        componentProps: {
          clearable: true,
          options: DB_TYPE_OPTIONS,
          placeholder: '请选择数据库类型',
        },
        fieldName: 'dbType',
        label: '数据库类型',
      },
      {
        component: 'Input',
        componentProps: {
          clearable: true,
          placeholder: '请输入数据库名称',
        },
        fieldName: 'dbName',
        label: '数据库名称',
      },
    ],
  },
  gridOptions,
});

const [FormModal, formModalApi] = useVbenModal({
  connectedComponent: DbForm,
});

const [DetailModal, detailModalApi] = useVbenModal({
  connectedComponent: DbDetailModal,
});

function handleCreate() {
  formModalApi.setData({ values: {} });
  formModalApi.open();
}

function handleView(row: DbItem) {
  detailModalApi.setData({ values: row });
  detailModalApi.open();
}

function handleEdit(row: DbItem) {
  formModalApi.setData({
    values: { convertDbId: row.convertDbId },
  });
  formModalApi.open();
}

async function handleDelete(row: DbItem) {
  if (!row.convertDbId) return;
  try {
    await deleteDb(row.convertDbId);
    message.success('删除数据库配置成功');
    gridApi.reload();
  } catch (error) {
    console.error('删除数据库配置失败:', error);
  }
}
</script>

<template>
  <Page auto-content-height>
    <FormModal @success="gridApi.reload()" />
    <DetailModal />

    <Grid
      table-title="数据库信息列表"
      table-title-help="管理数据 ETL 转换任务使用的源数据库与目标数据库连接配置"
    >
      <template #toolbar-tools>
        <Button theme="primary" @click="handleCreate">
          <template #icon>
            <IconifyIcon class="mr-1 text-sm" icon="mdi:plus" />
          </template>
          新增数据库
        </Button>
      </template>

      <template #db_type="{ row }">
        <Tag
          :theme="getDbTypeTheme(row.dbType)"
          shape="round"
          variant="light"
        >
          {{ row.dbType || '-' }}
        </Tag>
      </template>

      <template #action="{ row }">
        <Space>
          <Link theme="primary" @click="handleView(row)">详情</Link>
          <Link theme="primary" @click="handleEdit(row)">编辑</Link>
          <Popconfirm
            content="是否确认删除该数据库配置？(若已被 ETL SQL 引用将无法删除)"
            @confirm="handleDelete(row)"
          >
            <Link theme="danger">删除</Link>
          </Popconfirm>
        </Space>
      </template>
    </Grid>
  </Page>
</template>
