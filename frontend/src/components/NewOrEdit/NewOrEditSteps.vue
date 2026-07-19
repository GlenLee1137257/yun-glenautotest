<script
  lang="ts"
  setup
  generic="
    T extends {
      id: number
      stepList: Record<string, any>[]
    },
    C extends object
  "
>
import dayjs from 'dayjs'
import { Button, Modal, Popconfirm, Table, message } from 'ant-design-vue'
import { type AfterFetchContext, objectOmit } from '@vueuse/core'
import type { IBasic, StepItem } from '~/types/apis/basic'
import type { ColumnsType } from 'ant-design-vue/es/table'
import type NewOrEditBodyVue from './NewOrEditBody.vue'
import type { ComponentExposed } from 'vue-component-type-helpers'
import type { IDict } from '~/types/apis/dict'
import { useGlobalConfigStore } from '~/stores/global-config.store'

const props = withDefaults(
  defineProps<{
    localizedName: string
    baseApiName: string
    columns: ColumnsType<any>
    defaultConstantSelectOptions: C
    defaultWithStepInstance: T
    defaultWithStepItem: StepItem<T>
    info?: 'ui' | 'api'
  }>(),
  {
    info: 'api',
  },
)

const { info, baseApiName, defaultWithStepItem, defaultWithStepInstance } =
  toRefs(props)

const route = useRoute()
const router = useRouter()
const globalConfigStore = useGlobalConfigStore()
const [createModalVisible, toggleCreateModalVisible] = useToggle(false)

const controlStepState = ref<'new' | 'edit' | 'default'>('default')
const isEditState = computed(() => route.fullPath.includes('is-edit=true'))
const isSaving = ref(false)  // 添加保存状态，防止重复提交

const stepSlotRef = ref<{ serialize: () => void }>()
function setStepSlotRef(ref: { serialize: () => void }) {
  stepSlotRef.value = ref
}

const formModel = ref<T>({ ...defaultWithStepInstance.value, stepList: [] })
const bodyRef = ref<ComponentExposed<typeof NewOrEditBodyVue>>()

const selectedStepNum = ref(-1)
const selectedStep = computed<StepItem<T>>(() => {
  return formModel.value.stepList?.length > 0
    ? (formModel.value.stepList[
        selectedStepNum.value <= 0 ? 0 : selectedStepNum.value
      ] as StepItem<T>)
    : defaultWithStepItem.value
})

const constantSelectOptions = reactive<C>({
  ...props.defaultConstantSelectOptions,
})

// 表格分页状态，用于计算全局排序序号
const tablePagination = reactive({
  current: 1,
  pageSize: 10,
  showSizeChanger: false,
})

const { post: fetchCreateApiCase } = useCustomFetch(
  `/engine-service/api/v1/${baseApiName.value}/save`,
  {
    immediate: false,
    afterFetch(ctx: AfterFetchContext<IBasic>) {
      if (ctx.data && ctx.data.code === 0) {
        message.success(ctx.data.msg ?? '保存成功！')
      }
      return ctx
    },
  },
)

const { post: fetchUpdateApiCase } = useCustomFetch(
  `/engine-service/api/v1/${baseApiName.value}/update`,
  {
    immediate: false,
    afterFetch(ctx: AfterFetchContext<IBasic>) {
      if (ctx.data && ctx.data.code === 0) {
        message.success(ctx.data.msg ?? '更新成功！')
      }
      return ctx
    },
  },
)

const fetchGetApiCaseUrl = computed(
  () =>
    `/engine-service/api/v1/${baseApiName.value}/find?id=${
      formModel.value.id === -1 ? route.query.id : formModel.value.id
    }`,
)
const { isFetching, execute: fetchGetApiCase } = useCustomFetch(
  fetchGetApiCaseUrl,
  {
    immediate: false,
    afterFetch(ctx: AfterFetchContext<IBasic<any>>) {
      if (ctx.data && ctx.data.code === 0) {
        formModel.value = {
          ...formModel.value,
          ...ctx.data.data,
          stepList: ctx.data.data.list,
        }
        formModel.value.stepList = formModel.value.stepList.map((item) => ({
          ...defaultWithStepItem.value,
          ...item,
          caseId: formModel.value.id,
        }))
      }
      return ctx
    },
  },
)

const { post: fetchDeleteApiCaseStep } = useCustomFetch(
  `/engine-service/api/v1/${baseApiName.value}_step/delete`,
  {
    immediate: false,
    afterFetch(ctx: AfterFetchContext<IBasic>) {
      if (ctx.data && ctx.data.code === 0) {
        message.success(ctx.data.msg ?? '删除成功！')
      }
      return ctx
    },
  },
)

const { post: fetchUpdateApiCaseStep } = useCustomFetch(
  `/engine-service/api/v1/${baseApiName.value}_step/update`,
  {
    immediate: false,
    afterFetch(ctx: AfterFetchContext<IBasic>) {
      if (ctx.data && ctx.data.code === 0) {
        message.success(ctx.data.msg ?? '更新成功！')
      }
      return ctx
    },
  },
)

