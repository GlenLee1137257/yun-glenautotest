import type { IDict } from './dict'

export const defualtWithIUICase: IUICase = {
  id: -1,
  moduleId: -1,
  browser: 'CHROME', // 默认选中谷歌浏览器，避免AI生成/新建用例时浏览器为空导致执行失败
  name: '默认名称',
  level: 'p0',
  status: '未执行',
  description: '无描述',
  headlessMode: 0, // 默认显示窗口
  createAccountId: 0,
  updateAccountId: 0,
  gmtCreate: new Date(),
  gmtModified: new Date(),
  stepList: [],
}

export interface IUICase {
  id: number
  moduleId: number
  browser: string
  name: string
  level: string
  status: string
  description: string
  headlessMode: number // 0-显示窗口 1-无头模式
  createAccountId: number
  updateAccountId: number
  gmtCreate: Date
  gmtModified: Date
  stepList: IUICaseStep[]
}

export const defaultWithIUICaseStep: IUICaseStep = {
  id: -1,
  caseId: -1,
  num: -1,
  name: '默认名称',
  operationType: '',
  locationType: '',
  locationExpress: '',
  elementId: null,
  useElementLibrary: false,
  elementWait: 0,
  targetLocationType: '',
  targetLocationExpress: '',
  targetElementId: null,
  useTargetElementLibrary: false,
  targetElementWait: 0,
  value: '',
  expectKey: '',
  expectValue: '',
  description: '',
  isContinue: false,
  isScreenshot: false,
  stepType: 'LOCAL',
  referStepId: null,
  createAccountId: -1,
  updateAccountId: -1,
  gmtCreate: new Date(),
  gmtModified: new Date(),
}

export interface IUICaseStep {
  id: number
  caseId: number
  num: number
  name: string
  operationType: string
  locationType: string
  locationExpress: string
  elementId: number | null
  useElementLibrary: boolean
  elementWait: number
  targetLocationType: string
  targetLocationExpress: string
  targetElementId: number | null
  useTargetElementLibrary: boolean
  targetElementWait: number
  value: string
  expectKey: string
  expectValue: string
  description: string
  isContinue: boolean
  isScreenshot: boolean
  stepType: string // 'LOCAL' | 'REFER'
  referStepId: number | null
  createAccountId: number
  updateAccountId: number
  gmtCreate: Date
  gmtModified: Date
}

export const defaultWithIUIConstantSelectOptions: IUIConstantSelectOptions = {
  ui_location_type: [],
}

export interface IUIConstantSelectOptions {
  ui_location_type: IDict[]
}
