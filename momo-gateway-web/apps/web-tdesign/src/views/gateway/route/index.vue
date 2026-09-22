<script lang="ts" setup>
import type { VxeGridProps } from '#/adapter/vxe-table';
import type { ServiceRouteItem } from '#/api/gateway/model/ConfRouteModel';

import { onMounted } from 'vue';

import { Page, useVbenModal } from '@vben/common-ui';
import { IconifyIcon } from '@vben/icons';

import {
  Button,
  Dropdown,
  Link,
  Popconfirm,
  Space,
  Switch,
  Tag,
} from 'tdesign-vue-next';

import { message } from '#/adapter/tdesign';
import { useVbenVxeGrid } from '#/adapter/vxe-table';
import {
  changeServiceRouteEnable,
  deleteServiceRoute,
  pageServiceRoute,
} from '#/api/gateway/conf-route';
import { listServiceAll } from '#/api/gateway/conf-service';
import {
  reloadRoute,
  reloadSingleRoute,
  removeLoadRoute,
} from '#/api/gateway/route';

import RouteFilterModal from './route-filter-modal.vue';
import RouteForm from './route-form.vue';
import RouteHeaderModal from './route-header-modal.vue';
import RouteParamModal from './route-param-modal.vue';
import RoutePathModal from './route-path-modal.vue';
import RouteRequestModal from './route-request-modal.vue';
import RouteResponseModal from './route-response-modal.vue';

const gridOptions: VxeGridProps<ServiceRouteItem> = {
  columns: [
    { title: '序号', type: 'seq', width: 60 },
    { align: 'left', field: 'routeName', minWidth: 150, title: '路由名称' },
    { align: 'left', field: 'serviceName', minWidth: 140, title: '所属业务服务' },
    {
      field: 'requestMethod',
      minWidth: 100,
      slots: { default: 'method_tag' },
      title: '请求方法',
    },
    { align: 'left', field: 'requestPath', minWidth: 180, title: '请求路径' },
    {
      field: 'allowUnauthorized',
      minWidth: 90,
      slots: { default: 'anonymous_tag' },
      title: '免鉴权',
    },
    {
      field: 'headers',
      minWidth: 120,
      slots: { default: 'headers_col' },
      title: '请求头转换',
    },
    {
      field: 'paths',
      minWidth: 110,
      slots: { default: 'paths_col' },
      title: '路径转换',
    },
    {
      field: 'params',
      minWidth: 110,
      slots: { default: 'params_col' },
      title: '参数转换',
    },
    {
      field: 'requests',
      minWidth: 110,
      slots: { default: 'requests_col' },
      title: '请求体转换',
    },
    {
      field: 'responses',
      minWidth: 110,
      slots: { default: 'responses_col' },
      title: '响应体转换',
    },
    {
      field: 'filters',
      minWidth: 110,
      slots: { default: 'filters_col' },
      title: '过滤配置',
    },
    {
      field: 'enable',
      minWidth: 90,
      slots: { default: 'enable_status' },
      title: '状态',
    },
    { field: 'updateTime', minWidth: 160, title: '更新时间' },
    {
      field: 'action',
      fixed: 'right',
      slots: { default: 'action' },
      title: '操作',
      width: 180,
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
        return await pageServiceRoute({
          page: page.currentPage,
          pageSize: page.pageSize,
          requestMethod: formValues?.requestMethod || undefined,
          requestPath: formValues?.requestPath || undefined,
          routeName: formValues?.routeName || undefined,
          serviceId: formValues?.serviceId || undefined,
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
        component: 'Select',
        componentProps: {
          clearable: true,
          filterable: true,
          options: [],
          placeholder: '请选择所属业务服务',
        },
        fieldName: 'serviceId',
        label: '业务服务',
      },
      {
        component: 'Input',
        componentProps: {
          clearable: true,
          placeholder: '请输入路由名称',
        },
        fieldName: 'routeName',
        label: '路由名称',
      },
      {
        component: 'Select',
        componentProps: {
          clearable: true,
          options: [
            { label: 'ALL', value: 'ALL' },
            { label: 'GET', value: 'GET' },
            { label: 'POST', value: 'POST' },
            { label: 'PUT', value: 'PUT' },
            { label: 'DELETE', value: 'DELETE' },
            { label: 'PATCH', value: 'PATCH' },
          ],
          placeholder: '请求方法',
        },
        fieldName: 'requestMethod',
        label: '请求方法',
      },
      {
        component: 'Input',
        componentProps: {
          clearable: true,
          placeholder: '请输入请求路径',
        },
        fieldName: 'requestPath',
        label: '请求路径',
      },
    ],
  },
  gridOptions,
});