const { post: fetchCreateApiCaseStep } = useCustomFetch(
  `/engine-service/api/v1/${baseApiName.value}_step/save`,
  {
    immediate: false,
    afterFetch(ctx: AfterFetchContext<IBasic>) {
      if (ctx.data && ctx.data.code === 0) {
        message.success(ctx.data.msg ?? '保存成功！')
      }
      return ctx
    },
  },
)

const url = computed(() => {
  const _url = '/engine-service/api/v1/dict/list'
  if (info.value === 'api') {
    return handleParams(_url, {
      category:
        'api_relation_from,api_relation_type,api_assertion_from,api_assertion_type,api_assertion_action',
    })
  } else {
    return handleParams(_url, {
      category: 'ui_location_type',
    })
  }
})
const { execute } = useCustomFetch(url, {
  immediate: false,
  afterFetch(ctx: AfterFetchContext<IBasic<Record<string, IDict[]>>>) {
    if (ctx.data && ctx.data.code === 0) {
      for (const [key, value] of Object.entries(ctx.data.data)) {
        // @ts-expect-error
        constantSelectOptions[key] = value
      }
    }
    return ctx
  },
})

function handleTableChange(pagination: any) {
  tablePagination.current = pagination.current
  tablePagination.pageSize = pagination.pageSize
}

function handleAdd() {
  if (isEditState.value) {
    controlStepState.value = 'new'
  }
  formModel.value.stepList.push({
    ...defaultWithStepItem.value,
    projectId: globalConfigStore.config.projectId,
    caseId: formModel.value.id,
    num: formModel.value.stepList.length + 1, // 从1开始
  })
  selectedStepNum.value = formModel.value.stepList.length - 1
  toggleCreateModalVisible()
}

function handleEdit(step: StepItem<T>) {
  if (isEditState.value) {
    controlStepState.value = 'edit'
  }

  // 根据 id 或 num 从完整 stepList 中找到真正的索引，避免分页导致 index 错乱
  // 优先使用 id 匹配（id 是唯一标识，不会因为排序改变而重复）
  let index = -1
  
  if (step.id && step.id !== -1) {
    // 如果步骤有 id，优先使用 id 查找（这是最可靠的方式）
    index = formModel.value.stepList.findIndex((item: any) => item.id === step.id)
  }
  
  // 如果通过 id 没找到，且步骤没有 id 或 id 无效，才使用 num 匹配
  // 注意：num 可能重复（允许相同排序号），所以需要结合其他条件
  if (index === -1) {
    // 对于新建但未保存的步骤，使用 num 匹配
    // 但需要确保匹配的是同一个步骤（通过其他唯一字段，如 name 或其他标识）
    index = formModel.value.stepList.findIndex((item: any) => {
      // 如果两个步骤都没有 id，或者 id 都是 -1，则使用 num 匹配
      const bothNoId = (!item.id || item.id === -1) && (!step.id || step.id === -1)
      if (bothNoId && item.num === step.num) {
        // 进一步验证：如果步骤有 name，也匹配 name（增加准确性）
        if (step.name && item.name) {
          return item.name === step.name
        }
        return true
      }
      return false
    })
  }

  selectedStepNum.value = index > -1 ? index : 0
  toggleCreateModalVisible()
}

async function handleDelete(step: StepItem<T>) {
  if (isEditState.value) {
    // 编辑模式：根据步骤 id 删除，避免受分页影响
    await fetchDeleteApiCaseStep({
      id: step.id,
      projectId: step.projectId || globalConfigStore.config.projectId, // 优先使用步骤自己的 projectId
    }).execute()
    await fetchGetApiCase()
    
    // 删除后，检查当前页是否有效，如果当前页超出范围，自动调整到最后一页
    const totalPages = Math.ceil((formModel.value.stepList?.length || 0) / tablePagination.pageSize)
    if (tablePagination.current > totalPages && totalPages > 0) {
      tablePagination.current = totalPages
    } else if (totalPages === 0) {
      tablePagination.current = 1
    }
    return
  }

  // 新增模式：本地删除，根据 num 删除对应步骤
  formModel.value.stepList = formModel.value.stepList.filter(
    (item) => item.num !== step.num,
  )
  // 重新整理本地步骤的 num 序号（从1开始）
  formModel.value.stepList?.forEach((item, index) => (item.num = index + 1))
  
  // 删除后，检查当前页是否有效，如果当前页超出范围，自动调整到最后一页
  const totalPages = Math.ceil((formModel.value.stepList?.length || 0) / tablePagination.pageSize)
  if (tablePagination.current > totalPages && totalPages > 0) {
    tablePagination.current = totalPages
  } else if (totalPages === 0) {
    tablePagination.current = 1
  }
}

async function handleOk() {
  stepSlotRef.value?.serialize()
  if (isEditState.value) {
    if (controlStepState.value === 'new') {
      await fetchCreateApiCaseStep(
        objectOmit(selectedStep.value, ['id']),
      ).execute()
      // 新增后重新获取数据
      await fetchGetApiCase()
    } else {
      await fetchUpdateApiCaseStep(selectedStep.value).execute()
      // 更新后重新获取数据，确保排序和其他步骤的数据同步
      // 这样可以避免因为排序改变导致的数据不一致问题
      await fetchGetApiCase()
    }
    // 恢复默认的 StepState
    controlStepState.value = 'default'
  }
  toggleCreateModalVisible()

  selectedStepNum.value = -1
}

