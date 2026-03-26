import api from './index'

export const documentationApi = {
  generate: (data: { projectId: number; docType: string; filePaths?: string[] }) =>
    fetch('/api/docs/generate', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(data)
    }),

  list: (projectId: number) =>
    api.get(`/docs/list/${projectId}`),

  get: (docId: number) =>
    api.get(`/docs/${docId}`),

  save: (data: any) =>
    api.post('/docs/save', data)
}
