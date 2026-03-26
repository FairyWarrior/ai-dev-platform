import { ref, onUnmounted } from 'vue'

export function useWebSocket() {
  const connected = ref(false)
  const messages = ref<string[]>([])
  let ws: WebSocket | null = null

  function connect(url: string, onMessage?: (data: string) => void) {
    const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:'
    const wsUrl = `${protocol}//${window.location.host}${url}`
    ws = new WebSocket(wsUrl)

    ws.onopen = () => {
      connected.value = true
    }

    ws.onmessage = (event) => {
      messages.value.push(event.data)
      onMessage?.(event.data)
    }

    ws.onclose = () => {
      connected.value = false
    }

    ws.onerror = () => {
      connected.value = false
    }
  }

  function send(data: string) {
    if (ws && ws.readyState === WebSocket.OPEN) {
      ws.send(data)
    }
  }

  function disconnect() {
    ws?.close()
    ws = null
    connected.value = false
  }

  onUnmounted(() => {
    disconnect()
  })

  return { connected, messages, connect, send, disconnect }
}
