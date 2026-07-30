<script lang="ts" setup>
import { Button } from 'ant-design-vue'
import type { ColumnsType } from 'ant-design-vue/es/table/Table'
import { reactive, ref } from 'vue'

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
</template>
