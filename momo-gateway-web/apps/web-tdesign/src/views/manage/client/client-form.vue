<script lang="ts" setup>
import type { ClientManageItem } from '#/api/manager/model/ClientManageModel';

import { computed, ref } from 'vue';

import { useVbenModal } from '@vben/common-ui';

import { useVbenForm } from '#/adapter/form';
import { message } from '#/adapter/tdesign';
import {
  addClientManage,
  getClientManage,
  updateClientManage,
} from '#/api/manager/client-manage';

defineOptions({
  name: 'ClientForm',
});

const emit = defineEmits(['success']);
const isEdit = ref(false);

const getTitle = computed(() => (isEdit.value ? '修改客户端' : '新增客户端'));

async function onSubmit(values: Record<string, any>) {
  modalApi.lock();
  try {
    if (values.clientManageId) {
      await updateClientManage(values.clientManageId, values as ClientManageItem);
      message.success('保存客户端成功！');
    } else {
      await addClientManage(values as ClientManageItem);
      message.success('新增客户端成功！');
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
      if (values && values.clientManageId) {
        isEdit.value = true;
        try {
          const res = await getClientManage(values.clientManageId);
          formApi.setValues(res.content);
        } catch (error) {
          console.error('获取客户端详情失败:', error);
        }
      } else {
        isEdit.value = false;
        formApi.reset();
        formApi.setValues({
          accessTokenValidity: 7200,
          authorizationGrantTypes: 'authorization_code,refresh_token',
          clientAuthenticationMethods: 'client_secret_basic',
          refreshTokenValidity: 259200,
          requireAuthorizationConsent: 'false',
          scopes: 'openid,profile',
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
        triggerFields: ['clientManageId'],
      },
      fieldName: 'clientManageId',
      label: '管理ID',
    },
    {
      component: 'Input',
      componentProps: {
        placeholder: '请输入客户端ID，如 web-client',
      },
      fieldName: 'clientId',
      label: '客户端ID',
      rules: 'required',
    },
    {
      component: 'Input',
      componentProps: {
        placeholder: '请输入客户端名称',
      },
      fieldName: 'clientName',
      label: '客户端名称',
      rules: 'required',
    },
    {
      component: 'Input',
      componentProps: {
        placeholder: '请输入客户端密钥Secret',
      },
      fieldName: 'clientSecret',
      label: '客户端密钥',
    },
    {
      component: 'Input',
      componentProps: {
        placeholder: '请输入所属公司名称',
      },
      fieldName: 'companyName',
      label: '所属公司',
    },
    {
      component: 'Input',
      componentProps: {
        placeholder: '请输入联系人姓名',
      },
      fieldName: 'contactName',
      label: '联系人',
    },
    {
      component: 'Input',
      componentProps: {
        placeholder: '请输入联系人电话',
      },
      fieldName: 'contactPhone',
      label: '联系电话',
    },
    {
      component: 'Input',
      componentProps: {
        placeholder: '如: authorization_code,refresh_token,client_credentials',
      },
      defaultValue: 'authorization_code,refresh_token',
      fieldName: 'authorizationGrantTypes',
      help: '允许的授权模式，多个使用英文逗号分隔',
      label: '授权模式',
      rules: 'required',
    },
    {
      component: 'Input',
      componentProps: {
        placeholder: '如: client_secret_basic,client_secret_post',
      },
      defaultValue: 'client_secret_basic',
      fieldName: 'clientAuthenticationMethods',
      help: '客户端认证方式，多个使用英文逗号分隔',
      label: '认证方式',
    },
    {
      component: 'Input',
      componentProps: {
        placeholder: '如: openid,profile,message.read',
      },
      defaultValue: 'openid,profile',
      fieldName: 'scopes',
      help: '授权范围权限，多个使用英文逗号分隔',
      label: '授权范围',
      rules: 'required',
    },
    {
      component: 'Textarea',
      componentProps: {
        maxlength: 500,
        placeholder: '重定向跳转地址，多个使用英文逗号分隔',
      },
      fieldName: 'redirectUris',
      label: '重定向地址',
    },
    {
      component: 'Input',
      componentProps: {
        placeholder: '登出重定向跳转地址，多个使用英文逗号分隔',
      },
      fieldName: 'postLogoutRedirectUris',
      label: '登出跳转地址',
    },
    {
      component: 'RadioGroup',
      componentProps: {
        options: [
          { label: '是', value: 'true' },
          { label: '否', value: 'false' },
        ],
      },
      defaultValue: 'false',
      fieldName: 'requireAuthorizationConsent',
      help: '仅对 authorization_code 模式生效',
      label: '授权确认',
    },
    {
      component: 'InputNumber',
      componentProps: {
        min: 60,
      },
      defaultValue: 7200,
      fieldName: 'accessTokenValidity',
      help: '单位：秒，默认 7200 秒 (2小时)',
      label: 'Access Token 时效',
    },
    {
      component: 'InputNumber',
      componentProps: {
        min: 60,
      },
      defaultValue: 259200,
      fieldName: 'refreshTokenValidity',
      help: '单位：秒，默认 259200 秒 (3天)',
      label: 'Refresh Token 时效',
    },
    {
      component: 'Textarea',
      componentProps: {
        maxlength: 300,
        placeholder: '请输入业务系统描述或接入用途说明',
      },
      fieldName: 'description',
      label: '描述说明',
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
