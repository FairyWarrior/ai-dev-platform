import { ref, watchEffect } from 'vue'

export function useTheme() {
  const isDark = ref(false)

  function toggle() {
    isDark.value = !isDark.value
    apply()
  }

  function apply() {
    document.documentElement.classList.toggle('dark', isDark.value)
  }

  watchEffect(() => {
    apply()
  })

  return { isDark, toggle }
}
