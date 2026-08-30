<script lang="ts" setup>
import type { SelectInputProps, TreeKeysType, TreeProps } from 'tdesign-vue-next';

import type { VxeGridProps } from '#/adapter/vxe-table';
import type { AsyncTreeItem } from '#/api/manager/model/OrganizationModel';
import type { UserItem } from '#/api/manager/model/UserModel';

import { onMounted, ref } from 'vue';

import { Page, useVbenModal } from '@vben/common-ui';
import { IconifyIcon } from '@vben/icons';

import { Button, Card, Link, Popconfirm, SelectInput, Space, Switch, Tree } from 'tdesign-vue-next';

import { message } from '#/adapter/tdesign';
import { useVbenVxeGrid } from '#/adapter/vxe-table';
import { asyncOrganizationTree, listOrganization } from '#/api/manager/organization';
import { changeUserEnable, deleteUser, pageUser } from '#/api/manager/user';

import PasswordResetModal from './password-reset-modal.vue';
import UserForm from './user-form.vue';
import UserRoleModal from './user-role-modal.vue';

const fieldNames: TreeKeysType = {
  children: 'children',
  label: 'label',
  value: 'id',
};

const treeData = ref<AsyncTreeItem[]>([]);
const currentOrgId = ref<string>('');
const activable = ref(true);
const actived = ref<Array<number | string>>([]);
const selectValue = ref<{ label?: string; value?: number | string }>();
const popupVisible = ref(false);
const options = ref<Array<{ label: string; value: string }>>([]);

const gridOptions: VxeGridProps<UserItem> = {
  columns: [
    { title: '序号', type: 'seq', width: 60 },
    { align: 'left', field: 'userName', minWidth: 120, title: '用户名称' },
    { field: 'loginId', minWidth: 120, title: '登录账号' },
    { field: 'orgName', minWidth: 120, title: '部门名称' },
    { field: 'parentUnitName', minWidth: 120, title: '单位名称' },
    { field: 'mobile', minWidth: 130, title: '手机号码' },
    {
      field: 'enable',
      slots: { default: 'enable_type' },
      title: '状态',
      width: 100,
    },
    { field: 'createTime', minWidth: 180, title: '创建时间' },
    {
      field: 'action',
      fixed: 'right',
      slots: { default: 'action' },
      title: '操作',
      width: 260,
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
        return await pageUser({
          loginId: formValues?.loginId || undefined,
          mobile: formValues?.mobile || undefined,
          orgId: currentOrgId.value || undefined,
          page: page.currentPage,
          pageSize: page.pageSize,
          userName: formValues?.userName || undefined,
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
          placeholder: '请输入用户名称',
        },
        fieldName: 'userName',
        label: '用户名称',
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
          placeholder: '请输入手机号码',
        },
        fieldName: 'mobile',
        label: '手机号码',
      },
    ],
  },
  gridOptions,
});

const [UserModal, userModalApi] = useVbenModal({
  connectedComponent: UserForm,
});

const [PwdResetModal, pwdResetModalApi] = useVbenModal({
  connectedComponent: PasswordResetModal,
});

const [UserRoleManagementModal, userRoleModalApi] = useVbenModal({
  connectedComponent: UserRoleModal,
});

const onClick = async (context: any) => {
  const { node } = context;
  if (node && node.value) {
    currentOrgId.value = node.value;
    selectValue.value = {
      label: node.label || node.data?.label,
      value: node.value,
    };
    actived.value = [node.value];
    gridApi.query();
  }
};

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

const initTreeData = async (id: string = '0') => {
  try {
    const rootData = await asyncOrganizationTree(id);
    treeData.value = rootData.content || [];
  } catch (error) {
    console.error('加载树节点失败:', error);
  }
};

function handleAdd() {
  userModalApi.setData({
    values: { orgId: currentOrgId.value || undefined },
  });
  userModalApi.open();
}

function handleEdit(row: any) {
  userModalApi.setData({
    values: { userId: row.userId },
  });
  userModalApi.open();
}

function handleResetPassword(row: any) {
  pwdResetModalApi.setData({
    values: { userId: row.userId },
  });
  pwdResetModalApi.open();
}

function handleRemove(userId: string) {
  if (!userId) return;
  deleteUser(userId).then(() => {
    message.success('删除成功');
    gridApi.reload();
  });
}

