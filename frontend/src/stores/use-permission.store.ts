import type { IRole } from '~/types/apis/role'

export interface IPermissionUserInfo {
  username: string
  identifier: string
  identityType: string
  /** @deprecated 兼容旧本地缓存 */
  phone?: string
  /** @deprecated 兼容旧本地缓存 */
  mail?: string
}

export const usePermissionStore = defineStore('permission', () => {
  const roles = ref<{ roleList: IRole[] }>({ roleList: [] })
  const userInfo = ref<IPermissionUserInfo>({
    username: '',
    identifier: '',
    identityType: '',
    phone: '',
    mail: '',
  })

  // 请求用户角色信息
  const { execute: fetchUserRole } = useCustomFetch<{
    roleList: IRole[]
    username: string
    identifier: string
    identityType: string
    phone?: string
    mail?: string
  }>(
    '/account-service/api/v1/account/findLoginAccountRole',
    {
      initialData: {
        roleList: [],
        username: '',
        identifier: '',
        identityType: '',
      },
      immediate: false,
      afterFetch(ctx) {
        if (ctx.data && ctx.data.code === 0) {
          roles.value = { roleList: ctx.data.data.roleList || [] }
          const data = ctx.data.data
          userInfo.value = {
            username: data.username || '',
            identifier: data.identifier || data.account || data.phone || data.mail || '',
            identityType: data.identityType || '',
            phone: data.phone || '',
            mail: data.mail || '',
          }
        }
        return ctx
      },
    },
  )

  return {
    roles,
    userInfo,
    fetchUserRole,
  }
},
{
  persist: {
    paths: ['roles', 'userInfo'],
  },
})
