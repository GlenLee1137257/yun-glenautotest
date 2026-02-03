<!--
  Glen AutoTest Platform
  
  @Description UI测试报告详情页面 - 图片懒加载示例
  @Author Glen Team
  @Remark 演示如何在报告中使用图片懒加载功能
  @Version 1.0
  
  使用说明：
  1. 引入 LazyImage 组件或 useLazyImage composable
  2. 将原有的 <img> 标签替换为 <LazyImage>
  3. 或使用 useLazyImage 实现自定义懒加载逻辑
-->

<template>
  <div class="ui-report-details">
    <!-- 示例1：使用 LazyImage 组件 -->
    <div class="screenshot-list">
      <h3>测试步骤截图</h3>
      <div class="screenshot-grid">
        <div 
          v-for="(screenshot, index) in screenshots" 
          :key="index"
          class="screenshot-item"
        >
          <LazyImage
            :src="screenshot.url"
            :alt="`步骤${index + 1}截图`"
            class="screenshot-img"
            :show-loading="true"
            loading-text="加载中..."
            root-margin="100px"
          />
          <div class="screenshot-info">
            <span>步骤 {{ index + 1 }}</span>
            <span>{{ screenshot.stepName }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 示例2：使用 useLazyImage composable -->
    <div class="failure-screenshots">
      <h3>失败截图</h3>
      <div 
        v-for="(failure, index) in failureScreenshots" 
        :key="index"
        class="failure-item"
      >
        <img
          :ref="el => setImageRef(el, index)"
          :src="failure.currentSrc"
          :alt="`失败截图${index + 1}`"
          class="failure-img"
          :class="{ 'loaded': failure.isLoaded }"
        />
        <div class="failure-info">
          <p>{{ failure.errorMessage }}</p>
          <p class="time">{{ failure.timestamp }}</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useLazyImage } from '~/composables/useLazyImage'

interface Screenshot {
  url: string
  stepName: string
}

interface FailureScreenshot {
  url: string
  errorMessage: string
  timestamp: string
  currentSrc: string
  isLoaded: boolean
}

// 模拟数据（实际应从API获取）
const screenshots = ref<Screenshot[]>([
  { url: '/api/screenshots/step1.png', stepName: '打开登录页' },
  { url: '/api/screenshots/step2.png', stepName: '输入用户名' },
  { url: '/api/screenshots/step3.png', stepName: '输入密码' },
  { url: '/api/screenshots/step4.png', stepName: '点击登录' },
  { url: '/api/screenshots/step5.png', stepName: '验证登录成功' },
])

const failureScreenshots = ref<FailureScreenshot[]>([
  { 
    url: '/api/screenshots/failure1.png', 
    errorMessage: '元素未找到：#username',
    timestamp: '2026-01-31 10:30:25',
    currentSrc: '',
    isLoaded: false,
  },
])

// 为失败截图创建懒加载实例
const imageRefs = new Map<number, any>()

const setImageRef = (el: any, index: number) => {
  if (el && !imageRefs.has(index)) {
    const failure = failureScreenshots.value[index]
    const { imgSrc, isLoaded } = useLazyImage(failure.url, {
      rootMargin: '100px',
    })
    
    watch(imgSrc, (newSrc) => {
      failure.currentSrc = newSrc
    })
    
    watch(isLoaded, (loaded) => {
      failure.isLoaded = loaded
    })
    
    imageRefs.set(index, { imgSrc, isLoaded })
  }
}

onMounted(() => {
  console.log('[UI报告] 页面已加载，图片将按需懒加载')
})
</script>

<style scoped>
.ui-report-details {
  padding: 20px;
}

.screenshot-list,
.failure-screenshots {
  margin-bottom: 40px;
}

.screenshot-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
  margin-top: 16px;
}

.screenshot-item {
  border: 1px solid #e8e8e8;
  border-radius: 4px;
  overflow: hidden;
  transition: box-shadow 0.3s;
}

.screenshot-item:hover {
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.screenshot-img {
  width: 100%;
  height: 200px;
  object-fit: cover;
}

.screenshot-info {
  padding: 12px;
  display: flex;
  justify-content: space-between;
  background-color: #fafafa;
  font-size: 14px;
}

.failure-item {
  display: flex;
  gap: 16px;
  padding: 16px;
  border: 1px solid #ffccc7;
  border-radius: 4px;
  background-color: #fff2f0;
  margin-bottom: 16px;
}

.failure-img {
  width: 200px;
  height: 150px;
  object-fit: cover;
  border-radius: 4px;
  opacity: 0.6;
  transition: opacity 0.3s;
}

.failure-img.loaded {
  opacity: 1;
}

.failure-info {
  flex: 1;
}

.failure-info p {
  margin: 0 0 8px 0;
  color: #cf1322;
}

.failure-info .time {
  color: #8c8c8c;
  font-size: 12px;
}
</style>
