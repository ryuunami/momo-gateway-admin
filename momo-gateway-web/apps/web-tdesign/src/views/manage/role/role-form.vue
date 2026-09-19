<script lang="ts" setup>
import type { RoleItem } from '#/api/manager/model/RoleModel';

import { computed, ref } from 'vue';

import { useVbenModal, z } from '@vben/common-ui';

import { useVbenForm } from '#/adapter/form';
import { message } from '#/adapter/tdesign';
import { chooseClientManage } from '#/api/manager/client-manage';
import { addRole, getRole, updateRole } from '#/api/manager/role';

defineOptions({
  name: 'RoleForm',
});

const emit = defineEmits(['success']);
const isEdit = ref(false);

const getTitle = computed(() => (isEdit.value ? '修改角色' : '新增角色'));

async function onSubmit(values: Record<string, any>) {
  modalApi.lock();
  try {
    if (values.roleId) {
      await updateRole(values.roleId, values as RoleItem);
      message.success('保存角色成功！');
    } else {
      await addRole(values as RoleItem);
      message.success('新增角色成功！');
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
      if (values && values.roleId) {
        isEdit.value = true;
        try {
          const currentRole = await getRole(values.roleId);
          formApi.setValues(currentRole.content);
        } catch (error) {
          console.error('获取角色详情失败:', error);
        }
      } else {
        isEdit.value = false;
        formApi.reset();
        formApi.setValues({
          enable: '1',
          isPublic: '0',
          roleCode: 'ROLE_',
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
        triggerFields: ['roleId'],
      },
      fieldName: 'roleId',
      label: '角色ID',
    },
    {
      component: 'Input',
      componentProps: {
        placeholder: '请输入角色名称',
      },
      fieldName: 'roleName',
      label: '角色名称',
      rules: 'required',
    },
    {
      component: 'Input',
      componentProps: {
        placeholder: '请输入角色代码，如 ROLE_ADMIN（必须以“ROLE_”开头）',
      },
      fieldName: 'roleCode',
      label: '角色代码',
      rules: z
        .string()
        .min(1, { message: '请输入角色代码' })
        .refine((val) => val.startsWith('ROLE_'), {
          message: '角色代码必须以“ROLE_”开头',
        }),
    },
    {
      component: 'RadioGroup',
      componentProps: {
        options: [
          { label: '是', value: '1' },
          { label: '否', value: '0' },
        ],
      },
      defaultValue: '0',
      fieldName: 'isPublic',
      help: '公有角色可分配所有资源，可写入token，私有角色按客户端选资源',
      label: '公有角色',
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
      dependencies: {
        triggerFields: ['isPublic'],
        resolve({ actions, values }) {
          const isPublic = values.isPublic === '1';
          if (isPublic && values.clientId) {
            actions.setFieldValue('clientId', undefined);
          }
          return {
            disabled: isPublic,
          };
        },
      },
      fieldName: 'clientId',
      label: '应用ID',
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
      label: '角色状态',
    },
    {
      component: 'Textarea',
      componentProps: {
        maxlength: 200,
        placeholder: '请输入角色描述',
      },
      fieldName: 'roleNote',
      label: '角色描述',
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
