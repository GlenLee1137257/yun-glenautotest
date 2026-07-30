<script lang="ts" setup>
import { ref, computed, watch } from 'vue'
import { Button, Input, message, Modal, Spin, Table } from 'ant-design-vue'

export interface AiStep {
  num: number
  name?: string
  operationType: string
  locationType?: string
  locationExpress?: string
  targetLocationType?: string
  targetLocationExpress?: string
  value?: string
  expectKey?: string
  expectValue?: string
  description?: string
  isScreenshot?: boolean
  isContinue?: boolean
}

/** AI 确认时回传的用例元信息 + 步骤 */
export interface AiGenerateConfirmPayload {
  steps: AiStep[]
  caseName?: string
  caseDescription?: string
  prompt?: string
  /** Playwright：确认后覆盖现有步骤；Selenium 可不传 */
  importMode?: 'append' | 'replace'
}

const props = withDefaults(
  defineProps<{
    visible: boolean
    /** selenium=旧UI用例；playwright=AI用例管理 */
    mode?: 'selenium' | 'playwright'
    /** 用例已保存的 AI 原始描述，打开弹窗时预填 */
    initialPrompt?: string
  }>(),
  {
    mode: 'selenium',
    initialPrompt: '',
  },
)

const emit = defineEmits<{
  'update:visible': [value: boolean]
  confirm: [payload: AiGenerateConfirmPayload]
}>()

const prompt = ref('')
const loading = ref(false)
const generatedSteps = ref<AiStep[]>([])
const generatedCaseName = ref('')
const generatedCaseDescription = ref('')

watch(
  () => props.visible,
  (open) => {
    if (open) {
      prompt.value = (props.initialPrompt || '').trim()
      generatedSteps.value = []
      generatedCaseName.value = ''
      generatedCaseDescription.value = ''
      loading.value = false
    } else {
      reset()
    }
  },
)

const dialogTitle = computed(() => 'AI 智能生成 UI 步骤')

const columns = [
  { title: '#', dataIndex: 'num', width: 50, key: 'num' },
  { title: '步骤名', dataIndex: 'name', width: 140, key: 'name' },
  { title: '操作类型', dataIndex: 'operationType', width: 180, key: 'operationType' },
  { title: '定位方式', dataIndex: 'locationType', width: 120, key: 'locationType' },
  { title: '定位表达式', dataIndex: 'locationExpress', key: 'locationExpress', ellipsis: true },
  { title: '值', dataIndex: 'value', width: 120, key: 'value', ellipsis: true },
]

function normalizeSteps(raw: unknown): AiStep[] {
  const list = Array.isArray(raw) ? raw : []
  return list.map((step: any, index: number) => ({
    ...step,
    num: step.num || index + 1,
    isScreenshot: step.isScreenshot ?? false,
    isContinue: step.isContinue ?? true,
  }))
}

function deriveMetaFromPrompt(text: string) {
  const oneLine = text.trim().replace(/\s+/g, ' ')
  return {
    caseName: oneLine.length > 30 ? oneLine.slice(0, 30) : oneLine || 'AI生成用例',
    caseDescription: oneLine.length > 200 ? oneLine.slice(0, 200) : oneLine || '由 AI 根据自然语言描述自动生成',
  }
}

function parseGenerateResponse(mode: string, data: any, userPrompt: string) {
  const payload = data?.data
  const fallback = deriveMetaFromPrompt(userPrompt)

  if (mode === 'playwright') {
    let stepsRaw: unknown = []
    let caseName = fallback.caseName
    let caseDescription = fallback.caseDescription

    if (Array.isArray(payload)) {
      stepsRaw = payload
    } else if (payload && typeof payload === 'object') {
      stepsRaw = Array.isArray(payload.steps) ? payload.steps : []
      const name = typeof payload.caseName === 'string' ? payload.caseName.trim() : ''
      const desc = typeof payload.caseDescription === 'string' ? payload.caseDescription.trim() : ''
      if (name && name !== '默认名称') caseName = name
      if (desc && desc !== '无描述') caseDescription = desc
    }

    return {
      steps: normalizeSteps(stepsRaw),
      caseName,
      caseDescription,
    }
  }

  return {
    steps: normalizeSteps(Array.isArray(payload) ? payload : payload?.steps),
    caseName: '',
    caseDescription: '',
  }
}

