<script lang="ts" setup>
import type {
  ServiceRouteFilterItem,
  ServiceRouteHeaderItem,
  ServiceRouteParamItem,
  ServiceRoutePathItem,
  ServiceRouteRequestItem,
  ServiceRouteResponseItem,
} from '#/api/gateway/model/ConfRouteModel';

import { computed, reactive, ref } from 'vue';

import { useVbenModal } from '@vben/common-ui';
import { IconifyIcon } from '@vben/icons';

import {
  Button,
  Dialog,
  Form,
  FormItem,
  Input,
  InputNumber,
  Link,
  Popconfirm,
  Radio,
  RadioGroup,
  Select,
  Space,
  Table,
  TabPanel,
  Tabs,
  Tag,
} from 'tdesign-vue-next';

import { message } from '#/adapter/tdesign';
import { getCodeDataByType } from '#/api/gateway/conf-code';
import { CodeTypeEnum } from '#/api/gateway/model/ConfCodeModel';
import {
  addServiceRouteFilter,
  addServiceRouteHeader,
  addServiceRouteParam,
  addServiceRoutePath,
  addServiceRouteRequest,
  addServiceRouteResponse,
  deleteServiceRouteFilter,
  deleteServiceRouteHeader,
  deleteServiceRouteParam,
  deleteServiceRoutePath,
  deleteServiceRouteRequest,
  deleteServiceRouteResponse,
  listServiceRouteFilters,
  listServiceRouteHeaders,
  listServiceRouteParams,
  listServiceRoutePaths,
  listServiceRouteRequests,
  listServiceRouteResponses,
  updateServiceRouteFilter,
  updateServiceRouteHeader,
  updateServiceRouteParam,
  updateServiceRoutePath,
  updateServiceRouteRequest,
  updateServiceRouteResponse,
} from '#/api/gateway/conf-route';

defineOptions({
  name: 'RouteSubConfigModal',
});

const emit = defineEmits(['success']);

const currentRouteId = ref('');
const currentRouteName = ref('');
const currentRequestPath = ref('');
const activeTab = ref<string>('headers');
const loading = ref(false);

// 各子项列表数据
const headerList = ref<ServiceRouteHeaderItem[]>([]);
const pathList = ref<ServiceRoutePathItem[]>([]);
const paramList = ref<ServiceRouteParamItem[]>([]);
const requestList = ref<ServiceRouteRequestItem[]>([]);
const responseList = ref<ServiceRouteResponseItem[]>([]);
const filterList = ref<ServiceRouteFilterItem[]>([]);

// 码表字典
const convertTypeOptions = ref<{ label: string; value: string }[]>([]);
const processMethodOptions = ref<{ label: string; value: string }[]>([]);
const filterTypeOptions = ref<{ label: string; value: string }[]>([]);

// 快速根据 value 获取 label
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
function getFilterTypeName(val?: string) {
  if (!val) return '-';
  const found = filterTypeOptions.value.find((i) => i.value === val);
  return found ? found.label : val;
}

// 二级编辑弹窗状态
const editDialogVisible = ref(false);
const editDialogTitle = ref('');
const editType = ref<'filter' | 'header' | 'param' | 'path' | 'request' | 'response'>('header');
const editFormData = reactive<Record<string, any>>({});

const modalTitle = computed(() => `接口子项配置 - ${currentRouteName.value || ''} (${currentRequestPath.value || ''})`);

// 加载码表
async function loadDicts() {
  try {
    const [convertTypes, processMethods, filterTypes] = await Promise.all([
      getCodeDataByType(CodeTypeEnum.CONVERT_TYPE).catch(() => []),
      getCodeDataByType(CodeTypeEnum.PROCESS_METHOD).catch(() => []),
      getCodeDataByType(CodeTypeEnum.FILTER_TYPE).catch(() => []),
    ]);
    convertTypeOptions.value = convertTypes || [];
    processMethodOptions.value = processMethods || [];
    filterTypeOptions.value = filterTypes || [];
  } catch (e) {
    console.error('加载码表数据失败:', e);
  }
}

