<script lang="ts" setup>
import type { PermissionTokenItem } from '#/api/gateway/model/ConfServiceModel';

import { computed, ref } from 'vue';

import { useVbenModal } from '@vben/common-ui';

import { Alert, Button, Popconfirm, Space } from 'tdesign-vue-next';

import { useVbenForm } from '#/adapter/form';
import { message } from '#/adapter/tdesign';
import {
  addExchangeToken,
  deleteExchangeToken,
  getTokenByServiceId,
  updateExchangeToken,
} from '#/api/gateway/conf-service';
import { deleteBusinessTokenCache } from '#/api/gateway/gateway-cache';

defineOptions({
  name: 'ServiceTokenModal',
});

const emit = defineEmits(['success']);

const currentServiceId = ref('');
const currentServiceName = ref('');
const hasExistingToken = ref(false);
const permissionTokenId = ref<string | undefined>();

const getTitle = computed(() => `服务令牌配置 - ${currentServiceName.value || '未知服务'}`);

async function onSubmit(values: Record<string, any>) {
  modalApi.lock();
  try {
    const submitValues: PermissionTokenItem = {
      ...(values as PermissionTokenItem),
      serviceId: currentServiceId.value,
      tokenLiveMinute: values.tokenLiveMinute ? Number(values.tokenLiveMinute) : 30,
    };

    if (permissionTokenId.value) {
      submitValues.permissionTokenId = permissionTokenId.value;
      await updateExchangeToken(permissionTokenId.value, submitValues);
      message.success('保存服务令牌配置成功！');
    } else {
      await addExchangeToken(submitValues);
      message.success('新增服务令牌配置成功！');
    }
    modalApi.close();
    emit('success');
  } catch (error) {
    console.error('提交服务令牌失败:', error);
  } finally {
    modalApi.lock(false);
  }
}

async function handleDeleteToken() {
  if (!permissionTokenId.value) return;
  modalApi.lock();
  try {
    await deleteExchangeToken(permissionTokenId.value);
    // 同时清理令牌缓存
    if (currentServiceId.value) {
      await deleteBusinessTokenCache(currentServiceId.value).catch(() => {});
    }
    message.success('删除服务令牌成功！');
    modalApi.close();
    emit('success');
  } catch (error) {
    console.error('删除服务令牌失败:', error);
  } finally {
    modalApi.lock(false);
  }
}

const [Modal, modalApi] = useVbenModal({
  class: 'w-[800px]',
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
      currentServiceId.value = values?.serviceId || '';
      currentServiceName.value = values?.serviceName || '';
      permissionTokenId.value = undefined;
      hasExistingToken.value = false;
      formApi.reset();

      if (currentServiceId.value) {
        try {
          const res = await getTokenByServiceId(currentServiceId.value);
          if (res && res.content && res.content.permissionTokenId) {
            hasExistingToken.value = true;
            permissionTokenId.value = res.content.permissionTokenId;
            formApi.setValues({
              ...res.content,
              tokenLiveMinute: res.content.tokenLiveMinute ?? 30,
            });
          } else {
            initDefaultValues();
          }
        } catch {
          // 未配置令牌时初始化
          initDefaultValues();
        }
      }
    }
  },
});

function initDefaultValues() {
  hasExistingToken.value = false;
  permissionTokenId.value = undefined;
  formApi.setValues({
    enable: '1',
    serviceId: currentServiceId.value,
    tokenLiveMinute: 30,
  });
}

const [Form, formApi] = useVbenForm({
  commonConfig: {
    componentProps: {
      class: 'w-full',
    },
    labelWidth: 160,
  },
  handleSubmit: onSubmit,
  schema: [
    {
      component: 'Input',
      dependencies: {
        show: false,
        triggerFields: ['permissionTokenId'],
      },
      fieldName: 'permissionTokenId',
      label: '令牌ID',
    },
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
      component: 'InputNumber',
      componentProps: {
        min: 10,
        placeholder: '请输入令牌有效期（分钟）',
        step: 5,
      },
      defaultValue: 30,
      fieldName: 'tokenLiveMinute',
      help: 'Token有效期，必须大于或等于10分钟',
      label: 'Token有效期(分钟)',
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
    {
      component: 'Input',
      componentProps: {
        placeholder: '为空沿用客户端原令牌用户信息',
      },
      fieldName: 'userName',
      label: '用户姓名',
    },
    {
      component: 'Input',
      componentProps: {
        placeholder: '为空沿用客户端原令牌登录账号',
      },
      fieldName: 'loginId',
      label: '登录账号',
    },
    {
      component: 'Input',
      componentProps: {
        placeholder: '为空沿用客户端原令牌用户ID',
      },
      fieldName: 'userId',
      label: '用户ID',
    },
    {
      component: 'Input',
      componentProps: {
        placeholder: '为空沿用客户端原令牌客户端ID',
      },
      fieldName: 'clientId',
      label: '客户端ID',
    },
    {
      component: 'Input',
      componentProps: {
        placeholder: '为空沿用客户端原令牌机构ID',
      },
      fieldName: 'orgId',
      label: '机构ID',
    },
    {
      component: 'Input',
      componentProps: {
        placeholder: '为空沿用客户端原令牌机构代码',
      },
      fieldName: 'orgCode',
      label: '机构代码',
    },
    {
      component: 'Input',
      componentProps: {
        placeholder: '为空沿用客户端原令牌机构名称',
      },
      fieldName: 'orgName',
      label: '机构名称',
    },
    {
      component: 'Input',
      componentProps: {
        placeholder: '多个角色以英文逗号分隔，为空沿用原角色',
      },
      fieldName: 'roles',
      help: '多个角色以英文逗号(,)分隔',
      label: '角色列表',
    },
    {
      component: 'Input',
      componentProps: {
        placeholder: '多个Scope以英文逗号分隔，为空沿用原范围',
      },
      fieldName: 'scope',
      help: '多个访问范围以英文逗号(,)分隔',
      label: '访问范围(Scope)',
    },
  ],
  showDefaultActions: false,
});
</script>

<template>
  <Modal :title="getTitle">
    <div class="mb-4">
      <Alert
        message="说明：业务服务令牌用于在网关转发给下游服务时生成或替换专属身份令牌。下方若留空，则默认沿用客户端请求中的原令牌信息。"
        theme="info"
      />
    </div>
    <Form />

    <template #extra>
      <Space v-if="hasExistingToken" class="mr-2">
        <Popconfirm
          content="确定要删除当前服务的令牌配置吗？删除后将不再替换下游令牌。"
          theme="danger"
          @confirm="handleDeleteToken"
        >
          <Button theme="danger" variant="outline">删除当前令牌</Button>
        </Popconfirm>
      </Space>
    </template>
  </Modal>
</template>
