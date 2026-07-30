<script lang="ts" setup>
import { Button, Modal, Table, Tooltip, Empty } from 'ant-design-vue'
import dayjs from 'dayjs'
import JsonEditorVue from 'json-editor-vue'
import type { IBasicWithPage } from '~/types/apis/basic'
import type { AfterFetchContext } from '@vueuse/core'
import type { ColumnsType } from 'ant-design-vue/es/table'
import type { IReport, IReportDetails } from '~/types/apis/report'

defineProps<{
  columns: ColumnsType
}>()

const route = useRoute()

/** 从路由路径推断报告类型（飞书外链常只有 id，没有 type） */
function resolveReportTypeFromRoute(): string {
  const path = route.path || ''
  if (path.includes('/report/ui')) {
    return 'UI'
  }
  if (path.includes('/report/interface')) {
    return 'API'
  }
  if (path.includes('/report/stress')) {
    return 'STRESS'
  }
  const queryType = route.query.type
  if (typeof queryType === 'string' && queryType) {
    return queryType.toUpperCase()
  }
  return 'UI'
}

const pageConfig = reactive<{
  page: number
  size: number
  reportId: number | undefined
  type: string
  totalSize: number
}>({
  page: 1,
  size: 8,
  reportId: undefined,
  type: resolveReportTypeFromRoute(),
  totalSize: 0,
})

const router = useRouter()
const modalOpen = ref<boolean>()
const modalContent = ref<Record<string, any>>({})

const screenshotModalOpen = ref<boolean>()
const screenshotPreviewSrc = ref('')

const reportInfo = ref<IReport | null>(null)
const playbackVideoSrc = ref('')

function toFileStreamSrc(fileUrl: string) {
  const globalConfigStore = useGlobalConfigStore()
  const token = globalConfigStore.loginToken || ''
  return `/engine-service/api/v1/file/stream?fileUrl=${encodeURIComponent(fileUrl)}&satoken=${encodeURIComponent(token)}`
}

function openScreenshot(fileUrl: string) {
  if (!fileUrl) {
    screenshotPreviewSrc.value = ''
    return
  }
  screenshotPreviewSrc.value = toFileStreamSrc(fileUrl)
  screenshotModalOpen.value = true
}

const {
  post,
  data: dataSource,
  isFetching,
} = useCustomFetch<IReportDetails[]>(
  '/data-service/api/v1/report_detail/page',
  {
    immediate: false,
    initialData: [],
    afterFetch: (ctx: AfterFetchContext<IBasicWithPage<IReportDetails>>) => {
      if (ctx.data && ctx.data.code === 0) {
        pageConfig.totalSize = ctx.data.data.total_record
        return {
          data: ctx.data.data.current_data,
          response: ctx.response,
        }
      }
      return {
        data: [],
        response: ctx.response,
      }
    },
  },
)

const { post: postReportPage } = useCustomFetch<IReport[]>(
  '/data-service/api/v1/report/page',
  {
    immediate: false,
    afterFetch: (ctx: AfterFetchContext<IBasicWithPage<IReport>>) => {
      if (ctx.data && ctx.data.code === 0) {
        const list = ctx.data.data.current_data || []
        reportInfo.value = list[0] || null
        const videoUrl = reportInfo.value?.videoUrl
        playbackVideoSrc.value = videoUrl ? toFileStreamSrc(videoUrl) : ''
        return { data: list, response: ctx.response }
      }
      reportInfo.value = null
      playbackVideoSrc.value = ''
      return { data: [], response: ctx.response }
    },
  },
)

async function reFetch() {
  await nextTick()
  post(toRaw(pageConfig)).execute()
}

async function fetchReportHeader() {
  if (!pageConfig.reportId) return
  await postReportPage({
    page: 1,
    size: 1,
    reportId: pageConfig.reportId,
    type: pageConfig.type,
  }).execute()
}

onMounted(async () => {
  if (route.query.id) {
    pageConfig.reportId = Number(route.query.id)
  }
  const queryType = route.query.type
  pageConfig.type =
    typeof queryType === 'string' && queryType
      ? queryType.toUpperCase()
      : resolveReportTypeFromRoute()
  await fetchReportHeader()
  reFetch()
})
</script>

