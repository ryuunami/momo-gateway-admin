<script lang="ts" setup>
import type { SqlItem } from '#/api/task/model/SqlModel';

import { computed, ref } from 'vue';

import { useVbenModal, z } from '@vben/common-ui';

import { useVbenForm } from '#/adapter/form';
import { message } from '#/adapter/tdesign';
import { listDbAll } from '#/api/task/db';
import { addSql, getSql, updateSql } from '#/api/task/sql';

defineOptions({
  name: 'SqlForm',
});

const emit = defineEmits(['success']);

const WRITE_MODE_OPTIONS = [
  { label: '附加写入 (append)', value: 'append' },
  { label: '全覆盖 (overwrite)', value: 'overwrite' },
  { label: '更新写入 (upset)', value: 'upset' },
  { label: '删除后更新写入 (delete_upset)', value: 'delete_upset' },
];

const isEdit = ref(false);

const getTitle = computed(() =>
  isEdit.value ? '编辑ETL数据转换' : '新增ETL数据转换',
);

async function loadDbOptions() {
  try {
    const res = await listDbAll();
    const options = (res.content || [])
      .filter((db) => Boolean(db.convertDbId))
      .map((db) => ({
        label: db.dbDescribe || db.convertDbId!,
        value: db.convertDbId!,
      }));
    formApi.updateSchema([
      {
        componentProps: { options },
        fieldName: 'sourceDb',
      },
      {
        componentProps: { options },
        fieldName: 'targetDb',
      },
    ]);
  } catch (error) {
    console.error('获取数据库选项失败:', error);
  }
}

async function onSubmit(values: Record<string, any>) {
  modalApi.lock();
  try {
    const submitValues: SqlItem = {
      convertSqlId: values.convertSqlId || undefined,
      convertSqlName: values.convertSqlName?.trim(),
      groupId: values.groupId,
      keyColumns: values.keyColumns?.trim(),
      postSql: values.postSql || undefined,
      preSql: values.preSql || undefined,
      sourceDb: values.sourceDb,
      sourceSql: values.sourceSql,
      targetColumns: values.targetColumns?.trim() || undefined,
      targetDb: values.targetDb,
      targetTable: values.targetTable?.trim(),
      writeMode: values.writeMode,
    };

    if (submitValues.convertSqlId) {
      await updateSql(submitValues.convertSqlId, submitValues);
      message.success('更新SQL转换配置成功！');
    } else {
      await addSql(submitValues);
      message.success('新增SQL转换配置成功！');
    }
    modalApi.close();
    emit('success');
  } catch (error) {
    console.error('保存SQL转换配置失败:', error);
  } finally {
    modalApi.lock(false);
  }
}

const [Modal, modalApi] = useVbenModal<{ values?: Partial<SqlItem> }>({
  class: 'w-[820px]',
  fullscreenButton: true,
  onCancel() {
    modalApi.close();
  },
  onConfirm: async () => {
    await formApi.validateAndSubmitForm();
  },
  async onOpenChange(isOpen: boolean) {
    if (!isOpen) return;
    await loadDbOptions();
    const { values } = modalApi.getData() || {};
    await formApi.reset();
    if (values?.convertSqlId) {
      isEdit.value = true;
      try {
        const res = await getSql(values.convertSqlId);
        const data = res.content ? { ...res.content } : ({} as SqlItem);
        await formApi.setValues(data, false);
      } catch (error) {
        console.error('获取SQL转换配置详情失败:', error);
      }
    } else {
      isEdit.value = false;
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
      component: 'Hidden',
      fieldName: 'convertSqlId',
      hideLabel: true,
      label: 'SQL转换ID',
    },
    {
      component: 'Input',
      componentProps: {
        maxlength: 200,
        placeholder: '请输入转换名称',
      },
      fieldName: 'convertSqlName',
      label: '转换名称',
      rules: 'required',
    },
    {
      component: 'Select',
      componentProps: {
        clearable: true,
        filterable: true,
        options: [],
        placeholder: '请选择源数据库',
      },
      fieldName: 'sourceDb',
      label: '源数据库',
      rules: 'required',
    },
    {
      component: 'Textarea',
      componentProps: {
        autosize: { maxRows: 16, minRows: 6 },
        class: 'w-full font-mono text-xs',
        placeholder: '请输入源数据库提取数据SQL（SELECT 查询语句）',
      },
      fieldName: 'sourceSql',
      label: '提取数据SQL',
      rules: 'required',
    },
    {
      component: 'Select',
      componentProps: {
        clearable: true,
        filterable: true,
        options: [],
        placeholder: '请选择目标数据库',
      },
      fieldName: 'targetDb',
      label: '目标数据库',
      rules: 'required',
    },
    {
      component: 'Input',
      componentProps: {
        maxlength: 50,
        placeholder: '请输入目标表名',
      },
      fieldName: 'targetTable',
      label: '目标表',
      rules: 'required',
    },
    {
      component: 'Input',
      componentProps: {
        maxlength: 200,
        placeholder: '请输入主键字段，多个用逗号分隔',
      },
      fieldName: 'keyColumns',
      help: '目标表的主键字段，多个用逗号分隔',
      label: '主键字段',
      rules: 'required',
    },
    {
      component: 'Textarea',
      componentProps: {
        autosize: { maxRows: 5, minRows: 2 },
        maxlength: 500,
        placeholder: '请输入目标表需写入的字段，多个用逗号分隔',
      },
      fieldName: 'targetColumns',
      help: '目标表需写入的字段，多个用逗号分隔',
      label: '需写入字段',
    },
    {
      component: 'Select',
      componentProps: {
        clearable: false,
        options: WRITE_MODE_OPTIONS,
        placeholder: '请选择写入模式',
      },
      fieldName: 'writeMode',
      label: '写入模式',
      rules: 'required',
    },
    {
      component: 'Textarea',
      componentProps: {
        autosize: { maxRows: 8, minRows: 2 },
        class: 'w-full font-mono text-xs',
        placeholder: '可选：写入目标表前执行的SQL',
      },
      fieldName: 'preSql',
      label: '写入前SQL',
    },
    {
      component: 'Textarea',
      componentProps: {
        autosize: { maxRows: 8, minRows: 2 },
        class: 'w-full font-mono text-xs',
        placeholder: '可选：写入目标表后执行的SQL',
      },
      fieldName: 'postSql',
      label: '写入后SQL',
    },
    {
      component: 'InputNumber',
      componentProps: {
        decimalPlaces: 0,
        min: 1,
        placeholder: '请输入大于等于1的整数',
        theme: 'normal',
      },
      fieldName: 'groupId',
      help: '大于等于1的整数，用于分组调度',
      label: '分组ID',
      rules: z
        .number({ message: '请输入分组ID' })
        .int('分组ID必须为整数')
        .min(1, '分组ID必须大于等于1'),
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
