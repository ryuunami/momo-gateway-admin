<script lang="ts" setup>
import type { FilterRelationItem } from '#/api/gateway/model/ConfFilterModel';

import { computed, ref } from 'vue';

import { useVbenModal } from '@vben/common-ui';

import { useVbenForm } from '#/adapter/form';
import { message } from '#/adapter/tdesign';
import {
  addFilterRelation,
  updateFilterRelation,
} from '#/api/gateway/conf-filter';

defineOptions({
  name: 'FilterRelationModal',
});

const emit = defineEmits(['success']);

const currentFilterId = ref('');
const isEdit = ref(false);

const getTitle = computed(() => (isEdit.value ? '修改过滤关联数据' : '新增过滤关联数据'));

async function onSubmit(values: Record<string, any>) {
  modalApi.lock();
  try {
    const submitValues: FilterRelationItem = {
      ...(values as FilterRelationItem),
    };

    if (submitValues.filterRelationId) {
      await updateFilterRelation(submitValues.filterRelationId, submitValues);
      message.success('保存关联数据成功！');
    } else {
      if (!currentFilterId.value) {
        message.warning('缺少过滤配置ID！');
        return;
      }
      await addFilterRelation(currentFilterId.value, submitValues);
      message.success('新增关联数据成功！');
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
  class: 'w-[550px]',
  fullscreenButton: false,
  onCancel() {
    modalApi.close();
  },
  onConfirm: async () => {
    await formApi.validateAndSubmitForm();
  },
  onOpenChange(isOpen: boolean) {
    if (isOpen) {
      const { values } = modalApi.getData<Record<string, any>>() || {};
      currentFilterId.value = values?.filterId || '';
      if (values && values.filterRelationId) {
        isEdit.value = true;
        formApi.setValues({
          filterId: values.filterId,
          filterRelationId: values.filterRelationId,
          relationDesc: values.relationDesc || '',
          relationId: values.relationId || '',
        });
      } else {
        isEdit.value = false;
        formApi.reset();
        formApi.setValues({
          filterId: currentFilterId.value,
          relationDesc: '',
          relationId: '',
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
    labelWidth: 100,
  },
  handleSubmit: onSubmit,
  schema: [
    {
      component: 'Input',
      dependencies: {
        show: false,
        triggerFields: ['filterRelationId'],
      },
      fieldName: 'filterRelationId',
      label: '关联ID主键',
    },
    {
      component: 'Input',
      dependencies: {
        show: false,
        triggerFields: ['filterId'],
      },
      fieldName: 'filterId',
      label: '过滤配置ID',
    },
    {
      component: 'Input',
      componentProps: {
        placeholder: '请输入关联数据标识/机构/角色等',
      },
      fieldName: 'relationId',
      label: '关联ID',
      rules: 'required',
    },
    {
      component: 'Input',
      componentProps: {
        placeholder: '可选说明描述',
      },
      fieldName: 'relationDesc',
      label: '说明描述',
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
