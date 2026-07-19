export const defaultWithIUIPwElement: IUIPwElement = {
  id: -1,
  moduleId: -1,
  name: '默认名称',
  description: '无描述',
  locationType: 'CSS_SELECTOR',
  locationExpress: '',
  createAccountId: -1,
  updateAccountId: -1,
  gmtCreate: new Date(),
  gmtModified: new Date(),
}

export interface IUIPwElement {
  id: number
  moduleId: number
  name: string
  locationType: string
  locationExpress: string
  description: string
  createAccountId: number
  updateAccountId: number
  gmtCreate: Date
  gmtModified: Date
}
