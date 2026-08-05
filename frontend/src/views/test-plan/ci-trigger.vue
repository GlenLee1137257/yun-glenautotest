<script lang="ts" setup>
import { Button, Input, InputNumber, Select, Typography, message } from 'ant-design-vue'
import { CopyOutlined } from '@ant-design/icons-vue'

const { Text, Paragraph, Title } = Typography

const globalConfigStore = useGlobalConfigStore()
const { config } = storeToRefs(globalConfigStore)

const testType = ref('API')
const caseIdsText = ref('101')
const moduleId = ref<number | undefined>()
const planJobId = ref<number | undefined>()
const source = ref('gitee')

const triggerUrl = computed(() => {
  const origin = typeof window !== 'undefined' ? window.location.origin : 'https://glentest.cn'
  return `${origin}/engine-service/api/v1/ci/trigger`
})

const projectId = computed(() => {
  const id = config.value.projectId
  return id && id > 0 ? id : 1
})

const bodyJson = computed(() => {
  const body: Record<string, unknown> = {
    projectId: projectId.value,
    source: source.value,
    ref: 'main',
  }
  if (planJobId.value) {
    body.planJobId = planJobId.value
  } else if (moduleId.value) {
    body.testType = testType.value
    body.moduleId = moduleId.value
  } else {
    body.testType = testType.value
    const ids = caseIdsText.value
      .split(/[,，\s]+/)
      .map(s => Number(s.trim()))
      .filter(n => !Number.isNaN(n) && n > 0)
    body.caseIds = ids.length ? ids : [101]
  }
  return JSON.stringify(body, null, 2)
})

const curlExample = computed(() => {
  return `curl -sS -X POST "${triggerUrl.value}" \\
  -H "Content-Type: application/json" \\
  -H "X-CI-Token: <CI_TRIGGER_TOKEN>" \\
  -d '${bodyJson.value.replace(/\n/g, '').replace(/\s+/g, ' ')}'`
})

const giteeYaml = computed(() => {
  return `name: Glen CI Trigger
on:
  push:
    branches: [master, main]

jobs:
  trigger-autotest:
    runs-on: ubuntu-latest
    steps:
      - name: Trigger Glen Autotest
        env:
          CI_TOKEN: \${{ secrets.GLEN_CI_TOKEN }}
        run: |
          curl -sS -X POST "${triggerUrl.value}" \\
            -H "Content-Type: application/json" \\
            -H "X-CI-Token: $CI_TOKEN" \\
            -d '${JSON.stringify(JSON.parse(bodyJson.value))}'`
})

const githubYaml = computed(() => {
  return `name: Glen CI Trigger
on:
  push:
    branches: [main, master]

jobs:
  trigger-autotest:
    runs-on: ubuntu-latest
    steps:
      - name: Trigger Glen Autotest
        env:
          CI_TOKEN: \${{ secrets.GLEN_CI_TOKEN }}
        run: |
          curl -sS -X POST "${triggerUrl.value}" \\
            -H "Content-Type: application/json" \\
            -H "X-CI-Token: $CI_TOKEN" \\
            -d '${JSON.stringify(JSON.parse(bodyJson.value))}'`
})

async function copyText(text: string, tip = '已复制') {
  try {
    await navigator.clipboard.writeText(text)
    message.success(tip)
  } catch {
    message.error('复制失败，请手动选择复制')
  }
}
</script>

