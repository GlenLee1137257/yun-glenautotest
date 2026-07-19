<script lang="ts" setup>
import { Button, Form, Input, Switch, message } from 'ant-design-vue'
import type { AfterFetchContext } from '@vueuse/core'
import type { IBasic } from '~/types/apis/basic'

interface NotifyConfig {
  id?: number
  projectId?: number
  channel?: string
  enabled?: number
  webhook?: string
}

const globalConfigStore = useGlobalConfigStore()
const { config } = storeToRefs(globalConfigStore)

const formModel = reactive({
  enabled: false,
  webhook: '',
})

const saving = ref(false)
const loading = ref(false)

const { execute: fetchConfig } = useCustomFetch(
  () =>
    `/engine-service/api/v1/notify_config/get?projectId=${config.value.projectId}&channel=FEISHU`,
  {
    immediate: false,
    afterFetch(ctx: AfterFetchContext<IBasic<NotifyConfig>>) {
      if (ctx.data && ctx.data.code === 0 && ctx.data.data) {
        formModel.enabled = ctx.data.data.enabled === 1
        formModel.webhook = ctx.data.data.webhook || ''
      } else {
        formModel.enabled = false
        formModel.webhook = ''
      }
      return {
        data: ctx.data,
        response: ctx.response,
      }
    },
  },
)

const { post: saveConfig } = useCustomFetch(
  '/engine-service/api/v1/notify_config/save',
  {
    immediate: false,
    afterFetch(ctx: AfterFetchContext<IBasic<number>>) {
      if (ctx.data && ctx.data.code === 0) {
        message.success('保存成功')
      }
      return ctx
    },
  },
)

async function loadConfig() {
  if (!config.value.projectId || config.value.projectId === -1) {
    return
  }
  loading.value = true
  try {
    await fetchConfig()
  } finally {
    loading.value = false
  }
}

function handleSave() {
  if (!config.value.projectId || config.value.projectId === -1) {
    message.warning('请先选择项目')
    return
  }
  if (formModel.enabled && !formModel.webhook.trim()) {
    message.warning('启用通知时必须填写 Webhook 地址')
    return
  }

  saving.value = true
  saveConfig({
    projectId: config.value.projectId,
    channel: 'FEISHU',
    enabled: formModel.enabled ? 1 : 0,
    webhook: formModel.webhook.trim(),
  })
    .execute()
    .finally(() => {
      saving.value = false
    })
}

watchImmediate(
  () => config.value.projectId,
  () => {
    void loadConfig()
  },
)
</script>

<template>
  <div class="notify-page">
    <div class="notify-panel">
      <h2 class="notify-title">飞书消息通知</h2>
      <p class="notify-desc">
        当前阶段仅支持飞书机器人 Webhook。启用后，接口 / UI 用例执行结束将向该地址推送结果摘要。
      </p>

      <Form layout="vertical" class="notify-form" :disabled="loading">
        <Form.Item label="启用通知">
          <Switch
            v-model:checked="formModel.enabled"
            checked-children="启用"
            un-checked-children="禁用"
          />
        </Form.Item>

        <Form.Item label="Webhook 地址" required>
          <Input
            v-model:value="formModel.webhook"
            placeholder="请填写飞书自定义机器人 Webhook 地址"
            allow-clear
          />
        </Form.Item>

        <Form.Item>
          <Button type="primary" :loading="saving" @click="handleSave">
            保存
          </Button>
        </Form.Item>
      </Form>
    </div>
  </div>
</template>

<style scoped>
.notify-page {
  min-height: calc(100vh - 120px);
  padding: 24px;
  background:
    radial-gradient(circle at top left, rgba(22, 119, 255, 0.08), transparent 40%),
    linear-gradient(180deg, #f7f9fc 0%, #eef2f7 100%);
}

.notify-panel {
  max-width: 720px;
  padding: 28px 32px;
  border: 1px solid rgba(15, 23, 42, 0.06);
  background: rgba(255, 255, 255, 0.92);
}

.notify-title {
  margin: 0 0 8px;
  font-size: 22px;
  font-weight: 600;
  color: #0f172a;
}

.notify-desc {
  margin: 0 0 28px;
  color: #64748b;
  line-height: 1.6;
}

.notify-form {
  max-width: 560px;
}
</style>
