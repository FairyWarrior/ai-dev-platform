<template>
  <div class="test-panel">
    <el-row :gutter="16" style="height: 100%">
      <!-- Left: Input -->
      <el-col :span="10">
        <el-card shadow="never" class="panel-card">
          <template #header><span>单元测试生成</span></template>

          <el-form label-position="top">
            <el-form-item label="编程语言">
              <el-select v-model="form.language" style="width: 100%">
                <el-option label="Java" value="java" />
                <el-option label="Python" value="python" />
                <el-option label="JavaScript" value="javascript" />
              </el-select>
            </el-form-item>
            <el-form-item label="测试框架">
              <el-select v-model="form.framework" placeholder="自动检测" style="width: 100%">
                <el-option label="自动检测" value="" />
                <el-option label="JUnit 5" value="JUnit 5" />
                <el-option label="pytest" value="pytest" />
                <el-option label="Jest" value="Jest" />
              </el-select>
            </el-form-item>
            <el-form-item label="源代码">
              <MonacoEditor v-model="form.sourceCode" :language="form.language" height="300px" />
            </el-form-item>
          </el-form>

          <el-button type="primary" :loading="sse.isStreaming.value" @click="generate" style="width: 100%">
            <el-icon><Checked /></el-icon>
            {{ sse.isStreaming.value ? '生成中...' : '生成单元测试' }}
          </el-button>
        </el-card>
      </el-col>

      <!-- Right: Result -->
      <el-col :span="14">
        <el-card shadow="never" class="panel-card">
          <template #header>
            <div class="card-header">
              <span>生成的测试代码</span>
              <el-button v-if="sse.data.value" size="small" @click="copyResult">
                <el-icon><CopyDocument /></el-icon> 复制
              </el-button>
            </div>
          </template>
          <StreamingText
            v-if="sse.data.value"
            :text="sse.data.value"
            :streaming="sse.isStreaming.value"
          />
          <el-empty v-else description="粘贴源代码后点击生成" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { reactive } from 'vue'
import { Checked, CopyDocument } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import MonacoEditor from '@/components/common/MonacoEditor.vue'
import StreamingText from '@/components/common/StreamingText.vue'
import { useSSE } from '@/composables/useSSE'

const sse = useSSE()

const form = reactive({
  sourceCode: '',
  language: 'java',
  framework: ''
})

function generate() {
  if (!form.sourceCode.trim()) {
    ElMessage.warning('请输入源代码')
    return
  }
  sse.startStream('/api/testing/generate', {
    sourceCode: form.sourceCode,
    language: form.language,
    framework: form.framework || undefined
  })
}

function copyResult() {
  navigator.clipboard.writeText(sse.data.value)
  ElMessage.success('已复制')
}
</script>

<style scoped lang="scss">
.test-panel {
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
</style>
