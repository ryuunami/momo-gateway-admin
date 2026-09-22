<script lang="ts" setup>
import type { FilterItem } from '#/api/gateway/model/ConfFilterModel';

import { computed, ref } from 'vue';

import { useVbenModal } from '@vben/common-ui';

import { useVbenForm } from '#/adapter/form';
import { message } from '#/adapter/tdesign';
import { getCodeDataByType } from '#/api/gateway/conf-code';
import { addFilter, getFilter, updateFilter } from '#/api/gateway/conf-filter';
import { CodeTypeEnum } from '#/api/gateway/model/ConfCodeModel';

defineOptions({
  name: 'FilterForm',
});

const emit = defineEmits(['success']);
const isEdit = ref(false);
const filterTypeOptions = ref<{ label: string; value: string }[]>([]);

const getTitle = computed(() => (isEdit.value ? '修改过滤配置' : '新增过滤配置'));

async function loadDicts() {
  try {
    const list = await getCodeDataByType(CodeTypeEnum.FILTER_TYPE);
    filterTypeOptions.value = list || [];
    formApi.updateSchema([
      {
        componentProps: {
          options: filterTypeOptions.value,
        },
        fieldName: 'filterType',
      },
    ]);
  } catch (e) {
    console.error('加载过滤类型字典失败:', e);
  }
}

async function onSubmit(values: Record<string, any>) {
  modalApi.lock();
  try {
    const submitValues: FilterItem = {
      ...(values as FilterItem),
    };

    if (submitValues.filterId) {
      await updateFilter(submitValues.filterId, submitValues);
      message.success('保存过滤配置成功！');
    } else {
      await addFilter(submitValues);
      message.success('新增过滤配置成功！');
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
  class: 'w-[600px]',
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
      if (values && values.filterId) {
        isEdit.value = true;
        try {
          const res = await getFilter(values.filterId);
          const data = res.content ? { ...res.content } : ({} as FilterItem);
          formApi.setValues(data);
        } catch (error) {
          console.error('获取过滤配置详情失败:', error);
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
        triggerFields: ['filterId'],
      },
      fieldName: 'filterId',
      label: 'ID',
    },
    {
      component: 'Input',
      componentProps: {
        placeholder: '请输入机构ID，例如: ORG001',
      },
      fieldName: 'orgId',
      label: '机构ID',
      rules: 'required',
    },
    {
      component: 'Select',
      componentProps: {
        clearable: false,
        options: filterTypeOptions.value,
        placeholder: '请选择过滤类型',
      },
      fieldName: 'filterType',
      help: '权限过滤类型规则',
      label: '过滤类型',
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
