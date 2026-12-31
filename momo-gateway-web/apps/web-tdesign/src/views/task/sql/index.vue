<script lang="ts" setup>
import type { VxeGridProps } from '#/adapter/vxe-table';
import type { SqlItem } from '#/api/task/model/SqlModel';

import { onMounted, ref } from 'vue';

import { Page, useVbenModal } from '@vben/common-ui';
import { IconifyIcon } from '@vben/icons';

import { Button, Link, Popconfirm, Space, Tag } from 'tdesign-vue-next';

import { message } from '#/adapter/tdesign';
import { useVbenVxeGrid } from '#/adapter/vxe-table';
import { listDbAll } from '#/api/task/db';
import { deleteSql, pageSql } from '#/api/task/sql';

import SqlDetailModal from './sql-detail-modal.vue';
import SqlForm from './sql-form.vue';

defineOptions({
  name: 'TaskSql',
});

const WRITE_MODE_META: Record<
  string,
  {
    label: string;
    theme: 'danger' | 'default' | 'primary' | 'success' | 'warning';
  }
> = {
  append: { label: '附加写入', theme: 'primary' },
  delete_upset: { label: '删除后更新写入', theme: 'danger' },
  overwrite: { label: '全覆盖', theme: 'warning' },
  upset: { label: '更新写入', theme: 'success' },
};

const dbNameMap = ref<Record<string, string>>({});

function getDbLabel(dbId?: string) {
  if (!dbId) return '-';
  return dbNameMap.value[dbId] || dbId;
}

function getWriteModeMeta(mode?: string) {
  if (!mode) {
    return { label: '-', theme: 'default' as const };
  }
  return WRITE_MODE_META[mode] || { label: mode, theme: 'default' as const };
}

const gridOptions: VxeGridProps<SqlItem> = {
  columns: [
    { title: '序号', type: 'seq', width: 60 },
    {
      align: 'left',
      field: 'convertSqlName',
      minWidth: 180,
      showOverflow: 'tooltip',
      title: '转换名称',
    },
    {
      align: 'left',
      field: 'sourceDb',
      minWidth: 160,
      showOverflow: 'tooltip',
      slots: { default: 'source_db' },
      title: '源数据库',
    },
    {
      align: 'left',
      field: 'targetDb',
      minWidth: 160,
      showOverflow: 'tooltip',
      slots: { default: 'target_db' },
      title: '目标数据库',
    },
    {
      align: 'left',
      field: 'targetTable',
      minWidth: 150,
      showOverflow: 'tooltip',
      title: '目标表',
    },
    {
      field: 'writeMode',
      slots: { default: 'write_mode' },
      title: '写入模式',
      width: 140,
    },
    { field: 'groupId', title: '分组ID', width: 90 },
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
        return await pageSql({
          convertSqlId: formValues?.convertSqlId || undefined,
          convertSqlName: formValues?.convertSqlName || undefined,
          groupId:
            typeof formValues?.groupId === 'number'
              ? formValues.groupId
              : undefined,
          page: page.currentPage,
          pageSize: page.pageSize,
          sourceDb: formValues?.sourceDb || undefined,
          targetDb: formValues?.targetDb || undefined,
          targetTable: formValues?.targetTable || undefined,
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
          placeholder: '请输入转换ID',
        },
        fieldName: 'convertSqlId',
        label: '转换ID',
      },
      {
        component: 'Input',
        componentProps: {
          clearable: true,
          placeholder: '请输入转换名称',
        },
        fieldName: 'convertSqlName',
        label: '转换名称',
      },
      {
        component: 'Select',
        componentProps: {
          clearable: true,
          filterable: true,
          options: [],
          placeholder: '请选择源数据库',
        },
        fieldName: 'sourceDb',
        label: '源数据库',
      },
      {
        component: 'Select',
        componentProps: {
          clearable: true,
          filterable: true,
          options: [],
          placeholder: '请选择目标数据库',
        },
        fieldName: 'targetDb',
        label: '目标数据库',
      },
      {
        component: 'Input',
        componentProps: {
          clearable: true,
          placeholder: '请输入目标表名',
        },
        fieldName: 'targetTable',
        label: '目标表',
      },
      {
        component: 'InputNumber',
        componentProps: {
          clearable: true,
          decimalPlaces: 0,
          min: 1,
          placeholder: '请输入分组ID',
          theme: 'normal',
        },
        fieldName: 'groupId',
        label: '分组ID',
      },
    ],
  },
  gridOptions,
});

async function loadDbOptions() {
  try {
    const res = await listDbAll();
    const list = (res.content || []).filter((db) => Boolean(db.convertDbId));
    const map: Record<string, string> = {};
    const options = list.map((db) => {
      const id = db.convertDbId!;
      const label = db.dbDescribe || id;
      map[id] = label;
      return { label, value: id };
    });
    dbNameMap.value = map;
    gridApi.formApi.updateSchema([
      {
        componentProps: { options },
        fieldName: 'sourceDb',
      },
      {
        componentProps: { options },
        fieldName: 'targetDb',
      },
    ]);
  } catch (error) {
    console.error('获取数据库选项失败:', error);
  }
}

onMounted(() => {
  loadDbOptions();
});

const [FormModal, formModalApi] = useVbenModal({
  connectedComponent: SqlForm,
});

const [DetailModal, detailModalApi] = useVbenModal({
  connectedComponent: SqlDetailModal,
});

function handleCreate() {
  formModalApi.setData({ values: {} });
  formModalApi.open();
}

function handleView(row: SqlItem) {
  detailModalApi.setData({
    dbNameMap: dbNameMap.value,
    values: row,
  });
  detailModalApi.open();
}

function handleEdit(row: SqlItem) {
  formModalApi.setData({
    values: { convertSqlId: row.convertSqlId },
  });
  formModalApi.open();
}

async function handleDelete(row: SqlItem) {
  if (!row.convertSqlId) return;
  try {
    await deleteSql(row.convertSqlId);
    message.success('删除SQL转换配置成功');
    gridApi.reload();
  } catch (error) {
    console.error('删除SQL转换配置失败:', error);
  }
}

function handleSuccess() {
  loadDbOptions();
  gridApi.reload();
}
</script>

<template>
  <Page auto-content-height>
    <FormModal @success="handleSuccess" />
    <DetailModal />

    <Grid
      table-title="ETL转换列表"
      table-title-help="管理通过 SQL 执行的数据抽取与同步转换任务配置"
    >
      <template #toolbar-tools>
        <Button theme="primary" @click="handleCreate">
          <template #icon>
            <IconifyIcon class="mr-1 text-sm" icon="mdi:plus" />
          </template>
          新增数据转换
        </Button>
      </template>

      <template #source_db="{ row }">
        <span>{{ getDbLabel(row.sourceDb) }}</span>
      </template>

      <template #target_db="{ row }">
        <span>{{ getDbLabel(row.targetDb) }}</span>
      </template>

      <template #write_mode="{ row }">
        <Tag
          :theme="getWriteModeMeta(row.writeMode).theme"
          shape="round"
          variant="light"
        >
          {{ getWriteModeMeta(row.writeMode).label }}
        </Tag>
      </template>

      <template #action="{ row }">
        <Space>
          <Link theme="primary" @click="handleView(row)">详情</Link>
          <Link theme="primary" @click="handleEdit(row)">编辑</Link>
          <Popconfirm
            content="是否确认删除该SQL转换配置？"
            @confirm="handleDelete(row)"
          >
            <Link theme="danger">删除</Link>
          </Popconfirm>
        </Space>
      </template>
    </Grid>
  </Page>
</template>
