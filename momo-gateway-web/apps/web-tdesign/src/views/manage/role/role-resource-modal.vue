<!-- eslint-disable vue/attribute-hyphenation -->
<script lang="ts" setup>
import { computed, ref } from 'vue';

import { useVbenModal } from '@vben/common-ui';

import { Button, Loading, Space, Tree } from 'tdesign-vue-next';

import { message } from '#/adapter/tdesign';
import { resourceTree } from '#/api/manager/resource';
import { getRoleResources, saveRoleResources } from '#/api/manager/role';

defineOptions({
  name: 'RoleResourceModal',
});

const emit = defineEmits(['success']);

const roleId = ref('');
const roleName = ref('');
const treeData = ref<any[]>([]);
const rawResourceData = ref<any[]>([]);
const checkedKeys = ref<string[]>([]);
const expandedKeys = ref<Array<number | string>>([]);
const loading = ref(false);

const getTitle = computed(() =>
  roleName.value ? `分配资源 - ${roleName.value}` : '分配资源',
);

function buildTree(items: any[]) {
  const nodeMap = new Map<string, any>();
  const rootNodes: any[] = [];

  // 将节点拷贝存入 map
  items.forEach((item) => {
    nodeMap.set(item.id, { ...item });
  });

  // 建立父子层级关系，仅当真正有子节点时才创建 children 数组
  items.forEach((item) => {
    const node = nodeMap.get(item.id);
    if (item.pid && item.pid !== '0' && nodeMap.has(item.pid)) {
      const parent = nodeMap.get(item.pid);
      if (!parent.children) {
        parent.children = [];
      }
      parent.children.push(node);
    } else {
      rootNodes.push(node);
    }
  });

  return rootNodes;
}

function handleExpandAll() {
  expandedKeys.value = rawResourceData.value.map((item: any) => item.id);
}

function handleCollapseAll() {
  expandedKeys.value = [];
}

const [Modal, modalApi] = useVbenModal({
  onCancel() {
    modalApi.close();
  },
  onConfirm: async () => {
    if (!roleId.value) {
      return;
    }
    modalApi.lock();
    try {
      // 获取所有相关联的父节点映射
      const pidMap = new Map<string, string>();
      rawResourceData.value.forEach((item) => {
        if (item.id && item.pid) {
          pidMap.set(item.id, item.pid);
        }
      });

      // 收集选中的节点以及其所有父节点
      const finalResourceIds = new Set<string>(checkedKeys.value);
      checkedKeys.value.forEach((key) => {
        let currentId = key;
        while (currentId && currentId !== '0') {
          const parentId = pidMap.get(currentId);
          if (parentId && parentId !== '0') {
            finalResourceIds.add(parentId);
            currentId = parentId;
          } else {
            break;
          }
        }
      });

      await saveRoleResources(roleId.value, [...finalResourceIds]);

      message.success('资源分配成功！');
      modalApi.close();
      emit('success');
    } catch (error) {
      console.error('保存角色资源失败:', error);
    } finally {
      modalApi.lock(false);
    }
  },
  async onOpenChange(isOpen: boolean) {
    if (isOpen) {
      loading.value = true;
      try {
        const { values } = modalApi.getData<Record<string, any>>() || {};
        roleId.value = values?.roleId || '';
        roleName.value = values?.roleName || '';
        checkedKeys.value = [];

        // 并行获取资源树与当前角色拥有的资源ID列表
        const [resourceTreeRes, roleResourcesRes] = await Promise.all([
          // resourceTree(values?.clientId || undefined),
          resourceTree(undefined),
          roleId.value
            ? getRoleResources(roleId.value)
            : Promise.resolve({ content: [] }),
        ]);

        const rawData = resourceTreeRes?.content || [];
        rawResourceData.value = rawData;
        treeData.value = buildTree(rawData);

        // 默认全部展开所有节点
        expandedKeys.value = rawData.map((node: any) => node.id);

        const roleResources = roleResourcesRes?.content || [];
        const assignedIds: string[] = roleResources.map((res: any) =>
          typeof res === 'string' ? res : res.resourceId || res.id,
        );

        // 构建所有父节点 ID 的集合
        const parentIds = new Set(
          rawData
            .map((item: any) => item.pid)
            .filter((pid: any) => pid && pid !== '0'),
        );

        // 获取所有的选中节点 ID，并过滤掉父节点，只保留叶子节点进行初始化
        checkedKeys.value = assignedIds.filter((id: string) => !parentIds.has(id));
      } catch (error) {
        console.error('加载角色资源失败:', error);
      } finally {
        loading.value = false;
      }
    } else {
      roleId.value = '';
      roleName.value = '';
      treeData.value = [];
      checkedKeys.value = [];
      expandedKeys.value = [];
    }
  },
});

function onCheck(value: any) {
  checkedKeys.value = value;
}
</script>

<template>
  <Modal :title="getTitle">
    <div class="mb-2 flex items-center justify-between border-b pb-2">
      <span class="text-sm text-gray-500">请勾选需要赋予该角色的资源</span>
      <Space size="small">
        <Button size="small" variant="text" theme="primary" @click="handleExpandAll">
          展开全部
        </Button>
        <Button size="small" variant="text" theme="default" @click="handleCollapseAll">
          折叠全部
        </Button>
      </Space>
    </div>
    <Loading :loading="loading" class="block h-[450px] overflow-y-auto p-2">
      <Tree
        v-if="treeData.length > 0"
        v-model:expanded="expandedKeys"
        :data="treeData"
        :keys="{ label: 'label', value: 'id', children: 'children' }"
        :value="checkedKeys"
        checkable
        hover
        transition
        value-mode="all"
        @change="onCheck"
      />
      <div v-else-if="!loading" class="mt-10 text-center text-gray-500">
        暂无资源数据
      </div>
    </Loading>
  </Modal>
</template>
