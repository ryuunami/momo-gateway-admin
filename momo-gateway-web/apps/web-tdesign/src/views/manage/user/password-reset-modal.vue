<script lang="ts" setup>
import { useVbenModal, z } from '@vben/common-ui';

import { useVbenForm } from '#/adapter/form';
import { message } from '#/adapter/tdesign';
import { resetPassword } from '#/api/manager/user';

defineOptions({
  name: 'PasswordResetModal',
});

const emit = defineEmits(['success']);

const [Form, formApi] = useVbenForm({
  commonConfig: {
    componentProps: {
      class: 'w-full',
    },
  },
  handleSubmit: async (values: Record<string, any>) => {
    modalApi.lock();
    try {
      await resetPassword(values.userId, {
        newPassword: values.newPassword,
      });
      message.success('密码重置成功！');
      modalApi.close();
      emit('success');
    } catch (error) {
      console.error(error);
    } finally {
      modalApi.lock(false);
    }
  },
  schema: [
    {
      component: 'Hidden',
      fieldName: 'userId',
    },
    {
      component: 'VbenInputPassword',
      componentProps: {
        placeholder: '请输入新密码',
      },
      fieldName: 'newPassword',
      label: '新密码',
      rules: z.string().min(1, { message: '请输入新密码' }),
    },
    {
      component: 'VbenInputPassword',
      componentProps: {
        placeholder: '请确认新密码',
      },
      dependencies: {
        rules(values) {
          const { newPassword } = values;
          return z
            .string({ message: '请确认新密码' })
            .min(1, { message: '请确认新密码' })
            .refine((value) => value === newPassword, {
              message: '两次输入的密码不一致',
            });
        },
        triggerFields: ['newPassword'],
      },
      fieldName: 'confirmPassword',
      label: '确认密码',
    },
  ],
  showDefaultActions: false,
});

const [Modal, modalApi] = useVbenModal({
  onCancel() {
    modalApi.close();
  },
  onConfirm: async () => {
    await formApi.validateAndSubmitForm();
  },
  async onOpenChange(isOpen: boolean) {
    if (isOpen) {
      const { values } = modalApi.getData<Record<string, any>>() || {};
      formApi.reset();
      if (values?.userId) {
        formApi.setValues({ userId: values.userId });
      }
    }
  },
  title: '重置密码',
});
</script>
<template>
  <Modal>
    <Form />
  </Modal>
</template>
