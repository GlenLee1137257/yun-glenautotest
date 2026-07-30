<script lang="ts" setup>
import { ref, watch } from 'vue'
import { Button, Input, Radio, Space, Spin, Table, message, Modal } from 'ant-design-vue'
import type { AiStep } from '~/components/AiGenerateDialog.vue'

const props = defineProps<{
  visible: boolean
}>()

const emit = defineEmits<{
  'update:visible': [value: boolean]
  confirm: [payload: { steps: AiStep[]; mode: 'append' | 'replace' }]
}>()

const script = ref('')
const loading = ref(false)
const parsedSteps = ref<AiStep[]>([])
const importMode = ref<'append' | 'replace'>('append')

const columns = [
  { title: '#', dataIndex: 'num', width: 50, key: 'num' },
  { title: '步骤名', dataIndex: 'name', width: 120, key: 'name' },
  { title: '操作类型', dataIndex: 'operationType', width: 160, key: 'operationType' },
  { title: '定位方式', dataIndex: 'locationType', width: 110, key: 'locationType' },
  { title: '定位表达式', dataIndex: 'locationExpress', key: 'locationExpress', ellipsis: true },
  { title: '值/期望', key: 'valueOrExpect', width: 140, ellipsis: true },
]

watch(
  () => props.visible,
  (open) => {
    if (!open) reset()
  },
)

function reset() {
  script.value = ''
  parsedSteps.value = []
  importMode.value = 'append'
  loading.value = false
}

async function parseScript() {
  if (!script.value.trim()) {
    message.warning('请先粘贴 Playwright Codegen 脚本')
    return
  }
  loading.value = true
  try {
    const globalConfigStore = useGlobalConfigStore()
    const headers: Record<string, string> = { 'Content-Type': 'application/json' }
    if (globalConfigStore.isLogin && globalConfigStore.loginToken) {
      headers.satoken = globalConfigStore.loginToken
    }
    const res = await fetch('/engine-service/api/v1/ui_ai_case/parse_codegen', {
      method: 'POST',
      headers,
      body: JSON.stringify({ script: script.value }),
    })
    const data = await res.json()
    if (data.code === 0 && Array.isArray(data.data)) {
      parsedSteps.value = data.data.map((step: any, index: number) => ({
        ...step,
        num: step.num || index + 1,
        isScreenshot: step.isScreenshot ?? false,
        isContinue: step.isContinue ?? true,
      }))
      if (parsedSteps.value.length === 0) {
        message.warning('未解析出步骤，请检查脚本内容')
      } else {
        message.success(`已解析 ${parsedSteps.value.length} 个步骤`)
      }
    } else {
      message.error(data.msg || '解析失败')
      parsedSteps.value = []
    }
  } catch (e: any) {
    message.error('解析接口调用失败: ' + (e.message || '网络错误'))
    parsedSteps.value = []
  } finally {
    loading.value = false
  }
}

function handleConfirm() {
  if (parsedSteps.value.length === 0) {
    message.warning('请先解析出步骤')
    return
  }
  emit('confirm', { steps: parsedSteps.value, mode: importMode.value })
  reset()
  emit('update:visible', false)
}

function handleCancel() {
  reset()
  emit('update:visible', false)
}
</script>

<template>
  <Modal
    :open="visible"
    title="导入 录制脚本"
    width="960px"
    :footer="null"
    @cancel="handleCancel"
  >
    <div style="margin-bottom: 12px; color: #666; line-height: 1.6; font-size: 13px">
      <div>1. 本机执行：<code>npx playwright codegen https://你的站点 --target javascript</code></div>
      <div>2. 在弹出的浏览器中操作页面，将右侧生成的脚本复制到下方</div>
      <div>3. 点击「解析脚本」预览步骤，确认后填入用例（支持追加 / 覆盖）</div>
    </div>

    <Input.TextArea
      v-model:value="script"
      :rows="16"
      placeholder="粘贴 codegen 脚本，例如：&#10;await page.goto('https://www.saucedemo.com/');&#10;await page.locator('[data-test=&quot;username&quot;]').fill('standard_user');&#10;await page.locator('[data-test=&quot;login-button&quot;]').click();"
      style="margin-bottom: 12px; font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, monospace"
    />

    <div style="display: flex; align-items: center; gap: 16px; margin-bottom: 16px">
      <Button type="primary" :loading="loading" @click="parseScript">解析脚本</Button>
      <Radio.Group v-model:value="importMode">
        <Radio value="append">追加到现有步骤</Radio>
        <Radio value="replace">覆盖现有步骤</Radio>
      </Radio.Group>
    </div>

    <Spin :spinning="loading" tip="正在解析脚本...">
      <Table
        v-if="parsedSteps.length > 0"
        :columns="columns"
        :data-source="parsedSteps"
        :pagination="false"
        row-key="num"
        size="small"
        :scroll="{ y: 560 }"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'valueOrExpect'">
            {{ record.value || record.expectValue || '' }}
          </template>
        </template>
      </Table>

      <div v-if="parsedSteps.length > 0" style="margin-top: 16px; text-align: right">
        <Space>
          <Button @click="handleCancel">取消</Button>
          <Button type="primary" @click="handleConfirm">
            确认导入（{{ parsedSteps.length }} 步）
          </Button>
        </Space>
      </div>
    </Spin>
  </Modal>
</template>
