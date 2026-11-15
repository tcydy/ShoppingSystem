<script setup>
import { computed, ref, watch } from 'vue';
import { resolveImageUrl } from '@/utils/image';

const props = defineProps({
  src: { type: String, default: '' },
  fallback: { type: String, default: '/default-image.png' } // 换成你项目里的默认图路径
});

const isError = ref(false);

// 当母组件切换图片时，重置错误状态
watch(() => props.src, () => {
  isError.value = false;
});

const realSrc = computed(() => {
  if (isError.value) return props.fallback;
  return resolveImageUrl(props.src, props.fallback);
});
</script>

<template>
  <img :src="realSrc" @error="isError = true" v-bind="$attrs" />
</template>