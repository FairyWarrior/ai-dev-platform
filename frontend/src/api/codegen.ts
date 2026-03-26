import api from './index'

export const codegenApi = {
  generate: (data: { prompt: string; language: string; projectId?: number; documentText?: string }) =>
    fetch('/api/codegen/generate', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(data)
    }),

  optimize: (data: { code: string; language: string; optimizationGoal?: string }) =>
    fetch('/api/codegen/optimize', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(data)
    }),

  uploadDocument: (file: File) => {
    const formData = new FormData()
    formData.append('file', file)
    return api.post('/codegen/upload-document', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },

  apply: (projectId: number, filePath: string, content: string) =>
    api.post(`/codegen/apply?projectId=${projectId}&filePath=${encodeURIComponent(filePath)}`, content, {
      headers: { 'Content-Type': 'text/plain' }
    })
}
