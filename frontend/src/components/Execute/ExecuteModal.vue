<script lang="ts" setup generic="T extends ExexecuteList">
import { Button, Modal, Table } from 'ant-design-vue'
import { type AfterFetchContext, objectOmit } from '@vueuse/core'
import { LoadingOutlined } from '@ant-design/icons-vue'
import type { IBasic } from '~/types/apis/basic'
import type {
  ExexecuteList,
  IExexute,
  IExexuteList,
} from '~/types/apis/execute'
import type { ColumnsType } from 'ant-design-vue/es/table'

const props = withDefaults(
  defineProps<{
    baseName: string
    expandColumnsAfter?: ColumnsType<any>
    expandColumnsBefore?: ColumnsType<any>
  }>(),
  {
    expandColumnsAfter: () => [],
    expandColumnsBefore: () => [],
  },
)
const { baseName, expandColumnsBefore, expandColumnsAfter } = toRefs(props)
const executeId = defineModel<number>('executeId', { required: true })
const visibleModel = defineModel<boolean>('visibleModel', { required: true })

/** Playwright AI 用例展示录屏回放 */
const enableVideoPlayback = computed(() => baseName.value === 'ui_ai')

const playbackVideoSrc = ref('')

const executeUrl = computed(
  () => `/engine-service/api/v1/${baseName.value}_case/execute?id=${executeId.value}`,
)

const {
  data: executeInfo,
  execute: fetchGetExecuteInfo,
  isFetching: loadingWithFetchExexuteInfo,
} = useCustomFetch<IExexute<T>>(executeUrl, {
  immediate: false,
  initialData: [],
  afterFetch(ctx: AfterFetchContext<IBasic<IExexute<T>>>) {
    if (ctx.data && ctx.data.code === 0) {
      return {
        data: ctx.data.data,
        response: ctx.response,
      }
    }
    return ctx
  },
})

async function resolvePlaybackVideo(rawUrl?: string | null) {
  if (!rawUrl) {
    playbackVideoSrc.value = ''
    return
  }
  const globalConfigStore = useGlobalConfigStore()
  const token = globalConfigStore.loginToken || ''
  playbackVideoSrc.value =
    `/engine-service/api/v1/file/stream?fileUrl=${encodeURIComponent(rawUrl)}&satoken=${encodeURIComponent(token)}`
}

const modalDetails = reactive({
  title: '',
  content: '',
  visible: false,
})

const columns = ref<ColumnsType<any>>([
  {
    key: 'executeState',
    dataIndex: 'executeState',
    title: '执行结果',
    align: 'center',
    width: 100,
  },
  ...expandColumnsBefore.value,
  {
    key: 'assertionState',
    dataIndex: 'assertionState',
    title: '断言结果',
    align: 'center',
    width: 100,
  },
  {
    key: 'exceptionMsg',
    dataIndex: 'exceptionMsg',
    title: '异常信息',
    align: 'center',
    width: 100,
  },
  {
    key: 'expendTime',
    dataIndex: 'expendTime',
    title: '耗时',
    align: 'center',
    width: 80,
  },
  ...expandColumnsAfter.value,
])
const dataSource = computed<(Omit<IExexuteList<T>, 'step'> & T)[]>(() => {
  if (!executeInfo.value?.list || executeInfo.value.list.length <= 0) return []

  const list = executeInfo.value.list

  return list.map((item: any) => {
    const step = item.step || item.apiCaseStep || item.uiCaseStep || item.uiAiCaseStep
    return {
      ...objectOmit(item, ['step', 'apiCaseStep', 'uiCaseStep', 'uiAiCaseStep']),
      ...step,
    }
  })
})

watchImmediate(executeId, async () => {
  if (executeId.value === -1) return
  playbackVideoSrc.value = ''
  try {
    await fetchGetExecuteInfo()
  } finally {
    if (enableVideoPlayback.value) {
      const fromResult = (executeInfo.value as any)?.videoUrl as string | undefined
      await resolvePlaybackVideo(fromResult)
    }
  }
})

function handleModalCancel() {
  playbackVideoSrc.value = ''
  executeId.value = -1
  visibleModel.value = false
}

