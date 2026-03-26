<template>
  <div class="doc-panel">
    <el-row :gutter="16" style="height: 100%">
      <!-- Left: Config -->
      <el-col :span="8">
        <el-card shadow="never" class="panel-card">
          <template #header><span>文档生成</span></template>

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
            <el-form-item label="文档类型">
              <el-select v-model="form.docType" style="width: 100%">
                <el-option label="详细设计文档" value="DESIGN_DOC" />
                <el-option label="API 接口文档" value="API_DOC" />
                <el-option label="类图" value="CLASS_DIAGRAM" />
                <el-option label="时序图" value="SEQUENCE_DIAGRAM" />
              </el-select>
            </el-form-item>
          </el-form>

          <el-button type="primary" :loading="sse.isStreaming.value" @click="generate" style="width: 100%">
            <el-icon><Document /></el-icon>
            {{ sse.isStreaming.value ? '生成中...' : '生成文档' }}
          </el-button>

          <!-- Saved Docs List -->
          <div style="margin-top: 16px">
            <el-divider>历史文档</el-divider>
            <el-empty v-if="!savedDocs.length" description="暂无文档" :image-size="60" />
            <div v-for="doc in savedDocs" :key="doc.id" class="doc-item" @click="viewDoc(doc)">
              <el-icon><Document /></el-icon>
              <span>{{ doc.title }}</span>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- Right: Preview -->
      <el-col :span="16">
        <el-card shadow="never" class="panel-card">
          <template #header>
            <div class="card-header">
              <span>文档预览</span>
              <div>
                <el-button v-if="sse.isStreaming.value" size="small" type="danger" @click="sse.stopStream()">停止</el-button>
                <el-button v-if="sse.data.value" size="small" @click="saveDoc">保存</el-button>
                <el-button v-if="sse.data.value" size="small" @click="copyDoc">复制</el-button>
              </div>
            </div>
          </template>
          <div class="doc-preview">
            <StreamingText
              v-if="sse.data.value"
              :text="sse.data.value"
              :streaming="sse.isStreaming.value"
            />
            <el-empty v-else description="选择项目和文档类型后开始生成" />
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { Document } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import StreamingText from '@/components/common/StreamingText.vue'
import { useSSE } from '@/composables/useSSE'
import { useProjectStore } from '@/stores/project'
import { documentationApi } from '@/api/documentation'

const projectStore = useProjectStore()
const sse = useSSE()
const savedDocs = ref<any[]>([])

const form = reactive({
  projectId: null as number | null,
  docType: 'DESIGN_DOC'
})

function generate() {
  if (!form.projectId) {
    ElMessage.warning('请选择项目')
    return
  }
  sse.startStream('/api/docs/generate', {
    projectId: form.projectId,
    docType: form.docType
  })
}

async function saveDoc() {
  if (!form.projectId) return
  try {
    const typeLabels: Record<string, string> = {
      DESIGN_DOC: '详细设计文档',
      API_DOC: 'API文档',
      CLASS_DIAGRAM: '类图',
      SEQUENCE_DIAGRAM: '时序图'
    }
    await documentationApi.save({
      projectId: form.projectId,
      title: typeLabels[form.docType] || form.docType,
      type: form.docType,
      content: sse.data.value,
      format: 'MARKDOWN'
    })
    ElMessage.success('文档已保存')
    loadDocs()
  } catch {
    ElMessage.error('保存失败')
  }
}

async function loadDocs() {
  if (form.projectId) {
    const { data } = await documentationApi.list(form.projectId)
    savedDocs.value = data
  }
}

function viewDoc(doc: any) {
  sse.data.value = doc.content
}

function copyDoc() {
  navigator.clipboard.writeText(sse.data.value)
  ElMessage.success('已复制')
}
</script>

<style scoped lang="scss">
.doc-panel {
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

.doc-preview {
  min-height: 200px;
}

.doc-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px;
  cursor: pointer;
  border-radius: 4px;
  font-size: 13px;

  &:hover {
    background: var(--bg-secondary);
  }
}
</style>