// 刷新当前 Tab 数据
async function loadTabData(tab: string) {
  if (!currentRouteId.value) return;
  loading.value = true;
  try {
    switch (tab) {
      case 'headers': {
        const res = await listServiceRouteHeaders(currentRouteId.value);
        headerList.value = res.content || [];
        break;
      }
      case 'paths': {
        const res = await listServiceRoutePaths(currentRouteId.value);
        pathList.value = res.content || [];
        break;
      }
      case 'params': {
        const res = await listServiceRouteParams(currentRouteId.value);
        paramList.value = res.content || [];
        break;
      }
      case 'requests': {
        const res = await listServiceRouteRequests(currentRouteId.value);
        requestList.value = res.content || [];
        break;
      }
      case 'responses': {
        const res = await listServiceRouteResponses(currentRouteId.value);
        responseList.value = res.content || [];
        break;
      }
      case 'filters': {
        const res = await listServiceRouteFilters(currentRouteId.value);
        filterList.value = res.content || [];
        break;
      }
    }
  } catch (e) {
    console.error('加载子配置列表失败:', e);
  } finally {
    loading.value = false;
  }
}

function handleTabChange(tab: string) {
  activeTab.value = tab;
  loadTabData(tab);
}

// 打开添加/编辑
function handleOpenAdd(type: 'filter' | 'header' | 'param' | 'path' | 'request' | 'response') {
  editType.value = type;
  Object.keys(editFormData).forEach((k) => delete editFormData[k]);
  editFormData.serviceRouteId = currentRouteId.value;
  editFormData.enable = '1';

  switch (type) {
    case 'header':
      editDialogTitle.value = '新增请求头转换';
      break;
    case 'path':
      editDialogTitle.value = '新增路径转换';
      editFormData.pathPosition = 1;
      break;
    case 'param':
      editDialogTitle.value = '新增参数转换';
      break;
    case 'request':
      editDialogTitle.value = '新增请求体转换';
      break;
    case 'response':
      editDialogTitle.value = '新增响应体转换';
      break;
    case 'filter':
      editDialogTitle.value = '新增数据过滤规则';
      editFormData.orderNum = 0;
      break;
  }
  editDialogVisible.value = true;
}

function handleOpenEdit(type: 'filter' | 'header' | 'param' | 'path' | 'request' | 'response', row: any) {
  editType.value = type;
  Object.keys(editFormData).forEach((k) => delete editFormData[k]);
  Object.assign(editFormData, { ...row });

  switch (type) {
    case 'header':
      editDialogTitle.value = '编辑请求头转换';
      break;
    case 'path':
      editDialogTitle.value = '编辑路径转换';
      break;
    case 'param':
      editDialogTitle.value = '编辑参数转换';
      break;
    case 'request':
      editDialogTitle.value = '编辑请求体转换';
      break;
    case 'response':
      editDialogTitle.value = '编辑响应体转换';
      break;
    case 'filter':
      editDialogTitle.value = '编辑数据过滤规则';
      break;
  }
  editDialogVisible.value = true;
}

