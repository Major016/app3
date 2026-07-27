// 调解工作台

const MediationWorkbench = () => import('~/pages/mediation-workbench/mediation-workbench.vue')

export default [
  {
    path: '/mediation-workbench/:id',
    name: 'mediation-workbench',
    title: '调解工作台',
    component: MediationWorkbench,
    meta: { traceName: '工作台' }
  }
]
