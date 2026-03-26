<template>
  <div class="codegen-panel">
    <el-row :gutter="16" style="height: 100%">
      <!-- Left: Input Panel -->
      <el-col :span="10">
        <el-card shadow="never" class="panel-card">
          <template #header>
            <div class="card-header">
              <span>代码生成</span>
              <el-radio-group v-model="mode" size="small">
                <el-radio-button value="generate">生成</el-radio-button>
                <el-radio-button value="optimize">优化</el-radio-button>
              </el-radio-group>
            </div>
          </template>

          <!-- Generate Mode -->
          <template v-if="mode === 'generate'">
            <el-form label-position="top">
              <el-form-item label="编程语言">
                <el-select v-model="form.language" style="width: 100%">
                  <el-option label="Java" value="java" />
                  <el-option label="Python" value="python" />
                  <el-option label="JavaScript" value="javascript" />
                  <el-option label="TypeScript" value="typescript" />
                  <el-option label="Go" value="go" />
                  <el-option label="SQL" value="sql" />
                </el-select>
              </el-form-item>
              <el-form-item label="需求描述">
                <el-input
                  v-model="form.prompt"
                  type="textarea"
                  :rows="6"
                  placeholder="描述你需要的功能，例如：创建一个用户登录的REST API接口，包含JWT认证..."
                />
              </el-form-item>
              <el-form-item label="参考文档（可选）">
                <el-upload
                  action=""
                  :auto-upload="false"
                  :on-change="handleFileChange"
                  accept=".pdf,.doc,.docx,.txt"
                  :limit="1"
                >
                  <el-button size="small" type="info" plain>
                    <el-icon><Upload /></el-icon> 上传文档
                  </el-button>
                  <template #tip>
                    <div class="el-upload__tip">支持 PDF、Word、TXT</div>
                  </template>
                </el-upload>
              </el-form-item>
            </el-form>
          </template>

          <!-- Optimize Mode -->
          <template v-else>
            <el-form label-position="top">
              <el-form-item label="编程语言">
                <el-select v-model="form.language" style="width: 100%">
                  <el-option label="Java" value="java" />
                  <el-option label="Python" value="python" />
                  <el-option label="JavaScript" value="javascript" />
                </el-select>
              </el-form-item>
              <el-form-item label="待优化代码">
                <MonacoEditor v-model="form.code" :language="form.language" height="200px" />
              </el-form-item>
              <el-form-item label="优化目标">
                <el-input v-model="form.optimizationGoal" placeholder="例如：提高性能、增强可读性..." />
              </el-form-item>
            </el-form>
          </template>

          <el-button type="primary" :loading="sse.isStreaming.value" @click="submit" style="width: 100%">
            <el-icon><MagicStick /></el-icon>
            {{ sse.isStreaming.value ? 'AI 生成中...' : (mode === 'generate' ? '生成代码' : '优化代码') }}
          </el-button>
        </el-card>
      </el-col>

      <!-- Right: Output Panel -->
      <el-col :span="14">
        <el-card shadow="never" class="panel-card result-card">
          <template #header>
            <div class="card-header">
              <span>生成结果</span>
              <div>
                <el-button v-if="sse.isStreaming.value" size="small" type="danger" @click="sse.stopStream()">
                  停止
                </el-button>
                <el-button v-if="sse.data.value" size="small" @click="copyResult">
                  <el-icon><CopyDocument /></el-icon> 复制
                </el-button>
              </div>
            </div>
          </template>
          <div class="result-area">
            <StreamingText
              v-if="sse.data.value"
              :text="sse.data.value"
              :streaming="sse.isStreaming.value"
            />
            <el-empty v-else description="等待生成..." />
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { Upload, MagicStick, CopyDocument } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import MonacoEditor from '@/components/common/MonacoEditor.vue'
import StreamingText from '@/components/common/StreamingText.vue'
import { useSSE } from '@/composables/useSSE'
import { codegenApi } from '@/api/codegen'

const mode = ref<'generate' | 'optimize'>('generate')
const sse = useSSE()
const form = reactive({
  prompt: '',
  language: 'java',
  code: '',
  optimizationGoal: 'performance and readability',
  documentText: ''
})

async function handleFileChange(uploadFile: any) {
  try {
    const { data } = await codegenApi.uploadDocument(uploadFile.raw)
    form.documentText = data.extractedText
    ElMessage.success('文档解析成功')
  } catch {
    ElMessage.error('文档解析失败')
  }
}

function submit() {
  if (mode.value === 'generate') {
    if (!form.prompt.trim()) {
      ElMessage.warning('请输入需求描述')
      return
    }
    sse.startStream('/api/codegen/generate', {
      prompt: form.prompt,
      language: form.language,
      documentText: form.documentText || undefined
    })
  } else {
    if (!form.code.trim()) {
      ElMessage.warning('请输入待优化代码')
      return
    }
    sse.startStream('/api/codegen/optimize', {
      code: form.code,
      language: form.language,
      optimizationGoal: form.optimizationGoal
    })
  }
}

function copyResult() {
  navigator.clipboard.writeText(sse.data.value)
  ElMessage.success('已复制到剪贴板')
}
</script>

<style scoped lang="scss">
.codegen-panel {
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

.result-card .result-area {
  min-height: 200px;
}
</style>
