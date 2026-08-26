<script lang="ts" setup>
import type { TreeListItem } from '#/api/manager/model/OrganizationModel';
import type { UserItem } from '#/api/manager/model/UserModel';

import { ref } from 'vue';

import { useVbenModal } from '@vben/common-ui';

import { useVbenForm } from '#/adapter/form';
import { message } from '#/adapter/tdesign';
import { organizationTree } from '#/api/manager/organization';
import { addUser, getUser, updateUser } from '#/api/manager/user';

defineOptions({
  name: 'UserForm',
});

const emit = defineEmits(['success']);
const isEdit = ref(false);

interface TreeSelectNode {
  children?: TreeSelectNode[];
  id: string;
  label: string;
  pid?: string;
}

function makeTree(treeNodes: TreeListItem[] = []): TreeSelectNode[] {
  const nodesMap = new Map<string, TreeSelectNode>();
  treeNodes.forEach((node) => {
    nodesMap.set(node.id, { ...node, children: [] });
  });
  const roots: TreeSelectNode[] = [];
  treeNodes.forEach((node) => {
    const current = nodesMap.get(node.id)!;
    if (node.pid && node.pid !== '0' && nodesMap.has(node.pid)) {
      nodesMap.get(node.pid)!.children!.push(current);
    } else {
      roots.push(current);
    }
  });
  return roots;
}

async function getOrgTree() {
  const data = await organizationTree();
  if (data && data.content && data.content.length > 0) {
    return makeTree(data.content);
  }
  return [];
}

async function onSubmit(values: Record<string, any>) {
  modalApi.lock();
  try {
    if (values.userId) {
      await updateUser(values.userId, values as UserItem);
      message.success('保存用户成功！');
    } else {
      await addUser(values as UserItem);
      message.success('新增用户成功！');
    }
    modalApi.close();
    emit('success');
  } catch (error) {
    console.error(error);
  } finally {
    modalApi.lock(false);
  }
}

const [Modal, modalApi] = useVbenModal({
  fullscreenButton: false,
  onCancel() {
    modalApi.close();
  },
  onConfirm: async () => {
    await formApi.validateAndSubmitForm();
  },
  async onOpenChange(isOpen: boolean) {
    if (isOpen) {
      const { values } = modalApi.getData<Record<string, any>>() || {};
      if (values && values.userId) {
        isEdit.value = true;
        modalApi.setState({ title: '修改用户' });
        try {
          const currentUser = await getUser(values.userId);
          formApi.setValues(currentUser.content);
        } catch (error) {
          console.error(error);
        }
      } else {
        isEdit.value = false;
        modalApi.setState({ title: '新增用户' });
        formApi.reset();
        formApi.setValues({
          enable: '1',
          orgId: values?.orgId || undefined,
        });
      }
    }
  },
  title: '用户管理',
});

const [Form, formApi] = useVbenForm({
  commonConfig: {
    componentProps: {
      class: 'w-full',
    },
  },
  handleSubmit: onSubmit,
  schema: [
    {
      component: 'Hidden',
      fieldName: 'userId',
      hideLabel: true,
      label: '用户ID',
    },
    {
      component: 'Input',
      componentProps: {
        placeholder: '请输入登录账号',
      },
      fieldName: 'loginId',
      label: '登录账号',
      rules: 'required',
    },
    {
      component: 'VbenInputPassword',
      componentProps: {
        placeholder: '请输入初始密码',
      },
      dependencies: {
        show() {
          return !isEdit.value;
        },
        triggerFields: ['userId'],
      },
      fieldName: 'password',
      label: '登录密码',
      rules: 'required',
    },
    {
      component: 'Input',
      componentProps: {
        placeholder: '请输入用户名称',
      },
      fieldName: 'userName',
      label: '用户名称',
      rules: 'required',
    },
    {
      component: 'ApiTreeSelect',
      componentProps: {
        api: getOrgTree,
        childrenField: 'children',
        clearable: true,
        filterable: true,
        labelField: 'label',
        placeholder: '请选择所属机构',
        valueField: 'id',
      },
      fieldName: 'orgId',
      label: '所属机构',
      rules: 'required',
    },
    {
      component: 'Input',
      componentProps: {
        placeholder: '请输入手机号码',
      },
      fieldName: 'mobile',
      label: '手机号码',
    },
    {
      component: 'Input',
      componentProps: {
        placeholder: '请输入电子邮箱',
      },
      fieldName: 'email',
      label: '电子邮箱',
    },
    {
      component: 'Input',
      componentProps: {
        placeholder: '请输入联系电话',
      },
      fieldName: 'phone',
      label: '联系电话',
    },
    {
      component: 'InputNumber',
      componentProps: {
        placeholder: '请输入排序号',
      },
      defaultValue: 0,
      fieldName: 'orderNum',
      label: '排序号',
    },
    {
      component: 'RadioGroup',
      componentProps: {
        options: [
          { label: '启用', value: '1' },
          { label: '停用', value: '0' },
        ],
      },
      defaultValue: '1',
      fieldName: 'enable',
      label: '用户状态',
    },
  ],
  showDefaultActions: false,
});
</script>
<template>
  <Modal>
    <Form />
  </Modal>
</template>
