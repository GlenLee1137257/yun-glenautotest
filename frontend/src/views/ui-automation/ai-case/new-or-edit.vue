<script lang="ts" setup>
import { computed, nextTick, onMounted, ref, watch } from 'vue'
import {
  Button,
  Cascader,
  Form,
  Input,
  InputNumber,
  Modal,
  Select,
  Switch,
  Table,
  message,
} from 'ant-design-vue'
import type { CascaderProps } from 'ant-design-vue/es/vc-cascader'
import type { ColumnsType } from 'ant-design-vue/es/table'
import type { AfterFetchContext } from '@vueuse/core'
import type { AiGenerateConfirmPayload, AiStep } from '~/components/AiGenerateDialog.vue'
import AiGenerateDialog from '~/components/AiGenerateDialog.vue'
import CodegenImportDialog from '~/components/CodegenImportDialog.vue'
import type { IBasic } from '~/types/apis/basic'
import type { IUIPwElement } from '~/types/apis/ui-pw-element'
import {
  PLAYWRIGHT_BROWSER_OPTIONS,
  PLAYWRIGHT_LOCATION_OPTIONS,
  PLAYWRIGHT_OPERATION_FIELDS,
  PLAYWRIGHT_OPERATION_OPTIONS,
  defaultWithIUIAiCase,
  defaultWithIUIAiCaseStep,
  defaultWithIUIAiConstantSelectOptions,
} from '~/types/apis/ui-ai-case'
import { normalizeStepLocators } from '~/utils/playwright-locator'

const PLACEHOLDER_NAMES = new Set(['', '默认名称'])
const PLACEHOLDER_DESCRIPTIONS = new Set(['', '无描述'])

const aiDialogVisible = ref(false)
const codegenDialogVisible = ref(false)
const aiDialogInitialPrompt = ref('')
const stepsComponentRef = ref<any>(null)
const currentSelectedOptions = ref<string[]>([])
const globalConfigStore = useGlobalConfigStore()

// 元素库选择
const elementSelectModalVisible = ref(false)
const currentLocationField = ref<'locationExpress' | 'targetLocationExpress' | ''>('')
const currentEditingStep = ref<Record<string, any> | null>(null)
const elementList = ref<IUIPwElement[]>([])
const elementModules = ref<any[]>([])
const elementModuleId = ref<number>(-1)

const operationTypeMap = computed(() => {
  const map: Record<string, string> = {}
  PLAYWRIGHT_OPERATION_OPTIONS.forEach((item) => {
    map[item.value] = item.name
  })
  return map
})

const cascaderOptions = computed(() => {
  const groups = new Map<string, { value: string; label: string; children: { value: string; label: string }[] }>()
  PLAYWRIGHT_OPERATION_OPTIONS.forEach((item) => {
    if (!groups.has(item.category)) {
      groups.set(item.category, {
        value: item.category,
        label: item.categoryName,
        children: [],
      })
    }
    groups.get(item.category)!.children.push({
      value: item.value,
      label: item.name,
    })
  })
  return Array.from(groups.values()) as CascaderProps['options']
})

const currentSelectedFields = computed(() => {
  const op = currentSelectedOptions.value?.[1]
  if (!op) return []
  return PLAYWRIGHT_OPERATION_FIELDS[op] || []
})

const fetchElementModulesUrl = computed(() =>
  handleParams('/engine-service/api/v1/ui_pw_element_module/list', {
    projectId: globalConfigStore.config.projectId,
  }),
)

const { execute: fetchElementModules } = useCustomFetch<any[]>(fetchElementModulesUrl, {
  immediate: false,
  afterFetch(ctx: AfterFetchContext<IBasic<any[]>>) {
    if (ctx.data && ctx.data.code === 0) {
      elementModules.value = ctx.data.data || []
      if (elementModules.value.length > 0 && elementModuleId.value === -1) {
        elementModuleId.value = elementModules.value[0].id
        fetchElementList()
      }
    }
    return ctx
  },
})