function handleUserRole(row: any) {
  userRoleModalApi.setData({
    values: { userId: row.userId },
  });
  userRoleModalApi.open();
}

async function handleEnableChange(row: any) {
  if (!row.userId) return false;
  const targetEnable = row.enable === '1' ? '0' : '1';
  const numEnable = targetEnable === '1' ? 1 : 0;
  try {
    await changeUserEnable(row.userId, numEnable);
    row.enable = targetEnable;
    message.success(numEnable === 1 ? '启用成功' : '停用成功');
    return true;
  } catch (error) {
    console.error('修改用户状态失败:', error);
    return false;
  }
}

async function reloadTree() {
  await initTreeData('0');
}

function handleShowAllUsers() {
  currentOrgId.value = '';
  selectValue.value = undefined;
  actived.value = [];
  gridApi.query();
}

const onInputChange: SelectInputProps['onInputChange'] = async (keyword) => {
  if (keyword && keyword.trim() !== '') {
    const filterData = await listOrganization({ orgName: keyword.trim() });
    options.value = (filterData.content || []).map((v) => ({
      label: v.orgName,
      value: v.orgId,
    }));
  } else {
    options.value = [];
  }
};

const onOptionClick = (item: any) => {
  selectValue.value = item;
  popupVisible.value = false;
  currentOrgId.value = item.value;
  actived.value = item.value ? [item.value] : [];
  gridApi.query();
};

const onPopupVisibleChange = (val: any) => {
  popupVisible.value = val;
};

const onClear = async () => {
  selectValue.value = undefined;
  currentOrgId.value = '';
  actived.value = [];
  options.value = [];
  await initTreeData('0');
  gridApi.query();
};

onMounted(async () => {
  await initTreeData('0');
});
</script>

<template>
  <Page>
    <UserModal @success="gridApi.reload()" />
    <PwdResetModal @success="gridApi.reload()" />
    <UserRoleManagementModal />

    <div class="m-2 flex flex-col lg:flex-row">
      <Card class="h-[calc(100vh-136px)] w-full lg:w-1/5 overflow-y-auto">
        <Space class="w-full" direction="vertical">
          <div class="flex w-full items-center justify-between">
            <span class="font-bold">组织机构</span>
            <Space size="small">
              <Button
                :variant="currentOrgId ? 'outline' : 'base'"
                size="small"
                theme="default"
                @click="handleShowAllUsers"
              >
                全部
              </Button>
              <Button variant="outline" theme="success" size="small" @click="reloadTree">
                <template #icon><IconifyIcon class="mr-1 text-sm" icon="material-symbols:sync-outline" /></template>
                刷新
              </Button>
            </Space>
          </div>
          <SelectInput
            :popup-visible="popupVisible"
            :value="selectValue"
            allow-input
            clearable
            placeholder="搜索机构名称"
            @clear="onClear"
            @input-change="onInputChange"
            @popup-visible-change="onPopupVisibleChange"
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
            :activable="activable"
            :data="treeData"
            :keys="fieldNames"
            :load="load"
            hover
            line
            transition
            @click="onClick"
          />
        </Space>
      </Card>
      <div class="ml-0 lg:ml-2 mt-2 lg:mt-0 h-[calc(100vh-136px)] w-full lg:w-4/5">
        <Grid table-title="用户列表" table-title-help="管理组织机构下的用户">
          <template #toolbar-tools>
            <Button theme="primary" @click="handleAdd">
              <template #icon><IconifyIcon class="mr-1 text-sm" icon="mdi:plus" /></template>
              新增用户
            </Button>
          </template>
          <template #enable_type="{ row }">
            <Switch
              :value="row.enable"
              :custom-value="['1', '0']"
              :before-change="() => handleEnableChange(row)"
            />
          </template>
          <template #action="{ row }">
            <Space>
              <Link theme="primary" @click="handleEdit(row)">编辑</Link>
              <Link theme="warning" @click="handleResetPassword(row)">重置密码</Link>
              <Link theme="warning" @click="handleUserRole(row)">用户角色</Link>
              <Popconfirm content="确认要删除该用户吗?" @confirm="handleRemove(row.userId)">
                <Link theme="danger">删除</Link>
              </Popconfirm>
            </Space>
          </template>
        </Grid>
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
