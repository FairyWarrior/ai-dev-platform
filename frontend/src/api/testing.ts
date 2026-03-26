export const testingApi = {
  generate: (data: { sourceCode: string; language: string; framework?: string }) =>
    fetch('/api/testing/generate', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(data)
    })
}