const fetchElementListUrl = computed(() =>
  handleParams('/engine-service/api/v1/ui_pw_element_module/find', {
    projectId: globalConfigStore.config.projectId,
    moduleId: elementModuleId.value,
  }),
)

const { execute: fetchElementList, isFetching: loadingElementList } = useCustomFetch<any>(
  fetchElementListUrl,
  {
    immediate: false,
    afterFetch(ctx: AfterFetchContext<IBasic<any>>) {
      if (ctx.data && ctx.data.code === 0) {
        elementList.value = ctx.data.data?.list || []
      }
      return ctx
    },
  },
)

const elementColumns: ColumnsType<IUIPwElement> = [
  { title: '名称', dataIndex: 'name', key: 'name', width: 150 },
  { title: '定位类型', dataIndex: 'locationType', key: 'locationType', width: 120 },
  { title: '定位表达式', dataIndex: 'locationExpress', key: 'locationExpress', width: 200 },
  { title: '描述', dataIndex: 'description', key: 'description' },
  { title: '操作', key: 'operation', width: 100, align: 'center' },
]

watch(elementModuleId, (id) => {
  if (id !== -1) fetchElementList()
})

function openElementSelectModal(
  field: 'locationExpress' | 'targetLocationExpress',
  step: Record<string, any>,
) {
  currentLocationField.value = field
  currentEditingStep.value = step
  elementSelectModalVisible.value = true
  if (elementModules.value.length === 0) {
    fetchElementModules()
  } else {
    fetchElementList()
  }
}

function handleSelectElement(element: IUIPwElement) {
  if (!currentEditingStep.value) return
  // Playwright 元素库本身即为 Playwright 语义，无需再做 Selenium 转换
  if (currentLocationField.value === 'locationExpress') {
    currentEditingStep.value.locationType = element.locationType
    currentEditingStep.value.locationExpress = element.locationExpress
  } else if (currentLocationField.value === 'targetLocationExpress') {
    currentEditingStep.value.targetLocationType = element.locationType
    currentEditingStep.value.targetLocationExpress = element.locationExpress
  }
  elementSelectModalVisible.value = false
  currentLocationField.value = ''
  message.success(
    `已从 Playwright 元素库选择「${element.name}」：${element.locationType} / ${element.locationExpress}`,
  )
}

function applyAiCaseMeta(formModel: any, payload: Partial<AiGenerateConfirmPayload>, force = false) {
  if (!formModel.browser) {
    formModel.browser = 'CHROMIUM'
  }
  if (payload.caseName && (force || PLACEHOLDER_NAMES.has(String(formModel.name || '').trim()))) {
    formModel.name = payload.caseName
  }
  if (
    payload.caseDescription
    && (force || PLACEHOLDER_DESCRIPTIONS.has(String(formModel.description || '').trim()))
  ) {
    formModel.description = payload.caseDescription
  }

  const nextPrompt = typeof payload.prompt === 'string' ? payload.prompt.trim() : ''
  if (!nextPrompt) return

  const currentPrompt = String(formModel.prompt || '').trim()
  // Playwright AI 确认默认为覆盖；追加仅在显式 importMode=append 时（当前 UI 已不用）
  if (force || payload.importMode === 'replace' || !currentPrompt) {
    formModel.prompt = nextPrompt
  } else if (payload.importMode === 'append') {
    formModel.prompt = `${currentPrompt}\n\n---\n[追加] ${nextPrompt}`
  }
}

function appendAiSteps(formModel: any, steps: AiStep[]) {
  const projectId = globalConfigStore.config.projectId
  steps.forEach((step: any, index: number) => {
    const row = normalizeStepLocators({
      ...defaultWithIUIAiCaseStep,
      num: formModel.stepList.length + 1,
      name: step.name || `步骤${index + 1}`,
      operationType: step.operationType,
      locationType: step.locationType || '',
      locationExpress: step.locationExpress || '',
      targetLocationType: step.targetLocationType || '',
      targetLocationExpress: step.targetLocationExpress || '',
      value: step.value || '',
      expectKey: step.expectKey || '',
      expectValue: step.expectValue || '',
      description: step.description || '',
      isScreenshot: step.isScreenshot ?? false,
      isContinue: step.isContinue ?? true,
      projectId,
    })
    formModel.stepList.push(row)
  })
}

