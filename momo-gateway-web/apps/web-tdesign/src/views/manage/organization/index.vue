<script lang="ts" setup>
import type { SelectInputProps, TreeKeysType, TreeProps } from 'tdesign-vue-next';

import type { VxeGridProps } from '#/adapter/vxe-table';
import type { AsyncTreeItem, OrganizationItem } from '#/api/manager/model/OrganizationModel';

import { onMounted, ref } from 'vue';

import { Page, useVbenModal } from '@vben/common-ui';
import { IconifyIcon } from '@vben/icons';

import {
  Button,
  Card,
  Descriptions,
  DescriptionsItem,
  Link,
  Popconfirm,
  SelectInput,
  Space,
  Tag,
  Tree,
} from 'tdesign-vue-next';

import { message } from '#/adapter/tdesign';
import { useVbenVxeGrid } from '#/adapter/vxe-table';
import {
  asyncOrganizationTree,
  deleteOrganization,
  getOrganization,
  listOrganization,
  pageOrganization,
} from '#/api/manager/organization';

import OrgForm from './org-form.vue';

const fieldNames: TreeKeysType = {
  label: 'label',
  value: 'id',
  children: 'children',
};

// 树形数据与当前选中机构
const treeData = ref<AsyncTreeItem[]>([]);
const chooseOrganization = ref<OrganizationItem>();
const activable = ref(true);
const actived = ref<Array<number | string>>([]);

// 搜索筛选部分
const selectValue = ref<{ label?: string; value?: number | string }>();
const popupVisible = ref(false);
const options = ref<Array<{ label: string; value: string }>>([]);

const gridOptions: VxeGridProps<OrganizationItem> = {
  columns: [
    { title: '序号', type: 'seq', width: 60 },
    { field: 'orgName', align: 'left', title: '机构名称' },
    { field: 'orgCode', sortable: true, title: '机构代码' },
    {
      field: 'orgType',
      sortable: true,
      title: '机构类型',
      slots: { default: 'type_type' },
    },
    {
      field: 'orgKind',
      sortable: true,
      title: '机构类别',
      slots: { default: 'kind_type' },
    },
    { field: 'sortOrder', sortable: true, title: '排序号', width: 90 },
    { field: 'createTime', sortable: true, title: '创建时间', width: 180 },
    {
      field: 'action',
      fixed: 'right',
      slots: { default: 'action' },
      title: '操作',
      width: 150,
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
      query: async ({ page }) => {
        if (chooseOrganization.value && chooseOrganization.value.orgId) {
          return await pageOrganization({
            page: page.currentPage,
            pageSize: page.pageSize,
            parentId: chooseOrganization.value.orgId,
          });
        }
        return { items: [], total: 0 };
      },
    },
    sort: true,
  },
  sortConfig: {
    defaultSort: { field: 'orgCode', order: 'asc' },
    remote: true,
  },
  toolbarConfig: {
    custom: true,
    export: true,
    refresh: { code: 'query' },
    zoom: true,
  },
};

const [Grid, gridApi] = useVbenVxeGrid({
  gridOptions,
});

const [OrgModal, orgModalApi] = useVbenModal({
  connectedComponent: OrgForm,
});

// 异步加载子节点
const load: TreeProps['load'] = (node: any) => {
  return new Promise(async (resolve) => {
    try {
      const nodes = await asyncOrganizationTree(node.value);
      resolve(nodes.content || []);
    } catch {
      resolve([]);
    }
  });
};

// 初始化树数据
const initTreeData = async (id: string = '0') => {
  try {
    const rootData = await asyncOrganizationTree(id);
    treeData.value = rootData.content || [];
    if (treeData.value.length > 0 && treeData.value[0]?.id) {
      const firstOrgId = treeData.value[0].id;
      const firstOrg = await getOrganization(firstOrgId);
      chooseOrganization.value = firstOrg.content;
      selectValue.value = {
        label: treeData.value[0].label || firstOrg.content?.orgName,
        value: firstOrgId,
      };
      actived.value = [firstOrgId];
      gridApi.query();
    } else {
      chooseOrganization.value = undefined;
      selectValue.value = undefined;
      actived.value = [];
      gridApi.query();
    }
  } catch (error) {
    console.error('加载组织机构树失败:', error);
  }
};

const onClick = async (context: any) => {
  const { node } = context;
  if (node && node.value) {
    const clickOrg = await getOrganization(node.value);
    chooseOrganization.value = clickOrg.content;
    selectValue.value = {
      label: node.label || node.data?.label || clickOrg.content?.orgName,
      value: node.value,
    };
    actived.value = [node.value];
    gridApi.query();
  }
};

const getOrgKind = (kind?: string) => {
  switch (kind) {
    case '1': {
      return '行政单位';
    }
    case '2': {
      return '企业';
    }
    case '3': {
      return '运维单位';
    }
    case '4': {
      return '其他';
    }
    default: {
      return kind || '-';
    }
  }
};

