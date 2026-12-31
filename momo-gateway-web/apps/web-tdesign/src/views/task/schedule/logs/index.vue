<script lang="ts" setup>
import type { PageInfo, PrimaryTableCol } from 'tdesign-vue-next';

import type {
  ExecutionLog,
  ExecutionStatus,
  TaskBlueprint,
  TriggerType,
} from '#/api/task/schedule';

import {
  onActivated,
  onDeactivated,
  onMounted,
  reactive,
  ref,
  watch,
} from 'vue';
import { useRoute, useRouter } from 'vue-router';

import { Page } from '@vben/common-ui';

import dayjs from 'dayjs';
import {
  Button as TButton,
  Card as TCard,
  DateRangePicker as TDateRangePicker,
  Drawer as TDrawer,
  Input as TInput,
  Loading as TLoading,
  Option as TOption,
  Select as TSelect,
  Space as TSpace,
  Table as TTable,
  Tag as TTag,
} from 'tdesign-vue-next';

import { message } from '#/adapter/tdesign';
import {
  fetchBlueprintsApi,
  fetchLogDetailApi,
  queryLogsApi,
} from '#/api/task/schedule';
import {
  formatDateTime,
  formatDuration,
  getExecutionStatusMeta,
  getTriggerTypeLabel,
  prettyFormatJson,
} from '#/utils/schedule';

defineOptions({ name: 'ScheduleLogs' });

const route = useRoute();
const router = useRouter();
const currentPagePath = route.path;

const loading = ref(false);
const blueprints = ref<TaskBlueprint[]>([]);
const records = ref<ExecutionLog[]>([]);
const total = ref(0);

const filters = reactive<{
  dateRange: string[];
  keyword: string;
  page: number;
  size: number;
  status: '' | ExecutionStatus;
  taskInstance: string;
  taskName: string;
  triggerType: '' | TriggerType;
}>({
  dateRange: [],
  keyword: '',
  page: 1,
  size: 20,
  status: '',
  taskInstance: '',
  taskName: '',
  triggerType: '',
});

const detailVisible = ref(false);
const detailLoading = ref(false);
const detailLog = ref<ExecutionLog | null>(null);

const columns: PrimaryTableCol[] = [
  { colKey: 'taskName', minWidth: 160, title: '任务蓝图' },
  { colKey: 'taskInstance', minWidth: 165, title: '任务实例' },
  { colKey: 'status', title: '执行状态', width: 105 },
  { colKey: 'triggerType', title: '触发方式', width: 100 },
  { colKey: 'pickedBy', ellipsis: true, title: '执行节点', width: 145 },
  { colKey: 'startTime', title: '开始时间', width: 175 },
  { colKey: 'durationMs', title: '耗时', width: 95 },
  {
    colKey: 'exceptionMessage',
    ellipsis: true,
    minWidth: 200,
    title: '异常摘要',
  },
  { colKey: 'actions', fixed: 'right', title: '操作', width: 90 },
];

async function loadLogs() {
  loading.value = true;
  try {
    const startFrom = filters.dateRange[0]
      ? dayjs(filters.dateRange[0]).toISOString()
      : undefined;
    const startTo = filters.dateRange[1]
      ? dayjs(filters.dateRange[1]).toISOString()
      : undefined;

    const res = await queryLogsApi({
      keyword: filters.keyword.trim() || undefined,
      page: filters.page,
      size: filters.size,
      startFrom,
      startTo,
      status: filters.status || undefined,
      taskInstance: filters.taskInstance.trim() || undefined,
      taskName: filters.taskName || undefined,
      triggerType: filters.triggerType || undefined,
    });
    records.value = res.records;
    total.value = res.total;
  } finally {
    loading.value = false;
  }
}

function handleSearch() {
  filters.page = 1;
  void loadLogs();
}

function handleReset() {
  lastQueryTaskName = '';
  lastQueryTaskInstance = '';
  if (route.query.taskName || route.query.taskInstance) {
    void router.replace({ path: currentPagePath });
  }
  filters.taskName = '';
  filters.taskInstance = '';
  filters.status = '';
  filters.triggerType = '';
  filters.keyword = '';
  filters.dateRange = [];
  filters.page = 1;
  void loadLogs();
}

function handlePageChange(pageInfo: PageInfo) {
  filters.page = pageInfo.current;
  filters.size = pageInfo.pageSize;
  void loadLogs();
}

async function openDetail(row: ExecutionLog) {
  detailVisible.value = true;
  detailLoading.value = true;
  detailLog.value = row;
  try {
    detailLog.value = await fetchLogDetailApi(row.id);
  } finally {
    detailLoading.value = false;
  }
}

async function copyText(text: string) {
  try {
    await navigator.clipboard.writeText(text);
    void message.success('已复制到剪贴板');
  } catch {
    void message.warning('复制失败，请手动选中复制');
  }
}