function setModalDetails(title: string, content: string) {
  modalDetails.title = title
  modalDetails.content = content
  modalDetails.visible = true
}

function handleModalDetailsCancel() {
  modalDetails.title = ''
  modalDetails.content = ''
  modalDetails.visible = false
}

defineExpose({
  setModalDetails,
})

function getModalContainer() {
  return document.body
}
</script>

<template>
  <div>
    <Modal
      v-model:open="modalDetails.visible"
      :title="modalDetails.title"
      width="50%"
      :z-index="1200"
      :get-container="getModalContainer"
      destroy-on-close
      @ok="handleModalDetailsCancel"
      @cancel="handleModalDetailsCancel"
    >
      <pre style="white-space: pre-wrap; word-break: break-all">{{ modalDetails.content }}</pre>
    </Modal>
    <Modal
      v-model:open="visibleModel"
      :footer="null"
      title="执行结果"
      width="90%"
      :z-index="1100"
      :get-container="getModalContainer"
      wrap-class-name="execute-result-modal"
      destroy-on-close
      @cancel="handleModalCancel"
    >
      <div class="execute-result-body">
        <div
          v-if="loadingWithFetchExexuteInfo"
          flex="~ items-center justify-center"
          text="20"
        >
          <LoadingOutlined />
        </div>

        <template v-if="!loadingWithFetchExexuteInfo">
          <ExecuteResult :model-value="executeInfo" :base-name="baseName" />

          <div v-if="enableVideoPlayback" class="video-playback-panel">
            <div class="video-playback-title">执行录屏回放</div>
            <video
              v-if="playbackVideoSrc"
              class="video-playback-player"
              :src="playbackVideoSrc"
              controls
              playsinline
            />
            <div v-else class="video-playback-empty">
              暂无录屏（可能上传失败，请查看引擎日志或重试执行）
            </div>
          </div>

          <Table
            :pagination="false"
            :loading="loadingWithFetchExexuteInfo"
            :columns="columns"
            :data-source="dataSource"
            :scroll="{ x: 1400, y: 360 }"
            size="small"
            row-key="num"
          >
            <template #bodyCell="{ column, record, index, text, value }">
              <template
                v-if="
                  ['executeState', 'assertionState'].includes(
                    column.key?.toString() ?? '',
                  )
                "
              >
                <ExecuteState :model-value="record[column.key!]" />
              </template>

              <template v-else-if="column.key === 'exceptionMsg'">
                <span v-if="record[column.key!] == null">无</span>
                <div v-else>
                  <Button
                    type="primary"
                    size="small"
                    @click="
                      setModalDetails(
                        column.title as string,
                        record[column.key].toString(),
                      )
                    "
                  >
                    查看详情
                  </Button>
                </div>
              </template>

              <template v-else-if="column.key === 'expendTime'">
                <div>{{ record[column.key!] ?? 0 }}ms</div>
              </template>

              <template v-else-if="value">
                <p truncate :title="String(value)">{{ value }}</p>
              </template>

              <template v-else-if="value == null || value === ''"> - </template>

              <slot
                name="bodyCell"
                :column="column"
                :record="record"
                :text="text"
                :index="index"
                :value="value"
              />
            </template>
          </Table>
        </template>
      </div>
    </Modal>
  </div>
</template>

<style>
.execute-result-modal .ant-modal {
  max-width: 1400px;
  top: 40px;
  padding-bottom: 0;
}
.execute-result-modal .ant-modal-content {
  overflow: hidden;
}
.execute-result-modal .ant-modal-body {
  overflow: auto;
  max-height: calc(100vh - 160px);
}
.execute-result-body {
  position: relative;
  z-index: 1;
  background: #fff;
}
.video-playback-panel {
  margin: 0 0 16px;
  border: 1px solid #f0f0f0;
  border-radius: 8px;
  overflow: hidden;
  background: #111827;
}
.video-playback-title {
  padding: 10px 14px;
  color: #e5e7eb;
  font-size: 13px;
  background: #1f2937;
}
.video-playback-player {
  display: block;
  width: 100%;
  max-height: 420px;
  background: #000;
}
.video-playback-empty {
  padding: 28px 16px;
  text-align: center;
  color: #94a3b8;
  background: #0b1220;
  font-size: 13px;
}
</style>