function addOrganizationModal(parentId: string = '') {
  orgModalApi.setData({
    orgId: undefined,
    parentId: parentId || undefined,
  });
  orgModalApi.open();
}

function editOrganizationModal(row: any) {
  orgModalApi.setData(row);
  orgModalApi.open();
}

function removeOrganizationSelf(orgId: string, parentId?: string) {
  if (!orgId) return;
  deleteOrganization(orgId).then(async () => {
    message.success('删除成功');
    if (parentId && parentId !== '0') {
      try {
        const parentOrg = await getOrganization(parentId);
        chooseOrganization.value = parentOrg.content;
      } catch {
        chooseOrganization.value = undefined;
      }
    } else {
      chooseOrganization.value = undefined;
    }
    await initTreeData('0');
    reload();
  });
}

function removeOrganization(orgId: string) {
  if (!orgId) return;
  deleteOrganization(orgId).then(() => {
    message.success('删除成功');
    reload();
  });
}

async function reloadTree() {
  await initTreeData('0');
}

async function reload() {
  gridApi.reload();
}

async function handleSuccess() {
  await initTreeData('0');
  if (chooseOrganization.value?.orgId) {
    try {
      const refreshed = await getOrganization(chooseOrganization.value.orgId);
      chooseOrganization.value = refreshed.content;
    } catch {
      // ignore
    }
  }
  reload();
}

const onInputChange: SelectInputProps['onInputChange'] = async (keyword) => {
  if (keyword && keyword.trim() !== '') {
    const filterData = await listOrganization({ orgName: keyword.trim() });
    options.value = (filterData.content || []).map((v) => ({
      label: v.orgName,
      value: v.orgId || '',
    }));
  } else {
    options.value = [];
  }
};

const onOptionClick = async (item: { label: string; value: string }) => {
  selectValue.value = item;
  popupVisible.value = false;
  if (item.value) {
    const res = await getOrganization(item.value);
    chooseOrganization.value = res.content;
    actived.value = [item.value];
    gridApi.query();
  }
};

const onPopupVisibleChange = (val: any) => {
  popupVisible.value = val;
};

const onClear = async () => {
  selectValue.value = undefined;
  options.value = [];
  actived.value = [];
  await initTreeData('0');
};

onMounted(async () => {
  await initTreeData('0');
});
</script>

