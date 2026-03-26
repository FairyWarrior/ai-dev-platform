<template>
  <el-container class="main-layout">
    <!-- Sidebar -->
    <el-aside :width="appStore.sidebarCollapsed ? '64px' : '220px'" class="sidebar">
      <div class="logo" @click="appStore.toggleSidebar">
        <el-icon :size="24"><Cpu /></el-icon>
        <span v-show="!appStore.sidebarCollapsed" class="logo-text">AI Dev</span>
      </div>

      <!-- Project Selector -->
      <div v-show="!appStore.sidebarCollapsed" class="project-selector">
        <el-select
          v-model="selectedProjectId"
          placeholder="选择项目"
          size="small"
          @change="onProjectChange"
          style="width: 100%"
        >
          <el-option
            v-for="p in projectStore.projects"
            :key="p.id"
            :label="p.name"
            :value="p.id"
          />
        </el-select>
        <el-button size="small" :icon="Plus" circle @click="showCreateProject = true" style="margin-left: 4px" />
      </div>

      <!-- Navigation -->
      <el-menu
        :default-active="currentRoute"
        :collapse="appStore.sidebarCollapsed"
        router
        class="nav-menu"
        background-color="transparent"
        text-color="#bfcbd9"
        active-text-color="#409eff"
      >
        <el-menu-item v-for="route in menuRoutes" :key="route.path" :index="route.path">
          <el-icon><component :is="route.meta?.icon" /></el-icon>
          <template #title>{{ route.meta?.title }}</template>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <!-- Main Content -->
    <el-container>
      <el-header class="header">
        <div class="header-left">
          <h3>{{ currentTitle }}</h3>
        </div>
        <div class="header-right">
          <el-switch
            v-model="appStore.isDarkTheme"
            @change="appStore.toggleTheme"
            inline-prompt
            active-text="暗"
            inactive-text="亮"
          />
        </div>
      </el-header>

      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>

    <!-- Create Project Dialog -->
    <el-dialog v-model="showCreateProject" title="创建项目" width="400px">
      <el-form :model="newProject" label-width="80px">
        <el-form-item label="项目名称">
          <el-input v-model="newProject.name" placeholder="请输入项目名称" />
        </el-form-item>
        <el-form-item label="语言">
          <el-select v-model="newProject.language" placeholder="选择主要语言">
            <el-option label="Java" value="java" />
            <el-option label="Python" value="python" />
            <el-option label="JavaScript" value="javascript" />
            <el-option label="TypeScript" value="typescript" />
            <el-option label="Go" value="go" />
          </el-select>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="newProject.description" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateProject = false">取消</el-button>
        <el-button type="primary" @click="createProject">创建</el-button>
      </template>
    </el-dialog>
  </el-container>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { Plus, Cpu } from '@element-plus/icons-vue'
import { useAppStore } from '@/stores/app'
import { useProjectStore } from '@/stores/project'
import { projectApi } from '@/api/project'
import { ElMessage } from 'element-plus'
import router from '@/router'

const appStore = useAppStore()
const projectStore = useProjectStore()
const route = useRoute()

const selectedProjectId = ref<number | null>(null)
const showCreateProject = ref(false)
const newProject = ref({ name: '', language: 'java', description: '' })

const menuRoutes = computed(() => {
  const mainRoute = router.options.routes.find(r => r.path === '/')
  return mainRoute?.children || []
})

const currentRoute = computed(() => route.path)
const currentTitle = computed(() => {
  const matched = route.matched.find(r => r.meta?.title)
  return (matched?.meta?.title as string) || 'AI Dev Platform'
})

function onProjectChange(id: number) {
  const project = projectStore.projects.find(p => p.id === id)
  if (project) projectStore.setCurrentProject(project)
}

async function createProject() {
  try {
    await projectApi.create(newProject.value)
    await projectStore.loadProjects()
    showCreateProject.value = false
    newProject.value = { name: '', language: 'java', description: '' }
    ElMessage.success('项目创建成功')
  } catch (e) {
    ElMessage.error('创建失败')
  }
}

onMounted(() => {
  projectStore.loadProjects()
})
</script>

<style scoped lang="scss">
.main-layout {
  height: 100vh;
}

.sidebar {
  background-color: var(--bg-sidebar);
  transition: width 0.3s;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.logo {
  height: 50px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: #409eff;
  cursor: pointer;
  border-bottom: 1px solid #2d2d2d;
  flex-shrink: 0;
}

.logo-text {
  font-size: 18px;
  font-weight: bold;
}

.project-selector {
  padding: 8px 12px;
  display: flex;
  align-items: center;
  gap: 4px;
  flex-shrink: 0;
}

.nav-menu {
  border-right: none;
  flex: 1;
}

.nav-menu .el-menu-item {
  height: 46px;
  line-height: 46px;
}

.header {
  height: var(--header-height);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  border-bottom: 1px solid var(--border-color);
  background-color: var(--bg-primary);
}

.header-left h3 {
  font-size: 16px;
  font-weight: 600;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.main-content {
  padding: 16px;
  background-color: var(--bg-secondary);
  overflow: auto;
}
</style>
