import { ref, onUnmounted } from 'vue'

export function useSSE() {
  const data = ref('')
  const isStreaming = ref(false)
  const error = ref<string | null>(null)
  let abortController: AbortController | null = null

  // Parse a single SSE event: extract data: lines and join with \n (per SSE spec)
  function parseSSEEvent(event: string): string | null {
    const lines = event.split('\n')
    const dataLines: string[] = []
    for (const line of lines) {
      if (line.startsWith('data:')) {
        dataLines.push(line.slice(5))
      }
    }
    if (dataLines.length === 0) return null
    return dataLines.join('\n')
  }

  async function startStream(url: string, body: any) {
    data.value = ''
    isStreaming.value = true
    error.value = null
    abortController = new AbortController()

    try {
      const response = await fetch(url, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(body),
        signal: abortController.signal
      })

      if (!response.ok) {
        throw new Error(`HTTP ${response.status}: ${response.statusText}`)
      }

      const reader = response.body?.getReader()
      const decoder = new TextDecoder()

      if (!reader) throw new Error('No response body')

      let buffer = ''

      while (true) {
        const { done, value } = await reader.read()
        if (done) break

        buffer += decoder.decode(value, { stream: true })

        // Split on event boundaries (\n\n)
        const events = buffer.split('\n\n')
        // Keep the last (possibly incomplete) chunk in buffer
        buffer = events.pop() || ''

        for (const event of events) {
          const eventData = parseSSEEvent(event)
          if (eventData === null || eventData.trim() === '[DONE]') continue
          data.value += eventData
        }
      }

      // Flush remaining buffer
      if (buffer.trim()) {
        const eventData = parseSSEEvent(buffer)
        if (eventData !== null && eventData.trim() !== '[DONE]') {
          data.value += eventData
        }
      }
    } catch (e: any) {
      if (e.name !== 'AbortError') {
        error.value = e.message
      }
    } finally {
      isStreaming.value = false
      abortController = null
    }
  }

  function stopStream() {
    abortController?.abort()
    isStreaming.value = false
  }

  onUnmounted(() => {
    stopStream()
  })

  return { data, isStreaming, error, startStream, stopStream }
}
