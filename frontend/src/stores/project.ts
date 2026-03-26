import { defineStore } from 'pinia'
import { ref } from 'vue'
import { projectApi } from '@/api/project'

export interface Project {
  id: number
  name: string
  description: string
  workspacePath: string
  language: string
  createdAt: string
  updatedAt: string
}

export const useProjectStore = defineStore('project', () => {
  const projects = ref<Project[]>([])
  const currentProject = ref<Project | null>(null)

  async function loadProjects() {
    const { data } = await projectApi.list()
    projects.value = data
  }

  function setCurrentProject(project: Project) {
    currentProject.value = project
  }

  return { projects, currentProject, loadProjects, setCurrentProject }
})
