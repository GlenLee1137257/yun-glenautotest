/**
 * Glen AutoTest Platform
 * 
 * @Description 项目列表请求缓存 Composable
 * @Author Glen Team
 * @Remark 通过缓存机制减少重复请求，提升用户体验
 * @Version 1.0
 */

import { useStorage } from '@vueuse/core'

interface IProject {
  id: number
  projectName: string
  projectDesc?: string
  projectAdmin?: number
  projectAdminName?: string
  createTime?: string
  updateTime?: string
}

const projectListCache = useStorage<IProject[]>('glen_project_list', [])
const lastFetchTime = useStorage<number>('glen_project_fetch_time', 0)
const CACHE_DURATION = 5 * 60 * 1000 // 5分钟缓存

/**
 * 项目列表管理 Composable
 * 
 * 功能：
 * 1. 自动缓存项目列表数据到 localStorage
 * 2. 5分钟内重复请求直接使用缓存
 * 3. 支持强制刷新
 * 4. 支持手动清除缓存
 * 
 * @returns {Object} { projects, isLoading, fetchProjects, clearCache }
 */
export function useProjectList() {
  const isLoading = ref(false)
  
  const fetchProjects = async (forceRefresh = false) => {
    const now = Date.now()
    
    // 如果缓存有效且不是强制刷新，直接使用缓存
    if (!forceRefresh && 
        projectListCache.value.length > 0 && 
        now - lastFetchTime.value < CACHE_DURATION) {
      console.log('[useProjectList] 使用缓存数据，剩余有效时间:', 
        Math.floor((CACHE_DURATION - (now - lastFetchTime.value)) / 1000), '秒')
      return projectListCache.value
    }
    
    isLoading.value = true
    try {
      const response = await fetch('/engine-service/api/v1/project/list', {
        method: 'GET',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': useGlobalConfigStore().loginToken || '',
        },
      })
      
      if (!response.ok) {
        throw new Error(`HTTP error! status: ${response.status}`)
      }
      
      const data = await response.json()
      
      if (data.code === 0 && data.data) {
        // 更新缓存
        projectListCache.value = data.data
        lastFetchTime.value = now
        console.log('[useProjectList] 数据已更新并缓存，项目数量:', data.data.length)
        
        return data.data
      } else {
        throw new Error(data.msg || '获取项目列表失败')
      }
    } catch (error) {
      console.error('[useProjectList] 获取项目列表失败:', error)
      // 如果请求失败但有缓存数据，返回缓存数据
      if (projectListCache.value.length > 0) {
        console.log('[useProjectList] 请求失败，使用过期缓存数据')
        return projectListCache.value
      }
      throw error
    } finally {
      isLoading.value = false
    }
  }
  
  const clearCache = () => {
    projectListCache.value = []
    lastFetchTime.value = 0
    console.log('[useProjectList] 缓存已清除')
  }
  
  return {
    projects: projectListCache,
    isLoading,
    fetchProjects,
    clearCache,
  }
}