// 提交编辑
async function handleSaveSubItem() {
  try {
    switch (editType.value) {
      case 'header': {
        if (!editFormData.headerKey || !editFormData.headerValue) {
          message.warning('请填写请求头键值和内容');
          return;
        }
        if (editFormData.serviceRouteHeaderId) {
          await updateServiceRouteHeader(editFormData.serviceRouteHeaderId, editFormData as ServiceRouteHeaderItem);
        } else {
          await addServiceRouteHeader(editFormData as ServiceRouteHeaderItem);
        }
        break;
      }
      case 'path': {
        if (editFormData.serviceRoutePathId) {
          await updateServiceRoutePath(editFormData.serviceRoutePathId, editFormData as ServiceRoutePathItem);
        } else {
          await addServiceRoutePath(editFormData as ServiceRoutePathItem);
        }
        break;
      }
      case 'param': {
        if (!editFormData.paramName) {
          message.warning('请填写参数名称');
          return;
        }
        if (editFormData.serviceRouteParamId) {
          await updateServiceRouteParam(editFormData.serviceRouteParamId, editFormData as ServiceRouteParamItem);
        } else {
          await addServiceRouteParam(editFormData as ServiceRouteParamItem);
        }
        break;
      }
      case 'request': {
        if (!editFormData.convertPath) {
          message.warning('请填写转换路径');
          return;
        }
        if (editFormData.serviceRouteRequestId) {
          await updateServiceRouteRequest(editFormData.serviceRouteRequestId, editFormData as ServiceRouteRequestItem);
        } else {
          await addServiceRouteRequest(editFormData as ServiceRouteRequestItem);
        }
        break;
      }
      case 'response': {
        if (!editFormData.convertPath) {
          message.warning('请填写转换路径');
          return;
        }
        if (editFormData.serviceRouteResponseId) {
          await updateServiceRouteResponse(editFormData.serviceRouteResponseId, editFormData as ServiceRouteResponseItem);
        } else {
          await addServiceRouteResponse(editFormData as ServiceRouteResponseItem);
        }
        break;
      }
      case 'filter': {
        if (editFormData.serviceRouteFilterId) {
          await updateServiceRouteFilter(editFormData.serviceRouteFilterId, editFormData as ServiceRouteFilterItem);
        } else {
          await addServiceRouteFilter(editFormData as ServiceRouteFilterItem);
        }
        break;
      }
    }
    message.success('保存成功！');
    editDialogVisible.value = false;
    loadTabData(activeTab.value);
    emit('success');
  } catch (e) {
    console.error('保存失败:', e);
  }
}

// 删除项
async function handleDeleteSubItem(type: string, id: string) {
  try {
    switch (type) {
      case 'header':
        await deleteServiceRouteHeader(id);
        break;
      case 'path':
        await deleteServiceRoutePath(id);
        break;
      case 'param':
        await deleteServiceRouteParam(id);
        break;
      case 'request':
        await deleteServiceRouteRequest(id);
        break;
      case 'response':
        await deleteServiceRouteResponse(id);
        break;
      case 'filter':
        await deleteServiceRouteFilter(id);
        break;
    }
    message.success('删除成功！');
    loadTabData(activeTab.value);
    emit('success');
  } catch (e) {
    console.error('删除失败:', e);
  }
}

const [Modal, modalApi] = useVbenModal({
  class: 'w-[950px]',
  fullscreenButton: false,
  footer: false,
  async onOpenChange(isOpen: boolean) {
    if (isOpen) {
      const { values } = modalApi.getData<Record<string, any>>() || {};
      currentRouteId.value = values?.serviceRouteId || '';
      currentRouteName.value = values?.routeName || '';
      currentRequestPath.value = values?.requestPath || '';
      activeTab.value = values?.activeTab || 'headers';

      loadDicts();
      if (currentRouteId.value) {
        loadTabData(activeTab.value);
      }
    }
  },
});
</script>

