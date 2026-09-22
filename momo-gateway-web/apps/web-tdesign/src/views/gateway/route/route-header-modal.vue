<script lang="ts" setup>
import type { VxeGridProps } from '#/adapter/vxe-table';
import type { ServiceRouteHeaderItem } from '#/api/gateway/model/ConfRouteModel';

import { computed, ref } from 'vue';

import { useVbenModal } from '@vben/common-ui';
import { IconifyIcon } from '@vben/icons';

import { Button, Link, Popconfirm, Space, Tag } from 'tdesign-vue-next';

import { message } from '#/adapter/tdesign';
import { useVbenVxeGrid } from '#/adapter/vxe-table';
import {
  addServiceRouteHeader,
  deleteServiceRouteHeader,
  listServiceRouteHeaders,
  updateServiceRouteHeader,
} from '#/api/gateway/conf-route';

defineOptions({
  name: 'RouteHeaderModal',
});

const emit = defineEmits(['success']);

const currentRouteId = ref('');
const currentRouteName = ref('');
const currentRequestPath = ref('');
const tableData = ref<ServiceRouteHeaderItem[]>([]);

const modalTitle = computed(
  () =>
    `请求头转换配置 - ${currentRouteName.value || ''} (${currentRequestPath.value || ''})`,
);

const gridOptions: VxeGridProps<ServiceRouteHeaderItem> = {
  columns: [
    { title: '序号', type: 'seq', width: 60 },
    {
      editRender: {
        name: 'input',
        props: { placeholder: '例如: X-Custom-Tenant' },
      },
      field: 'headerKey',
      minWidth: 160,
      title: 'Header 键名',
    },
    {
      editRender: {
        name: 'input',
        props: { placeholder: '请输入 Header 键值' },
      },
      field: 'headerValue',
      minWidth: 180,
      title: 'Header 键值',
    },
    {
      editRender: {
        name: 'input',
        props: { placeholder: '可选备注说明' },
      },
      field: 'headerDesc',
      minWidth: 160,
      title: '说明备注',
    },
    {
      editRender: {
        name: 'select',
        options: [
          { label: '启用', value: '1' },
          { label: '禁用', value: '0' },
        ],
      },
      field: 'enable',
      slots: { default: 'enable_default' },
      title: '状态',
      width: 100,
    },
    {
      field: 'action',
      fixed: 'right',
      slots: { default: 'action' },
      title: '操作',
      width: 140,
    },
  ],
  editConfig: {
    mode: 'row',
    showStatus: true,
    trigger: 'manual',
  },
  height: 380,
  keepSource: true,
  pagerConfig: {
    enabled: false,
  },
  showOverflow: true,
};

const [Grid, gridApi] = useVbenVxeGrid({
  gridOptions,
});

async function loadData() {
  if (!currentRouteId.value) return;
  gridApi.setLoading(true);
  try {
    const res = await listServiceRouteHeaders(currentRouteId.value);
    tableData.value = res.content || [];
    gridApi.setGridOptions({ data: tableData.value });
  } catch (e) {
    console.error('加载请求头配置失败:', e);
  } finally {
    gridApi.setLoading(false);
  }
}

function hasEditStatus(row: ServiceRouteHeaderItem) {
  return gridApi.grid?.isEditByRow(row);
}

async function handleEdit(row: ServiceRouteHeaderItem) {
  await gridApi.grid?.setEditRow(row);
}

async function handleSave(row: ServiceRouteHeaderItem) {
  if (!row.headerKey?.trim() || !row.headerValue?.trim()) {
    message.warning('Header 键名和键值不能为空！');
    return;
  }

  try {
    await gridApi.grid?.clearEdit();
    if (row.serviceRouteHeaderId) {
      await updateServiceRouteHeader(row.serviceRouteHeaderId, row);
      message.success('保存成功！');
    } else {
      row.serviceRouteId = currentRouteId.value;
      if (!row.enable) row.enable = '1';
      await addServiceRouteHeader(row);
      message.success('新增成功！');
    }
    await loadData();
    emit('success');
  } catch (e) {
    console.error('保存请求头配置失败:', e);
  }
}

async function handleCancel(row: ServiceRouteHeaderItem) {
  await gridApi.grid?.clearEdit();
  if (!row.serviceRouteHeaderId) {
    await gridApi.grid?.remove(row);
  } else {
    await gridApi.grid?.revertData(row);
  }
}

async function handleAddRow() {
  if (!currentRouteId.value) return;
  const newRow: ServiceRouteHeaderItem = {
    enable: '1',
    headerDesc: '',
    headerKey: '',
    headerValue: '',
    serviceRouteId: currentRouteId.value,
  };
  const { row } = (await gridApi.grid?.insertAt(newRow, -1)) as any;
  if (row) {
    await gridApi.grid?.setEditRow(row);
  }
}

async function handleDelete(row: ServiceRouteHeaderItem) {
  try {
    if (!row.serviceRouteHeaderId) {
      await gridApi.grid?.remove(row);
      message.success('已删除');
    } else {
      await deleteServiceRouteHeader(row.serviceRouteHeaderId);
      message.success('删除成功！');
      await loadData();
      emit('success');
    }
  } catch (e) {
    console.error('删除请求头配置失败:', e);
  }
}

const [Modal, modalApi] = useVbenModal({
  class: 'w-[950px]',
  footer: false,
  fullscreenButton: false,
  async onOpenChange(isOpen: boolean) {
    if (isOpen) {
      const { values } = modalApi.getData<Record<string, any>>() || {};
      currentRouteId.value = values?.serviceRouteId || '';
      currentRouteName.value = values?.routeName || '';
      currentRequestPath.value = values?.requestPath || '';
      if (currentRouteId.value) {
        await loadData();
      }
    }
  },
});
</script>

<template>
  <Modal :title="modalTitle">
    <div class="mb-3 flex items-center justify-between">
      <span class="text-xs text-neutral-400">
        向后端转发请求时自动追加或覆盖指定 Header。支持行内直接编辑。
      </span>
      <Button size="small" theme="primary" @click="handleAddRow">
        <template #icon><IconifyIcon class="mr-1" icon="mdi:plus" /></template>
        新增请求头
      </Button>
    </div>

    <Grid>
      <!-- 状态列 -->
      <template #enable_default="{ row }">
        <Tag
          :theme="row.enable === '1' ? 'success' : 'default'"
          shape="round"
          variant="light"
        >
          {{ row.enable === '1' ? '启用' : '禁用' }}
        </Tag>
      </template>

      <!-- 操作列 -->
      <template #action="{ row }">
        <Space>
          <template v-if="hasEditStatus(row)">
            <Link theme="primary" @click="handleSave(row)">保存</Link>
            <Link theme="default" @click="handleCancel(row)">取消</Link>
          </template>
          <template v-else>
            <Link theme="primary" @click="handleEdit(row)">编辑</Link>
            <Popconfirm
              content="确认删除此请求头配置吗？"
              @confirm="handleDelete(row)"
            >
              <Link theme="danger">删除</Link>
            </Popconfirm>
          </template>
        </Space>
      </template>
    </Grid>
  </Modal>
</template>
