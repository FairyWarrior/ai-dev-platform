import api from './index'

export const executionApi = {
  run: (data: { projectId: number; command?: string; language?: string; entryPoint?: string }) =>
    api.post('/execution/run', data),

  stop: (executionId: string) =>
    api.post(`/execution/stop/${executionId}`),

  status: (executionId: string) =>
    api.get(`/execution/status/${executionId}`)
}
