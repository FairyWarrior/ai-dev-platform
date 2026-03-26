<template>
  <div class="diagnosis-panel">
    <el-row :gutter="16" style="height: 100%">
      <!-- Left: Input -->
      <el-col :span="10">
        <el-card shadow="never" class="panel-card">
          <template #header><span>问题诊断</span></template>

          <el-form label-position="top">
            <el-form-item label="错误日志 / 堆栈信息">
              <el-input
                v-model="form.errorLog"
                type="textarea"
                :rows="8"
                placeholder="粘贴错误日志或堆栈信息..."
              />
            </el-form-item>
            <el-form-item label="相关源代码（可选）">
              <MonacoEditor v-model="form.sourceCode" :language="form.language" height="200px" />
            </el-form-item>
            <el-form-item label="编程语言">
              <el-select v-model="form.language" style="width: 100%">
                <el-option label="Java" value="java" />
                <el-option label="Python" value="python" />
                <el-option label="JavaScript" value="javascript" />
                <el-option label="其他" value="" />
              </el-select>
            </el-form-item>
          </el-form>

          <div style="display: flex; gap: 8px">
            <el-button type="primary" :loading="sse.isStreaming.value" @click="analyze" style="flex: 1">
              <el-icon><Search /></el-icon> 分析问题
            </el-button>
            <el-button type="warning" :loading="sse.isStreaming.value" @click="suggestFix" style="flex: 1">
              <el-icon><MagicStick /></el-icon> 生成修复
            </el-button>
          </div>
        </el-card>
      </el-col>

      <!-- Right: Analysis Result -->
      <el-col :span="14">
        <el-card shadow="never" class="panel-card">
          <template #header>
            <div class="card-header">
              <span>诊断结果</span>
              <el-button v-if="sse.isStreaming.value" size="small" type="danger" @click="sse.stopStream()">停止</el-button>
            </div>
          </template>
          <div class="result-area">
            <StreamingText
              v-if="sse.data.value"
              :text="sse.data.value"
              :streaming="sse.isStreaming.value"
            />
            <el-empty v-else description="粘贴错误日志后点击分析" />
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { reactive } from 'vue'
import { Search, MagicStick } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import MonacoEditor from '@/components/common/MonacoEditor.vue'
import StreamingText from '@/components/common/StreamingText.vue'
import { useSSE } from '@/composables/useSSE'

const sse = useSSE()

const form = reactive({
  errorLog: '',
  sourceCode: '',
  language: 'java'
})

function analyze() {
  if (!form.errorLog.trim()) {
    ElMessage.warning('请输入错误日志')
    return
  }
  sse.startStream('/api/diagnosis/analyze', {
    errorLog: form.errorLog,
    sourceCode: form.sourceCode || undefined,
    language: form.language || undefined
  })
}

function suggestFix() {
  if (!form.errorLog.trim()) {
    ElMessage.warning('请输入错误日志')
    return
  }
  sse.startStream('/api/diagnosis/suggest-fix', {
    errorLog: form.errorLog,
    sourceCode: form.sourceCode || undefined,
    language: form.language || undefined
  })
}
</script>

<style scoped lang="scss">
.diagnosis-panel {
  height: calc(100vh - var(--header-height) - 48px);
}

.panel-card {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.panel-card :deep(.el-card__body) {
  flex: 1;
  overflow: auto;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.result-area {
  min-height: 200px;
}
</style>
