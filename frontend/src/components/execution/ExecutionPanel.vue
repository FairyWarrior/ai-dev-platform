<template>
  <div class="execution-panel">
    <el-row :gutter="16" style="height: 100%">
      <!-- Left: Controls -->
      <el-col :span="8">
        <el-card shadow="never" class="panel-card">
          <template #header><span>运行配置</span></template>

          <el-form label-position="top">
            <el-form-item label="项目">
              <el-select v-model="form.projectId" placeholder="选择项目" style="width: 100%">
                <el-option
                  v-for="p in projectStore.projects"
                  :key="p.id"
                  :label="p.name"
                  :value="p.id"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="语言">
              <el-select v-model="form.language" style="width: 100%">
                <el-option label="Java" value="java" />
                <el-option label="Python" value="python" />
                <el-option label="Node.js" value="javascript" />
              </el-select>
            </el-form-item>
            <el-form-item label="自定义命令（可选）">
              <el-input v-model="form.command" placeholder="例如: mvn spring-boot:run" />
            </el-form-item>
            <el-form-item label="入口文件（可选）">
              <el-input v-model="form.entryPoint" placeholder="例如: Main.java" />
            </el-form-item>
          </el-form>

          <div class="action-buttons">
            <el-button type="success" :loading="isRunning" @click="run" style="flex:1">
              <el-icon><VideoPlay /></el-icon> 运行
            </el-button>
            <el-button type="danger" :disabled="!isRunning" @click="stop" style="flex:1">
              <el-icon><VideoPause /></el-icon> 停止
            </el-button>
          </div>
        </el-card>
      </el-col>

      <!-- Right: Output -->
      <el-col :span="16">
        <el-card shadow="never" class="panel-card">
          <template #header>
            <div class="card-header">
              <span>运行输出</span>
              <el-tag :type="isRunning ? 'success' : 'info'" size="small">
                {{ isRunning ? '运行中' : '已停止' }}
              </el-tag>
            </div>
          </template>
          <div class="output-console" ref="consoleRef">
            <pre><code>{{ outputText }}</code></pre>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, nextTick } from 'vue'
import { VideoPlay, VideoPause } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { useProjectStore } from '@/stores/project'
import { executionApi } from '@/api/execution'
import { useWebSocket } from '@/composables/useWebSocket'

const projectStore = useProjectStore()
const ws = useWebSocket()
const consoleRef = ref<HTMLElement>()
const isRunning = ref(false)
const outputText = ref('')
let currentExecutionId = ''

const form = reactive({
  projectId: null as number | null,
  language: 'java',
  command: '',
  entryPoint: ''
})

async function run() {
  if (!form.projectId) {
    ElMessage.warning('请选择项目')
    return
  }

  outputText.value = ''
  try {
    const { data } = await executionApi.run({
      projectId: form.projectId,
      command: form.command || undefined,
      language: form.language,
      entryPoint: form.entryPoint || undefined
    })

    currentExecutionId = data.executionId
    isRunning.value = true

    // Connect WebSocket for real-time output
    ws.connect(`/ws/execution/${currentExecutionId}`, (msg) => {
      try {
        const parsed = JSON.parse(msg)
        if (parsed.type === 'stdout' || parsed.type === 'stderr') {
          outputText.value += parsed.data + '\n'
        } else if (parsed.type === 'exit') {
          outputText.value += `\nProcess exited with code: ${parsed.code}\n`
          isRunning.value = false
          ws.disconnect()
        }
      } catch {
        outputText.value += msg + '\n'
      }
      // Auto-scroll
      nextTick(() => {
        if (consoleRef.value) {
          consoleRef.value.scrollTop = consoleRef.value.scrollHeight
        }
      })
    })
  } catch {
    ElMessage.error('启动失败')
  }
}

async function stop() {
  try {
    await executionApi.stop(currentExecutionId)
    isRunning.value = false
    ws.disconnect()
    outputText.value += '\n--- Process stopped ---\n'
  } catch {
    ElMessage.error('停止失败')
  }
}
</script>

<style scoped lang="scss">
.execution-panel {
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

.action-buttons {
  display: flex;
  gap: 8px;
  margin-top: 16px;
}

.output-console {
  background: #1e1e1e;
  border-radius: 6px;
  padding: 12px;
  height: 100%;
  overflow: auto;
  font-family: 'Consolas', 'Monaco', monospace;
}

.output-console pre {
  margin: 0;
  white-space: pre-wrap;
  word-break: break-all;
}

.output-console code {
  color: #d4d4d4;
  font-size: 13px;
}
</style>
