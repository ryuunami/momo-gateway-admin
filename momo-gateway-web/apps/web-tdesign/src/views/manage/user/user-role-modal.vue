<script lang="ts" setup>
import type { RoleItem } from '#/api/manager/model/RoleModel';

import { ref } from 'vue';

import { useVbenModal } from '@vben/common-ui';

import { message } from '#/adapter/tdesign';
import { useVbenVxeGrid } from '#/adapter/vxe-table';
import { listRole } from '#/api/manager/role';
import { getUserRoles, saveUserRoles } from '#/api/manager/user';

defineOptions({
  name: 'UserRoleModal',
});

const emit = defineEmits(['success']);

const userId = ref('');

const [Grid, gridApi] = useVbenVxeGrid<RoleItem>({
  gridOptions: {
    checkboxConfig: { reserve: true },
    columns: [
      { type: 'checkbox', width: 60 },
      { field: 'roleName', minWidth: 120, title: '角色名称' },
      { field: 'roleCode', minWidth: 120, title: '角色代码' },
      { field: 'roleNote', minWidth: 150, title: '角色描述' },
    ],
    data: [],
    height: 400,
    keepSource: true,
    pagerConfig: { enabled: false },
    rowConfig: { isCurrent: true, keyField: 'roleId' },
  },
});

const [Modal, modalApi] = useVbenModal({
  onCancel() {
    modalApi.close();
  },
  onConfirm: async () => {
    if (!userId.value) {
      return;
    }
    modalApi.lock();
    try {
      const records = gridApi.grid.getCheckboxRecords();
      const roleIds = records
        .map((item: RoleItem) => item.roleId)
        .filter(Boolean) as string[];

      await saveUserRoles(userId.value, roleIds);

      message.success('角色分配成功！');
      modalApi.close();
      emit('success');
    } catch (error) {
      console.error(error);
    } finally {
      modalApi.lock(false);
    }
  },
  async onOpenChange(isOpen: boolean) {
    if (isOpen) {
      gridApi.setLoading(true);
      try {
        const { values } = modalApi.getData<Record<string, any>>() || {};
        userId.value = values?.userId || '';

        // 并行获取所有角色和当前用户的角色ID
        const [allRolesRes, userRolesRes] = await Promise.all([
          listRole(),
          userId.value ? getUserRoles(userId.value) : Promise.resolve({ content: [] }),
        ]);

        const allRoles = allRolesRes.content || [];
        const userRoleIds = new Set(userRolesRes.content || []);

        gridApi.setGridOptions({ data: allRoles });

        // 延迟执行选中操作，确保表格数据渲染完毕
        setTimeout(() => {
          if (gridApi.grid) {
            gridApi.grid.clearCheckboxRow();
            const rowsToSelect = allRoles.filter(
              (role: RoleItem) => role.roleId && userRoleIds.has(role.roleId),
            );
            if (rowsToSelect.length > 0) {
              gridApi.grid.setCheckboxRow(rowsToSelect, true);
            }
          }
        }, 100);
      } catch (error) {
        console.error(error);
      } finally {
        gridApi.setLoading(false);
      }
    }
  },
  title: '用户角色管理',
});
</script>

<template>
  <Modal>
    <div class="h-[400px]">
      <Grid />
    </div>
  </Modal>
</template>
