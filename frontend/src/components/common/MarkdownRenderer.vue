<template>
  <div class="markdown-body" v-html="renderedHtml"></div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { marked } from 'marked'
import { markedHighlight } from 'marked-highlight'
import hljs from 'highlight.js'
import 'highlight.js/styles/github-dark.css'

const props = defineProps<{
  content: string
}>()

// Use marked-highlight extension for syntax highlighting (marked v5+ compatible)
marked.use(
  markedHighlight({
    langPrefix: 'hljs language-',
    highlight(code: string, lang: string) {
      if (lang && hljs.getLanguage(lang)) {
        return hljs.highlight(code, { language: lang }).value
      }
      return hljs.highlightAuto(code).value
    }
  })
)

// Enable GFM and breaks (single \n renders as <br>)
marked.use({
  breaks: true,
  gfm: true
})

const renderedHtml = computed(() => {
  return marked(props.content || '') as string
})
</script>

<style scoped>
.markdown-body {
  font-size: 14px;
  line-height: 1.8;
  word-break: break-word;
  color: var(--text-primary);
}

/* Paragraphs */
.markdown-body :deep(p) {
  margin: 8px 0;
}

/* Headings */
.markdown-body :deep(h1),
.markdown-body :deep(h2),
.markdown-body :deep(h3),
.markdown-body :deep(h4),
.markdown-body :deep(h5),
.markdown-body :deep(h6) {
  margin-top: 20px;
  margin-bottom: 10px;
  font-weight: 600;
  line-height: 1.4;
}

.markdown-body :deep(h1) { font-size: 1.6em; }
.markdown-body :deep(h2) { font-size: 1.4em; }
.markdown-body :deep(h3) { font-size: 1.2em; }
.markdown-body :deep(h4) { font-size: 1.1em; }

/* Code blocks */
.markdown-body :deep(pre) {
  background: #1e1e1e;
  border-radius: 8px;
  padding: 16px;
  margin: 12px 0;
  overflow-x: auto;
}

.markdown-body :deep(pre code) {
  font-family: 'Consolas', 'Monaco', 'Courier New', monospace;
  font-size: 13px;
  line-height: 1.6;
  color: #d4d4d4;
  background: none;
  padding: 0;
  border-radius: 0;
}

/* Inline code */
.markdown-body :deep(code) {
  font-family: 'Consolas', 'Monaco', 'Courier New', monospace;
  font-size: 13px;
}

.markdown-body :deep(p code),
.markdown-body :deep(li code),
.markdown-body :deep(td code) {
  background: var(--bg-secondary, #f0f0f0);
  color: var(--text-primary, #c7254e);
  padding: 2px 6px;
  border-radius: 4px;
  font-size: 0.9em;
}

/* Lists */
.markdown-body :deep(ul),
.markdown-body :deep(ol) {
  padding-left: 2em;
  margin: 8px 0;
}

.markdown-body :deep(li) {
  margin: 4px 0;
  line-height: 1.7;
}

.markdown-body :deep(li > ul),
.markdown-body :deep(li > ol) {
  margin: 2px 0;
}

/* Blockquotes */
.markdown-body :deep(blockquote) {
  border-left: 4px solid var(--accent-color, #409eff);
  margin: 12px 0;
  padding: 8px 16px;
  background: var(--bg-secondary, #f6f8fa);
  border-radius: 0 6px 6px 0;
  color: var(--text-secondary, #666);
}

.markdown-body :deep(blockquote p) {
  margin: 4px 0;
}

/* Tables */
.markdown-body :deep(table) {
  border-collapse: collapse;
  width: 100%;
  margin: 12px 0;
  overflow-x: auto;
  display: block;
}

.markdown-body :deep(th) {
  border: 1px solid var(--border-color);
  padding: 8px 12px;
  background: var(--bg-secondary, #f6f8fa);
  font-weight: 600;
}

.markdown-body :deep(td) {
  border: 1px solid var(--border-color);
  padding: 8px 12px;
}

.markdown-body :deep(tr:nth-child(even)) {
  background: var(--bg-secondary, #f9f9f9);
}

/* Horizontal rules */
.markdown-body :deep(hr) {
  border: none;
  border-top: 1px solid var(--border-color, #e0e0e0);
  margin: 20px 0;
}

/* Links */
.markdown-body :deep(a) {
  color: var(--accent-color, #409eff);
  text-decoration: none;
}

.markdown-body :deep(a:hover) {
  text-decoration: underline;
}

/* Images */
.markdown-body :deep(img) {
  max-width: 100%;
  border-radius: 6px;
}

/* Strong / emphasis */
.markdown-body :deep(strong) {
  font-weight: 600;
}
</style>
