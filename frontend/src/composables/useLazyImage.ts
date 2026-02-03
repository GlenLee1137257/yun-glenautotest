/**
 * Glen AutoTest Platform
 * 
 * @Description 图片懒加载 Composable
 * @Author Glen Team
 * @Remark 使用 Intersection Observer API 实现图片懒加载，提升页面性能
 * @Version 1.0
 */

import { useIntersectionObserver } from '@vueuse/core'

interface UseLazyImageOptions {
  /**
   * 占位图片 URL
   */
  placeholder?: string
  /**
   * 根边距，用于提前加载（例如：'50px' 表示距离可视区域50px时开始加载）
   */
  rootMargin?: string
  /**
   * 触发阈值（0-1之间）
   */
  threshold?: number
}

/**
 * 图片懒加载 Composable
 * 
 * 使用方式：
 * ```vue
 * <script setup>
 * const { imgRef, imgSrc, isLoaded } = useLazyImage(actualImageUrl, {
 *   placeholder: '/path/to/placeholder.png',
 *   rootMargin: '50px'
 * })
 * </script>
 * 
 * <template>
 *   <img 
 *     ref="imgRef" 
 *     :src="imgSrc" 
 *     :class="{ 'loaded': isLoaded }"
 *     alt="懒加载图片" 
 *   />
 * </template>
 * ```
 * 
 * @param imageUrl 实际图片 URL
 * @param options 配置选项
 * @returns { imgRef, imgSrc, isLoaded, isVisible }
 */
export function useLazyImage(
  imageUrl: MaybeRef<string>,
  options: UseLazyImageOptions = {}
) {
  const {
    placeholder = 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMTAwIiBoZWlnaHQ9IjEwMCIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj48cmVjdCB3aWR0aD0iMTAwIiBoZWlnaHQ9IjEwMCIgZmlsbD0iI2VlZSIvPjx0ZXh0IHg9IjUwJSIgeT0iNTAlIiBmb250LXNpemU9IjE0IiBmaWxsPSIjOTk5IiB0ZXh0LWFuY2hvcj0ibWlkZGxlIiBkb21pbmFudC1iYXNlbGluZT0ibWlkZGxlIj5sb2FkaW5nLi4uPC90ZXh0Pjwvc3ZnPg==',
    rootMargin = '50px',
    threshold = 0.01,
  } = options

  const imgRef = ref<HTMLImageElement>()
  const isVisible = ref(false)
  const isLoaded = ref(false)
  const imgSrc = ref(placeholder)

  // 使用 Intersection Observer 监听图片是否进入可视区域
  const { stop } = useIntersectionObserver(
    imgRef,
    ([{ isIntersecting }]) => {
      if (isIntersecting && !isLoaded.value) {
        isVisible.value = true
        
        // 加载实际图片
        const img = new Image()
        img.onload = () => {
          imgSrc.value = unref(imageUrl)
          isLoaded.value = true
          console.log('[useLazyImage] 图片加载成功:', unref(imageUrl))
        }
        img.onerror = () => {
          console.error('[useLazyImage] 图片加载失败:', unref(imageUrl))
          // 加载失败时使用默认占位图
          imgSrc.value = placeholder
        }
        img.src = unref(imageUrl)
        
        // 停止观察
        stop()
      }
    },
    {
      rootMargin,
      threshold,
    }
  )

  // 监听 imageUrl 变化
  watch(() => unref(imageUrl), (newUrl) => {
    if (isLoaded.value && newUrl) {
      // 如果已加载过，直接更新
      imgSrc.value = newUrl
    }
  })

  return {
    imgRef,
    imgSrc,
    isLoaded,
    isVisible,
  }
}

/**
 * 批量图片懒加载 Composable
 * 
 * 用于列表场景，批量管理多个图片的懒加载
 * 
 * @param imageUrls 图片URL列表
 * @param options 配置选项
 * @returns { getImageProps }
 */
export function useLazyImages(
  imageUrls: MaybeRef<string[]>,
  options: UseLazyImageOptions = {}
) {
  const imageStates = reactive<Map<string, {
    isLoaded: boolean
    isVisible: boolean
    currentSrc: string
  }>>(new Map())

  const getImageProps = (url: string) => {
    if (!imageStates.has(url)) {
      imageStates.set(url, {
        isLoaded: false,
        isVisible: false,
        currentSrc: options.placeholder || '',
      })
    }
    return imageStates.get(url)!
  }

  return {
    getImageProps,
  }
}