function parseStoredAiPayload(raw: string): AiGenerateConfirmPayload | null {
  try {
    const parsed = JSON.parse(raw)
    if (parsed && Array.isArray(parsed.steps)) {
      return {
        steps: parsed.steps,
        caseName: parsed.caseName,
        caseDescription: parsed.caseDescription,
        prompt: parsed.prompt,
      }
    }
    if (Array.isArray(parsed)) {
      return { steps: parsed }
    }
  } catch (e) {
    console.error('AI 用例数据解析失败', e)
  }
  return null
}

function resolveStepsFormModel(): any | null {
  const comp = stepsComponentRef.value
  if (!comp) return null
  if (typeof comp.getFormModel === 'function') {
    const model = comp.getFormModel()
    if (model && Array.isArray(model.stepList)) return model
  }
  const exposed = comp.formModel
  if (!exposed) return null
  const model = exposed?.value !== undefined && !Array.isArray(exposed.stepList)
    ? exposed.value
    : exposed
  if (!model || typeof model !== 'object') return null
  if (!Array.isArray(model.stepList)) {
    model.stepList = []
  }
  return Array.isArray(model.stepList) ? model : null
}

async function waitForStepsFormModel(retries = 20, intervalMs = 100): Promise<any | null> {
  for (let i = 0; i < retries; i++) {
    await nextTick()
    const model = resolveStepsFormModel()
    if (model) return model
    await new Promise((r) => setTimeout(r, intervalMs))
  }
  return null
}

onMounted(async () => {
  const caseJson =
    sessionStorage.getItem('ai_generated_playwright_case')
    || sessionStorage.getItem('ai_generated_playwright_steps')
  if (!caseJson) return

  const payload = parseStoredAiPayload(caseJson)
  if (!payload?.steps?.length) {
    sessionStorage.removeItem('ai_generated_playwright_case')
    sessionStorage.removeItem('ai_generated_playwright_steps')
    return
  }

  const formModel = await waitForStepsFormModel()
  sessionStorage.removeItem('ai_generated_playwright_case')
  sessionStorage.removeItem('ai_generated_playwright_steps')
  if (!formModel) {
    message.error('AI 步骤填充失败：用例表单尚未初始化，请重试')
    return
  }
  applyAiCaseMeta(formModel, payload, true)
  appendAiSteps(formModel, payload.steps)
  message.success(`已填充 ${payload.steps.length} 个 AI 步骤`)
})

async function openAiDialog() {
  const formModel = await waitForStepsFormModel(5, 50)
  aiDialogInitialPrompt.value = String(formModel?.prompt || '').trim()
  aiDialogVisible.value = true
}

async function handleAiGenerate(payload: AiGenerateConfirmPayload) {
  const steps = payload?.steps
  if (!steps || steps.length === 0) return
  const formModel = await waitForStepsFormModel(10, 50)
  if (!formModel) {
    message.error('AI 步骤填充失败：用例表单尚未初始化，请重试')
    return
  }
  // 确认即覆盖：更新 prompt，并替换全部步骤
  applyAiCaseMeta(formModel, { ...payload, importMode: 'replace' }, false)
  formModel.stepList = []
  appendAiSteps(formModel, steps)
  message.success(`已用 AI 步骤覆盖并填入 ${steps.length} 个步骤`)
}

async function handleCodegenImport(payload: { steps: AiStep[]; mode: 'append' | 'replace' }) {
  const steps = payload?.steps
  if (!steps || steps.length === 0) return
  const formModel = await waitForStepsFormModel(10, 50)
  if (!formModel) {
    message.error('导入失败：用例表单尚未初始化，请重试')
    return
  }
  if (payload.mode === 'replace') {
    formModel.stepList = []
  }
  appendAiSteps(formModel, steps)
  message.success(
    payload.mode === 'replace'
      ? `已用录制脚本覆盖并填入 ${steps.length} 个步骤`
      : `已追加 ${steps.length} 个录制步骤`,
  )
}