let initialized = false;
let isActive = false;
let lastQueryTaskName = '';
let lastQueryTaskInstance = '';

function syncRouteQuery() {
  const nextTaskName =
    typeof route.query.taskName === 'string' ? route.query.taskName : '';
  const nextTaskInstance =
    typeof route.query.taskInstance === 'string'
      ? route.query.taskInstance
      : '';

  if (nextTaskName || nextTaskInstance) {
    if (
      filters.taskName !== nextTaskName ||
      filters.taskInstance !== nextTaskInstance
    ) {
      filters.taskName = nextTaskName;
      filters.taskInstance = nextTaskInstance;
      filters.page = 1;
    }
    lastQueryTaskName = nextTaskName;
    lastQueryTaskInstance = nextTaskInstance;
    return;
  }

  if (lastQueryTaskName || lastQueryTaskInstance) {
    filters.taskName = '';
    filters.taskInstance = '';
    filters.page = 1;
    lastQueryTaskName = '';
    lastQueryTaskInstance = '';
  }
}

watch(
  () => [route.query.taskName, route.query.taskInstance],
  () => {
    if (!initialized || !isActive || route.path !== currentPagePath) return;
    const prevKey = `${filters.taskName}|${filters.taskInstance}`;
    syncRouteQuery();
    if (`${filters.taskName}|${filters.taskInstance}` !== prevKey) {
      void loadLogs();
    }
  },
);

onMounted(async () => {
  isActive = true;
  syncRouteQuery();
  const [bpRes] = await Promise.all([
    fetchBlueprintsApi(true),
    loadLogs(),
  ]);
  blueprints.value = bpRes;
  initialized = true;
});

onActivated(() => {
  isActive = true;
  if (!initialized) return;
  syncRouteQuery();
  void loadLogs();
});

onDeactivated(() => {
  isActive = false;
});
</script>

