<script lang="ts" setup>
import type { VxeGridProps } from '#/adapter/vxe-table';
import type { ServiceItem } from '#/api/gateway/model/ConfServiceModel';

import { Page, useVbenModal } from '@vben/common-ui';
import { IconifyIcon } from '@vben/icons';

import { Button, Link, Popconfirm, Space, Switch, Tag } from 'tdesign-vue-next';

import { message } from '#/adapter/tdesign';
import { useVbenVxeGrid } from '#/adapter/vxe-table';
import {
  changeServiceEnable,
  deleteService,
  pageService,
} from '#/api/gateway/conf-service';
import { deleteBusinessTokenCache } from '#/api/gateway/gateway-cache';

import ServiceForm from './service-form.vue';
import ServiceTokenModal from './service-token-modal.vue';

const gridOptions: VxeGridProps<ServiceItem> = {
  columns: [
    { title: '序号', type: 'seq', width: 60 },
    { align: 'left', field: 'serviceName', minWidth: 160, title: '服务名称' },
    { align: 'left', field: 'baseUrl', minWidth: 200, title: '基础路径/服务地址' },
    {
      field: 'permissionMode',
      minWidth: 130,
      slots: { default: 'permission_mode' },
      title: '权限模式',
    },
    {
      field: 'tokenStatus',
      minWidth: 120,
      slots: { default: 'token_status' },
      title: '令牌配置',
    },
    {
      field: 'enable',
      minWidth: 100,
      slots: { default: 'enable_status' },
      title: '状态',
    },
    { field: 'createTime', minWidth: 180, title: '创建时间' },
    { field: 'updateTime', minWidth: 180, title: '更新时间' },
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
        return await pageService({
          baseUrl: formValues?.baseUrl || undefined,
          page: page.currentPage,
          pageSize: page.pageSize,
          serviceName: formValues?.serviceName || undefined,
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
          placeholder: '请输入服务名称',
        },
        fieldName: 'serviceName',
        label: '服务名称',
      },
      {
        component: 'Input',
        componentProps: {
          clearable: true,
          placeholder: '请输入基础路径',
        },
        fieldName: 'baseUrl',
        label: '基础路径',
      },
    ],
  },
  gridOptions,
});

const [ServiceModal, serviceModalApi] = useVbenModal({
  connectedComponent: ServiceForm,
});

const [TokenModal, tokenModalApi] = useVbenModal({
  connectedComponent: ServiceTokenModal,
});

function handleAdd() {
  serviceModalApi.setData({ values: {} });
  serviceModalApi.open();
}

function handleEdit(row: ServiceItem) {
  serviceModalApi.setData({
    values: { serviceId: row.serviceId },
  });
  serviceModalApi.open();
}

function handleConfigToken(row: ServiceItem) {
  tokenModalApi.setData({
    values: {
      serviceId: row.serviceId,
      serviceName: row.serviceName,
    },
  });
  tokenModalApi.open();
}

async function handleEnableChange(row: ServiceItem) {
  if (!row.serviceId) return false;
  const targetEnable = row.enable === '1' ? '0' : '1';
  try {
    await changeServiceEnable(row.serviceId, targetEnable);
    row.enable = targetEnable;
    message.success(targetEnable === '1' ? '服务已启用' : '服务已禁用');
    return true;
  } catch (error) {
    console.error('修改服务启用状态失败:', error);
    return false;
  }
}

async function handleClearCache(row: ServiceItem) {
  if (!row.serviceId) return;
  try {
    await deleteBusinessTokenCache(row.serviceId);
    message.success(`已成功清除【${row.serviceName}】的令牌缓存`);
  } catch (error) {
    console.error('清除服务缓存失败:', error);
  }
}

async function handleDelete(row: ServiceItem) {
  if (!row.serviceId) return;
  try {
    await deleteService(row.serviceId);
    message.success('删除服务成功');
    gridApi.reload();
  } catch (error) {
    console.error('删除服务失败:', error);
  }
}
</script>

<template>
  <Page auto-content-height>
    <ServiceModal @success="gridApi.reload()" />
    <TokenModal @success="gridApi.reload()" />

    <Grid table-title="业务服务列表" table-title-help="管理网关代理注册的后端服务、鉴权认证模式与令牌配置">
      <template #toolbar-tools>
        <Button theme="primary" @click="handleAdd">
          <template #icon><IconifyIcon class="mr-1 text-sm" icon="mdi:plus" /></template>
          新增服务
        </Button>
      </template>

      <!-- 权限模式渲染 -->
      <template #permission_mode="{ row }">
        <Tag v-if="row.permissionMode === '01'" shape="round" theme="warning" variant="light">
          远程调用(curl)
        </Tag>
        <Tag v-else-if="row.permissionMode === '02'" shape="round" theme="primary" variant="light">
          固定Header
        </Tag>
        <Tag v-else-if="row.permissionMode === '03'" shape="round" theme="success" variant="light">
          私钥生成
        </Tag>
        <Tag v-else shape="round" theme="default" variant="light">
          不处理
        </Tag>
      </template>

      <!-- 令牌配置状态渲染 -->
      <template #token_status="{ row }">
        <Space align="center" size="small">
          <Tag v-if="row.permissionTokenVo" shape="round" theme="success" variant="outline">
            已配置
          </Tag>
          <Tag v-else shape="round" theme="default" variant="outline">
            未配置
          </Tag>
          <Button
            size="small"
            theme="primary"
            variant="text"
            title="修改令牌配置"
            @click="handleConfigToken(row)"
          >
            <template #icon>
              <IconifyIcon class="text-sm" icon="mdi:pencil-outline" />
            </template>
          </Button>
        </Space>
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
            content="确认要清除该业务系统的令牌缓存吗?"
            @confirm="handleClearCache(row)"
          >
            <Link theme="default">清缓存</Link>
          </Popconfirm>
          <Popconfirm
            content="确认要删除该业务服务吗? (若存在关联接口将无法删除)"
            @confirm="handleDelete(row)"
          >
            <Link theme="danger">删除</Link>
          </Popconfirm>
        </Space>
      </template>
    </Grid>
  </Page>
</template>
