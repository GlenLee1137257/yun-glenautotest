<script lang="ts" setup>
import { Form, Input, Select, message } from 'ant-design-vue'
import type { AfterFetchContext } from '@vueuse/core'
import type { ComponentExposed } from 'vue-component-type-helpers'
import type NewOrEditBodyVue from '~/components/NewOrEdit/NewOrEditBody.vue'
import type { IBasic } from '~/types/apis/basic'
import {
  type IUIPwElement,
  defaultWithIUIPwElement,
} from '~/types/apis/ui-pw-element'
import { PLAYWRIGHT_LOCATION_OPTIONS } from '~/types/apis/ui-ai-case'

const formModel = ref<IUIPwElement>({ ...defaultWithIUIPwElement })
const isSaving = ref(false)
const bodyRef = ref<ComponentExposed<typeof NewOrEditBodyVue>>()
const router = useRouter()

const { post: fetchCreate } = useCustomFetch(
  '/engine-service/api/v1/ui_pw_element/save',
  {
    immediate: false,
    afterFetch(ctx: AfterFetchContext<IBasic>) {
      if (ctx.data && ctx.data.code === 0) {
        message.success(ctx.data.msg ?? '创建成功！')
        router.push('/ui-automation/pw-elements')
      }
      return ctx
    },
  },
)

const { post: fetchUpdate } = useCustomFetch(
  '/engine-service/api/v1/ui_pw_element/update',
  {
    immediate: false,
    afterFetch(ctx: AfterFetchContext<IBasic>) {
      if (ctx.data && ctx.data.code === 0) {
        message.success(ctx.data.msg ?? '更新成功！')
        router.push('/ui-automation/pw-elements')
      }
      return ctx
    },
  },
)

function handleSave() {
  if (isSaving.value) {
    message.warning('正在保存中，请勿重复提交...')
    return
  }

  if (bodyRef.value?.isEditState) {
    isSaving.value = true
    fetchUpdate(formModel.value).execute().finally(() => {
      isSaving.value = false
    })
    return
  }

  if (
    !formModel.value.name
    || !formModel.value.description
    || !formModel.value.locationType
    || !formModel.value.locationExpress
    || formModel.value.moduleId === -1
  ) {
    message.error('请填写完整信息')
    return
  }

  isSaving.value = true
  fetchCreate(formModel.value).execute().finally(() => {
    isSaving.value = false
  })
}
</script>

<template>
  <div>
    <NewOrEditBody ref="bodyRef" v-model:form-model="formModel">
      <Form :model="formModel" layout="vertical" px-36>
        <Form.Item label="元素名称" name="name">
          <Input v-model:value="formModel.name" />
        </Form.Item>

        <Form.Item label="定位类型" name="locationType">
          <Select
            v-model:value="formModel.locationType"
            :options="PLAYWRIGHT_LOCATION_OPTIONS"
            placeholder="请选择 Playwright 定位类型"
          />
        </Form.Item>

        <Form.Item label="定位表达式" name="locationExpress">
          <Input
            v-model:value="formModel.locationExpress"
            placeholder="例如 #user-name 或 //button[@id='login']"
          />
        </Form.Item>

        <FormItemModules v-model:module-id="formModel.moduleId" />

        <Form.Item label="元素描述" name="description">
          <Input.TextArea v-model:value="formModel.description" />
        </Form.Item>
      </Form>
    </NewOrEditBody>
    <NewOrEditFooter name="Playwright 元素" :loading="isSaving" @save="handleSave" />
  </div>
</template>
