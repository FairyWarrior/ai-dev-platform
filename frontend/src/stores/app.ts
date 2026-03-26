import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useAppStore = defineStore('app', () => {
  const isDarkTheme = ref(false)
  const sidebarCollapsed = ref(false)

  function toggleTheme() {
    isDarkTheme.value = !isDarkTheme.value
    document.documentElement.classList.toggle('dark', isDarkTheme.value)
  }

  function toggleSidebar() {
    sidebarCollapsed.value = !sidebarCollapsed.value
  }

  return { isDarkTheme, sidebarCollapsed, toggleTheme, toggleSidebar }
})