onMounted(async () => {
  try {
    const res = await listServiceAll();
    const serviceOptions = (res.content || []).map((s) => ({
      label: s.serviceName,
      value: s.serviceId,
    }));
    gridApi.formApi.updateSchema([
      {
        componentProps: {
          options: serviceOptions,
        },
        fieldName: 'serviceId',
      },
    ]);
  } catch (e) {
    console.error('加载业务服务列表失败:', e);
  }
});

const [RouteModal, routeModalApi] = useVbenModal({
  connectedComponent: RouteForm,
});

const [HeaderModal, headerModalApi] = useVbenModal({
  connectedComponent: RouteHeaderModal,
});

const [PathModal, pathModalApi] = useVbenModal({
  connectedComponent: RoutePathModal,
});

const [ParamModal, paramModalApi] = useVbenModal({
  connectedComponent: RouteParamModal,
});

const [RequestModal, requestModalApi] = useVbenModal({
  connectedComponent: RouteRequestModal,
});

const [ResponseModal, responseModalApi] = useVbenModal({
  connectedComponent: RouteResponseModal,
});

const [FilterModal, filterModalApi] = useVbenModal({
  connectedComponent: RouteFilterModal,
});

function handleAdd() {
  routeModalApi.setData({ values: {} });
  routeModalApi.open();
}

function handleEdit(row: ServiceRouteItem) {
  routeModalApi.setData({
    values: { serviceRouteId: row.serviceRouteId },
  });
  routeModalApi.open();
}

function handleOpenHeader(row: ServiceRouteItem) {
  headerModalApi.setData({
    values: {
      requestPath: row.requestPath,
      routeName: row.routeName,
      serviceRouteId: row.serviceRouteId,
    },
  });
  headerModalApi.open();
}

function handleOpenPath(row: ServiceRouteItem) {
  pathModalApi.setData({
    values: {
      requestPath: row.requestPath,
      routeName: row.routeName,
      serviceRouteId: row.serviceRouteId,
    },
  });
  pathModalApi.open();
}

function handleOpenParam(row: ServiceRouteItem) {
  paramModalApi.setData({
    values: {
      requestPath: row.requestPath,
      routeName: row.routeName,
      serviceRouteId: row.serviceRouteId,
    },
  });
  paramModalApi.open();
}

function handleOpenRequest(row: ServiceRouteItem) {
  requestModalApi.setData({
    values: {
      requestPath: row.requestPath,
      routeName: row.routeName,
      serviceRouteId: row.serviceRouteId,
    },
  });
  requestModalApi.open();
}

function handleOpenResponse(row: ServiceRouteItem) {
  responseModalApi.setData({
    values: {
      requestPath: row.requestPath,
      routeName: row.routeName,
      serviceRouteId: row.serviceRouteId,
    },
  });
  responseModalApi.open();
}

function handleOpenFilter(row: ServiceRouteItem) {
  filterModalApi.setData({
    values: {
      requestPath: row.requestPath,
      routeName: row.routeName,
      serviceRouteId: row.serviceRouteId,
    },
  });
  filterModalApi.open();
}

