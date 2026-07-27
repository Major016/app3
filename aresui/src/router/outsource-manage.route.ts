// const BackCIndex = () => import('~/pages/outsource-manage/backc-manage.vue')
// const CollectionIndex = () => import('~/pages/outsource-manage/collection-manage.vue')
// const CommissionedIndex = () => import('~/pages/outsource-manage/commissioned-manage.vue')
// // const LawsuitIndex = () => import('~/pages/outsource-manage/lawsuit-manage.vue')
// const OutsourceLawsuitBackIndex = () => import('~/pages/outsource-manage/outsource-lawsuit-back-manage.vue')
// // const OutsourceLawsuitIndex = () => import('~/pages/outsource-manage/outsource-lawsuit-manage.vue')
// const OutsourcePerformanceIndex = () => import('~/pages/outsource-manage/outsource-performance-manage.vue')
// // const OutsourceReconciliationIndex = () => import('~/pages/outsource-manage/outsource-reconciliation-manage.vue')
// // const OutsourceSettleIndex = () => import('~/pages/outsource-manage/outsource-settle-manage.vue')
// const RecycleIndex = () => import('~/pages/outsource-manage/recycle-manage.vue')
// const SettleIndex = () => import('~/pages/outsource-manage/settle-manage.vue')
// const StayIndex = () => import('~/pages/outsource-manage/stay-manage.vue')
// const Detial = () => import('~/pages/outsource-manage/outsource-detail.vue')

const OutsourceCompany = () => import(`~/pages/outsource-manage/outsource-company-manage.vue`);
const OursourceAllotPool = () => import(`~/pages/outsource-manage/outsource-allot-pool.vue`);
const OutsourceBatchList = () => import(`~/pages/outsource-manage/outsource-batch-list.vue`);
const OutsourceClientList = () => import(`~/pages/outsource-manage/outsource-client-list.vue`);

export default [
  {
    path: "/outsource-manage/company-manage",
    name: "outsource-company-manage",
    title: "外包公司管理",
    component: OutsourceCompany
  }, {
    path: "/outsource-manage/allot-pool",
    name: "allot-pool",
    title: "委外待分配池",
    component: OursourceAllotPool,
    meta: { keepAlive: true,isBack: true},
  }, {
    path: "/outsource-manage/batch-list",
    name: "batch-list",
    title: "委外批次列表",
    component: OutsourceBatchList
  }, {
    path: "/outsource-manage/client-list",
    name: "client-list",
    title: "委外客户列表",
    component: OutsourceClientList,
    meta: { keepAlive: true,isBack: true},
  }
  // {
  //   path: '/outsource-manage/commissioned-manage',
  //   name: 'commissioned-manage',
  //   title: '委外方管理',
  //   component: CommissionedIndex
  // }, {
  //   path: '/outsource-manage/stay-manage',
  //   name: 'stay-manage',
  //   title: '待分配案件',
  //   component: StayIndex
  // }, {
  //   path: '/outsource-manage/collection-manage',
  //   name: 'collection-manage',
  //   title: '委外催收案件',
  //   component: CollectionIndex
  // }, {
  //   path: '/outsource-manage/backc-manage',
  //   name: 'backC-manage',
  //   title: '归C案件池',
  //   component: BackCIndex
  // }, {
  //   path: '/outsource-manage/settle-manage',
  //   name: 'settle-manage',
  //   title: '结清案件池',
  //   component: SettleIndex
  // }, {
  //   path: '/outsource-manage/recycle-manage',
  //   name: 'recycle-manage',
  //   title: '回收案件池',
  //   component: RecycleIndex
  // },
  // {
  //   path: '/outsource-manage/outsource-performance-manage',
  //   name: 'outsource-performance-manage',
  //   title: '委外业绩查询',
  //   component: OutsourcePerformanceIndex
  // },
  // {
  //   path: '/outsource-manage/outsource-lawsuit-back-manage',
  //   name: 'outsource-lawsuit-back-manage',
  //   title: '委外诉讼回收案件',
  //   component: OutsourceLawsuitBackIndex
  // },
  // {
  //   path: '/outsource-manage/outsource-detial/:mode?/:caseId',
  //   name: 'outsource-detial',
  //   title: '案件详情',
  //   component: Detial
  // }
]
