<script lang="ts" setup>
import type { ResourceItem } from '#/api/manager/model/ResourceModel';
import type { TreeListItem } from '#/api/manager/model/TreeModel';

import { computed, ref } from 'vue';

import { useVbenModal } from '@vben/common-ui';

import { useVbenForm } from '#/adapter/form';
import { message } from '#/adapter/tdesign';
import { chooseClientManage } from '#/api/manager/client-manage';
import { addResource, getResource, resourceTree, updateResource } from '#/api/manager/resource';

defineOptions({
  name: 'ResourceForm',
});

const emit = defineEmits(['success']);
const isEdit = ref(false);

const getTitle = computed(() => (isEdit.value ? '修改资源' : '新增资源'));

interface TreeSelectNode {
  children?: TreeSelectNode[];
  label: string;
  value: string;
}

function buildTreeSelectData(items: TreeListItem[]): TreeSelectNode[] {
  const nodeMap = new Map<string, TreeSelectNode>();
  items.forEach((item) => {
    nodeMap.set(item.id, {
      label: item.label,
      value: item.id,
    });
  });

  const roots: TreeSelectNode[] = [];
  items.forEach((item) => {
    const node = nodeMap.get(item.id)!;
    if (item.pid && item.pid !== '0' && nodeMap.has(item.pid)) {
      const parent = nodeMap.get(item.pid)!;
      if (!parent.children) {
        parent.children = [];
      }
      parent.children.push(node);
    } else {
      roots.push(node);
    }
  });

  return [
    {
      children: roots,
      label: '顶级资源',
      value: '0',
    },
  ];
}

async function onSubmit(values: Record<string, any>) {
  modalApi.lock();
  try {
    if (values.resourceId) {
      await updateResource(values.resourceId, values as ResourceItem);
      message.success('保存资源成功！');
    } else {
      await addResource(values as ResourceItem);
      message.success('新增资源成功！');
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
      try {
        const treeRes = await resourceTree();
        const treeData = buildTreeSelectData(treeRes?.content || []);
        formApi.updateSchema([
          {
            componentProps: {
              data: treeData,
            },
            fieldName: 'parentId',
          },
        ]);
      } catch (error) {
        console.error('加载资源树失败:', error);
      }

      const { values } = modalApi.getData<Record<string, any>>() || {};
      if (values && values.resourceId) {
        isEdit.value = true;
        try {
          const currentResource = await getResource(values.resourceId);
          formApi.setValues(currentResource.content);
        } catch (error) {
          console.error('获取资源详情失败:', error);
        }
      } else {
        isEdit.value = false;
        formApi.reset();
        formApi.setValues({
          enable: '1',
          orderNum: 0,
          parentId: values?.parentId || '0',
          resourceType: values?.resourceType || 'MENU',
        });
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
  handleSubmit: onSubmit,
  schema: [
    {
      component: 'Input',
      dependencies: {
        show: false,
        triggerFields: ['resourceId'],
      },
      fieldName: 'resourceId',
      label: '资源ID',
    },
    {
      component: 'TreeSelect',
      componentProps: {
        clearable: true,
        data: [],
        filterable: true,
        placeholder: '请选择上级资源',
      },
      fieldName: 'parentId',
      label: '上级资源',
      rules: 'required',
    },
    {
      component: 'Input',
      componentProps: {
        placeholder: '请输入资源名称',
      },
      fieldName: 'resourceName',
      label: '资源名称',
      rules: 'required',
    },
    {
      component: 'RadioGroup',
      componentProps: {
        options: [
          { label: '菜单', value: 'MENU' },
          { label: '按钮', value: 'BUTTON' },
          { label: '接口', value: 'API' },
        ],
      },
      defaultValue: 'MENU',
      fieldName: 'resourceType',
      label: '资源类型',
      rules: 'required',
    },
    {
      component: 'Input',
      componentProps: {
        placeholder: '请输入路由路径或权限标识（如 /system/user 或 system:user:add）',
      },
      fieldName: 'resourceUri',
      label: '路径/权限',
    },
    {
      component: 'Input',
      componentProps: {
        placeholder: '请输入图标名称，如 mdi:cog',
      },
      fieldName: 'resourceIcon',
      label: '资源图标',
    },
    {
      component: 'InputNumber',
      componentProps: {
        min: 0,
      },
      defaultValue: 0,
      fieldName: 'orderNum',
      label: '排序号',
    },
    {
      component: 'ApiSelect',
      componentProps: {
        api: chooseClientManage,
        clearable: true,
        filterable: true,
        labelFn: (item: any) => `${item.clientName}(${item.clientId})`,
        placeholder: '请选择所属客户端/应用（可选）',
        resultField: 'content',
        valueField: 'clientId',
      },
      fieldName: 'clientId',
      label: '客户端ID',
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
      label: '资源状态',
    },
    {
      component: 'Textarea',
      componentProps: {
        maxlength: 200,
        placeholder: '请输入资源描述',
      },
      fieldName: 'resourceNote',
      label: '资源描述',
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
