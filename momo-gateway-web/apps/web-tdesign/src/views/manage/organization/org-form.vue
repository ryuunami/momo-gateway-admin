<script lang="ts" setup>
import type {
  OrganizationItem,
  TreeListItem,
} from '#/api/manager/model/OrganizationModel';

import { computed, ref } from 'vue';

import { useVbenModal } from '@vben/common-ui';

import { useVbenForm } from '#/adapter/form';
import { message } from '#/adapter/tdesign';
import {
  addOrganization,
  getOrganization,
  organizationTree,
  updateOrganization,
} from '#/api/manager/organization';

defineOptions({
  name: 'OrgForm',
});

// 定义emit事件
const emit = defineEmits(['success']);

const formData = ref<OrganizationItem>();

type OrgModalData =
  | OrganizationItem
  | { orgId?: string; parentId?: string };

const getTitle = computed(() => {
  return formData.value?.orgId ? '修改机构' : '新增机构';
});

interface TreeSelectNode {
  id: string;
  label: string;
  pid?: string;
  children?: TreeSelectNode[];
}

function makeTree(treeNodes: TreeListItem[]): TreeSelectNode[] {
  const nodesMap = new Map<string, TreeSelectNode>();
  treeNodes.forEach((node) => {
    nodesMap.set(node.id, { ...node, children: [] });
  });
  const roots: TreeSelectNode[] = [];
  treeNodes.forEach((node) => {
    const current = nodesMap.get(node.id)!;
    if (node.pid && nodesMap.has(node.pid)) {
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

const [Modal, modalApi] = useVbenModal<OrgModalData>({
  fullscreenButton: false,
  onCancel() {
    modalApi.close();
  },
  async onConfirm() {
    const { valid } = await formApi.validate();
    if (!valid) {
      return;
    }
    modalApi.lock();
    try {
      const values = (await formApi.getValues()) as OrganizationItem;
      if (formData.value?.orgId) {
        await updateOrganization(formData.value.orgId, values);
        message.success('保存机构成功！');
      } else {
        await addOrganization(values);
        message.success('新增机构成功！');
      }
      modalApi.close();
      emit('success');
    } finally {
      modalApi.lock(false);
    }
  },
  async onOpenChange(isOpen: boolean) {
    if (isOpen) {
      const data = modalApi.getData();
      if (data && 'orgId' in data && data.orgId) {
        formData.value = data as OrganizationItem;
        const currentOrg = await getOrganization(data.orgId);
        formApi.setValues(currentOrg.content || data);
      } else if (data && 'parentId' in data) {
        formData.value = undefined;
        formApi.reset();
        formApi.setValues({ parentId: data.parentId });
      } else {
        formData.value = undefined;
        formApi.reset();
      }
    }
  },
});

const [Form, formApi] = useVbenForm({
  commonConfig: {
    componentProps: {
      class: 'w-full',
    },
  },
  schema: [
    {
      component: 'Input',
      fieldName: 'orgId',
      label: '机构ID',
      dependencies: {
        show: false,
        triggerFields: ['orgId'],
      },
    },
    {
      component: 'ApiTreeSelect',
      componentProps: {
        class: 'w-full',
        api: getOrgTree,
        labelField: 'label',
        valueField: 'id',
        childrenField: 'children',
        filterable: true,
        clearable: true,
        placeholder: '请选择上级机构（顶级机构可留空）',
      },
      fieldName: 'parentId',
      label: '上级机构',
    },
    {
      component: 'Input',
      fieldName: 'orgName',
      label: '机构名称',
      rules: 'required',
      componentProps: {
        placeholder: '请输入机构名称',
      },
    },
    {
      component: 'Input',
      componentProps: {
        placeholder: '请输入机构代码',
      },
      fieldName: 'orgCode',
      label: '机构代码',
      rules: 'required',
    },
    {
      component: 'Select',
      componentProps: {
        options: [
          { label: '单位', value: '0' },
          { label: '部门', value: '1' },
        ],
        placeholder: '请选择机构类型',
      },
      fieldName: 'orgType',
      label: '机构类型',
      rules: 'required',
    },
    {
      component: 'Select',
      componentProps: {
        options: [
          { label: '行政单位', value: '1' },
          { label: '企业', value: '2' },
          { label: '运维单位', value: '3' },
          { label: '其他', value: '4' },
        ],
        placeholder: '请选择机构类别',
      },
      fieldName: 'orgKind',
      label: '机构类别',
      rules: 'required',
    },
    {
      component: 'InputNumber',
      componentProps: {
        placeholder: '请输入排序号',
        min: 0,
      },
      fieldName: 'sortOrder',
      label: '排序号',
    },
    {
      component: 'Textarea',
      componentProps: {
        placeholder: '请输入机构描述',
        maxlength: 200,
      },
      fieldName: 'orgNote',
      label: '机构描述',
    },
  ],
  showDefaultActions: false,
});
</script>

<template>
  <Modal :title="getTitle">
    <Form />
  </Modal>
</template>