<template>
  <Page auto-content-height>
    <OrgModal @success="handleSuccess" />
    <div class="flex h-full flex-col gap-2 lg:flex-row">
      <!-- 左侧组织机构树 -->
      <Card class="h-full w-full shrink-0 overflow-y-auto lg:w-1/5">
        <Space direction="vertical" class="w-full">
          <div class="flex w-full items-center justify-between">
            <span class="font-bold">组织机构</span>
            <Space>
              <Button theme="primary" size="small" @click="addOrganizationModal('')">
                <template #icon><IconifyIcon class="mr-1 text-sm" icon="mdi:plus" /></template>
                新增
              </Button>
              <Button variant="outline" theme="success" size="small" @click="reloadTree">
                <template #icon><IconifyIcon class="mr-1 text-sm" icon="material-symbols:sync-outline" /></template>
                刷新
              </Button>
            </Space>
          </div>
          <SelectInput
            :value="selectValue"
            placeholder="请输入机构名称搜索"
            allow-input
            :popup-visible="popupVisible"
            @popup-visible-change="onPopupVisibleChange"
            clearable
            @clear="onClear"
            @input-change="onInputChange"
          >
            <template #panel>
              <ul class="tdesign-demo__select-input-ul-single">
                <li v-for="item in options" :key="item.value" @click="() => onOptionClick(item)">
                  {{ item.label }}
                </li>
              </ul>
            </template>
            <template #suffixIcon><IconifyIcon class="mr-1 text-sm" icon="gravity-ui:magnifier" /></template>
          </SelectInput>
          <Tree
            v-model:actived="actived"
            :data="treeData"
            :load="load"
            :keys="fieldNames"
            :activable="activable"
            line
            hover
            transition
            @click="onClick"
          />
        </Space>
      </Card>

      <!-- 右侧详情与下级机构列表 -->
      <div class="flex h-full min-h-0 w-full flex-1 flex-col lg:w-4/5">
        <!-- 上部机构详情 -->
        <Card title="header" header-bordered class="shrink-0">
          <template #header>
            <Space>
              <span class="text-2xl font-bold">{{ chooseOrganization?.orgName || '未选择机构' }}</span>
              <Tag v-if="chooseOrganization?.orgType === '1'" shape="round" theme="primary" variant="light" style="margin-top: 6px;">
                单位
              </Tag>
              <Tag v-else-if="chooseOrganization?.orgType === '2'" shape="round" theme="warning" variant="light" style="margin-top: 6px;">
                部门
              </Tag>
              <Tag v-if="chooseOrganization?.orgKind" shape="round" theme="default" variant="outline" style="margin-top: 6px;">
                {{ getOrgKind(chooseOrganization?.orgKind) }}
              </Tag>
            </Space>
            <Space v-if="chooseOrganization?.orgId">
              <Button theme="primary" size="small" @click="addOrganizationModal(chooseOrganization.orgId)">
                <template #icon><IconifyIcon class="mr-1 text-sm" icon="mdi:plus" /></template>
                新增子机构
              </Button>
              <Button
                v-if="treeData.length > 0 && chooseOrganization?.orgId !== treeData[0]?.id"
                variant="outline"
                theme="success"
                size="small"
                @click="editOrganizationModal(chooseOrganization)"
              >
                <template #icon><IconifyIcon class="mr-1 text-sm" icon="mdi:pencil" /></template>
                编辑
              </Button>
              <Popconfirm
                v-if="treeData.length > 0 && chooseOrganization?.orgId !== treeData[0]?.id"
                content="确认要删除该机构吗?"
                @confirm="removeOrganizationSelf(chooseOrganization.orgId, chooseOrganization.parentId)"
              >
                <Button variant="outline" theme="danger" size="small">
                  <template #icon><IconifyIcon class="mr-1 text-sm" icon="mdi:delete-outline" /></template>
                  删除
                </Button>
              </Popconfirm>
            </Space>
          </template>
          <Descriptions
            bordered
            :column="3"
            size="small"
            :label-style="{ width: '100px', textAlign: 'left' }"
            :content-style="{ wordWrap: 'break-word', overflowWrap: 'break-word'}"
          >
            <DescriptionsItem label="机构代码">{{ chooseOrganization?.orgCode || '-' }}</DescriptionsItem>
            <DescriptionsItem label="机构类型">{{ chooseOrganization?.orgType === '1' ? '单位' : chooseOrganization?.orgType === '2' ? '部门' : (chooseOrganization?.orgType || '-') }}</DescriptionsItem>
            <DescriptionsItem label="机构类别">{{ getOrgKind(chooseOrganization?.orgKind) }}</DescriptionsItem>
            <DescriptionsItem label="排序号">{{ chooseOrganization?.sortOrder ?? '-' }}</DescriptionsItem>
            <DescriptionsItem label="创建时间">{{ chooseOrganization?.createTime || '-' }}</DescriptionsItem>
            <DescriptionsItem label="机构描述">{{ chooseOrganization?.orgNote || '无' }}</DescriptionsItem>
          </Descriptions>
        </Card>

        <!-- 下部下级机构表格 -->
        <div class="mt-2 flex-1 min-h-0">
          <Grid table-title="下级机构" table-title-help="仅展示当前机构下直属机构，不包含多层级子机构">
            <template #type_type="{ row }">
              <Tag v-if="row.orgType === '1'" shape="round" theme="primary">单位</Tag>
              <Tag v-else-if="row.orgType === '2'" shape="round" theme="warning">部门</Tag>
              <span v-else>{{ row.orgType }}</span>
            </template>
            <template #kind_type="{ row }">
              <Tag v-if="row.orgKind === '1'" shape="round" theme="primary" variant="outline">行政</Tag>
              <Tag v-else-if="row.orgKind === '2'" shape="round" theme="warning" variant="outline">企业</Tag>
              <Tag v-else-if="row.orgKind === '3'" shape="round" theme="success" variant="outline">运维</Tag>
              <Tag v-else-if="row.orgKind === '4'" shape="round" theme="default" variant="outline">其他</Tag>
              <span v-else>{{ row.orgKind }}</span>
            </template>
            <template #action="{ row }">
              <Space>
                <Link theme="primary" @click="editOrganizationModal(row)">编辑</Link>
                <Popconfirm
                  content="确认要删除该机构吗?"
                  @confirm="removeOrganization(row.orgId!)"
                >
                  <Link theme="danger">删除</Link>
                </Popconfirm>
              </Space>
            </template>
          </Grid>
        </div>
      </div>
    </div>
  </Page>
</template>
<style lang="less" scoped>
.tdesign-demo__select-input-ul-single {
  display: flex;
  flex-direction: column;
  padding: 0;
  gap: 2px;
}
.tdesign-demo__select-input-ul-single > li {
  display: block;
  border-radius: 3px;
  line-height: 22px;
  cursor: pointer;
  padding: 3px 8px;
  color: var(--td-text-color-primary);
  transition: background-color 0.2s linear;
  white-space: nowrap;
  word-wrap: normal;
  overflow: hidden;
  text-overflow: ellipsis;
}

.tdesign-demo__select-input-ul-single > li:hover {
  background-color: var(--td-bg-color-container-hover);
}
</style>
