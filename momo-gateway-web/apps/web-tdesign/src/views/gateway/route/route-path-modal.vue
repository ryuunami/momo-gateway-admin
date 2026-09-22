<script lang="ts" setup>
import type { VxeGridProps } from '#/adapter/vxe-table';
import type { ServiceRoutePathItem } from '#/api/gateway/model/ConfRouteModel';

import { computed, ref } from 'vue';

import { useVbenModal } from '@vben/common-ui';
import { IconifyIcon } from '@vben/icons';

import { Button, Link, Popconfirm, Space, Tag } from 'tdesign-vue-next';

import { message } from '#/adapter/tdesign';
import { useVbenVxeGrid } from '#/adapter/vxe-table';
import { getCodeDataByType } from '#/api/gateway/conf-code';
import {
  addServiceRoutePath,
  deleteServiceRoutePath,
  listServiceRoutePaths,
  updateServiceRoutePath,
} from '#/api/gateway/conf-route';
import { CodeTypeEnum } from '#/api/gateway/model/ConfCodeModel';

defineOptions({
  name: 'RoutePathModal',
});

const emit = defineEmits(['success']);

const currentRouteId = ref('');
const currentRouteName = ref('');
const currentRequestPath = ref('');
const tableData = ref<ServiceRoutePathItem[]>([]);

const convertTypeOptions = ref<{ label: string; value: string }[]>([]);
const processMethodOptions = ref<{ label: string; value: string }[]>([]);

function getConvertTypeName(val?: string) {
  if (!val) return '-';
  const found = convertTypeOptions.value.find((i) => i.value === val);
  return found ? found.label : val;
}
function getProcessMethodName(val?: string) {
  if (!val) return '-';
  const found = processMethodOptions.value.find((i) => i.value === val);
  return found ? found.label : val;
}

const modalTitle = computed(
  () =>
    `路径转换配置 - ${currentRouteName.value || ''} (${currentRequestPath.value || ''})`,
);

function getColumns(): VxeGridProps<ServiceRoutePathItem>['columns'] {
  return [
    { title: '序号', type: 'seq', width: 60 },
    {
      editRender: {
        name: 'input',
        props: { min: 1, placeholder: '位置(数字)', type: 'number' },
      },
      field: 'pathPosition',
      title: '路径段位置',
      width: 120,
    },
    {
      editRender: {
        name: 'select',
        options: convertTypeOptions.value,
      },
      field: 'convertType',
      minWidth: 160,
      slots: { default: 'convertType_default' },
      title: '转换类型',
    },
    {
      editRender: {
        name: 'select',
        options: processMethodOptions.value,
      },
      field: 'processMethodCode',
      minWidth: 160,
      slots: { default: 'processMethodCode_default' },
      title: '无关联处理',
    },
    {
      editRender: {
        name: 'input',
        props: { placeholder: '处理方式为固定值时填写' },
      },
      field: 'processMethodFixedValue',
      minWidth: 160,
      title: '固定值',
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
  ];
}

const gridOptions: VxeGridProps<ServiceRoutePathItem> = {
  columns: getColumns(),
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

async function loadDicts() {
  try {
    const [convertTypes, processMethods] = await Promise.all([
      getCodeDataByType(CodeTypeEnum.CONVERT_TYPE).catch(() => []),
      getCodeDataByType(CodeTypeEnum.PROCESS_METHOD).catch(() => []),
    ]);
    convertTypeOptions.value = convertTypes || [];
    processMethodOptions.value = processMethods || [];
    gridApi.setGridOptions({ columns: getColumns() });
  } catch (e) {
    console.error('加载字典失败:', e);
  }
}

async function loadData() {
  if (!currentRouteId.value) return;
  gridApi.setLoading(true);
  try {
    const res = await listServiceRoutePaths(currentRouteId.value);
    tableData.value = res.content || [];
    gridApi.setGridOptions({ data: tableData.value });
  } catch (e) {
    console.error('加载路径转换配置失败:', e);
  } finally {
    gridApi.setLoading(false);
  }
}

function hasEditStatus(row: ServiceRoutePathItem) {
  return gridApi.grid?.isEditByRow(row);
}

async function handleEdit(row: ServiceRoutePathItem) {
  await gridApi.grid?.setEditRow(row);
}

async function handleSave(row: ServiceRoutePathItem) {
  if (row.pathPosition === undefined || row.pathPosition === null || `${row.pathPosition}`.trim() === '') {
    message.warning('请填写路径段位置！');
    return;
  }
  row.pathPosition = Number(row.pathPosition);

  try {
    await gridApi.grid?.clearEdit();
    if (row.serviceRoutePathId) {
      await updateServiceRoutePath(row.serviceRoutePathId, row);
      message.success('保存成功！');
    } else {
      row.serviceRouteId = currentRouteId.value;
      if (!row.enable) row.enable = '1';
      await addServiceRoutePath(row);
      message.success('新增成功！');
    }
    await loadData();
    emit('success');
  } catch (e) {
    console.error('保存路径转换配置失败:', e);
  }
}

async function handleCancel(row: ServiceRoutePathItem) {
  await gridApi.grid?.clearEdit();
  if (!row.serviceRoutePathId) {
    await gridApi.grid?.remove(row);
  } else {
    await gridApi.grid?.revertData(row);
  }
}

async function handleAddRow() {
  if (!currentRouteId.value) return;
  const newRow: ServiceRoutePathItem = {
    convertType: '',
    enable: '1',
    pathPosition: 1,
    processMethodCode: '',
    processMethodFixedValue: '',
    serviceRouteId: currentRouteId.value,
  };
  const { row } = (await gridApi.grid?.insertAt(newRow, -1)) as any;
  if (row) {
    await gridApi.grid?.setEditRow(row);
  }
}

async function handleDelete(row: ServiceRoutePathItem) {
  try {
    if (!row.serviceRoutePathId) {
      await gridApi.grid?.remove(row);
      message.success('已删除');
    } else {
      await deleteServiceRoutePath(row.serviceRoutePathId);
      message.success('删除成功！');
      await loadData();
      emit('success');
    }
  } catch (e) {
    console.error('删除路径转换配置失败:', e);
  }
}

const [Modal, modalApi] = useVbenModal({
  class: 'w-[1000px]',
  footer: false,
  fullscreenButton: false,
  async onOpenChange(isOpen: boolean) {
    if (isOpen) {
      const { values } = modalApi.getData<Record<string, any>>() || {};
      currentRouteId.value = values?.serviceRouteId || '';
      currentRouteName.value = values?.routeName || '';
      currentRequestPath.value = values?.requestPath || '';
      await loadDicts();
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
        针对 URL 路径中的指定位置片段进行转换。支持行内直接编辑。
      </span>
      <Button size="small" theme="primary" @click="handleAddRow">
        <template #icon><IconifyIcon class="mr-1" icon="mdi:plus" /></template>
        新增路径转换
      </Button>
    </div>

    <Grid>
      <!-- 转换类型显示 -->
      <template #convertType_default="{ row }">
        {{ getConvertTypeName(row.convertType) }}
      </template>

      <!-- 无关联处理显示 -->
      <template #processMethodCode_default="{ row }">
        {{ getProcessMethodName(row.processMethodCode) }}
      </template>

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
              content="确认删除此路径转换配置吗？"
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
