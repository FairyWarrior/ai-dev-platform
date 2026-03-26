import { createRouter, createWebHistory } from 'vue-router'
import MainLayout from '@/layouts/MainLayout.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      component: MainLayout,
      redirect: '/codegen',
      children: [
        {
          path: 'codegen',
          name: 'CodeGen',
          component: () => import('@/components/codegen/CodeGenPanel.vue'),
          meta: { title: '代码生成', icon: 'EditPen' }
        },
        {
          path: 'execution',
          name: 'Execution',
          component: () => import('@/components/execution/ExecutionPanel.vue'),
          meta: { title: '运行测试', icon: 'VideoPlay' }
        },
        {
          path: 'testing',
          name: 'Testing',
          component: () => import('@/components/testing/TestPanel.vue'),
          meta: { title: '单元测试', icon: 'Checked' }
        },
        {
          path: 'docs',
          name: 'Documentation',
          component: () => import('@/components/documentation/DocGenPanel.vue'),
          meta: { title: '文档生成', icon: 'Document' }
        },
        {
          path: 'diagnosis',
          name: 'Diagnosis',
          component: () => import('@/components/diagnosis/DiagnosisPanel.vue'),
          meta: { title: '问题诊断', icon: 'WarnTriangleFilled' }
        },
        {
          path: 'terminal',
          name: 'Terminal',
          component: () => import('@/components/terminal/TerminalPanel.vue'),
          meta: { title: 'CLI 终端', icon: 'Monitor' }
        }
      ]
    }
  ]
})

export default router
