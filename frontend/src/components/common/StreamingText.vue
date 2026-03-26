<template>
  <div class="streaming-text">
    <MarkdownRenderer :content="text" />
    <span v-if="streaming" class="streaming-cursor"></span>
  </div>
</template>

<script setup lang="ts">
import MarkdownRenderer from './MarkdownRenderer.vue'

defineProps<{
  text: string
  streaming?: boolean
}>()
</script>

<style scoped>
.streaming-text {
  min-height: 40px;
}

.streaming-cursor::after {
  content: '▊';
  animation: blink 1s step-end infinite;
  color: var(--accent-color);
}

@keyframes blink {
  0%, 50% { opacity: 1; }
  51%, 100% { opacity: 0; }
}
</style>
