<script lang="ts" setup>
import { Form, Select } from 'ant-design-vue'

withDefaults(
  defineProps<{
    /** 表单项标签：接口场景用「接口等级」，用例场景用「用例等级」 */
    label?: string
  }>(),
  {
    label: '接口等级',
  },
)

const level = defineModel<string>('level', { required: true })
</script>

<template>
  <Form.Item :label="label">
    <Select v-model:value="level" default-value="0">
      <Select.Option value="0">P0</Select.Option>
      <Select.Option value="1">P1</Select.Option>
      <Select.Option value="2">P2</Select.Option>
      <Select.Option value="3">P3</Select.Option>
    </Select>
  </Form.Item>
</template>