async function handleEnableChange(row: ServiceRouteItem) {
  if (!row.serviceRouteId) return false;
  const targetEnable = row.enable === '1' ? '0' : '1';
  try {
    await changeServiceRouteEnable(row.serviceRouteId, targetEnable);
    row.enable = targetEnable;
    message.success(targetEnable === '1' ? '路由已启用' : '路由已禁用');
    return true;
  } catch (error) {
    console.error('修改路由启用状态失败:', error);
    return false;
  }
}

async function handleReloadSingle(row: ServiceRouteItem) {
  if (!row.serviceId || !row.serviceRouteId) return;
  try {
    const res = await reloadSingleRoute(row.serviceId, row.serviceRouteId);
    const msg = typeof res?.content === 'string' ? res.content : res?.content?.message;
    message.success(msg || '单个路由重新加载成功！');
  } catch (e) {
    console.error('重载路由失败:', e);
  }
}

async function handleReloadAll() {
  try {
    const res = await reloadRoute();
    const msg = typeof res?.content === 'string' ? res.content : res?.content?.message;
    message.success(msg || '路由重载成功！');
  } catch (e) {
    console.error('全量重载路由失败:', e);
  }
}

async function handleRemoveAndLoad() {
  try {
    const res = await removeLoadRoute();
    const msg = typeof res?.content === 'string' ? res.content : res?.content?.message;
    message.success(msg || '清空并全量加载路由成功！');
  } catch (e) {
    console.error('重新加载路由失败:', e);
  }
}

async function handleDelete(row: ServiceRouteItem) {
  if (!row.serviceRouteId) return;
  try {
    await deleteServiceRoute(row.serviceRouteId);
    message.success('删除接口路由成功');
    gridApi.reload();
  } catch (error) {
    console.error('删除路由失败:', error);
  }
}

function getMethodTagTheme(method?: string) {
  switch (method?.toUpperCase()) {
    case 'GET':
      return 'success';
    case 'POST':
      return 'primary';
    case 'PUT':
      return 'warning';
    case 'DELETE':
      return 'danger';
    default:
      return 'default';
  }
}
</script>

