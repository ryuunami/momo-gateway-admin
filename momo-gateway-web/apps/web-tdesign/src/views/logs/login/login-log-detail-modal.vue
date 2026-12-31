<script lang="ts" setup>
import type { LoginLogItem } from '#/api/log';

import { computed, ref } from 'vue';

import { useVbenModal } from '@vben/common-ui';

import {
  Button,
  Descriptions,
  DescriptionsItem,
  Space,
  Tag,
} from 'tdesign-vue-next';

import { message } from '#/adapter/tdesign';

defineOptions({
  name: 'LoginLogDetailModal',
});

const logData = ref<LoginLogItem>({});

const modalTitle = computed(() => {
  return `登录日志详情 - ${logData.value.loginLogId || '-'}`;
});

function getMethodTheme(
  method?: string,
): 'default' | 'danger' | 'primary' | 'success' | 'warning' {
  if (!method) return 'default';
  switch (method.toUpperCase()) {
    case 'GET': {
      return 'primary';
    }
    case 'POST': {
      return 'success';
    }
    default: {
      return 'default';
    }
  }
}

function getCodeTheme(code?: number): 'danger' | 'default' | 'success' | 'warning' {
  if (!code) return 'default';
  if (code >= 200 && code < 300) return 'success';
  if (code >= 300 && code < 400) return 'warning';
  if (code >= 400) return 'danger';
  return 'default';
}

function copyText(text?: string) {
  if (!text) {
    message.warning('无内容可复制');
    return;
  }
  navigator.clipboard.writeText(text);
  message.success('已复制到剪贴板');
}

const [Modal, modalApi] = useVbenModal({
  class: 'w-[850px]',
  footer: false,
  fullscreenButton: true,
  onOpenChange(isOpen: boolean) {
    if (isOpen) {
      const { values } = modalApi.getData<Record<string, any>>() || {};
      logData.value = values || {};
    }
  },
});
</script>

<template>
  <Modal :title="modalTitle">
    <div class="max-h-[75vh] space-y-5 overflow-y-auto px-1 py-2">
      <!-- 基本信息 -->
      <Descriptions :column="3" bordered size="medium" title="基本信息">
        <DescriptionsItem label="登录日志ID">
          {{ logData.loginLogId || '-' }}
        </DescriptionsItem>
        <DescriptionsItem label="请求时间">
          {{ logData.dataTime || '-' }}
        </DescriptionsItem>
        <DescriptionsItem label="接收时间">
          {{ logData.receiveTime || '-' }}
        </DescriptionsItem>

        <DescriptionsItem label="客户端ID">
          {{ logData.clientId || '-' }}
        </DescriptionsItem>
        <DescriptionsItem label="响应代码">
          <Tag :theme="getCodeTheme(logData.code)" shape="round" variant="light">
            {{ logData.code ?? '-' }}
          </Tag>
        </DescriptionsItem>
        <DescriptionsItem label="响应时长">
          <span :class="logData.time && logData.time > 1000 ? 'text-amber-600 font-semibold' : ''">
            {{ logData.time !== undefined ? `${logData.time} ms` : '-' }}
          </span>
        </DescriptionsItem>

        <DescriptionsItem :span="3" label="服务地址">
          {{ logData.serverAddress || '-' }}
        </DescriptionsItem>
      </Descriptions>

      <!-- 用户及机构信息 -->
      <Descriptions :column="3" bordered size="medium" title="登录用户信息">
        <DescriptionsItem label="登录账号">
          <span class="font-medium text-neutral-800">{{ logData.loginId || '-' }}</span>
        </DescriptionsItem>
        <DescriptionsItem label="用户姓名">
          {{ logData.userName || '-' }}
        </DescriptionsItem>
        <DescriptionsItem label="用户ID">
          {{ logData.userId || '-' }}
        </DescriptionsItem>

        <DescriptionsItem label="机构名称">
          {{ logData.orgName || '-' }}
        </DescriptionsItem>
        <DescriptionsItem label="机构代码">
          {{ logData.orgCode || '-' }}
        </DescriptionsItem>
        <DescriptionsItem label="机构ID">
          {{ logData.orgId || '-' }}
        </DescriptionsItem>

        <DescriptionsItem :span="3" label="角色列表">
          <Space break-line size="small">
            <Tag
              v-for="role in (logData.roles || '').split(',').filter(Boolean)"
              :key="role"
              shape="round"
              theme="default"
              variant="outline"
            >
              {{ role }}
            </Tag>
            <span v-if="!logData.roles" class="text-neutral-400">-</span>
          </Space>
        </DescriptionsItem>
      </Descriptions>

      <!-- 网络与客户端设备环境 -->
      <Descriptions :column="2" bordered size="medium" title="网络与终端环境">
        <DescriptionsItem label="请求IP">
          {{ logData.ip || '-' }}
        </DescriptionsItem>
        <DescriptionsItem label="请求方式">
          <Tag :theme="getMethodTheme(logData.method)" shape="round" variant="light">
            {{ logData.method || '-' }}
          </Tag>
        </DescriptionsItem>

        <DescriptionsItem :span="2" label="访问路径">
          <span class="break-all font-mono text-xs">{{ logData.path || '-' }}</span>
        </DescriptionsItem>

        <DescriptionsItem :span="2" label="客户端浏览器 / 设备 (User-Agent)">
          <span class="break-all text-xs text-neutral-600">{{ logData.userAgent || '-' }}</span>
        </DescriptionsItem>

        <DescriptionsItem :span="2" label="令牌信息 (Token)">
          <div class="flex items-center justify-between">
            <span class="break-all font-mono text-xs text-neutral-600">
              {{ logData.token || '-' }}
            </span>
            <Button
              v-if="logData.token"
              size="small"
              theme="default"
              variant="text"
              @click="copyText(logData.token)"
            >
              复制
            </Button>
          </div>
        </DescriptionsItem>
      </Descriptions>
    </div>
  </Modal>
</template>
