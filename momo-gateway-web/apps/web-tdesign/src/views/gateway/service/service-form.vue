<script lang="ts" setup>
import type { ServiceItem } from '#/api/gateway/model/ConfServiceModel';

import { computed, ref } from 'vue';

import { useVbenModal } from '@vben/common-ui';

import { useVbenForm } from '#/adapter/form';
import { message } from '#/adapter/tdesign';
import {
  addService,
  getService,
  updateService,
} from '#/api/gateway/conf-service';

defineOptions({
  name: 'ServiceForm',
});

const emit = defineEmits(['success']);
const isEdit = ref(false);

const getTitle = computed(() => (isEdit.value ? '修改业务服务' : '新增业务服务'));

async function onSubmit(values: Record<string, any>) {
  modalApi.lock();
  try {
    const submitValues: ServiceItem = {
      ...(values as ServiceItem),
    };

    if (submitValues.serviceId) {
      await updateService(submitValues.serviceId, submitValues);
      message.success('保存业务服务成功！');
    } else {
      await addService(submitValues);
      message.success('新增业务服务成功！');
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
  class: 'w-[750px]',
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
      if (values && values.serviceId) {
        isEdit.value = true;
        try {
          const res = await getService(values.serviceId);
          const data = res.content ? { ...res.content } : ({} as ServiceItem);
          formApi.setValues(data);
        } catch (error) {
          console.error('获取服务详情失败:', error);
        }
      } else {
        isEdit.value = false;
        formApi.reset();
        formApi.setValues({
          enable: '1',
          permissionMode: '99',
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
    labelWidth: 140,
  },
  handleSubmit: onSubmit,
  schema: [
    {
      component: 'Input',
      dependencies: {
        show: false,
        triggerFields: ['serviceId'],
      },
      fieldName: 'serviceId',
      label: '服务ID',
    },
    {
      component: 'Input',
      componentProps: {
        placeholder: '请输入业务服务名称，如: 用户权限服务',
      },
      fieldName: 'serviceName',
      label: '服务名称',
      rules: 'required',
    },
    {
      component: 'Input',
      componentProps: {
        placeholder: '请输入基础路径，例如: lb://momo-auth-service 或 http://127.0.0.1:8080',
      },
      fieldName: 'baseUrl',
      help: '支持注册中心微服务名(lb://服务名)或HTTP地址',
      label: '基础路径',
      rules: 'required',
    },
    {
      component: 'Select',
      componentProps: {
        clearable: false,
        options: [
          { label: '不处理 (默认)', value: '99' },
          { label: '远程调用 (curl)', value: '01' },
          { label: '固定值 (Header)', value: '02' },
          { label: '私钥生成 (OAuth2私钥)', value: '03' },
        ],
        placeholder: '请选择权限校验模式',
      },
      defaultValue: '99',
      fieldName: 'permissionMode',
      help: '网关向后端业务服务转发请求时的认证模式',
      label: '权限模式',
      rules: 'required',
    },
    {
      component: 'Textarea',
      componentProps: {
        maxlength: 500,
        placeholder: '请输入权限远程调用(curl)配置或脚本命令',
      },
      dependencies: {
        if(values) {
          return values.permissionMode === '01';
        },
        triggerFields: ['permissionMode'],
      },
      fieldName: 'permissionCurl',
      help: '权限模式为远程调用时生效',
      label: '远程调用配置',
      rules: 'required',
    },
    {
      component: 'Input',
      componentProps: {
        placeholder: '请输入固定Header，如 Authorization:Bearer xxx',
      },
      dependencies: {
        if(values) {
          return values.permissionMode === '02';
        },
        triggerFields: ['permissionMode'],
      },
      fieldName: 'permissionFix',
      help: '权限模式为固定值时生效，Key与Value以冒号分隔',
      label: '权限固定值',
      rules: 'required',
    },
    {
      component: 'RadioGroup',
      componentProps: {
        options: [
          { label: '启用', value: '1' },
          { label: '禁用', value: '0' },
        ],
      },
      defaultValue: '1',
      fieldName: 'enable',
      label: '是否启用',
      rules: 'required',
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
