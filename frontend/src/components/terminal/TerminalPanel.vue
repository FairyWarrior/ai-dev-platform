<template>
  <div class="terminal-panel">
    <el-row :gutter="16" style="height: 100%">
      <!-- Left: Controls -->
      <el-col :span="8">
        <el-card shadow="never" class="panel-card">
          <template #header><span>CLI 终端</span></template>

          <el-tabs v-model="activeTab">
            <!-- Local Terminal -->
            <el-tab-pane label="本地终端" name="local">
              <el-button type="primary" @click="openLocalTerminal" style="width: 100%; margin-bottom: 16px">
                <el-icon><Monitor /></el-icon> 打开本地终端
              </el-button>
            </el-tab-pane>

            <!-- SSH -->
            <el-tab-pane label="SSH 远程" name="ssh">
              <el-form label-position="top" size="small">
                <el-form-item label="主机">
                  <el-input v-model="sshForm.host" placeholder="192.168.1.100" />
                </el-form-item>
                <el-form-item label="端口">
                  <el-input-number v-model="sshForm.port" :min="1" :max="65535" style="width: 100%" />
                </el-form-item>
                <el-form-item label="用户名">
                  <el-input v-model="sshForm.username" />
                </el-form-item>
                <el-form-item label="密码">
                  <el-input v-model="sshForm.password" type="password" show-password />
                </el-form-item>
              </el-form>
              <el-button type="primary" @click="openSSHTerminal" style="width: 100%">
                <el-icon><Connection /></el-icon> 连接
              </el-button>
            </el-tab-pane>
          </el-tabs>

          <!-- AI Command -->
          <el-divider>AI 命令助手</el-divider>
          <el-input
            v-model="aiPrompt"
            type="textarea"
            :rows="3"
            placeholder="用自然语言描述你想执行的操作..."
          />
          <el-button type="success" :loading="aiSSE.isStreaming.value" @click="aiSuggestCommand" style="width: 100%; margin-top: 8px">
            <el-icon><MagicStick /></el-icon> AI 生成命令
          </el-button>
          <div v-if="aiSSE.data.value" class="ai-result">
            <StreamingText :text="aiSSE.data.value" :streaming="aiSSE.isStreaming.value" />
          </div>
        </el-card>
      </el-col>

      <!-- Right: Terminal -->
      <el-col :span="16">
        <el-card shadow="never" class="panel-card terminal-card">
          <template #header>
            <div class="card-header">
              <span>终端</span>
              <el-tag v-if="ws.connected.value" type="success" size="small">已连接</el-tag>
              <el-tag v-else type="info" size="small">未连接</el-tag>
            </div>
          </template>
          <div ref="terminalRef" class="terminal-container"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { Monitor, Connection, MagicStick } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { Terminal } from '@xterm/xterm'
import { FitAddon } from '@xterm/addon-fit'
import '@xterm/xterm/css/xterm.css'
import StreamingText from '@/components/common/StreamingText.vue'
import { useWebSocket } from '@/composables/useWebSocket'
import { useSSE } from '@/composables/useSSE'

const ws = useWebSocket()
const aiSSE = useSSE()
const terminalRef = ref<HTMLElement>()
const activeTab = ref('local')
const aiPrompt = ref('')
let term: Terminal | null = null
let fitAddon: FitAddon | null = null

const sshForm = reactive({
  host: '',
  port: 22,
  username: 'root',
  password: ''
})

onMounted(() => {
  term = new Terminal({
    cursorBlink: true,
    fontSize: 14,
    fontFamily: "'Consolas', 'Monaco', monospace",
    theme: {
      background: '#1e1e1e',
      foreground: '#d4d4d4',
      cursor: '#d4d4d4'
    }
  })

  fitAddon = new FitAddon()
  term.loadAddon(fitAddon)

  if (terminalRef.value) {
    term.open(terminalRef.value)
    fitAddon.fit()
  }

  term.onData((data) => {
    ws.send(data)
  })

  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  term?.dispose()
  window.removeEventListener('resize', handleResize)
})

function handleResize() {
  fitAddon?.fit()
}

function openLocalTerminal() {
  // For local terminal, we use a placeholder session ID
  // In production, you'd call the API to create a session first
  ws.disconnect()
  ws.connect('/ws/terminal/local-1', (data) => {
    term?.write(data)
  })
  term?.clear()
  ElMessage.success('本地终端已连接')
}

function openSSHTerminal() {
  if (!sshForm.host || !sshForm.username) {
    ElMessage.warning('请填写主机和用户名')
    return
  }
  ws.disconnect()
  ws.connect('/ws/terminal/ssh-1', (data) => {
    term?.write(data)
  })
  term?.clear()
  ElMessage.success('SSH 连接中...')
}

function aiSuggestCommand() {
  if (!aiPrompt.value.trim()) {
    ElMessage.warning('请描述你想执行的操作')
    return
  }
  aiSSE.startStream('/api/terminal/ai-command', {
    description: aiPrompt.value
  })
}
</script>

<style scoped lang="scss">
.terminal-panel {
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

.terminal-card :deep(.el-card__body) {
  padding: 0;
}

.terminal-container {
  height: 100%;
  padding: 4px;
  background: #1e1e1e;
}

.ai-result {
  margin-top: 12px;
  padding: 8px;
  background: var(--bg-secondary);
  border-radius: 4px;
  font-size: 13px;
  max-height: 200px;
  overflow: auto;
}
</style>
