<script lang="ts" setup>
import type { ConvertRelationItem } from '#/api/gateway/model/ConfConvertRelationModel';

import { computed, ref } from 'vue';

import { useVbenModal } from '@vben/common-ui';

import { useVbenForm } from '#/adapter/form';
import { message } from '#/adapter/tdesign';
import { getCodeDataByType } from '#/api/gateway/conf-code';
import {
  addConvertRelation,
  getConvertRelation,
  updateConvertRelation,
} from '#/api/gateway/conf-convert-relation';
import { CodeTypeEnum } from '#/api/gateway/model/ConfCodeModel';

defineOptions({
  name: 'ConvertForm',
});

const emit = defineEmits(['success']);
const isEdit = ref(false);
const convertTypeOptions = ref<{ label: string; value: string }[]>([]);

const getTitle = computed(() => (isEdit.value ? '修改转换关系' : '新增转换关系'));

async function loadDicts() {
  try {
    const list = await getCodeDataByType(CodeTypeEnum.CONVERT_TYPE);
    convertTypeOptions.value = list || [];
    formApi.updateSchema([
      {
        componentProps: {
          options: convertTypeOptions.value,
        },
        fieldName: 'convertType',
      },
    ]);
  } catch (e) {
    console.error('加载转换类型字典失败:', e);
  }
}

async function onSubmit(values: Record<string, any>) {
  modalApi.lock();
  try {
    const submitValues: ConvertRelationItem = {
      ...(values as ConvertRelationItem),
    };

    if (submitValues.convertRelationId) {
      await updateConvertRelation(submitValues.convertRelationId, submitValues);
      message.success('保存转换关系成功！');
    } else {
      await addConvertRelation(submitValues);
      message.success('新增转换关系成功！');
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
  class: 'w-[680px]',
  fullscreenButton: false,
  onCancel() {
    modalApi.close();
  },
  onConfirm: async () => {
    await formApi.validateAndSubmitForm();
  },
  async onOpenChange(isOpen: boolean) {
    if (isOpen) {
      await loadDicts();
      const { values } = modalApi.getData<Record<string, any>>() || {};
      if (values && values.convertRelationId) {
        isEdit.value = true;
        try {
          const res = await getConvertRelation(values.convertRelationId);
          const data = res.content ? { ...res.content } : ({} as ConvertRelationItem);
          formApi.setValues(data);
        } catch (error) {
          console.error('获取转换关联详情失败:', error);
        }
      } else {
        isEdit.value = false;
        formApi.reset();
        formApi.setValues({
          enable: '1',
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
    labelWidth: 120,
  },
  handleSubmit: onSubmit,
  schema: [
    {
      component: 'Input',
      dependencies: {
        show: false,
        triggerFields: ['convertRelationId'],
      },
      fieldName: 'convertRelationId',
      label: 'ID',
    },
    {
      component: 'Select',
      componentProps: {
        clearable: false,
        options: convertTypeOptions.value,
        placeholder: '请选择转换类型',
      },
      fieldName: 'convertType',
      help: '网关转换分类规则',
      label: '转换类型',
      rules: 'required',
    },
    {
      component: 'Input',
      componentProps: {
        placeholder: '请输入原系统标识/原始ID',
      },
      fieldName: 'sourceId',
      label: '原ID',
      rules: 'required',
    },
    {
      component: 'Input',
      componentProps: {
        placeholder: '请输入原系统名称/业务名称(可选)',
      },
      fieldName: 'sourceName',
      label: '原名称',
    },
    {
      component: 'Input',
      componentProps: {
        placeholder: '请输入目标系统标识/转换后ID',
      },
      fieldName: 'targetId',
      label: '目标ID',
      rules: 'required',
    },
    {
      component: 'Input',
      componentProps: {
        placeholder: '请输入目标系统名称/业务名称(可选)',
      },
      fieldName: 'targetName',
      label: '目标名称',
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
      label: '启用状态',
      rules: 'required',
    },
  ],
  showDefaultActions: false,
});

</script>

<template>
  <Modal :title="getTitle">
    <div class="px-3 pt-3">
      <Form />
    </div>
  </Modal>
</template>
