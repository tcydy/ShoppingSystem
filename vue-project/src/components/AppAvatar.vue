
<script setup>
import { computed, ref, watch } from 'vue';
import { resolveImageUrl, FALLBACK_AVATAR } from '@/utils/image';

const props = defineProps({
  src: { type: String, default: '' },
  fallback: { type: String, default: FALLBACK_AVATAR }
});

const isError = ref(false);

watch(() => props.src, () => {
  isError.value = false;
});

const realSrc = computed(() => {
  if (isError.value) return props.fallback;
  return resolveImageUrl(props.src, props.fallback);
});
</script>

<template>
  <!-- 通过 v-bind="$attrs" 把 size、shape 等属性直接透传给 el-avatar -->
  <el-avatar :src="realSrc" @error="isError = true" v-bind="$attrs">
    <!-- 透传插槽（如果母组件写了默认插槽，比如显示首字母） -->
    <slot />
  </el-avatar>
</template>