async function handleSave() {
  // 防止重复提交
  if (isSaving.value) {
    message.warning('正在保存中，请勿重复提交...')
    return
  }
  
  try {
    isSaving.value = true  // 开始保存，设置状态
    
    if (bodyRef.value?.isEditState) {
      // 编辑模式：只更新用例基本信息，步骤已通过 handleOk 单独保存
      const updateData = {
        ...objectOmit(formModel.value, ['stepList', 'createAccountId', 'updateAccountId', 'gmtCreate', 'gmtModified'] as any),
      }
      await fetchUpdateApiCase(updateData).execute()
    } else {
      // 新增模式：将 stepList 转换为 list，并移除不需要的字段
      // 确保 stepList 存在且为数组
      const stepList = formModel.value.stepList || []
      const saveData = {
        ...objectOmit(formModel.value, ['stepList', 'id', 'createAccountId', 'updateAccountId', 'gmtCreate', 'gmtModified'] as any),
        list: stepList.map((step) =>
          objectOmit(step, ['id', 'caseId', 'createAccountId', 'updateAccountId', 'gmtCreate', 'gmtModified'] as any)
        ),
      }
      await fetchCreateApiCase(saveData).execute()
    }
    
    // 等待请求完成后再返回
    router.back()
  } catch (error) {
    console.error('保存失败:', error)
    // 错误信息已在 afterFetch 中处理
  } finally {
    isSaving.value = false  // 保存完成（成功或失败），恢复状态
  }
}

onMounted(async () => {
  try {
    await nextTick()
    if (isEditState.value) {
      fetchGetApiCase()
    }

    await execute()
  } catch (error) {
    console.error('初始化字典数据失败:', error)
  }
})

// 对外暴露表单模型，便于父组件通过 ref 访问 stepList 等数据
// getFormModel：始终返回解包后的普通对象，避免父组件拿到 Ref 导致 stepList 读失败
function getFormModel() {
  const model = formModel.value as T & { stepList?: unknown[] }
  if (!model.stepList || !Array.isArray(model.stepList)) {
    ;(model as any).stepList = []
  }
  return model
}

defineExpose({
  formModel,
  getFormModel,
})
</script>

<template>
  <div>
    <NewOrEditBody ref="bodyRef" v-model:form-model="formModel">
      <slot name="body-content" :form-model="formModel" />

      <div
        space-y-4
        :class="[
          isFetching && 'opacity-50 pointer-events-none cursor-not-allowed',
        ]"
      >
        <Button type="primary" @click="handleAdd"> 新增操作 </Button>
        <Table
          :columns="columns"
          :data-source="formModel.stepList"
          :scroll="{ x: 1500, y: 820 }"
          :loading="isFetching"
          :pagination="tablePagination"
          @change="handleTableChange"
        >
          <template #bodyCell="{ column, record, index, text }">
            <template v-if="column.key!.toString() === 'operation'">
              <Button type="link" @click="handleEdit(record)">编辑</Button>
              <Popconfirm
                title="确认是否删除此行！（注意此操作不可逆！）"
                @confirm="handleDelete(record)"
              >
                <Button type="link">删除</Button>
              </Popconfirm>
            </template>
            <template
              v-else-if="typeof record[column.key!.toString()] === 'boolean'"
            >
              <span
                :class="[
                  !record[column.key!.toString()]
                    ? 'text-red-500'
                    : 'text-blue-500',
                ]"
              >
                {{ record[column.key!.toString()] ? '是' : '否' }}
              </span>
            </template>
            <template
              v-else-if="
                record[column.key!.toString()] == null &&
                column.key !== 'operation'
              "
            >
              <span> - </span>
            </template>
            <template v-else-if="column.customRender">
              <span>{{ column.customRender({ text, record, index, column }) }}</span>
            </template>
            <template
              v-else-if="
                ['gmtCreate', 'gmtModified'].includes(column.key!.toString())
              "
            >
              {{
                dayjs(record[column.key!.toString()]).format(
                  'YYYY-MM-DD - HH:mm:ss',
                )
              }}
            </template>
            <template v-else-if="column.key!.toString() === 'num'">
              <!-- 直接显示 num 字段（数据库已从1开始） -->
              {{ record.num }}
            </template>
            <template v-else>
              <p truncate :title="record[column.key!.toString()]">
                {{ record[column.key!.toString()] }}
              </p>
            </template>
          </template>
        </Table>

        <Modal v-model:open="createModalVisible" width="50%" @ok="handleOk">
          <slot
            name="model-content"
            :set-step-slot-ref="setStepSlotRef"
            :selected-step="selectedStep"
            :form-model="formModel"
            :constant-select-options="constantSelectOptions"
          />
        </Modal>
      </div>
    </NewOrEditBody>
    <NewOrEditFooter :name="localizedName" :loading="isSaving" @save="handleSave" />
  </div>
</template>
