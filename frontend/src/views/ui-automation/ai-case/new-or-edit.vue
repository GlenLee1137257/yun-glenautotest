<script lang="ts" setup>
import { computed, onMounted, ref } from 'vue'
import { Button, Cascader, Form, Input, InputNumber, Select, Switch, message } from 'ant-design-vue'
import type { CascaderProps } from 'ant-design-vue/es/vc-cascader'
import type { ColumnsType } from 'ant-design-vue/es/table'
import type { AiGenerateConfirmPayload, AiStep } from '~/components/AiGenerateDialog.vue'
import AiGenerateDialog from '~/components/AiGenerateDialog.vue'
import {
  PLAYWRIGHT_BROWSER_OPTIONS,
  PLAYWRIGHT_LOCATION_OPTIONS,
  PLAYWRIGHT_OPERATION_FIELDS,
  PLAYWRIGHT_OPERATION_OPTIONS,
  defaultWithIUIAiCase,
  defaultWithIUIAiCaseStep,
  defaultWithIUIAiConstantSelectOptions,
} from '~/types/apis/ui-ai-case'

const PLACEHOLDER_NAMES = new Set(['', '默认名称'])
const PLACEHOLDER_DESCRIPTIONS = new Set(['', '无描述'])

const aiDialogVisible = ref(false)
const stepsComponentRef = ref<any>(null)
const currentSelectedOptions = ref<string[]>([])
const globalConfigStore = useGlobalConfigStore()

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

function applyAiCaseMeta(formModel: any, payload: Partial<AiGenerateConfirmPayload>, force = false) {
  // AI 用例默认使用谷歌浏览器（Chromium）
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
  if (payload.prompt && (force || !String(formModel.prompt || '').trim())) {
    formModel.prompt = payload.prompt
  }
}

function appendAiSteps(formModel: any, steps: AiStep[]) {
  const projectId = globalConfigStore.config.projectId
  steps.forEach((step: any, index: number) => {
    formModel.stepList.push({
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
  })
}

function parseStoredAiPayload(raw: string): AiGenerateConfirmPayload | null {
  try {
    const parsed = JSON.parse(raw)
    // 新格式对象
    if (parsed && Array.isArray(parsed.steps)) {
      return {
        steps: parsed.steps,
        caseName: parsed.caseName,
        caseDescription: parsed.caseDescription,
        prompt: parsed.prompt,
      }
    }
    // 旧格式：纯步骤数组
    if (Array.isArray(parsed)) {
      return { steps: parsed }
    }
  } catch (e) {
    console.error('AI 用例数据解析失败', e)
  }
  return null
}

onMounted(() => {
  const caseJson =
    sessionStorage.getItem('ai_generated_playwright_case')
    || sessionStorage.getItem('ai_generated_playwright_steps')
  if (!caseJson) return
  setTimeout(() => {
    const payload = parseStoredAiPayload(caseJson)
    sessionStorage.removeItem('ai_generated_playwright_case')
    sessionStorage.removeItem('ai_generated_playwright_steps')
    if (!payload?.steps?.length) return

    const formModel = stepsComponentRef.value?.formModel
    if (!formModel || !Array.isArray(formModel.stepList)) {
      message.error('AI 步骤填充失败：用例表单尚未初始化，请重试')
      return
    }
    applyAiCaseMeta(formModel, payload, true)
    appendAiSteps(formModel, payload.steps)
    message.success(`已填充 ${payload.steps.length} 个 AI 步骤`)
  }, 500)
})

function handleAiGenerate(payload: AiGenerateConfirmPayload) {
  const steps = payload?.steps
  if (!steps || steps.length === 0) return
  const formModel = stepsComponentRef.value?.formModel
  if (!formModel || !Array.isArray(formModel.stepList)) {
    message.error('AI 步骤填充失败：用例表单尚未初始化，请重试')
    return
  }
  applyAiCaseMeta(formModel, payload, false)
  appendAiSteps(formModel, steps)
  message.success(`已添加 ${steps.length} 个 AI 生成步骤`)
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
    <div mb-3>
      <Button type="dashed" @click="aiDialogVisible = true">AI 生成步骤</Button>
    </div>

    <NewOrEditSteps
      ref="stepsComponentRef"
      info="ui"
      localized-name="AI 用例"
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

          <Form.Item label="显示浏览器窗口">
            <Switch
              :checked="formModel.headlessMode === 0"
              checked-children="显示"
              un-checked-children="隐藏"
              @change="(checked: boolean) => (formModel.headlessMode = checked ? 0 : 1)"
            />
          </Form.Item>

          <FormItemModules v-model:module-id="formModel.moduleId" />
          <FormItemLevel v-model:level="formModel.level" label="用例等级" />

          <Form.Item label="描述">
            <Input.TextArea v-model:value="formModel.description" placeholder="请输入描述" />
          </Form.Item>

          <Form.Item label="AI原始描述" class="col-span-3">
            <Input.TextArea
              v-model:value="formModel.prompt"
              placeholder="可选：记录生成该用例时的自然语言描述"
              :rows="2"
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

    <AiGenerateDialog
      v-model:visible="aiDialogVisible"
      mode="playwright"
      @confirm="handleAiGenerate"
    />
  </div>
</template>
