<script lang="ts" setup>
import type { DbItem } from '#/api/task/model/DbModel';

import { computed, ref } from 'vue';

import { useVbenModal, z } from '@vben/common-ui';

import { useVbenForm } from '#/adapter/form';
import { message } from '#/adapter/tdesign';
import { addDb, getDb, updateDb } from '#/api/task/db';

defineOptions({
  name: 'DbForm',
});

const emit = defineEmits(['success']);

const MYSQL_DEFAULT_PARAMS =
  '?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai';

const DB_TYPE_PRESETS: Record<string, { driver: string; port: number }> = {
  mysql: {
    driver: 'com.mysql.cj.jdbc.Driver',
    port: 3306,
  },
  pgsql: {
    driver: 'org.postgresql.Driver',
    port: 5432,
  },
};

const DB_TYPE_OPTIONS = [
  { label: 'MySQL', value: 'mysql' },
  { label: 'PostgreSQL (pgsql)', value: 'pgsql' },
];

const isEdit = ref(false);
const isInitializing = ref(false);

const getTitle = computed(() =>
  isEdit.value ? '编辑转换用数据库' : '新增转换用数据库',
);

function buildDbUrl(
  dbType?: string,
  dbIp?: string,
  dbPort?: number,
  dbName?: string,
  currentUrl?: string,
): string {
  const ip = (dbIp || '').trim() || 'IP';
  const name = (dbName || '').trim() || 'DB';
  if (dbType === 'mysql') {
    const port = dbPort ?? DB_TYPE_PRESETS.mysql!.port;
    let params = MYSQL_DEFAULT_PARAMS;
    if (currentUrl && currentUrl.startsWith('jdbc:mysql://')) {
      const queryIndex = currentUrl.indexOf('?');
      if (queryIndex !== -1) {
        params = currentUrl.slice(queryIndex);
      }
    }
    return `jdbc:mysql://${ip}:${port}/${name}${params}`;
  }
  if (dbType === 'pgsql') {
    const port = dbPort ?? DB_TYPE_PRESETS.pgsql!.port;
    return `jdbc:postgresql://${ip}:${port}/${name}`;
  }
  return currentUrl || '';
}

async function handleDbTypeChange(value: unknown) {
  if (isInitializing.value) return;
  const dbType = typeof value === 'string' ? value : '';
  const preset = DB_TYPE_PRESETS[dbType];
  if (!preset) return;
  const values = await formApi.getValues<Partial<DbItem>>();
  const nextUrl = buildDbUrl(
    dbType,
    values.dbIp,
    preset.port,
    values.dbName,
    values.dbUrl,
  );
  await formApi.setValues(
    {
      dbDriver: preset.driver,
      dbPort: preset.port,
      dbUrl: nextUrl,
    },
    false,
  );
}

async function syncDbUrl(override: Partial<DbItem>) {
  if (isInitializing.value) return;
  const values = await formApi.getValues<Partial<DbItem>>();
  const dbType = override.dbType ?? values.dbType;
  if (!dbType || !DB_TYPE_PRESETS[dbType]) return;
  const nextUrl = buildDbUrl(
    dbType,
    override.dbIp ?? values.dbIp,
    override.dbPort ?? values.dbPort,
    override.dbName ?? values.dbName,
    values.dbUrl,
  );
  await formApi.setFieldValue('dbUrl', nextUrl, false);
}

async function onSubmit(values: Record<string, any>) {
  modalApi.lock();
  try {
    const submitValues: DbItem = {
      convertDbId: values.convertDbId || undefined,
      dbDescribe: values.dbDescribe?.trim(),
      dbDriver: values.dbDriver?.trim(),
      dbIp: values.dbIp?.trim(),
      dbName: values.dbName?.trim(),
      dbPassword: values.dbPassword,
      dbPort: values.dbPort,
      dbType: values.dbType,
      dbUrl: values.dbUrl?.trim(),
      dbUser: values.dbUser?.trim(),
    };

    if (submitValues.convertDbId) {
      await updateDb(submitValues.convertDbId, submitValues);
      message.success('更新数据库配置成功！');
    } else {
      await addDb(submitValues);
      message.success('新增数据库配置成功！');
    }
    modalApi.close();
    emit('success');
  } catch (error) {
    console.error('保存数据库配置失败:', error);
  } finally {
    modalApi.lock(false);
  }
}

