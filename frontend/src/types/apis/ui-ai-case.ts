import type { IDict } from './dict'

export const defaultWithIUIAiCase: IUIAiCase = {
  id: -1,
  moduleId: -1,
  // Playwright 使用 Chromium 内核，前端展示为「谷歌浏览器」
  browser: 'CHROMIUM',
  name: '',
  level: 'p0',
  description: '',
  headlessMode: 1, // Playwright 固定无头，依赖录屏回放
  prompt: '',
  createAccountId: 0,
  updateAccountId: 0,
  gmtCreate: new Date(),
  gmtModified: new Date(),
  stepList: [],
}

export interface IUIAiCase {
  id: number
  moduleId: number
  browser: string
  name: string
  level: string
  description: string
  headlessMode: number
  prompt: string
  createAccountId: number
  updateAccountId: number
  gmtCreate: Date
  gmtModified: Date
  stepList: IUIAiCaseStep[]
}

export const defaultWithIUIAiCaseStep: IUIAiCaseStep = {
  id: -1,
  caseId: -1,
  num: -1,
  name: '默认名称',
  operationType: '',
  locationType: '',
  locationExpress: '',
  targetLocationType: '',
  targetLocationExpress: '',
  value: '',
  expectKey: '',
  expectValue: '',
  description: '',
  isContinue: true,
  isScreenshot: false,
  /** 步骤执行后强制等待毫秒数，0 表示不等待 */
  forceWait: 0,
  createAccountId: -1,
  updateAccountId: -1,
  gmtCreate: new Date(),
  gmtModified: new Date(),
}

export interface IUIAiCaseStep {
  id: number
  caseId: number
  num: number
  name: string
  operationType: string
  locationType: string
  locationExpress: string
  targetLocationType: string
  targetLocationExpress: string
  value: string
  expectKey: string
  expectValue: string
  description: string
  isContinue: boolean
  isScreenshot: boolean
  /** 步骤执行后强制等待毫秒数，0 表示不等待 */
  forceWait: number
  createAccountId: number
  updateAccountId: number
  gmtCreate: Date
  gmtModified: Date
}

export const defaultWithIUIAiConstantSelectOptions: IUIAiConstantSelectOptions = {
  ui_ai_location_type: [],
}

export interface IUIAiConstantSelectOptions {
  ui_ai_location_type: IDict[]
}

/** Playwright 操作类型（前端本地字典，不依赖后端 sys_dict） */
export const PLAYWRIGHT_OPERATION_OPTIONS = [
  { category: 'page', categoryName: '页面操作', value: 'PAGE_GOTO', name: '打开网址' },
  { category: 'page', categoryName: '页面操作', value: 'PAGE_BACK', name: '后退' },
  { category: 'page', categoryName: '页面操作', value: 'PAGE_FORWARD', name: '前进' },
  { category: 'page', categoryName: '页面操作', value: 'PAGE_REFRESH', name: '刷新' },
  { category: 'page', categoryName: '页面操作', value: 'PAGE_CLOSE', name: '关闭页面' },
  { category: 'mouse', categoryName: '鼠标操作', value: 'CLICK', name: '点击' },
  { category: 'mouse', categoryName: '鼠标操作', value: 'DOUBLE_CLICK', name: '双击' },
  { category: 'mouse', categoryName: '鼠标操作', value: 'RIGHT_CLICK', name: '右键点击' },
  { category: 'mouse', categoryName: '鼠标操作', value: 'HOVER', name: '悬停' },
  { category: 'mouse', categoryName: '鼠标操作', value: 'DRAG_TO', name: '拖拽到目标' },
  { category: 'keyboard', categoryName: '键盘/表单', value: 'FILL', name: '输入文本' },
  { category: 'keyboard', categoryName: '键盘/表单', value: 'PRESS_KEY', name: '按键' },
  { category: 'keyboard', categoryName: '键盘/表单', value: 'CHECK', name: '勾选' },
  { category: 'keyboard', categoryName: '键盘/表单', value: 'UNCHECK', name: '取消勾选' },
  { category: 'keyboard', categoryName: '键盘/表单', value: 'SELECT_OPTION', name: '下拉选择' },
  { category: 'wait', categoryName: '等待', value: 'WAIT_TIMEOUT', name: '强制等待(毫秒)' },
  { category: 'wait', categoryName: '等待', value: 'WAIT_FOR_SELECTOR', name: '等待元素出现' },
  { category: 'assertion', categoryName: '断言', value: 'ASSERT_VISIBLE', name: '断言元素可见' },
  { category: 'assertion', categoryName: '断言', value: 'ASSERT_HIDDEN', name: '断言元素隐藏' },
  { category: 'assertion', categoryName: '断言', value: 'ASSERT_EXIST', name: '断言元素存在' },
  { category: 'assertion', categoryName: '断言', value: 'ASSERT_NOT_EXIST', name: '断言元素不存在' },
  { category: 'assertion', categoryName: '断言', value: 'ASSERT_TEXT_EQUAL', name: '断言文本相等' },
  { category: 'assertion', categoryName: '断言', value: 'ASSERT_TEXT_CONTAIN', name: '断言文本包含' },
  { category: 'assertion', categoryName: '断言', value: 'ASSERT_TITLE_EQUAL', name: '断言标题相等' },
  { category: 'assertion', categoryName: '断言', value: 'ASSERT_URL_EQUAL', name: '断言URL相等' },
  { category: 'assertion', categoryName: '断言', value: 'ASSERT_URL_CONTAIN', name: '断言URL包含' },
]

