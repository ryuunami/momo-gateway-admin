<script lang="ts" setup>
import type { VxeGridProps } from '#/adapter/vxe-table';
import type { ServiceRouteFilterItem } from '#/api/gateway/model/ConfRouteModel';

import { computed, ref } from 'vue';

import { useVbenModal } from '@vben/common-ui';
import { IconifyIcon } from '@vben/icons';

import { Button, Link, Popconfirm, Space, Tag } from 'tdesign-vue-next';

import { message } from '#/adapter/tdesign';
import { useVbenVxeGrid } from '#/adapter/vxe-table';
import { getCodeDataByType } from '#/api/gateway/conf-code';
import {
  addServiceRouteFilter,
  deleteServiceRouteFilter,
  listServiceRouteFilters,
  updateServiceRouteFilter,
} from '#/api/gateway/conf-route';
import { CodeTypeEnum } from '#/api/gateway/model/ConfCodeModel';

defineOptions({
  name: 'RouteFilterModal',
});

const emit = defineEmits(['success']);

const currentRouteId = ref('');
const currentRouteName = ref('');
const currentRequestPath = ref('');
const tableData = ref<ServiceRouteFilterItem[]>([]);

const filterTypeOptions = ref<{ label: string; value: string }[]>([]);

function getFilterTypeName(val?: string) {
  if (!val) return '-';
  const found = filterTypeOptions.value.find((i) => i.value === val);
  return found ? found.label : val;
}

const modalTitle = computed(
  () =>
    `数据过滤配置 - ${currentRouteName.value || ''} (${currentRequestPath.value || ''})`,
);

function getColumns(): VxeGridProps<ServiceRouteFilterItem>['columns'] {
  return [
    { title: '序号', type: 'seq', width: 60 },
    {
      editRender: {
        name: 'select',
        options: filterTypeOptions.value,
      },
      field: 'filterType',
      minWidth: 150,
      slots: { default: 'filterType_default' },
      title: '过滤类型',
    },
    {
      editRender: {
        name: 'input',
        props: { placeholder: '如: header, param, body' },
      },
      field: 'filterPosition',
      minWidth: 130,
      title: '过滤位置',
    },
    {
      editRender: {
        name: 'input',
        props: { placeholder: '如: $.orgId' },
      },
      field: 'filterPath',
      minWidth: 150,
      title: '过滤路径',
    },
    {
      editRender: {
        name: 'input',
        props: { placeholder: '指定匹配请求头(可选)' },
      },
      field: 'filterHeader',
      minWidth: 140,
      title: '请求头匹配',
    },
    {
      editRender: {
        name: 'input',
        props: { min: 0, placeholder: '0', type: 'number' },
      },
      field: 'orderNum',
      title: '排序',
      width: 90,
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

const gridOptions: VxeGridProps<ServiceRouteFilterItem> = {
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
    const filterTypes = await getCodeDataByType(CodeTypeEnum.FILTER_TYPE).catch(
      () => [],
    );
    filterTypeOptions.value = filterTypes || [];
    gridApi.setGridOptions({ columns: getColumns() });
  } catch (e) {
    console.error('加载过滤类型字典失败:', e);
  }
}

async function loadData() {
  if (!currentRouteId.value) return;
  gridApi.setLoading(true);
  try {
    const res = await listServiceRouteFilters(currentRouteId.value);
    tableData.value = res.content || [];
    gridApi.setGridOptions({ data: tableData.value });
  } catch (e) {
    console.error('加载过滤配置失败:', e);
  } finally {
    gridApi.setLoading(false);
  }
}

function hasEditStatus(row: ServiceRouteFilterItem) {
  return gridApi.grid?.isEditByRow(row);
}

async function handleEdit(row: ServiceRouteFilterItem) {
  await gridApi.grid?.setEditRow(row);
}

async function handleSave(row: ServiceRouteFilterItem) {
  if (!row.filterType?.trim()) {
    message.warning('请选择过滤类型！');
    return;
  }
  if (row.orderNum !== undefined && row.orderNum !== null && `${row.orderNum}`.trim() !== '') {
    row.orderNum = Number(row.orderNum);
  } else {
    row.orderNum = 0;
  }

  try {
    await gridApi.grid?.clearEdit();
    if (row.serviceRouteFilterId) {
      await updateServiceRouteFilter(row.serviceRouteFilterId, row);
      message.success('保存成功！');
    } else {
      row.serviceRouteId = currentRouteId.value;
      if (!row.enable) row.enable = '1';
      await addServiceRouteFilter(row);
      message.success('新增成功！');
    }
    await loadData();
    emit('success');
  } catch (e) {
    console.error('保存过滤配置失败:', e);
  }
}

async function handleCancel(row: ServiceRouteFilterItem) {
  await gridApi.grid?.clearEdit();
  if (!row.serviceRouteFilterId) {
    await gridApi.grid?.remove(row);
  } else {
    await gridApi.grid?.revertData(row);
  }
}

async function handleAddRow() {
  if (!currentRouteId.value) return;
  const newRow: ServiceRouteFilterItem = {
    enable: '1',
    filterHeader: '',
    filterPath: '',
    filterPosition: '',
    filterType: '',
    orderNum: 0,
    serviceRouteId: currentRouteId.value,
  };
  const { row } = (await gridApi.grid?.insertAt(newRow, -1)) as any;
  if (row) {
    await gridApi.grid?.setEditRow(row);
  }
}

async function handleDelete(row: ServiceRouteFilterItem) {
  try {
    if (!row.serviceRouteFilterId) {
      await gridApi.grid?.remove(row);
      message.success('已删除');
    } else {
      await deleteServiceRouteFilter(row.serviceRouteFilterId);
      message.success('删除成功！');
      await loadData();
      emit('success');
    }
  } catch (e) {
    console.error('删除过滤配置失败:', e);
  }
}

const [Modal, modalApi] = useVbenModal({
  class: 'w-[1050px]',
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
        配置该接口专属的数据范围权限过滤规则。支持行内直接编辑。
      </span>
      <Button size="small" theme="primary" @click="handleAddRow">
        <template #icon><IconifyIcon class="mr-1" icon="mdi:plus" /></template>
        新增过滤配置
      </Button>
    </div>

    <Grid>
      <!-- 过滤类型显示 -->
      <template #filterType_default="{ row }">
        {{ getFilterTypeName(row.filterType) }}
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
              content="确认删除此过滤配置吗？"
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