<template>
  <Modal :title="modalTitle">
    <div class="min-h-[420px]">
      <Tabs :value="activeTab" theme="card" @change="handleTabChange as any">
        <!-- 1. 请求头转换 Tab -->
        <TabPanel label="请求头转换 (Header)" value="headers">
          <div class="mb-3 flex justify-between pt-2">
            <span class="text-xs text-neutral-400">向后端转发请求时自动追加或覆盖指定 Header</span>
            <Button size="small" theme="primary" @click="handleOpenAdd('header')">
              <template #icon><IconifyIcon class="mr-1" icon="mdi:plus" /></template>
              新增请求头
            </Button>
          </div>
          <Table
            :columns="[
              { colKey: 'headerKey', title: 'Header 键名', width: 180 },
              { colKey: 'headerValue', title: 'Header 键值', minWidth: 200 },
              { colKey: 'headerDesc', title: '说明', minWidth: 160 },
              { colKey: 'enable', title: '状态', width: 90 },
              { colKey: 'action', title: '操作', width: 140, fixed: 'right' },
            ]"
            :data="headerList"
            :loading="loading"
            row-key="serviceRouteHeaderId"
            size="small"
          >
            <template #enable="{ row }">
              <Tag :theme="row.enable === '1' ? 'success' : 'default'" shape="round" variant="light">
                {{ row.enable === '1' ? '启用' : '禁用' }}
              </Tag>
            </template>
            <template #action="{ row }">
              <Space>
                <Link theme="primary" @click="handleOpenEdit('header', row)">编辑</Link>
                <Popconfirm content="确认删除此请求头配置吗？" @confirm="handleDeleteSubItem('header', row.serviceRouteHeaderId)">
                  <Link theme="danger">删除</Link>
                </Popconfirm>
              </Space>
            </template>
          </Table>
        </TabPanel>

        <!-- 2. 路径转换 Tab -->
        <TabPanel label="路径转换 (Path)" value="paths">
          <div class="mb-3 flex justify-between pt-2">
            <span class="text-xs text-neutral-400">针对 URL 路径中的指定位置片段进行转换</span>
            <Button size="small" theme="primary" @click="handleOpenAdd('path')">
              <template #icon><IconifyIcon class="mr-1" icon="mdi:plus" /></template>
              新增路径转换
            </Button>
          </div>
          <Table
            :columns="[
              { colKey: 'pathPosition', title: '路径段位置', width: 110 },
              { colKey: 'convertType', title: '转换类型', minWidth: 160 },
              { colKey: 'processMethodCode', title: '无关联处理', minWidth: 150 },
              { colKey: 'processMethodFixedValue', title: '固定值', minWidth: 120 },
              { colKey: 'enable', title: '状态', width: 90 },
              { colKey: 'action', title: '操作', width: 140, fixed: 'right' },
            ]"
            :data="pathList"
            :loading="loading"
            row-key="serviceRoutePathId"
            size="small"
          >
            <template #convertType="{ row }">
              {{ getConvertTypeName(row.convertType) }}
            </template>
            <template #processMethodCode="{ row }">
              {{ getProcessMethodName(row.processMethodCode) }}
            </template>
            <template #enable="{ row }">
              <Tag :theme="row.enable === '1' ? 'success' : 'default'" shape="round" variant="light">
                {{ row.enable === '1' ? '启用' : '禁用' }}
              </Tag>
            </template>
            <template #action="{ row }">
              <Space>
                <Link theme="primary" @click="handleOpenEdit('path', row)">编辑</Link>
                <Popconfirm content="确认删除此路径转换配置吗？" @confirm="handleDeleteSubItem('path', row.serviceRoutePathId)">
                  <Link theme="danger">删除</Link>
                </Popconfirm>
              </Space>
            </template>
          </Table>
        </TabPanel>

        <!-- 3. 参数转换 Tab -->
        <TabPanel label="参数转换 (Param)" value="params">
          <div class="mb-3 flex justify-between pt-2">
            <span class="text-xs text-neutral-400">针对 Query 请求参数中的指定参数值进行转换</span>
            <Button size="small" theme="primary" @click="handleOpenAdd('param')">
              <template #icon><IconifyIcon class="mr-1" icon="mdi:plus" /></template>
              新增参数转换
            </Button>
          </div>
          <Table
            :columns="[
              { colKey: 'paramName', title: '参数名称', width: 160 },
              { colKey: 'convertType', title: '转换类型', minWidth: 160 },
              { colKey: 'processMethodCode', title: '无关联处理', minWidth: 150 },
              { colKey: 'processMethodFixedValue', title: '固定值', minWidth: 120 },
              { colKey: 'enable', title: '状态', width: 90 },
              { colKey: 'action', title: '操作', width: 140, fixed: 'right' },
            ]"
            :data="paramList"
            :loading="loading"
            row-key="serviceRouteParamId"
            size="small"
          >
            <template #convertType="{ row }">
              {{ getConvertTypeName(row.convertType) }}
            </template>
            <template #processMethodCode="{ row }">
              {{ getProcessMethodName(row.processMethodCode) }}
            </template>
            <template #enable="{ row }">
              <Tag :theme="row.enable === '1' ? 'success' : 'default'" shape="round" variant="light">
                {{ row.enable === '1' ? '启用' : '禁用' }}
              </Tag>
            </template>
            <template #action="{ row }">
              <Space>
                <Link theme="primary" @click="handleOpenEdit('param', row)">编辑</Link>
                <Popconfirm content="确认删除此参数转换配置吗？" @confirm="handleDeleteSubItem('param', row.serviceRouteParamId)">
                  <Link theme="danger">删除</Link>
                </Popconfirm>
              </Space>
            </template>
          </Table>
        </TabPanel>

        <!-- 4. 请求体转换 Tab -->
        <TabPanel label="请求体转换 (Request)" value="requests">
          <div class="mb-3 flex justify-between pt-2">
            <span class="text-xs text-neutral-400">针对 JSON 请求体指定字段路径(JsonPath)进行转换</span>
            <Button size="small" theme="primary" @click="handleOpenAdd('request')">
              <template #icon><IconifyIcon class="mr-1" icon="mdi:plus" /></template>
              新增请求体转换
            </Button>
          </div>
          <Table
            :columns="[
              { colKey: 'convertPath', title: 'JSON 转换路径', minWidth: 180 },
              { colKey: 'convertType', title: '转换类型', minWidth: 160 },
              { colKey: 'processMethodCode', title: '无关联处理', minWidth: 150 },
              { colKey: 'processMethodFixedValue', title: '固定值', minWidth: 120 },
              { colKey: 'enable', title: '状态', width: 90 },
              { colKey: 'action', title: '操作', width: 140, fixed: 'right' },
            ]"
            :data="requestList"
            :loading="loading"
            row-key="serviceRouteRequestId"
            size="small"
          >
            <template #convertType="{ row }">
              {{ getConvertTypeName(row.convertType) }}
            </template>
            <template #processMethodCode="{ row }">
              {{ getProcessMethodName(row.processMethodCode) }}
            </template>
            <template #enable="{ row }">
              <Tag :theme="row.enable === '1' ? 'success' : 'default'" shape="round" variant="light">
                {{ row.enable === '1' ? '启用' : '禁用' }}
              </Tag>
            </template>
            <template #action="{ row }">
              <Space>
                <Link theme="primary" @click="handleOpenEdit('request', row)">编辑</Link>
                <Popconfirm content="确认删除此请求体转换配置吗？" @confirm="handleDeleteSubItem('request', row.serviceRouteRequestId)">
                  <Link theme="danger">删除</Link>
                </Popconfirm>
              </Space>
            </template>
          </Table>
        </TabPanel>

        <!-- 5. 响应体转换 Tab -->
        <TabPanel label="响应体转换 (Response)" value="responses">
          <div class="mb-3 flex justify-between pt-2">
            <span class="text-xs text-neutral-400">针对后端返回的 JSON 响应体指定字段路径(JsonPath)进行转换</span>
            <Button size="small" theme="primary" @click="handleOpenAdd('response')">
              <template #icon><IconifyIcon class="mr-1" icon="mdi:plus" /></template>
              新增响应体转换
            </Button>
          </div>
          <Table
            :columns="[
              { colKey: 'convertPath', title: 'JSON 转换路径', minWidth: 180 },
              { colKey: 'convertType', title: '转换类型', minWidth: 160 },
              { colKey: 'processMethodCode', title: '无关联处理', minWidth: 150 },
              { colKey: 'processMethodFixedValue', title: '固定值', minWidth: 120 },
              { colKey: 'enable', title: '状态', width: 90 },
              { colKey: 'action', title: '操作', width: 140, fixed: 'right' },
            ]"
            :data="responseList"
            :loading="loading"
            row-key="serviceRouteResponseId"
            size="small"
          >
            <template #convertType="{ row }">
              {{ getConvertTypeName(row.convertType) }}
            </template>
            <template #processMethodCode="{ row }">
              {{ getProcessMethodName(row.processMethodCode) }}
            </template>
            <template #enable="{ row }">
              <Tag :theme="row.enable === '1' ? 'success' : 'default'" shape="round" variant="light">
                {{ row.enable === '1' ? '启用' : '禁用' }}
              </Tag>
            </template>
            <template #action="{ row }">
              <Space>
                <Link theme="primary" @click="handleOpenEdit('response', row)">编辑</Link>
                <Popconfirm content="确认删除此响应体转换配置吗？" @confirm="handleDeleteSubItem('response', row.serviceRouteResponseId)">
                  <Link theme="danger">删除</Link>
                </Popconfirm>
              </Space>
            </template>
          </Table>
        </TabPanel>

        <!-- 6. 数据过滤 Tab -->
        <TabPanel label="过滤配置 (Filter)" value="filters">
          <div class="mb-3 flex justify-between pt-2">
            <span class="text-xs text-neutral-400">配置该接口专属的数据范围权限过滤规则</span>
            <Button size="small" theme="primary" @click="handleOpenAdd('filter')">
              <template #icon><IconifyIcon class="mr-1" icon="mdi:plus" /></template>
              新增过滤配置
            </Button>
          </div>
          <Table
            :columns="[
              { colKey: 'filterType', title: '过滤类型', minWidth: 140 },
              { colKey: 'filterPosition', title: '过滤位置', minWidth: 120 },
              { colKey: 'filterPath', title: '过滤路径', minWidth: 160 },
              { colKey: 'filterHeader', title: '请求头', minWidth: 140 },
              { colKey: 'orderNum', title: '排序', width: 80 },
              { colKey: 'enable', title: '状态', width: 90 },
              { colKey: 'action', title: '操作', width: 140, fixed: 'right' },
            ]"
            :data="filterList"
            :loading="loading"
            row-key="serviceRouteFilterId"
            size="small"
          >
            <template #filterType="{ row }">
              {{ getFilterTypeName(row.filterType) }}
            </template>
            <template #enable="{ row }">
              <Tag :theme="row.enable === '1' ? 'success' : 'default'" shape="round" variant="light">
                {{ row.enable === '1' ? '启用' : '禁用' }}
              </Tag>
            </template>
            <template #action="{ row }">
              <Space>
                <Link theme="primary" @click="handleOpenEdit('filter', row)">编辑</Link>
                <Popconfirm content="确认删除此过滤配置吗？" @confirm="handleDeleteSubItem('filter', row.serviceRouteFilterId)">
                  <Link theme="danger">删除</Link>
                </Popconfirm>
              </Space>
            </template>
          </Table>
        </TabPanel>
      </Tabs>
    </div>

    <!-- 二级编辑弹窗 Dialog -->
    <Dialog
      v-model:visible="editDialogVisible"
      :header="editDialogTitle"
      width="600px"
      @confirm="handleSaveSubItem"
    >
      <Form :data="editFormData" label-width="120px" class="pt-3">
        <!-- 1. 请求头表单 -->
        <template v-if="editType === 'header'">
          <FormItem label="Header 键名" requiredMark>
            <Input v-model="editFormData.headerKey" placeholder="例如: X-Custom-Tenant" />
          </FormItem>
          <FormItem label="Header 键值" requiredMark>
            <Input v-model="editFormData.headerValue" placeholder="请输入 Header 内容" />
          </FormItem>
          <FormItem label="说明说明">
            <Input v-model="editFormData.headerDesc" placeholder="可选备注说明" />
          </FormItem>
        </template>

        <!-- 2. 路径转换表单 -->
        <template v-else-if="editType === 'path'">
          <FormItem label="路径段位置" requiredMark>
            <InputNumber v-model="editFormData.pathPosition" :min="1" placeholder="第几个路径段（如 /api/user/{id} 中 3）" />
          </FormItem>
          <FormItem label="转换类型" requiredMark>
            <Select v-model="editFormData.convertType" :options="convertTypeOptions" clearable placeholder="请选择转换类型" />
          </FormItem>
          <FormItem label="无关联处理方式">
            <Select v-model="editFormData.processMethodCode" :options="processMethodOptions" clearable placeholder="无关联时处理方式" />
          </FormItem>
          <FormItem label="无关联固定值">
            <Input v-model="editFormData.processMethodFixedValue" placeholder="处理方式为固定值时填写" />
          </FormItem>
        </template>

        <!-- 3. 参数转换表单 -->
        <template v-else-if="editType === 'param'">
          <FormItem label="参数名称" requiredMark>
            <Input v-model="editFormData.paramName" placeholder="例如: orgId 或 deptCode" />
          </FormItem>
          <FormItem label="转换类型" requiredMark>
            <Select v-model="editFormData.convertType" :options="convertTypeOptions" clearable placeholder="请选择转换类型" />
          </FormItem>
          <FormItem label="无关联处理方式">
            <Select v-model="editFormData.processMethodCode" :options="processMethodOptions" clearable placeholder="无关联时处理方式" />
          </FormItem>
          <FormItem label="无关联固定值">
            <Input v-model="editFormData.processMethodFixedValue" placeholder="处理方式为固定值时填写" />
          </FormItem>
        </template>

        <!-- 4. 请求体转换表单 -->
        <template v-else-if="editType === 'request'">
          <FormItem label="JSON 转换路径" requiredMark>
            <Input v-model="editFormData.convertPath" placeholder="例如: $.user.orgId" />
          </FormItem>
          <FormItem label="转换类型" requiredMark>
            <Select v-model="editFormData.convertType" :options="convertTypeOptions" clearable placeholder="请选择转换类型" />
          </FormItem>
          <FormItem label="无关联处理方式">
            <Select v-model="editFormData.processMethodCode" :options="processMethodOptions" clearable placeholder="无关联时处理方式" />
          </FormItem>
          <FormItem label="无关联固定值">
            <Input v-model="editFormData.processMethodFixedValue" placeholder="处理方式为固定值时填写" />
          </FormItem>
        </template>

        <!-- 5. 响应体转换表单 -->
        <template v-else-if="editType === 'response'">
          <FormItem label="JSON 转换路径" requiredMark>
            <Input v-model="editFormData.convertPath" placeholder="例如: $.data[*].orgId" />
          </FormItem>
          <FormItem label="转换类型" requiredMark>
            <Select v-model="editFormData.convertType" :options="convertTypeOptions" clearable placeholder="请选择转换类型" />
          </FormItem>
          <FormItem label="无关联处理方式">
            <Select v-model="editFormData.processMethodCode" :options="processMethodOptions" clearable placeholder="无关联时处理方式" />
          </FormItem>
          <FormItem label="无关联固定值">
            <Input v-model="editFormData.processMethodFixedValue" placeholder="处理方式为固定值时填写" />
          </FormItem>
        </template>

        <!-- 6. 过滤配置表单 -->
        <template v-else-if="editType === 'filter'">
          <FormItem label="过滤类型" requiredMark>
            <Select v-model="editFormData.filterType" :options="filterTypeOptions" clearable placeholder="请选择过滤类型" />
          </FormItem>
          <FormItem label="过滤位置">
            <Input v-model="editFormData.filterPosition" placeholder="例如: header, param, body" />
          </FormItem>
          <FormItem label="过滤路径">
            <Input v-model="editFormData.filterPath" placeholder="例如: $.orgId" />
          </FormItem>
          <FormItem label="请求头">
            <Input v-model="editFormData.filterHeader" placeholder="指定匹配请求头" />
          </FormItem>
          <FormItem label="排序序号">
            <InputNumber v-model="editFormData.orderNum" :min="0" />
          </FormItem>
        </template>

        <!-- 通用启用状态 -->
        <FormItem label="启用状态">
          <RadioGroup v-model="editFormData.enable">
            <Radio value="1">启用</Radio>
            <Radio value="0">禁用</Radio>
          </RadioGroup>
        </FormItem>
      </Form>
    </Dialog>
  </Modal>
</template>