const [Modal, modalApi] = useVbenModal<{ values?: Partial<DbItem> }>({
  class: 'w-[680px]',
  fullscreenButton: false,
  onCancel() {
    modalApi.close();
  },
  onConfirm: async () => {
    await formApi.validateAndSubmitForm();
  },
  async onOpenChange(isOpen: boolean) {
    if (!isOpen) return;
    isInitializing.value = true;
    try {
      const { values } = modalApi.getData() || {};
      await formApi.reset();
      if (values?.convertDbId) {
        isEdit.value = true;
        try {
          const res = await getDb(values.convertDbId);
          const data = res.content ? { ...res.content } : ({} as DbItem);
          await formApi.setValues(data, false);
        } catch (error) {
          console.error('获取数据库配置详情失败:', error);
        }
      } else {
        isEdit.value = false;
      }
    } finally {
      isInitializing.value = false;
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
      fieldName: 'convertDbId',
      hideLabel: true,
      label: '数据库ID',
    },
    {
      component: 'Input',
      componentProps: {
        maxlength: 200,
        placeholder: '请输入数据库描述',
      },
      fieldName: 'dbDescribe',
      label: '数据库描述',
      rules: 'required',
    },
    {
      component: 'Select',
      componentProps: {
        clearable: false,
        onChange: handleDbTypeChange,
        options: DB_TYPE_OPTIONS,
        placeholder: '请选择数据库类型',
      },
      fieldName: 'dbType',
      help: '切换类型将自动填充默认端口、驱动类与连接串模板',
      label: '数据库类型',
      rules: 'required',
    },
    {
      component: 'Input',
      componentProps: {
        maxlength: 500,
        onChange: (value) => syncDbUrl({ dbIp: String(value ?? '') }),
        placeholder: '请输入数据库IP地址或主机名',
      },
      fieldName: 'dbIp',
      label: '数据库IP地址',
      rules: 'required',
    },
    {
      component: 'InputNumber',
      componentProps: {
        decimalPlaces: 0,
        max: 65535,
        min: 1,
        onChange: (value) =>
          syncDbUrl({
            dbPort: typeof value === 'number' ? value : undefined,
          }),
        placeholder: '请输入数据库端口',
        theme: 'normal',
      },
      fieldName: 'dbPort',
      label: '数据库端口',
      rules: z
        .number({ message: '请输入数据库端口' })
        .int('端口必须为整数')
        .min(1, '端口范围为 1-65535')
        .max(65535, '端口范围为 1-65535'),
    },
    {
      component: 'Input',
      componentProps: {
        maxlength: 50,
        onChange: (value) => syncDbUrl({ dbName: String(value ?? '') }),
        placeholder: '请输入数据库名称',
      },
      fieldName: 'dbName',
      label: '数据库名称',
      rules: 'required',
    },
    {
      component: 'Input',
      componentProps: {
        maxlength: 100,
        placeholder: '请输入数据库驱动类名',
      },
      fieldName: 'dbDriver',
      label: '数据库驱动',
      rules: 'required',
    },
    {
      component: 'Textarea',
      componentProps: {
        autosize: { maxRows: 4, minRows: 2 },
        maxlength: 500,
        placeholder: '请输入JDBC数据库连接串',
      },
      fieldName: 'dbUrl',
      label: '数据库连接串',
      rules: 'required',
    },
    {
      component: 'Input',
      componentProps: {
        maxlength: 50,
        placeholder: '请输入数据库登录名',
      },
      fieldName: 'dbUser',
      label: '数据库登录名',
      rules: 'required',
    },
    {
      component: 'VbenInputPassword',
      componentProps: {
        maxlength: 50,
        placeholder: '请输入数据库密码',
      },
      fieldName: 'dbPassword',
      label: '数据库密码',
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
