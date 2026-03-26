export const terminalApi = {
  aiCommand: (data: { description: string }) =>
    fetch('/api/terminal/ai-command', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(data)
    })
}