<template>
  <Page
    description="全量记录每次任务调度的执行节点、入参快照、耗时与完整异常堆栈"
    title="调度日志"
  >
    <template #extra>
      <TButton :loading="loading" theme="primary" @click="loadLogs">
        刷新日志
      </TButton>
    </template>

    <TCard :bordered="true">
      <div class="mb-4 flex flex-wrap items-center gap-3">
        <TSelect
          v-model="filters.taskName"
          class="w-56"
          clearable
          filterable
          placeholder="任务蓝图（支持搜索）"
          @change="handleSearch"
        >
          <TOption
            v-for="bp in blueprints"
            :key="bp.taskName"
            :label="`${bp.displayName} (${bp.taskName})`"
            :value="bp.taskName"
          />
        </TSelect>
        <TInput
          v-model="filters.taskInstance"
          class="w-44"
          clearable
          placeholder="实例 ID"
          @enter="handleSearch"
        />
        <TSelect
          v-model="filters.status"
          class="w-32"
          clearable
          placeholder="执行状态"
          @change="handleSearch"
        >
          <TOption label="执行成功" value="SUCCESS" />
          <TOption label="执行失败" value="FAILED" />
          <TOption label="心跳超时" value="DEAD" />
        </TSelect>
        <TSelect
          v-model="filters.triggerType"
          class="w-32"
          clearable
          placeholder="触发方式"
          @change="handleSearch"
        >
          <TOption label="定时调度" value="SCHEDULED" />
          <TOption label="手动触发" value="MANUAL" />
        </TSelect>
        <TDateRangePicker
          v-model="filters.dateRange"
          clearable
          enable-time-picker
          format="YYYY-MM-DD HH:mm:ss"
          placeholder="选择开始时间范围"
        />
        <TInput
          v-model="filters.keyword"
          class="w-48"
          clearable
          placeholder="关键字 / 异常信息"
          @enter="handleSearch"
        />
        <TSpace size="small">
          <TButton theme="primary" @click="handleSearch">查询</TButton>
          <TButton theme="default" variant="outline" @click="handleReset">
            重置
          </TButton>
        </TSpace>
      </div>

      <TTable
        :columns="columns"
        :data="records"
        :loading="loading"
        :pagination="{
          current: filters.page,
          pageSize: filters.size,
          total,
          showJumper: true,
        }"
        empty="暂无匹配的调度执行日志"
        hover
        row-key="id"
        size="medium"
        @page-change="handlePageChange"
      >
        <template #taskInstance="{ row }">
          <div class="font-medium">{{ row.displayName || row.taskInstance }}</div>
          <div
            v-if="row.displayName && row.displayName !== row.taskInstance"
            class="font-mono text-xs text-gray-400"
          >
            {{ row.taskInstance }}
          </div>
        </template>

        <template #status="{ row }">
          <TTag
            :theme="getExecutionStatusMeta(row.status).theme"
            size="small"
            variant="light"
          >
            {{ getExecutionStatusMeta(row.status).label }}
          </TTag>
        </template>

        <template #triggerType="{ row }">
          <TTag
            :theme="row.triggerType === 'MANUAL' ? 'warning' : 'default'"
            size="small"
            variant="outline"
          >
            {{ getTriggerTypeLabel(row.triggerType) }}
          </TTag>
        </template>

        <template #startTime="{ row }">
          {{ formatDateTime(row.startTime) }}
        </template>

        <template #durationMs="{ row }">
          {{ formatDuration(row.durationMs) }}
        </template>

        <template #actions="{ row }">
          <TButton
            size="small"
            theme="primary"
            variant="text"
            @click="openDetail(row)"
          >
            详情
          </TButton>
        </template>
      </TTable>
    </TCard>

    <TDrawer
      v-model:visible="detailVisible"
      :footer="false"
      header="调度执行日志详情"
      size="680px"
    >
      <TLoading :loading="detailLoading">
        <div v-if="detailLog" class="space-y-4 text-sm">
          <div
            class="grid grid-cols-2 gap-3 rounded-md bg-gray-50 p-3.5 dark:bg-gray-800/60"
          >
            <div>
              <span class="text-gray-400">日志流水号：</span>
              <span class="font-mono text-xs">{{ detailLog.id }}</span>
            </div>
            <div>
              <span class="text-gray-400">执行状态：</span>
              <TTag
                :theme="getExecutionStatusMeta(detailLog.status).theme"
                size="small"
                variant="light"
              >
                {{ getExecutionStatusMeta(detailLog.status).label }}
              </TTag>
            </div>
            <div>
              <span class="text-gray-400">任务蓝图：</span>
              <span class="font-medium">{{ detailLog.taskName }}</span>
            </div>
            <div>
              <span class="text-gray-400">任务实例：</span>
              <span class="font-medium">{{ detailLog.taskInstance }}</span>
            </div>
            <div>
              <span class="text-gray-400">触发方式：</span>
              <span>{{ getTriggerTypeLabel(detailLog.triggerType) }}</span>
            </div>
            <div>
              <span class="text-gray-400">执行节点：</span>
              <span class="font-mono text-xs">
                {{ detailLog.pickedBy || '-' }}
              </span>
            </div>
            <div>
              <span class="text-gray-400">计划触发时间：</span>
              <span>{{ formatDateTime(detailLog.executionTime) }}</span>
            </div>
            <div>
              <span class="text-gray-400">执行耗时：</span>
              <span class="font-medium">
                {{ formatDuration(detailLog.durationMs) }}
              </span>
            </div>
            <div>
              <span class="text-gray-400">实际开始时间：</span>
              <span>{{ formatDateTime(detailLog.startTime) }}</span>
            </div>
            <div>
              <span class="text-gray-400">实际结束时间：</span>
              <span>{{ formatDateTime(detailLog.endTime) }}</span>
            </div>
          </div>

          <div>
            <div class="mb-1.5 flex items-center justify-between">
              <span class="font-medium">任务入参快照</span>
              <TButton
                v-if="detailLog.taskParams"
                size="small"
                theme="primary"
                variant="text"
                @click="copyText(prettyFormatJson(detailLog.taskParams))"
              >
                复制参数
              </TButton>
            </div>
            <pre
              v-if="detailLog.taskParams"
              class="max-h-48 overflow-auto rounded bg-gray-900 p-3 text-xs text-gray-100"
            >{{ prettyFormatJson(detailLog.taskParams) }}</pre>
            <div v-else class="text-xs text-gray-400">无入参</div>
          </div>

          <div v-if="detailLog.exceptionClass || detailLog.exceptionMessage">
            <div class="mb-1.5 font-medium text-red-500">异常摘要</div>
            <div
              class="rounded border border-red-200 bg-red-50 p-3 text-xs text-red-700 dark:border-red-900 dark:bg-red-950/40 dark:text-red-300"
            >
              <div
                v-if="detailLog.exceptionClass"
                class="font-mono font-semibold"
              >
                {{ detailLog.exceptionClass }}
              </div>
              <div class="mt-1">{{ detailLog.exceptionMessage }}</div>
            </div>
          </div>

          <div v-if="detailLog.exceptionStacktrace">
            <div class="mb-1.5 flex items-center justify-between">
              <span class="font-medium">完整异常堆栈</span>
              <TButton
                size="small"
                theme="primary"
                variant="text"
                @click="copyText(detailLog.exceptionStacktrace)"
              >
                复制堆栈
              </TButton>
            </div>
            <pre
              class="max-h-96 overflow-auto rounded bg-gray-900 p-3 text-xs leading-relaxed text-red-200"
            >{{ detailLog.exceptionStacktrace }}</pre>
          </div>
        </div>
      </TLoading>
    </TDrawer>
  </Page>
</template>
