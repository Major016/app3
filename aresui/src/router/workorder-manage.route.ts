const WorkorderList = () => import('~/pages/workorder-manage/workorder-list.vue')
const HistoryClient = () => import('~/pages/integrated-management/history-client.vue')
export default [
    {
      // 工单处理
      path: '/workorder-manage/workorder-list',
      name: 'workorder-list',
      component: WorkorderList,
    },
    {
      // 历史客户查询
      path: '/integrated-management/history-client',
      name: 'history-client',
      meta: { keepAlive: true,isBack: true},
      component: HistoryClient,
    },
];