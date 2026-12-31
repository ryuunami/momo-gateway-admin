<script lang="ts" setup>
import type { VxeGridProps } from '#/adapter/vxe-table';
import type { AccessLogItem } from '#/api/log';

import { Page, useVbenModal } from '@vben/common-ui';
import { IconifyIcon } from '@vben/icons';

import { Link, Space, Tag } from 'tdesign-vue-next';

import { useVbenVxeGrid } from '#/adapter/vxe-table';
import { pageAccessLogs } from '#/api/log';

import AccessLogDetailModal from './access-log-detail-modal.vue';

defineOptions({
  name: 'AccessLogs',
});

function getMethodTheme(
  method?: string,
): 'default' | 'danger' | 'primary' | 'success' | 'warning' {
  if (!method) return 'default';
  switch (method.toUpperCase()) {
    case 'GET': {
      return 'primary';
    }
    case 'POST': {
      return 'success';
    }
    case 'PUT': {
      return 'warning';
    }
    case 'DELETE': {
      return 'danger';
    }
    default: {
      return 'default';
    }
  }
}

function getCodeTheme(code?: number): 'danger' | 'default' | 'success' | 'warning' {
  if (!code) return 'default';
  if (code >= 200 && code < 300) return 'success';
  if (code >= 300 && code < 400) return 'warning';
  if (code >= 400) return 'danger';
  return 'default';
}

const [DetailModal, detailModalApi] = useVbenModal({
  connectedComponent: AccessLogDetailModal,
});

function handleDetail(row: AccessLogItem) {
  detailModalApi.setData({ values: row });
  detailModalApi.open();
}

const gridOptions: VxeGridProps<AccessLogItem> = {
  columns: [
    { title: '序号', type: 'seq', width: 60 },
    { field: 'dataTime', minWidth: 160, title: '请求时间' },
    {
      field: 'userName',
      minWidth: 140,
      slots: { default: 'user_info' },
      title: '操作用户',
    },
    { field: 'clientId', minWidth: 110, title: '客户端ID' },
    {
      field: 'method',
      slots: { default: 'method_default' },
      title: '请求方式',
      width: 90,
    },
    {
      field: 'path',
      minWidth: 200,
      showOverflow: 'tooltip',
      title: '访问路径',
    },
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

        return await pageAccessLogs({
          clientId: formValues?.clientId || undefined,
          end,
          loginId: formValues?.loginId || undefined,
          method: formValues?.method || undefined,
          orgCode: formValues?.orgCode || undefined,
          page: page.currentPage,
          pageSize: page.pageSize,
          path: formValues?.path || undefined,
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
          placeholder: '请输入访问路径',
        },
        fieldName: 'path',
        label: '访问路径',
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
        component: 'Select',
        componentProps: {
          clearable: true,
          options: [
            { label: 'GET', value: 'GET' },
            { label: 'POST', value: 'POST' },
            { label: 'PUT', value: 'PUT' },
            { label: 'DELETE', value: 'DELETE' },
            { label: 'PATCH', value: 'PATCH' },
            { label: 'OPTIONS', value: 'OPTIONS' },
          ],
          placeholder: '请选择请求方式',
        },
        fieldName: 'method',
        label: '请求方式',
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

    <Grid table-title="访问日志" table-title-help="记录网关所有路由接口的访问请求、响应状态码、耗时及请求改写明细">
      <!-- 用户信息展示 -->
      <template #user_info="{ row }">
        <div class="flex flex-col">
          <span class="font-medium text-neutral-800">{{ row.userName || row.loginId || '-' }}</span>
          <span v-if="row.loginId && row.userName" class="text-xs text-neutral-400">({{ row.loginId }})</span>
        </div>
      </template>

      <!-- 请求方式 -->
      <template #method_default="{ row }">
        <Tag :theme="getMethodTheme(row.method)" shape="round" variant="light">
          {{ row.method || '-' }}
        </Tag>
      </template>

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
