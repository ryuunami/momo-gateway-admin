<script lang="ts" setup>
import type { DbItem } from '#/api/task/model/DbModel';

import { computed, ref } from 'vue';

import { useVbenModal } from '@vben/common-ui';

import {
  Button,
  Descriptions,
  DescriptionsItem,
  Loading,
  Tag,
} from 'tdesign-vue-next';

import { message } from '#/adapter/tdesign';
import { getDb } from '#/api/task/db';

defineOptions({
  name: 'DbDetailModal',
});

const dbData = ref<Partial<DbItem>>({});
const loading = ref(false);
const showPassword = ref(false);

const modalTitle = computed(() => {
  return `数据库配置详情${dbData.value.dbDescribe ? ` - ${dbData.value.dbDescribe}` : ''}`;
});

function getDbTypeTheme(
  dbType?: string,
): 'default' | 'primary' | 'success' | 'warning' {
  switch ((dbType || '').toLowerCase()) {
    case 'mysql': {
      return 'primary';
    }
    case 'pgsql': {
      return 'success';
    }
    default: {
      return 'default';
    }
  }
}

async function copyText(text?: string) {
  if (!text) {
    message.warning('无内容可复制');
    return;
  }
  try {
    await navigator.clipboard.writeText(text);
    message.success('已复制到剪贴板');
  } catch {
    message.error('复制失败，请手动复制');
  }
}

const [Modal, modalApi] = useVbenModal<{ values?: Partial<DbItem> }>({
  class: 'w-[760px]',
  footer: false,
  fullscreenButton: false,
  async onOpenChange(isOpen: boolean) {
    if (!isOpen) return;
    showPassword.value = false;
    const { values } = modalApi.getData() || {};
    dbData.value = values ? { ...values } : {};
    if (values?.convertDbId) {
      loading.value = true;
      try {
        const res = await getDb(values.convertDbId);
        if (res.content) {
          dbData.value = { ...res.content };
        }
      } catch (error) {
        console.error('获取数据库配置详情失败:', error);
      } finally {
        loading.value = false;
      }
    }
  },
});
</script>

<template>
  <Modal :title="modalTitle">
    <Loading :loading="loading">
      <div class="space-y-4 px-1 py-2">
        <Descriptions :column="2" bordered size="medium" title="连接信息">
          <DescriptionsItem :span="2" label="数据库ID">
            <div class="flex items-center justify-between gap-2">
              <span class="break-all font-mono text-xs">
                {{ dbData.convertDbId || '-' }}
              </span>
              <Button
                v-if="dbData.convertDbId"
                size="small"
                theme="default"
                variant="text"
                @click="copyText(dbData.convertDbId)"
              >
                复制
              </Button>
            </div>
          </DescriptionsItem>

          <DescriptionsItem label="数据库描述">
            {{ dbData.dbDescribe || '-' }}
          </DescriptionsItem>
          <DescriptionsItem label="数据库类型">
            <Tag
              :theme="getDbTypeTheme(dbData.dbType)"
              shape="round"
              variant="light"
            >
              {{ dbData.dbType || '-' }}
            </Tag>
          </DescriptionsItem>

          <DescriptionsItem label="数据库IP地址">
            <span class="font-mono text-xs">{{ dbData.dbIp || '-' }}</span>
          </DescriptionsItem>
          <DescriptionsItem label="数据库端口">
            {{ dbData.dbPort ?? '-' }}
          </DescriptionsItem>

          <DescriptionsItem label="数据库名称">
            {{ dbData.dbName || '-' }}
          </DescriptionsItem>
          <DescriptionsItem label="数据库驱动">
            <span class="break-all font-mono text-xs">
              {{ dbData.dbDriver || '-' }}
            </span>
          </DescriptionsItem>

          <DescriptionsItem :span="2" label="数据库连接串">
            <div class="flex items-start justify-between gap-2">
              <span class="break-all font-mono text-xs">
                {{ dbData.dbUrl || '-' }}
              </span>
              <Button
                v-if="dbData.dbUrl"
                class="shrink-0"
                size="small"
                theme="default"
                variant="text"
                @click="copyText(dbData.dbUrl)"
              >
                复制
              </Button>
            </div>
          </DescriptionsItem>

          <DescriptionsItem label="数据库登录名">
            {{ dbData.dbUser || '-' }}
          </DescriptionsItem>
          <DescriptionsItem label="数据库密码">
            <div class="flex items-center justify-between gap-2">
              <span class="break-all font-mono text-xs">
                {{
                  dbData.dbPassword
                    ? showPassword
                      ? dbData.dbPassword
                      : '••••••••'
                    : '-'
                }}
              </span>
              <Button
                v-if="dbData.dbPassword"
                size="small"
                theme="default"
                variant="text"
                @click="showPassword = !showPassword"
              >
                {{ showPassword ? '隐藏' : '显示' }}
              </Button>
            </div>
          </DescriptionsItem>
        </Descriptions>

        <Descriptions :column="2" bordered size="medium" title="审计信息">
          <DescriptionsItem label="操作人">
            {{ dbData.operateUser || '-' }}
          </DescriptionsItem>
          <DescriptionsItem label="创建时间">
            {{ dbData.createTime || '-' }}
          </DescriptionsItem>
          <DescriptionsItem :span="2" label="更新时间">
            {{ dbData.updateTime || '-' }}
          </DescriptionsItem>
        </Descriptions>
      </div>
    </Loading>
  </Modal>
</template>
