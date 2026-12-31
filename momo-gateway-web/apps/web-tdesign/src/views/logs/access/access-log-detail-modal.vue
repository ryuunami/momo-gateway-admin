<script lang="ts" setup>
import type { AccessLogItem } from '#/api/log';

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
  name: 'AccessLogDetailModal',
});

const logData = ref<AccessLogItem>({});

const modalTitle = computed(() => {
  return `访问日志详情 - ${logData.value.accessLogId || '-'}`;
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
    case 'PUT': {
      return 'warning';
    }
    case 'DELETE': {
      return 'danger';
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

function formatJsonIfPossible(raw?: string) {
  if (!raw) return '-';
  try {
    const parsed = JSON.parse(raw);
    return JSON.stringify(parsed, null, 2);
  } catch {
    return raw;
  }
}

const [Modal, modalApi] = useVbenModal({
  class: 'w-[950px]',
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
      <!-- 基础与网络信息 -->
      <Descriptions :column="3" bordered size="medium" title="基本信息">
        <DescriptionsItem label="日志ID">
          {{ logData.accessLogId || '-' }}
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
        <DescriptionsItem label="请求方式">
          <Tag :theme="getMethodTheme(logData.method)" shape="round" variant="light">
            {{ logData.method || '-' }}
          </Tag>
        </DescriptionsItem>
        <DescriptionsItem label="状态码">
          <Tag :theme="getCodeTheme(logData.code)" shape="round" variant="light">
            {{ logData.code ?? '-' }}
          </Tag>
        </DescriptionsItem>

        <DescriptionsItem label="响应时长">
          <span :class="logData.time && logData.time > 1000 ? 'text-amber-600 font-semibold' : ''">
            {{ logData.time !== undefined ? `${logData.time} ms` : '-' }}
          </span>
        </DescriptionsItem>
        <DescriptionsItem label="请求IP">
          {{ logData.ip || '-' }}
        </DescriptionsItem>
        <DescriptionsItem label="服务地址">
          {{ logData.serverAddress || '-' }}
        </DescriptionsItem>

        <DescriptionsItem :span="3" label="访问路径">
          <div class="flex items-center justify-between">
            <span class="break-all font-mono text-xs">{{ logData.path || '-' }}</span>
            <Button
              v-if="logData.path"
              size="small"
              theme="default"
              variant="text"
              @click="copyText(logData.path)"
            >
              复制
            </Button>
          </div>
        </DescriptionsItem>

        <DescriptionsItem :span="3" label="浏览器 / User-Agent">
          <span class="break-all text-xs text-neutral-600">{{ logData.userAgent || '-' }}</span>
        </DescriptionsItem>

        <DescriptionsItem :span="3" label="令牌信息 (Token)">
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

      <!-- 用户及机构信息 -->
      <Descriptions :column="3" bordered size="medium" title="用户信息">
        <DescriptionsItem label="用户姓名">
          {{ logData.userName || '-' }}
        </DescriptionsItem>
        <DescriptionsItem label="登录账号">
          {{ logData.loginId || '-' }}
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

        <DescriptionsItem :span="3" label="角色">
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

      <!-- 报文详情 -->
      <Descriptions :column="1" bordered size="medium" title="请求与响应报文">
        <DescriptionsItem label="请求参数 (Params)">
          <div class="relative">
            <pre class="max-h-40 overflow-auto rounded bg-neutral-50 p-2 text-xs font-mono text-neutral-800">{{ formatJsonIfPossible(logData.params) }}</pre>
            <Button
              v-if="logData.params"
              class="absolute right-2 top-2"
              size="small"
              theme="default"
              variant="outline"
              @click="copyText(logData.params)"
            >
              复制
            </Button>
          </div>
        </DescriptionsItem>

        <DescriptionsItem label="请求体 (Body)">
          <div class="relative">
            <pre class="max-h-48 overflow-auto rounded bg-neutral-50 p-2 text-xs font-mono text-neutral-800">{{ formatJsonIfPossible(logData.body) }}</pre>
            <Button
              v-if="logData.body"
              class="absolute right-2 top-2"
              size="small"
              theme="default"
              variant="outline"
              @click="copyText(logData.body)"
            >
              复制
            </Button>
          </div>
        </DescriptionsItem>

        <DescriptionsItem label="响应体 (Return Body)">
          <div class="mb-1 text-xs text-neutral-400">
            内容长度: {{ logData.rtnLength ?? '-' }} 字符
          </div>
          <div class="relative">
            <pre class="max-h-60 overflow-auto rounded bg-neutral-50 p-2 text-xs font-mono text-neutral-800">{{ formatJsonIfPossible(logData.rtnBody) }}</pre>
            <Button
              v-if="logData.rtnBody"
              class="absolute right-2 top-2"
              size="small"
              theme="default"
              variant="outline"
              @click="copyText(logData.rtnBody)"
            >
              复制
            </Button>
          </div>
        </DescriptionsItem>
      </Descriptions>

      <!-- 网关修改记录 -->
      <Descriptions :column="2" bordered size="medium" title="网关改写记录">
        <DescriptionsItem :span="2" label="转换令牌 (Token Replace)">
          <span class="break-all font-mono text-xs">{{ logData.tokenReplace || '无替换' }}</span>
        </DescriptionsItem>

        <DescriptionsItem :span="2" label="请求头修改 (Header Modify)">
          <pre class="max-h-32 overflow-auto rounded bg-neutral-50 p-2 text-xs font-mono text-neutral-800">{{ formatJsonIfPossible(logData.headerModify) }}</pre>
        </DescriptionsItem>

        <DescriptionsItem :span="2" label="请求路径修改 (Path Modify)">
          <span class="break-all font-mono text-xs">{{ logData.pathModify || '无修改' }}</span>
        </DescriptionsItem>

        <DescriptionsItem :span="2" label="请求参数修改 (Param Modify)">
          <pre class="max-h-32 overflow-auto rounded bg-neutral-50 p-2 text-xs font-mono text-neutral-800">{{ formatJsonIfPossible(logData.paramModify) }}</pre>
        </DescriptionsItem>

        <DescriptionsItem :span="2" label="请求体修改 (Body Modify)">
          <pre class="max-h-32 overflow-auto rounded bg-neutral-50 p-2 text-xs font-mono text-neutral-800">{{ formatJsonIfPossible(logData.bodyModify) }}</pre>
        </DescriptionsItem>
      </Descriptions>
    </div>
  </Modal>
</template>