<template>
  <div class="ci-trigger-page">
    <Title :level="4" style="margin-top: 0">
      CI 触发说明
    </Title>
    <Paragraph type="secondary">
      由 Gitee / GitHub 流水线在代码提交后调用平台接口，异步执行已配置的用例。
      本页仅作配置指引，侧栏「定时计划」仍用于平台内 cron 调度。
    </Paragraph>

    <div class="block">
      <div class="block-title">
        1. Webhook / Trigger 地址
      </div>
      <div class="row">
        <Input :value="triggerUrl" readonly class="flex-1" />
        <Button type="primary" @click="copyText(triggerUrl, '地址已复制')">
          <template #icon>
            <CopyOutlined />
          </template>
          复制
        </Button>
      </div>
      <Paragraph type="secondary" style="margin: 8px 0 0">
        方法：<Text code>POST</Text> · 鉴权 Header：<Text code>X-CI-Token</Text>（也可用 <Text code>Authorization: Bearer …</Text>）
      </Paragraph>
    </div>

    <div class="block">
      <div class="block-title">
        2. Token 说明
      </div>
      <Paragraph style="margin-bottom: 8px">
        Token 配置在服务器环境变量 <Text code>CI_TRIGGER_TOKEN</Text>，请勿写进仓库明文。
        在 Gitee / GitHub 流水线密钥中新增 <Text code>GLEN_CI_TOKEN</Text>，值与服务器一致。
      </Paragraph>
      <Paragraph type="secondary" style="margin-bottom: 0">
        出于安全考虑，本页不展示真实 Token；向运维索取或查看服务器
        <Text code>/etc/glen-autotest/glen-engine.env</Text>。
      </Paragraph>
    </div>

    <div class="block">
      <div class="block-title">
        3. 生成请求示例（基于当前项目）
      </div>
      <div class="form-grid">
        <div class="field">
          <span class="label">当前 projectId</span>
          <InputNumber :value="projectId" disabled style="width: 100%" />
        </div>
        <div class="field">
          <span class="label">testType</span>
          <Select
            v-model:value="testType"
            style="width: 100%"
            :options="[
              { value: 'API', label: 'API' },
              { value: 'UI', label: 'UI (Selenium)' },
              { value: 'UI_AI', label: 'UI_AI (Playwright)' },
              { value: 'STRESS', label: 'STRESS' },
            ]"
          />
        </div>
        <div class="field">
          <span class="label">source</span>
          <Select
            v-model:value="source"
            style="width: 100%"
            :options="[
              { value: 'gitee', label: 'gitee' },
              { value: 'github', label: 'github' },
              { value: 'curl', label: 'curl' },
            ]"
          />
        </div>
        <div class="field">
          <span class="label">caseIds（逗号分隔，优先）</span>
          <Input v-model:value="caseIdsText" placeholder="如 101,102" />
        </div>
        <div class="field">
          <span class="label">moduleId（可选）</span>
          <InputNumber v-model:value="moduleId" style="width: 100%" placeholder="按模块执行" />
        </div>
        <div class="field">
          <span class="label">planJobId（可选，最高优先）</span>
          <InputNumber v-model:value="planJobId" style="width: 100%" placeholder="定时计划 ID" />
        </div>
      </div>
      <Paragraph type="secondary" style="margin-top: 8px">
        三者选一：<Text code>planJobId</Text> &gt; <Text code>caseIds</Text> &gt; <Text code>moduleId</Text>。
        填了 planJobId 时可不填 testType（从计划读取）。
      </Paragraph>
    </div>

    <div class="block">
      <div class="block-head">
        <div class="block-title" style="margin: 0">
          请求 Body
        </div>
        <Button size="small" @click="copyText(bodyJson, 'Body 已复制')">
          <template #icon>
            <CopyOutlined />
          </template>
          复制
        </Button>
      </div>
      <pre class="code">{{ bodyJson }}</pre>
    </div>

    <div class="block">
      <div class="block-head">
        <div class="block-title" style="margin: 0">
          curl 示例
        </div>
        <Button size="small" type="primary" @click="copyText(curlExample, 'curl 已复制')">
          <template #icon>
            <CopyOutlined />
          </template>
          一键复制
        </Button>
      </div>
      <pre class="code">{{ curlExample }}</pre>
    </div>

    <div class="block">
      <div class="block-head">
        <div class="block-title" style="margin: 0">
          Gitee 流水线示例
        </div>
        <Button size="small" @click="copyText(giteeYaml, 'Gitee YAML 已复制')">
          <template #icon>
            <CopyOutlined />
          </template>
          一键复制
        </Button>
      </div>
      <pre class="code">{{ giteeYaml }}</pre>
    </div>

    <div class="block">
      <div class="block-head">
        <div class="block-title" style="margin: 0">
          GitHub Actions 示例
        </div>
        <Button size="small" @click="copyText(githubYaml, 'GitHub YAML 已复制')">
          <template #icon>
            <CopyOutlined />
          </template>
          一键复制
        </Button>
      </div>
      <pre class="code">{{ githubYaml }}</pre>
    </div>

    <Paragraph type="secondary">
      成功响应中 <Text code>status</Text> 为 <Text code>ACCEPTED</Text> 表示已受理；请到「测试报告」查看执行结果。
      更完整说明见仓库文档 <Text code>markdown/CI触发说明.md</Text>。
    </Paragraph>
  </div>
</template>

<style scoped>
.ci-trigger-page {
  padding: 8px 4px 24px;
  max-width: 960px;
}
.block {
  margin-bottom: 20px;
  padding: 16px;
  background: #fafafa;
  border: 1px solid #f0f0f0;
  border-radius: 8px;
}
.block-title {
  font-weight: 600;
  margin-bottom: 12px;
}
.block-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
  gap: 12px;
}
.row {
  display: flex;
  gap: 8px;
  align-items: center;
}
.flex-1 {
  flex: 1;
}
.form-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 12px;
}
.field .label {
  display: block;
  margin-bottom: 4px;
  color: rgba(0, 0, 0, 0.65);
  font-size: 13px;
}
.code {
  margin: 0;
  padding: 12px;
  background: #1e1e1e;
  color: #d4d4d4;
  border-radius: 6px;
  overflow: auto;
  font-size: 12px;
  line-height: 1.5;
  white-space: pre-wrap;
  word-break: break-all;
}
</style>