export const PLAYWRIGHT_LOCATION_OPTIONS = [
  { label: 'CSS_SELECTOR', value: 'CSS_SELECTOR' },
  { label: 'XPATH', value: 'XPATH' },
  { label: 'TEXT', value: 'TEXT' },
  { label: 'TEST_ID', value: 'TEST_ID' },
]

export const PLAYWRIGHT_BROWSER_OPTIONS = [
  { label: 'chromium', value: 'CHROMIUM' },
  { label: 'firefox', value: 'FIREFOX' },
  { label: 'webkit', value: 'WEBKIT' },
]

/** 各操作类型需要展示的表单字段 */
export const PLAYWRIGHT_OPERATION_FIELDS: Record<string, Array<{ name: string; field: string }>> = {
  PAGE_GOTO: [{ name: 'URL', field: 'value' }],
  PAGE_BACK: [],
  PAGE_FORWARD: [],
  PAGE_REFRESH: [],
  PAGE_CLOSE: [],
  CLICK: [
    { name: '定位类型', field: 'locationType' },
    { name: '定位表达式', field: 'locationExpress' },
  ],
  DOUBLE_CLICK: [
    { name: '定位类型', field: 'locationType' },
    { name: '定位表达式', field: 'locationExpress' },
  ],
  RIGHT_CLICK: [
    { name: '定位类型', field: 'locationType' },
    { name: '定位表达式', field: 'locationExpress' },
  ],
  HOVER: [
    { name: '定位类型', field: 'locationType' },
    { name: '定位表达式', field: 'locationExpress' },
  ],
  DRAG_TO: [
    { name: '定位类型', field: 'locationType' },
    { name: '定位表达式', field: 'locationExpress' },
    { name: '目标定位类型', field: 'targetLocationType' },
    { name: '目标定位表达式', field: 'targetLocationExpress' },
  ],
  FILL: [
    { name: '定位类型', field: 'locationType' },
    { name: '定位表达式', field: 'locationExpress' },
    { name: '输入内容', field: 'value' },
  ],
  PRESS_KEY: [
    { name: '定位类型(可选)', field: 'locationType' },
    { name: '定位表达式(可选)', field: 'locationExpress' },
    { name: '按键名', field: 'value' },
  ],
  CHECK: [
    { name: '定位类型', field: 'locationType' },
    { name: '定位表达式', field: 'locationExpress' },
  ],
  UNCHECK: [
    { name: '定位类型', field: 'locationType' },
    { name: '定位表达式', field: 'locationExpress' },
  ],
  SELECT_OPTION: [
    { name: '定位类型', field: 'locationType' },
    { name: '定位表达式', field: 'locationExpress' },
    { name: '选项值', field: 'value' },
  ],
  WAIT_TIMEOUT: [{ name: '等待毫秒', field: 'value' }],
  WAIT_FOR_SELECTOR: [
    { name: '定位类型', field: 'locationType' },
    { name: '定位表达式', field: 'locationExpress' },
  ],
  ASSERT_VISIBLE: [
    { name: '定位类型', field: 'locationType' },
    { name: '定位表达式', field: 'locationExpress' },
  ],
  ASSERT_HIDDEN: [
    { name: '定位类型', field: 'locationType' },
    { name: '定位表达式', field: 'locationExpress' },
  ],
  ASSERT_EXIST: [
    { name: '定位类型', field: 'locationType' },
    { name: '定位表达式', field: 'locationExpress' },
  ],
  ASSERT_NOT_EXIST: [
    { name: '定位类型', field: 'locationType' },
    { name: '定位表达式', field: 'locationExpress' },
  ],
  ASSERT_TEXT_EQUAL: [
    { name: '定位类型', field: 'locationType' },
    { name: '定位表达式', field: 'locationExpress' },
    { name: '期望文本', field: 'expectValue' },
  ],
  ASSERT_TEXT_CONTAIN: [
    { name: '定位类型', field: 'locationType' },
    { name: '定位表达式', field: 'locationExpress' },
    { name: '期望文本', field: 'expectValue' },
  ],
  ASSERT_TITLE_EQUAL: [{ name: '期望标题', field: 'expectValue' }],
  ASSERT_URL_EQUAL: [{ name: '期望URL', field: 'expectValue' }],
  ASSERT_URL_CONTAIN: [{ name: '期望URL片段', field: 'expectValue' }],
}
