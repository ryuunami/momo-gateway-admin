<script lang="ts" setup>
import type { ServiceRouteItem } from '#/api/gateway/model/ConfRouteModel';

import { computed, ref } from 'vue';

import { useVbenModal } from '@vben/common-ui';

import { useVbenForm } from '#/adapter/form';
import { message } from '#/adapter/tdesign';
import {
  addServiceRoute,
  getServiceRoute,
  updateServiceRoute,
} from '#/api/gateway/conf-route';
import { listServiceAll } from '#/api/gateway/conf-service';

defineOptions({
  name: 'RouteForm',
});

const emit = defineEmits(['success']);
const isEdit = ref(false);

const getTitle = computed(() => (isEdit.value ? '修改接口路由' : '新增接口路由'));

async function onSubmit(values: Record<string, any>) {
  modalApi.lock();
  try {
    const submitValues: ServiceRouteItem = {
      ...(values as ServiceRouteItem),
      stripPrefix: values.stripPrefix !== undefined && values.stripPrefix !== null
        ? Number(values.stripPrefix)
        : 0,
      orderNum: values.orderNum !== undefined && values.orderNum !== null
        ? Number(values.orderNum)
        : 0,
      limiterReplenishRate: values.limiterReplenishRate ? Number(values.limiterReplenishRate) : undefined,
      limiterBurstCapacity: values.limiterBurstCapacity ? Number(values.limiterBurstCapacity) : undefined,
      limiterRequestedTokens: values.limiterRequestedTokens ? Number(values.limiterRequestedTokens) : undefined,
    };

    if (submitValues.serviceRouteId) {
      await updateServiceRoute(submitValues.serviceRouteId, submitValues);
      message.success('保存接口路由成功！');
    } else {
      await addServiceRoute(submitValues);
      message.success('新增接口路由成功！');
    }
    modalApi.close();
    emit('success');
  } catch (error) {
    console.error('提交路由失败:', error);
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
      // 加载业务服务选项列表
      try {
        const serviceRes = await listServiceAll();
        const serviceOptions = (serviceRes.content || []).map((s) => ({
          label: `${s.serviceName} (${s.baseUrl})`,
          value: s.serviceId,
        }));
        formApi.updateSchema([
          {
            componentProps: {
              options: serviceOptions,
            },
            fieldName: 'serviceId',
          },
        ]);
      } catch (e) {
        console.error('获取服务列表失败:', e);
      }

      const { values } = modalApi.getData<Record<string, any>>() || {};
      if (values && values.serviceRouteId) {
        isEdit.value = true;
        try {
          const res = await getServiceRoute(values.serviceRouteId);
          const data = res.content ? { ...res.content } : ({} as ServiceRouteItem);
          formApi.setValues(data);
        } catch (error) {
          console.error('获取路由详情失败:', error);
        }
      } else {
        isEdit.value = false;
        formApi.reset();
        formApi.setValues({
          allowUnauthorized: '0',
          enable: '1',
          orderNum: 0,
          requestMethod: 'GET',
          stripPrefix: 0,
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
        triggerFields: ['serviceRouteId'],
      },
      fieldName: 'serviceRouteId',
      label: '路由ID',
    },
    {
      component: 'Select',
      componentProps: {
        clearable: true,
        filterable: true,
        options: [],
        placeholder: '请选择所属业务服务',
      },
      fieldName: 'serviceId',
      label: '所属业务服务',
      rules: 'required',
    },
    {
      component: 'Input',
      componentProps: {
        placeholder: '请输入路由接口名称，如: 用户登录接口',
      },
      fieldName: 'routeName',
      label: '路由名称',
      rules: 'required',
    },
    {
      component: 'Select',
      componentProps: {
        clearable: false,
        options: [
          { label: 'ALL (所有方法)', value: 'ALL' },
          { label: 'GET', value: 'GET' },
          { label: 'POST', value: 'POST' },
          { label: 'PUT', value: 'PUT' },
          { label: 'DELETE', value: 'DELETE' },
          { label: 'PATCH', value: 'PATCH' },
        ],
        placeholder: '请选择HTTP请求方法',
      },
      defaultValue: 'GET',
      fieldName: 'requestMethod',
      label: '请求方法',
      rules: 'required',
    },
    {
      component: 'Input',
      componentProps: {
        placeholder: '例如: /oauth/api/user/** 或 /api/v1/user/{id}',
      },
      fieldName: 'requestPath',
      help: '网关匹配的前端请求路径规则',
      label: '请求路径',
      rules: 'required',
    },
    {
      component: 'Input',
      componentProps: {
        placeholder: '匹配特定Host域名(可选)',
      },
      fieldName: 'requestHost',
      label: '请求地址(Host)',
    },
    {
      component: 'Input',
      componentProps: {
        placeholder: '匹配请求头规则(可选)',
      },
      fieldName: 'requestHeader',
      label: '请求头规则',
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
      fieldName: 'allowUnauthorized',
      help: '设置为“是”则无需登录认证即可访问',
      label: '允许无权限访问',
      rules: 'required',
    },
    {
      component: 'InputNumber',
      componentProps: {
        min: 0,
        placeholder: '转发给后端服务前去除路径前缀级数',
      },
      defaultValue: 0,
      fieldName: 'stripPrefix',
      help: '例如设置为 1 时，/api/user/list 将被转为 /user/list',
      label: '去除前缀级数',
    },
    {
      component: 'Input',
      componentProps: {
        placeholder: '格式如: /red/?(?<segment>.*), /${segment}',
      },
      fieldName: 'rewriteUrl',
      help: '正则表达式重写URL路径',
      label: '重写地址',
    },
    {
      component: 'Input',
      componentProps: {
        placeholder: '请输入限流解析器，如: KeyResolver实现Bean名',
      },
      fieldName: 'limiterResolver',
      label: '限流解析器',
    },
    {
      component: 'InputNumber',
      componentProps: {
        min: 1,
        placeholder: '每秒补充令牌速率',
      },
      fieldName: 'limiterReplenishRate',
      label: '补充令牌速率/秒',
    },
    {
      component: 'InputNumber',
      componentProps: {
        min: 1,
        placeholder: '令牌桶最大容量',
      },
      fieldName: 'limiterBurstCapacity',
      label: '令牌桶容量',
    },
    {
      component: 'InputNumber',
      componentProps: {
        min: 1,
        placeholder: '每次请求消耗令牌数',
      },
      fieldName: 'limiterRequestedTokens',
      label: '每次消耗令牌',
    },
    {
      component: 'Input',
      componentProps: {
        placeholder: '多个客户端ID以英文逗号分隔',
      },
      fieldName: 'limiterClients',
      label: '限流客户端',
    },
    {
      component: 'InputNumber',
      componentProps: {
        min: 0,
        placeholder: '数值越小优先级越高',
      },
      defaultValue: 0,
      fieldName: 'orderNum',
      label: '排序序号',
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
      component: 'Textarea',
      componentProps: {
        maxlength: 300,
        placeholder: '请输入路由说明或接口说明备注',
      },
      fieldName: 'routeNote',
      label: '路由说明',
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
