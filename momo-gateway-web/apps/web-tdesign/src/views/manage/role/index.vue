<script lang="ts" setup>
import type { VxeGridProps } from '#/adapter/vxe-table';
import type { RoleItem } from '#/api/manager/model/RoleModel';

import { Page, useVbenModal } from '@vben/common-ui';
import { IconifyIcon } from '@vben/icons';

import { Button, Link, Popconfirm, Space, Tag } from 'tdesign-vue-next';

import { message } from '#/adapter/tdesign';
import { useVbenVxeGrid } from '#/adapter/vxe-table';
import { deleteRole, pageRole } from '#/api/manager/role';

import RoleForm from './role-form.vue';
import RoleResourceModal from './role-resource-modal.vue';

const gridOptions: VxeGridProps<RoleItem> = {
  columns: [
    { title: '序号', type: 'seq', width: 60 },
    { align: 'left', field: 'roleName', minWidth: 140, title: '角色名称' },
    { field: 'roleCode', minWidth: 140, title: '角色代码' },
    { field: 'roleNote', minWidth: 160, title: '角色描述' },
    {
      field: 'isPublic',
      slots: { default: 'is_public' },
      title: '是否公有',
      width: 100,
    },
    {
      field: 'enable',
      slots: { default: 'enable_type' },
      title: '状态',
      width: 90,
    },
    { field: 'createTime', minWidth: 180, title: '创建时间' },
    {
      field: 'action',
      fixed: 'right',
      slots: { default: 'action' },
      title: '操作',
      width: 220,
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
        return await pageRole({
          page: page.currentPage,
          pageSize: page.pageSize,
          roleCode: formValues?.roleCode || undefined,
          roleName: formValues?.roleName || undefined,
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
          placeholder: '请输入角色名称',
        },
        fieldName: 'roleName',
        label: '角色名称',
      },
      {
        component: 'Input',
        componentProps: {
          clearable: true,
          placeholder: '请输入角色代码',
        },
        fieldName: 'roleCode',
        label: '角色代码',
      },
    ],
  },
  gridOptions,
});

const [RoleModal, roleModalApi] = useVbenModal({
  connectedComponent: RoleForm,
});

const [RoleResourceManagementModal, roleResourceModalApi] = useVbenModal({
  connectedComponent: RoleResourceModal,
});

function handleAdd() {
  roleModalApi.setData({ values: {} });
  roleModalApi.open();
}

function handleEdit(row: RoleItem) {
  roleModalApi.setData({ values: { roleId: row.roleId } });
  roleModalApi.open();
}

function handleAssignResources(row: RoleItem) {
  roleResourceModalApi.setData({
    values: {
      clientId: row.clientId,
      roleId: row.roleId,
      roleName: row.roleName,
    },
  });
  roleResourceModalApi.open();
}

function handleRemove(roleId?: string) {
  if (!roleId) return;
  deleteRole(roleId).then(() => {
    message.success('删除成功');
    gridApi.reload();
  });
}
</script>

<template>
  <Page auto-content-height>
    <RoleModal @success="gridApi.reload()" />
    <RoleResourceManagementModal @success="gridApi.reload()" />

    <Grid table-title="角色列表" table-title-help="管理系统中的角色及资源权限配置">
      <template #toolbar-tools>
        <Button theme="primary" @click="handleAdd">
          <template #icon><IconifyIcon class="mr-1 text-sm" icon="mdi:plus" /></template>
          新增角色
        </Button>
      </template>
      <template #is_public="{ row }">
        <Tag v-if="row.isPublic === '1'" shape="round" theme="primary" variant="light">
          公有
        </Tag>
        <Tag v-else shape="round" theme="default" variant="light">
          私有
        </Tag>
      </template>
      <template #enable_type="{ row }">
        <Tag v-if="row.enable === '0'" shape="round" theme="danger" variant="light">
          停用
        </Tag>
        <Tag v-else shape="round" theme="success" variant="light">
          正常
        </Tag>
      </template>
      <template #action="{ row }">
        <Space>
          <Link theme="primary" @click="handleEdit(row)">编辑</Link>
          <Link theme="warning" @click="handleAssignResources(row)">分配资源</Link>
          <Popconfirm content="确认要删除该角色吗?" @confirm="handleRemove(row.roleId)">
            <Link theme="danger">删除</Link>
          </Popconfirm>
        </Space>
      </template>
    </Grid>
  </Page>
</template>
