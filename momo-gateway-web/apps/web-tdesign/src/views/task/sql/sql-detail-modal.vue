<script lang="ts" setup>
import type { SqlItem } from '#/api/task/model/SqlModel';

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
import { getSql } from '#/api/task/sql';

defineOptions({
  name: 'SqlDetailModal',
});

const WRITE_MODE_META: Record<
  string,
  {
    label: string;
    theme: 'danger' | 'default' | 'primary' | 'success' | 'warning';
  }
> = {
  append: { label: '附加写入 (append)', theme: 'primary' },
  delete_upset: { label: '删除后更新写入 (delete_upset)', theme: 'danger' },
  overwrite: { label: '全覆盖 (overwrite)', theme: 'warning' },
  upset: { label: '更新写入 (upset)', theme: 'success' },
};

const sqlData = ref<Partial<SqlItem>>({});
const dbNameMap = ref<Record<string, string>>({});
const loading = ref(false);

const modalTitle = computed(() => {
  return `ETL数据转换详情${sqlData.value.convertSqlName ? ` - ${sqlData.value.convertSqlName}` : ''}`;
});

function getWriteModeMeta(mode?: string) {
  if (!mode) {
    return { label: '-', theme: 'default' as const };
  }
  return WRITE_MODE_META[mode] || { label: mode, theme: 'default' as const };
}

function getDbLabel(dbId?: string) {
  if (!dbId) return '-';
  return dbNameMap.value[dbId] || dbId;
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

const [Modal, modalApi] = useVbenModal<{
  dbNameMap?: Record<string, string>;
  values?: Partial<SqlItem>;
}>({
  class: 'w-[860px]',
  footer: false,
  fullscreenButton: true,
  async onOpenChange(isOpen: boolean) {
    if (!isOpen) return;
    const data = modalApi.getData() || {};
    dbNameMap.value = data.dbNameMap ? { ...data.dbNameMap } : {};
    sqlData.value = data.values ? { ...data.values } : {};
    if (data.values?.convertSqlId) {
      loading.value = true;
      try {
        const res = await getSql(data.values.convertSqlId);
        if (res.content) {
          sqlData.value = { ...res.content };
        }
      } catch (error) {
        console.error('获取SQL转换配置详情失败:', error);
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
      <div class="max-h-[75vh] space-y-4 overflow-y-auto px-1 py-2">
        <Descriptions :column="2" bordered size="medium" title="基础配置">
          <DescriptionsItem :span="2" label="转换ID">
            <div class="flex items-center justify-between gap-2">
              <span class="break-all font-mono text-xs">
                {{ sqlData.convertSqlId || '-' }}
              </span>
              <Button
                v-if="sqlData.convertSqlId"
                size="small"
                theme="default"
                variant="text"
                @click="copyText(sqlData.convertSqlId)"
              >
                复制
              </Button>
            </div>
          </DescriptionsItem>

          <DescriptionsItem :span="2" label="转换名称">
            {{ sqlData.convertSqlName || '-' }}
          </DescriptionsItem>

          <DescriptionsItem label="写入模式">
            <Tag
              :theme="getWriteModeMeta(sqlData.writeMode).theme"
              shape="round"
              variant="light"
            >
              {{ getWriteModeMeta(sqlData.writeMode).label }}
            </Tag>
          </DescriptionsItem>
          <DescriptionsItem label="分组ID">
            {{ sqlData.groupId ?? '-' }}
          </DescriptionsItem>

          <DescriptionsItem label="源数据库">
            {{ getDbLabel(sqlData.sourceDb) }}
          </DescriptionsItem>
          <DescriptionsItem label="源数据库ID">
            <span class="break-all font-mono text-xs">
              {{ sqlData.sourceDb || '-' }}
            </span>
          </DescriptionsItem>

          <DescriptionsItem label="目标数据库">
            {{ getDbLabel(sqlData.targetDb) }}
          </DescriptionsItem>
          <DescriptionsItem label="目标数据库ID">
            <span class="break-all font-mono text-xs">
              {{ sqlData.targetDb || '-' }}
            </span>
          </DescriptionsItem>

          <DescriptionsItem label="目标表">
            <span class="font-mono text-xs">
              {{ sqlData.targetTable || '-' }}
            </span>
          </DescriptionsItem>
          <DescriptionsItem label="主键字段">
            <span class="break-all font-mono text-xs">
              {{ sqlData.keyColumns || '-' }}
            </span>
          </DescriptionsItem>

          <DescriptionsItem :span="2" label="需写入字段">
            <span class="break-all font-mono text-xs">
              {{ sqlData.targetColumns || '-' }}
            </span>
          </DescriptionsItem>
        </Descriptions>

        <Descriptions :column="1" bordered size="medium" title="SQL 配置">
          <DescriptionsItem label="提取数据SQL">
            <div class="relative">
              <pre
                class="max-h-60 overflow-auto whitespace-pre-wrap break-all rounded bg-neutral-50 p-3 pr-16 font-mono text-xs text-neutral-800"
              >{{ sqlData.sourceSql || '-' }}</pre>
              <Button
                v-if="sqlData.sourceSql"
                class="absolute right-2 top-2"
                size="small"
                theme="default"
                variant="outline"
                @click="copyText(sqlData.sourceSql)"
              >
                复制
              </Button>
            </div>
          </DescriptionsItem>

          <DescriptionsItem label="写入前SQL">
            <div class="relative">
              <pre
                class="max-h-40 overflow-auto whitespace-pre-wrap break-all rounded bg-neutral-50 p-3 pr-16 font-mono text-xs text-neutral-800"
              >{{ sqlData.preSql || '-' }}</pre>
              <Button
                v-if="sqlData.preSql"
                class="absolute right-2 top-2"
                size="small"
                theme="default"
                variant="outline"
                @click="copyText(sqlData.preSql)"
              >
                复制
              </Button>
            </div>
          </DescriptionsItem>

          <DescriptionsItem label="写入后SQL">
            <div class="relative">
              <pre
                class="max-h-40 overflow-auto whitespace-pre-wrap break-all rounded bg-neutral-50 p-3 pr-16 font-mono text-xs text-neutral-800"
              >{{ sqlData.postSql || '-' }}</pre>
              <Button
                v-if="sqlData.postSql"
                class="absolute right-2 top-2"
                size="small"
                theme="default"
                variant="outline"
                @click="copyText(sqlData.postSql)"
              >
                复制
              </Button>
            </div>
          </DescriptionsItem>
        </Descriptions>

        <Descriptions :column="2" bordered size="medium" title="审计信息">
          <DescriptionsItem label="操作人">
            {{ sqlData.operateUser || '-' }}
          </DescriptionsItem>
          <DescriptionsItem label="创建时间">
            {{ sqlData.createTime || '-' }}
          </DescriptionsItem>
          <DescriptionsItem :span="2" label="更新时间">
            {{ sqlData.updateTime || '-' }}
          </DescriptionsItem>
        </Descriptions>
      </div>
    </Loading>
  </Modal>
</template>