function initOperationType(type: string | undefined) {
  if (!type) {
    currentSelectedOptions.value = []
    return
  }
  const found = cascaderOptions.value?.find((item) =>
    item.children?.some((child) => child.value === type),
  )
  if (!found) {
    currentSelectedOptions.value = []
    return
  }
  currentSelectedOptions.value = [
    found.value as string,
    found.children!.find((child) => child.value === type)!.value as string,
  ]
}

function isLocationExpressField(field: string) {
  return field === 'locationExpress' || field === 'targetLocationExpress'
}

const columns: ColumnsType<any> = [
  { title: '排序', dataIndex: 'num', key: 'num', fixed: 'left', align: 'center', width: 80 },
  { title: '名称', dataIndex: 'name', key: 'name', fixed: 'left', align: 'center', width: 150 },
  {
    title: '操作类型',
    dataIndex: 'operationType',
    key: 'operationType',
    align: 'center',
    width: 160,
    customRender: ({ text }: { text: string }) => operationTypeMap.value[text] || text,
  },
  { title: '定位类型', dataIndex: 'locationType', key: 'locationType', align: 'center', width: 120 },
  { title: '定位表达式', dataIndex: 'locationExpress', key: 'locationExpress', align: 'center', width: 200 },
  { title: '值', dataIndex: 'value', key: 'value', align: 'center', width: 160 },
  { title: '期望值', dataIndex: 'expectValue', key: 'expectValue', align: 'center', width: 120 },
  { title: '描述', dataIndex: 'description', key: 'description', align: 'center', width: 150 },
  { title: '失败是否继续', dataIndex: 'isContinue', key: 'isContinue', align: 'center', width: 120 },
  { title: '是否截图', dataIndex: 'isScreenshot', key: 'isScreenshot', align: 'center', width: 100 },
  { title: '操作', key: 'operation', dataIndex: 'operation', width: 180, fixed: 'right', align: 'center' },
]
</script>

