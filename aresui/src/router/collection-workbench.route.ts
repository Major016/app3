// 催收工作台

const CollectionWorkbench = () => import('~/pages/collection-workbench/collection-workbench.vue')
const LoadingPage = () => import('~/pages/collection-workbench/loading-page.vue')
const HistoryWorkbench = () => import('~/pages/integrated-management/history-workbench/index.vue')

export default [
  {
    path: '/collection-workbench/:id',
    name: 'collection-workbench',
    title: '催收工作台',
    component: CollectionWorkbench,
    meta: { traceName: '工作台' }
  }, 
  {
    path: '/history-workbench/:id',
    name: 'history-workbench',
    title: '历史人员工作台',
    component: HistoryWorkbench,
    meta: { traceName: '历史工作台' }
  }, {
    path: '/loading',
    name: 'loadingPage',
    title: '等待预测外呼',
    component: LoadingPage
  }
]
