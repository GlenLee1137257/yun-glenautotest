<!--
  Glen AutoTest Platform
  
  @Description 图片懒加载组件
  @Author Glen Team
  @Remark 封装的图片懒加载组件，可直接在模板中使用
  @Version 1.0
-->

<template>
  <div class="lazy-image-wrapper" :class="{ 'is-loaded': isLoaded }">
    <img
      ref="imgRef"
      :src="imgSrc"
      :alt="alt"
      :class="['lazy-image', { 'loaded': isLoaded }]"
      v-bind="$attrs"
    />
    <div v-if="!isLoaded && showLoading" class="lazy-image-loading">
      <span class="loading-spinner"></span>
      <span v-if="loadingText">{{ loadingText }}</span>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useLazyImage } from '~/composables/useLazyImage'

interface Props {
  /**
   * 图片 URL
   */
  src: string
  /**
   * 图片 alt 属性
   */
  alt?: string
  /**
   * 占位图片 URL
   */
  placeholder?: string
  /**
   * 是否显示加载动画
   */
  showLoading?: boolean
  /**
   * 加载文本
   */
  loadingText?: string
  /**
   * 根边距（提前加载距离）
   */
  rootMargin?: string
}

const props = withDefaults(defineProps<Props>(), {
  alt: '图片',
  placeholder: undefined,
  showLoading: true,
  loadingText: '',
  rootMargin: '50px',
})

const { imgRef, imgSrc, isLoaded } = useLazyImage(
  computed(() => props.src),
  {
    placeholder: props.placeholder,
    rootMargin: props.rootMargin,
  }
)
</script>

<style scoped>
.lazy-image-wrapper {
  position: relative;
  display: inline-block;
  overflow: hidden;
  background-color: #f5f5f5;
}

.lazy-image {
  display: block;
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: opacity 0.3s ease-in-out;
  opacity: 0.6;
}

.lazy-image.loaded {
  opacity: 1;
}

.lazy-image-loading {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  color: #999;
  font-size: 12px;
}

.loading-spinner {
  width: 24px;
  height: 24px;
  border: 3px solid #f3f3f3;
  border-top: 3px solid #1890ff;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.is-loaded .lazy-image-loading {
  display: none;
}
</style>
