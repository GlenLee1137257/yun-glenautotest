import { createFetch } from '@vueuse/core'
import { message } from 'ant-design-vue'
//测试 ip
// export const baseUrl = 'http://192.168.3.138:8000'
//线上 ip
// export const baseUrl = 'http://120.25.217.15:8000'
// 使用相对路径，通过 Nginx 代理到网关
export const baseUrl = ''

const PUBLIC_API_PATHS = [
  '/account-service/api/v1/account/login',
  '/account-service/api/v1/account/register',
  '/account-service/api/v1/account/logout',
]

function isPublicApi(url: string) {
  return PUBLIC_API_PATHS.some((path) => url.includes(path))
}

function isAuthNoiseMessage(msg?: string) {
  if (!msg) return false
  return (
    msg.includes('未能读取到有效 token') ||
    msg.includes('token 无效') ||
    msg.includes('token 已过期') ||
    msg.includes('当前会话未登录') ||
    msg.includes('未按照指定前缀提交 token')
  )
}

export const useCustomFetch = createFetch({
  baseUrl,
  options: {
    afterFetch(ctx) {
      if (ctx.data) {
        ctx.data = JSON.parse(ctx.data)
        if (ctx.data.code !== 0) {
          const globalConfigStore = useGlobalConfigStore()
          const msg = ctx.data.msg ?? ctx.data.message
          // 退出登录后或未登录时，忽略鉴权类噪声提示
          if (!globalConfigStore.isLogin && isAuthNoiseMessage(msg)) {
            return ctx
          }
          message.error(msg)
        }
      }
      return ctx
    },
    beforeFetch({ options, url, cancel }) {
      const globalConfigStore = useGlobalConfigStore()
      if (!options.method) return

      // 未登录时拦截受保护接口，避免退出后残留请求弹出 token 错误
      if (!globalConfigStore.isLogin && !isPublicApi(url)) {
        cancel()
        return
      }

      if (globalConfigStore.isLogin) {
        options.headers = {
          ...options.headers,
          satoken: `${globalConfigStore.loginToken}`,
        }

        // 获取 projectId，如果无效则不添加到请求中
        const projectId = globalConfigStore.config.projectId
        const isValidProjectId = projectId != null && projectId !== undefined && !isNaN(Number(projectId)) && projectId > 0

        if (
          ['POST', 'PUT'].includes(options.method.toUpperCase()) &&
          options.body
        ) {
          const bodyData = JSON.parse(options.body as string)
          // 只有当 projectId 有效时才添加
          if (isValidProjectId) {
            bodyData.projectId = projectId
          }
          options.body = JSON.stringify(bodyData)
        } else if (options.method === 'GET') {
          // 只有当 projectId 有效且 URL 中不包含 projectId 参数时才添加
          // 对于某些不需要 projectId 的接口（如登录、获取用户信息等），避免强制添加
          if (isValidProjectId && !url.includes('projectId=') && !url.includes('/login') && !url.includes('findLoginAccountRole')) {
            url = handleParams(url, {
              projectId: projectId,
            })
          }
        }
      }

      return {
        url,
        options,
      }
    },
  },
  fetchOptions: {
    headers: {
      'Content-Type': 'application/json',
    },
  },
})
