<script lang="ts" setup>
import { Button, message } from 'ant-design-vue'
import type { ColumnsType } from 'ant-design-vue/es/table/Table'
import { ref } from 'vue'
import AiGenerateDialog, { type AiGenerateConfirmPayload } from '~/components/AiGenerateDialog.vue'

const columns = reactive<ColumnsType<any>>([
  { title: 'ID', dataIndex: 'id', key: 'id', width: 70, align: 'center' },
  { title: '模块ID', dataIndex: 'moduleId', key: 'moduleId', width: 80, align: 'center' },
  {
    title: '浏览器',
    dataIndex: 'browser',
    key: 'browser',
    width: 100,
    align: 'center',
    customRender: ({ text }: { text: string }) =>
      text == null || text === '' ? '-' : String(text).toLowerCase(),
  },
  { title: '名称', dataIndex: 'name', key: 'name', width: 160, ellipsis: true },
  { title: '描述', dataIndex: 'description', key: 'description', width: 220, ellipsis: true },
  { title: '级别', dataIndex: 'level', key: 'level', width: 70, align: 'center' },
  { title: '创建时间', dataIndex: 'gmtCreate', key: 'gmtCreate', width: 170, align: 'center' },
  { title: '修改时间', dataIndex: 'gmtModified', key: 'gmtModified', width: 170, align: 'center' },
  { key: 'operation', title: '操作', dataIndex: 'operation', width: 180, align: 'center', fixed: 'right' },
])

const visibleModel = ref(false)
const executeId = ref<number>(-1)
const aiDialogVisible = ref(false)

const router = useRouter()
const route = useRoute()

function handleAiConfirm(payload: AiGenerateConfirmPayload) {
  const steps = payload?.steps
  if (!steps || steps.length === 0) return
  // 存到 sessionStorage，在 new-or-edit 页面读取
  sessionStorage.setItem('ai_generated_steps', JSON.stringify(steps))
  aiDialogVisible.value = false
  router.push(`${route.fullPath}/new-or-edit`)
}

const executeModalColumnsBefore: ColumnsType<any> = [
  { key: 'name', title: '接口名称', dataIndex: 'name', align: 'center', width: 90 },
  { key: 'locationType', title: '定位类型', dataIndex: 'locationType', align: 'center', width: 90 },
  { key: 'locationExpress', title: '定位表达式', dataIndex: 'locationExpress', align: 'center', width: 200 },
  { key: 'value', title: '值', dataIndex: 'value', align: 'center', width: 90 },
  { key: 'description', title: '步骤描述', dataIndex: 'description', align: 'center', width: 90 },
]

function handleExecute(id: number) {
  executeId.value = id
  visibleModel.value = true
}
</script>

<template>
  <TableModal 
    base-name="ui_case" 
    localized-name="UI 用例" 
    :columns="columns"
    :enable-batch-execution="true"
  >
    <template #extra-actions>
      <Button type="dashed" style="margin-left: 8px" @click="aiDialogVisible = true">
        🤖 AI 生成
      </Button>
    </template>
    <template #operation="{ record }">
      <Button type="link" size="small" @click="handleExecute(record.id)">执行</Button>
    </template>
  </TableModal>

  <ExecuteModal
    v-model:execute-id="executeId"
    v-model:visible-model="visibleModel"
    :expand-columns-before="executeModalColumnsBefore"
    base-name="ui"
  />

  <AiGenerateDialog
    v-model:visible="aiDialogVisible"
    @confirm="handleAiConfirm"
  />
</template>
