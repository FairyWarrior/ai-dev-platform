import api from './index'

export const fileApi = {
  getTree: (projectId: number) =>
    api.get(`/files/tree/${projectId}`),

  readFile: (projectId: number, path: string) =>
    api.get(`/files/content/${projectId}`, { params: { path } }),

  writeFile: (projectId: number, path: string, content: string) =>
    api.post(`/files/content/${projectId}?path=${encodeURIComponent(path)}`, content, {
      headers: { 'Content-Type': 'text/plain' }
    })
}