<template>
  <div>
    <div mb-3 style="display: flex; gap: 8px">
      <Button type="dashed" @click="openAiDialog">🤖 AI生成</Button>
      <Button type="dashed" @click="codegenDialogVisible = true">录制脚本</Button>
    </div>

    <NewOrEditSteps
      ref="stepsComponentRef"
      info="ui"
      localized-name="Playwright 用例"
      base-api-name="ui_ai_case"
      :columns="columns"
      :default-with-step-item="defaultWithIUIAiCaseStep"
      :default-with-step-instance="defaultWithIUIAiCase"
      :default-constant-select-options="defaultWithIUIAiConstantSelectOptions"
    >
      <template #body-content="{ formModel }">
        <Form :modal="formModel" layout="horizontal" class="grid grid-cols-3 gap-4">
          <Form.Item label="名称">
            <Input v-model:value="formModel.name" placeholder="请输入名称" />
          </Form.Item>

          <Form.Item label="浏览器">
            <Select v-model:value="formModel.browser">
              <Select.Option
                v-for="item in PLAYWRIGHT_BROWSER_OPTIONS"
                :key="item.value"
                :value="item.value"
              >
                {{ item.label }}
              </Select.Option>
            </Select>
          </Form.Item>

          <FormItemModules v-model:module-id="formModel.moduleId" />
          <FormItemLevel v-model:level="formModel.level" label="用例等级" />

          <Form.Item label="描述" class="col-span-3">
            <Input.TextArea
              v-model:value="formModel.description"
              placeholder="请输入描述"
              :rows="3"
            />
          </Form.Item>
        </Form>
      </template>

      <template #model-content="{ selectedStep }">
        <Form :model="selectedStep" layout="vertical">
          <Form.Item label="名称">
            <Input v-model:value="selectedStep.name" />
          </Form.Item>

          <Form.Item label="排序">
            <InputNumber v-model:value="selectedStep.num" :min="1" style="width: 100%" />
          </Form.Item>

          <Form.Item label="操作类型">
            <Cascader
              :key="`ai-cascader-${selectedStep.id || selectedStep.num || 'new'}-${selectedStep.operationType || 'empty'}`"
              v-model:value="currentSelectedOptions"
              :options="cascaderOptions"
              placeholder="请选择 Playwright 操作类型"
              :display-render="({ labels }) => labels[labels.length - 1]"
              @vue:mounted="() => initOperationType(selectedStep.operationType)"
              @change="(value) => {
                if (!value || value.length === 0) {
                  selectedStep.operationType = ''
                } else {
                  selectedStep.operationType = value[value.length - 1] as string
                }
              }"
            />
          </Form.Item>

          <Form.Item
            v-for="(item, index) in currentSelectedFields"
            :key="`field-${item.field}-${index}`"
            :label="item.name"
          >
            <Select
              v-if="item.field.toLowerCase().includes('locationtype')"
              v-model:value="selectedStep[item.field]"
              :options="PLAYWRIGHT_LOCATION_OPTIONS"
              allow-clear
            />
            <div v-else-if="isLocationExpressField(item.field)" style="display: flex; gap: 8px">
              <Input
                v-model:value="selectedStep[item.field]"
                :placeholder="`请输入${item.name}，或从元素库选择`"
                style="flex: 1"
              />
              <Button
                type="dashed"
                @click="openElementSelectModal(item.field as 'locationExpress' | 'targetLocationExpress', selectedStep)"
              >
                从元素库选择
              </Button>
            </div>
            <Input
              v-else
              v-model:value="selectedStep[item.field]"
              :placeholder="`请输入${item.name}`"
            />
          </Form.Item>

          <Form.Item
            label="强制等待(毫秒)"
            extra="本步执行完成后固定停顿，便于有头模式观察；0 表示不等待"
          >
            <InputNumber
              v-model:value="selectedStep.forceWait"
              :min="0"
              :step="500"
              :precision="0"
              style="width: 100%"
              placeholder="例如 3000"
            />
          </Form.Item>

          <div flex="~ justify-around">
            <Form.Item label="是否截图">
              <Switch v-model:checked="selectedStep.isScreenshot" />
            </Form.Item>
            <Form.Item label="失败是否继续">
              <Switch v-model:checked="selectedStep.isContinue" />
            </Form.Item>
          </div>
        </Form>
      </template>
    </NewOrEditSteps>

    <Modal
      v-model:open="elementSelectModalVisible"
      title="从 Playwright 元素库选择"
      width="800px"
      :footer="null"
    >
      <div class="mb-4 p-3 bg-blue-50 rounded text-sm text-gray-700">
        <p class="mb-1">• 数据来自「UI自动化 → Playwright → 元素库管理」</p>
        <p class="mb-1">• 定位类型为 Playwright 语义（CSS_SELECTOR / XPATH / TEXT / TEST_ID），无需转换</p>
        <p>• 与 Selenium 元素库完全独立，互不影响</p>
      </div>

      <div class="mb-4">
        <span class="mr-2">选择模块：</span>
        <Select
          v-model:value="elementModuleId"
          style="width: 220px"
          placeholder="请选择元素模块"
        >
          <Select.Option
            v-for="module in elementModules"
            :key="module.id"
            :value="module.id"
          >
            {{ module.name }}
          </Select.Option>
        </Select>
      </div>

      <Table
        :columns="elementColumns"
        :data-source="elementList"
        :loading="loadingElementList"
        :pagination="{ pageSize: 10 }"
        row-key="id"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'operation'">
            <Button type="link" @click="handleSelectElement(record)">选择</Button>
          </template>
        </template>
      </Table>
    </Modal>

    <AiGenerateDialog
      v-model:visible="aiDialogVisible"
      mode="playwright"
      :initial-prompt="aiDialogInitialPrompt"
      @confirm="handleAiGenerate"
    />

    <CodegenImportDialog
      v-model:visible="codegenDialogVisible"
      @confirm="handleCodegenImport"
    />
  </div>
</template>