const generate = async () => {
  if (!prompt.value.trim()) {
    message.warning('请输入测试步骤描述')
    return
  }
  loading.value = true
  try {
    const globalConfigStore = useGlobalConfigStore()
    const apiPath =
      props.mode === 'playwright'
        ? '/engine-service/api/v1/ai/generate-ui-ai-steps'
        : '/engine-service/api/v1/ai/generate-ui-steps'
    const headers: Record<string, string> = {
      'Content-Type': 'application/json',
    }
    if (globalConfigStore.isLogin && globalConfigStore.loginToken) {
      headers.satoken = globalConfigStore.loginToken
    }
    const res = await fetch(apiPath, {
      method: 'POST',
      headers,
      body: JSON.stringify({ prompt: prompt.value }),
    })
    const data = await res.json()
    if (data.code === 0 && data.data != null) {
      const parsed = parseGenerateResponse(props.mode, data, prompt.value)
      generatedSteps.value = parsed.steps
      generatedCaseName.value = parsed.caseName
      generatedCaseDescription.value = parsed.caseDescription
      if (parsed.steps.length === 0) {
        message.warning('AI 未返回有效步骤，请调整描述后重试')
      } else {
        message.success(`AI 生成了 ${parsed.steps.length} 个步骤`)
      }
    } else {
      message.error(data.msg || 'AI 生成失败')
    }
  } catch (e: any) {
    message.error('AI 服务调用失败: ' + (e.message || '网络错误'))
  } finally {
    loading.value = false
  }
}

const handleConfirm = () => {
  if (generatedSteps.value.length === 0) {
    message.warning('请先生成步骤')
    return
  }
  emit('confirm', {
    steps: generatedSteps.value,
    caseName: generatedCaseName.value || undefined,
    caseDescription: generatedCaseDescription.value || undefined,
    prompt: prompt.value.trim() || undefined,
    // Playwright：确认即用本次结果覆盖用例步骤与 prompt
    importMode: props.mode === 'playwright' ? 'replace' : undefined,
  })
  reset()
  emit('update:visible', false)
}

const handleCancel = () => {
  reset()
  emit('update:visible', false)
}

const reset = () => {
  prompt.value = ''
  generatedSteps.value = []
  generatedCaseName.value = ''
  generatedCaseDescription.value = ''
}
</script>

<template>
  <Modal
    :open="visible"
    :title="dialogTitle"
    width="900px"
    :footer="null"
    @cancel="handleCancel"
  >
    <div
      v-if="mode === 'playwright'"
      style="margin-bottom: 8px; color: #8c8c8c; font-size: 12px; line-height: 1.5"
    >
      打开时预填上次保存的描述，可直接在原文上修改后生成；确认后将覆盖用例中的步骤与 AI 描述。
    </div>
    <div style="display: flex; gap: 8px; margin-bottom: 16px">
      <Input.TextArea
        v-model:value="prompt"
        placeholder="请用自然语言描述测试步骤，例如：&#10;&#10;步骤：&#10;1. 打开登录页并输入用户名 admin 密码 admin23 点击登录&#10;2. 验证跳转到首页&#10;3. 点击商品列表，加购第一个商品&#10;4. 进入购物车，点击结算"
        :rows="16"
        style="flex: 1"
      />
    </div>
    <Button type="primary" :loading="loading" @click="generate" style="margin-bottom: 16px">
      🪄 AI 生成步骤
    </Button>

    <Spin :spinning="loading" tip="正在调用 AI 生成测试步骤...">
      <div
        v-if="mode === 'playwright' && generatedSteps.length > 0 && (generatedCaseName || generatedCaseDescription)"
        style="margin-bottom: 12px; padding: 8px 12px; background: #fafafa; border-radius: 6px"
      >
        <div v-if="generatedCaseName"><strong>用例名称：</strong>{{ generatedCaseName }}</div>
        <div v-if="generatedCaseDescription" style="margin-top: 4px">
          <strong>用例描述：</strong>{{ generatedCaseDescription }}
        </div>
      </div>

      <Table
        v-if="generatedSteps.length > 0"
        :columns="columns"
        :data-source="generatedSteps"
        :pagination="false"
        row-key="num"
        size="small"
        :scroll="{ y: 560 }"
      />

      <div v-if="generatedSteps.length > 0" style="margin-top: 16px; text-align: right">
        <Button @click="handleCancel" style="margin-right: 8px">取消</Button>
        <Button type="primary" @click="handleConfirm">
          确认并填充到用例（{{ generatedSteps.length }} 步）
        </Button>
      </div>
    </Spin>
  </Modal>
</template>
