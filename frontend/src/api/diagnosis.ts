export const diagnosisApi = {
  analyze: (data: { errorLog: string; sourceCode?: string; language?: string }) =>
    fetch('/api/diagnosis/analyze', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(data)
    }),

  suggestFix: (data: { errorLog: string; sourceCode?: string; language?: string }) =>
    fetch('/api/diagnosis/suggest-fix', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(data)
    })
}