<template>
  <Page auto-content-height>
    <RouteModal @success="gridApi.reload()" />
    <HeaderModal @success="gridApi.reload()" />
    <PathModal @success="gridApi.reload()" />
    <ParamModal @success="gridApi.reload()" />
    <RequestModal @success="gridApi.reload()" />
    <ResponseModal @success="gridApi.reload()" />
    <FilterModal @success="gridApi.reload()" />

    <Grid table-title="接口路由列表" table-title-help="管理网关请求路由匹配规则、请求/响应转换以及安全数据过滤">
      <template #toolbar-tools>
        <Space>
          <Button theme="primary" @click="handleAdd">
            <template #icon><IconifyIcon class="mr-1 text-sm" icon="mdi:plus" /></template>
            新增路由
          </Button>

          <Dropdown
            :options="[
              { content: '重载变更路由 (按MD5增量更新)', value: 'reload' },
              { content: '清空并重新加载所有路由', value: 'removeLoad' },
            ]"
            @click="(data: any) => data.value === 'reload' ? handleReloadAll() : handleRemoveAndLoad()"
          >
            <Button theme="default" variant="outline">
              <template #icon><IconifyIcon class="mr-1 text-sm" icon="mdi:refresh" /></template>
              刷新路由缓存
            </Button>
          </Dropdown>
        </Space>
      </template>

      <!-- 请求方法渲染 -->
      <template #method_tag="{ row }">
        <Tag :theme="getMethodTagTheme(row.requestMethod)" shape="round" variant="light">
          {{ row.requestMethod || 'ALL' }}
        </Tag>
      </template>

      <!-- 匿名访问免鉴权 -->
      <template #anonymous_tag="{ row }">
        <Tag v-if="row.allowUnauthorized === '1'" shape="round" theme="warning" variant="light">
          是
        </Tag>
        <Tag v-else shape="round" theme="default" variant="light">
          否
        </Tag>
      </template>

      <!-- 1. 请求头转换列 -->
      <template #headers_col="{ row }">
        <Space align="center" size="small">
          <Tag
            :theme="row.headers && row.headers.length > 0 ? 'primary' : 'default'"
            shape="round"
            variant="light"
          >
            {{ row.headers ? row.headers.length : 0 }}
          </Tag>
          <Button
            size="small"
            theme="primary"
            variant="text"
            title="配置请求头转换"
            @click="handleOpenHeader(row)"
          >
            <template #icon>
              <IconifyIcon class="text-sm" icon="mdi:pencil-outline" />
            </template>
          </Button>
        </Space>
      </template>

      <!-- 2. 路径转换列 -->
      <template #paths_col="{ row }">
        <Space align="center" size="small">
          <Tag
            :theme="row.paths && row.paths.length > 0 ? 'primary' : 'default'"
            shape="round"
            variant="light"
          >
            {{ row.paths ? row.paths.length : 0 }}
          </Tag>
          <Button
            size="small"
            theme="primary"
            variant="text"
            title="配置路径转换"
            @click="handleOpenPath(row)"
          >
            <template #icon>
              <IconifyIcon class="text-sm" icon="mdi:pencil-outline" />
            </template>
          </Button>
        </Space>
      </template>

      <!-- 3. 参数转换列 -->
      <template #params_col="{ row }">
        <Space align="center" size="small">
          <Tag
            :theme="row.params && row.params.length > 0 ? 'primary' : 'default'"
            shape="round"
            variant="light"
          >
            {{ row.params ? row.params.length : 0 }}
          </Tag>
          <Button
            size="small"
            theme="primary"
            variant="text"
            title="配置参数转换"
            @click="handleOpenParam(row)"
          >
            <template #icon>
              <IconifyIcon class="text-sm" icon="mdi:pencil-outline" />
            </template>
          </Button>
        </Space>
      </template>

      <!-- 4. 请求体转换列 -->
      <template #requests_col="{ row }">
        <Space align="center" size="small">
          <Tag
            :theme="row.requests && row.requests.length > 0 ? 'primary' : 'default'"
            shape="round"
            variant="light"
          >
            {{ row.requests ? row.requests.length : 0 }}
          </Tag>
          <Button
            size="small"
            theme="primary"
            variant="text"
            title="配置请求体转换"
            @click="handleOpenRequest(row)"
          >
            <template #icon>
              <IconifyIcon class="text-sm" icon="mdi:pencil-outline" />
            </template>
          </Button>
        </Space>
      </template>

      <!-- 5. 响应体转换列 -->
      <template #responses_col="{ row }">
        <Space align="center" size="small">
          <Tag
            :theme="row.responses && row.responses.length > 0 ? 'primary' : 'default'"
            shape="round"
            variant="light"
          >
            {{ row.responses ? row.responses.length : 0 }}
          </Tag>
          <Button
            size="small"
            theme="primary"
            variant="text"
            title="配置响应体转换"
            @click="handleOpenResponse(row)"
          >
            <template #icon>
              <IconifyIcon class="text-sm" icon="mdi:pencil-outline" />
            </template>
          </Button>
        </Space>
      </template>

      <!-- 6. 过滤配置列 -->
      <template #filters_col="{ row }">
        <Space align="center" size="small">
          <Tag
            :theme="row.filters && row.filters.length > 0 ? 'primary' : 'default'"
            shape="round"
            variant="light"
          >
            {{ row.filters ? row.filters.length : 0 }}
          </Tag>
          <Button
            size="small"
            theme="primary"
            variant="text"
            title="配置数据过滤"
            @click="handleOpenFilter(row)"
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
            content="确认重新加载并刷新该路由到网关节点吗?"
            @confirm="handleReloadSingle(row)"
          >
            <Link theme="warning">重载</Link>
          </Popconfirm>
          <Popconfirm
            content="确认要删除该接口路由吗?"
            @confirm="handleDelete(row)"
          >
            <Link theme="danger">删除</Link>
          </Popconfirm>
        </Space>
      </template>
    </Grid>
  </Page>
</template>