<template>
  <div>
    <Button float-right mb-6 @click="router.back()">返回</Button>

    <Modal v-model:open="modalOpen" :footer="null" width="80%">
      <JsonEditorVue v-model="modalContent" read-only />
    </Modal>

    <Modal v-model:open="screenshotModalOpen" :footer="null" width="50%">
      <div b="~ solid #333" my-8 w-full rounded>
        <a v-if="screenshotPreviewSrc" :href="screenshotPreviewSrc" target="_blank">
          <img :src="screenshotPreviewSrc" w-full />
        </a>
        <div v-else style="padding: 24px; text-align: center; color: #999">暂无截图</div>
      </div>
    </Modal>

    <div v-if="pageConfig.type === 'UI' && playbackVideoSrc" class="report-video-panel">
      <div class="report-video-title">执行录屏回放</div>
      <video
        class="report-video-player"
        :src="playbackVideoSrc"
        controls
        playsinline
      />
    </div>

    <Empty
      v-if="!isFetching && (!dataSource || dataSource.length === 0)"
      description="暂无步骤明细（若报告仍显示执行中，请重新执行用例生成报告）"
      style="margin: 48px 0"
    />

    <Table
      v-else
      :loading="isFetching"
      :columns="columns"
      :data-source="dataSource!"
      :scroll="{ x: 1500 }"
      :pagination="{
        showLessItems: true,
        current: pageConfig.page,
        pageSize: pageConfig.size,
        total: pageConfig.totalSize,
        onChange(page, pageSize) {
          pageConfig.page = page
          pageConfig.size = pageSize
          reFetch()
        },
      }"
    >
      <template #bodyCell="{ column, record, value }">
        <slot :column="column" :record="record" />

        <template
          v-if="['gmtCreate', 'gmtModified'].includes(column.key!.toString())"
        >
          <Tooltip
            :title="dayjs(record[column.key as string]).format('YYYY-MM-DD - HH:mm:ss')"
            placement="topLeft"
          >
            <span style="cursor: pointer">
              {{
                dayjs(record[column.key as string]).format('YYYY-MM-DD - HH:mm:ss')
              }}
            </span>
          </Tooltip>
        </template>

        <template v-else-if="column.key?.toString() === 'checkDetails'">
          <Button
            type="primary"
            size="small"
            @click="
              () => {
                modalOpen = true
                modalContent = record
              }
            "
          >
            查看详情
          </Button>
        </template>

        <template
          v-else-if="
            column.key === 'isContinue' || column.key === 'isScreenshot'
          "
        >
          <Tooltip :title="value ? '是' : '否'" placement="topLeft">
            <span style="cursor: pointer">{{ value ? '是' : '否' }}</span>
          </Tooltip>
        </template>

        <template v-else-if="column.key === 'screenshotUrl'">
          <Button
            v-if="value"
            type="primary"
            size="small"
            @click="openScreenshot(String(value))"
          >
            查看
          </Button>
          <span v-else> - </span>
        </template>

        <template v-else-if="typeof value === 'boolean'">
          <Tooltip :title="value ? '成功' : '失败'" placement="topLeft">
            <div font-bold style="cursor: pointer">
              <ExecuteState :model-value="value" />
            </div>
          </Tooltip>
        </template>

        <template v-else-if="column.key === 'exceptionMsg'">
          <span v-if="!value || value === ''">正常</span>
          <Tooltip v-else :title="String(value)" placement="topLeft">
            <p truncate style="cursor: pointer; margin: 0">{{ value }}</p>
          </Tooltip>
        </template>

        <template v-else-if="column.key === 'expendTime' || column.key === 'expandTime'">
          <Tooltip
            v-if="value && value > 0"
            :title="`${value}ms (${(value / 1000).toFixed(2)}s)`"
            placement="topLeft"
          >
            <span style="cursor: pointer">
              {{ value >= 1000 ? `${(value / 1000).toFixed(2)}s` : `${value}ms` }}
            </span>
          </Tooltip>
          <span v-else> - </span>
        </template>

        <template v-else-if="value && value !== ''">
          <Tooltip :title="String(value)" placement="topLeft">
            <p truncate style="cursor: pointer; margin: 0">{{ value }}</p>
          </Tooltip>
        </template>

        <template v-else-if="value == null || value === ''"> - </template>
      </template>
    </Table>
  </div>
</template>

<style scoped>
.report-video-panel {
  margin: 0 0 16px;
  clear: both;
  border: 1px solid #f0f0f0;
  border-radius: 8px;
  overflow: hidden;
  background: #111827;
}
.report-video-title {
  padding: 10px 14px;
  color: #e5e7eb;
  font-size: 13px;
  background: #1f2937;
}
.report-video-player {
  display: block;
  width: 100%;
  max-height: 420px;
  background: #000;
}
</style>
