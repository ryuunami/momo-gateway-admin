<script lang="ts" setup>
import type { VxeGridProps } from '#/adapter/vxe-table';
import type { LoginLogItem } from '#/api/log';

import { Page, useVbenModal } from '@vben/common-ui';
import { IconifyIcon } from '@vben/icons';

import { Link, Space, Tag } from 'tdesign-vue-next';

import { useVbenVxeGrid } from '#/adapter/vxe-table';
import { pageLoginLogs } from '#/api/log';

import LoginLogDetailModal from './login-log-detail-modal.vue';

defineOptions({
  name: 'LoginLogs',
});

function getCodeTheme(code?: number): 'danger' | 'default' | 'success' | 'warning' {
  if (!code) return 'default';
  if (code >= 200 && code < 300) return 'success';
  if (code >= 300 && code < 400) return 'warning';
  if (code >= 400) return 'danger';
  return 'default';
}

const [DetailModal, detailModalApi] = useVbenModal({
  connectedComponent: LoginLogDetailModal,
});

function handleDetail(row: LoginLogItem) {
  detailModalApi.setData({ values: row });
  detailModalApi.open();
}

const gridOptions: VxeGridProps<LoginLogItem> = {
  columns: [
    { title: '序号', type: 'seq', width: 60 },
    { field: 'dataTime', minWidth: 160, title: '请求时间' },
    { field: 'loginId', minWidth: 120, title: '登录账号' },
    { field: 'userName', minWidth: 120, title: '用户姓名' },
    { field: 'orgName', minWidth: 140, title: '机构名称' },
    { field: 'clientId', minWidth: 110, title: '客户端ID' },
    { field: 'ip', minWidth: 130, title: '请求IP' },
    {
      field: 'code',
      slots: { default: 'code_default' },
      title: '状态码',
      width: 90,
    },
    {
      field: 'time',
      slots: { default: 'time_default' },
      title: '响应时长',
      width: 100,
    },
    { field: 'receiveTime', minWidth: 160, title: '接收时间' },
    {
      field: 'action',
      fixed: 'right',
      slots: { default: 'action' },
      title: '操作',
      width: 90,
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
        let start: string | undefined;
        let end: string | undefined;

        if (Array.isArray(formValues?.timeRange) && formValues.timeRange.length === 2) {
          start = formValues.timeRange[0] || undefined;
          end = formValues.timeRange[1] || undefined;
        }

        return await pageLoginLogs({
          clientId: formValues?.clientId || undefined,
          end,
          loginId: formValues?.loginId || undefined,
          orgCode: formValues?.orgCode || undefined,
          page: page.currentPage,
          pageSize: page.pageSize,
          start,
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

const [Grid] = useVbenVxeGrid({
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
          placeholder: '请输入登录账号',
        },
        fieldName: 'loginId',
        label: '登录账号',
      },
      {
        component: 'Input',
        componentProps: {
          clearable: true,
          placeholder: '请输入机构代码',
        },
        fieldName: 'orgCode',
        label: '机构代码',
      },
      {
        component: 'RangePicker',
        componentProps: {
          allowInput: true,
          clearable: true,
          enableTimePicker: true,
          format: 'YYYY-MM-DD HH:mm:ss',
          placeholder: ['开始时间', '结束时间'],
        },
        fieldName: 'timeRange',
        label: '时间范围',
      },
    ],
  },
  gridOptions,
});
</script>

<template>
  <Page auto-content-height>
    <DetailModal />

    <Grid table-title="登录日志" table-title-help="记录平台用户登录身份认证相关的请求、IP、客户端及处理结果">
      <!-- 状态码 -->
      <template #code_default="{ row }">
        <Tag :theme="getCodeTheme(row.code)" shape="round" variant="light">
          {{ row.code ?? '-' }}
        </Tag>
      </template>

      <!-- 响应耗时 -->
      <template #time_default="{ row }">
        <span :class="row.time && row.time > 1000 ? 'text-amber-600 font-semibold' : ''">
          {{ row.time !== undefined ? `${row.time} ms` : '-' }}
        </span>
      </template>

      <!-- 操作列 -->
      <template #action="{ row }">
        <Space>
          <Link theme="primary" @click="handleDetail(row)">
            <template #icon>
              <IconifyIcon class="mr-0.5 text-xs" icon="mdi:eye-outline" />
            </template>
            详细
          </Link>
        </Space>
      </template>
    </Grid>
  </Page>
</template>
