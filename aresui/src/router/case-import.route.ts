
const ClientManage = () => import('~/pages/case-import/client-manage.vue')
const UndistributedCase = () => import('~/pages/case-import/undistributed-case.vue')
const IntroductionCase = () => import('~/pages/case-import/introduction-case.vue')
const RecoveredCase = () => import('~/pages/case-import/recovered-case.vue')
const RepaymentConfirmation = () => import('~/pages/case-import/repayment-confirmation.vue')
const CustomCaseCollection = () => import('~/pages/case-import/custom-case-collection.vue')
const CullPool = () => import('~/pages/case-import/cull-pool.vue')

export default [
  {
    path: '/case-import/client-manage',
    name: 'client-manage',
    component: ClientManage
  },
  {
    path: '/case-import/repayment-confirmation',
    name: 'repayment-confirmation',
    title: '还款确认',
    component: RepaymentConfirmation
  },
  {
    path: '/case-import/undistributed-case',
    name: 'undistributed-case',
    component: UndistributedCase,
    meta: { keepAlive: true,isBack: true},
  },
  {
    path: '/case-import/introduction-case',
    name: 'introduction-case',
    component: IntroductionCase
  },
  {
    path: '/case-import/recovered-case',
    name: 'recovered-case',
    component: RecoveredCase
  },
  {
    path: '/case-import/custom-case-collection',
    name: 'custom-case-collection',
    component: CustomCaseCollection,
    title: '自定义出入催',
    meta: { keepAlive: true,isBack: true},
  },
  {
    path: '/case-import/cull-pool',
    name: 'cull-pool',
    component: CullPool,
    title: '剔除案件池',
    meta: { keepAlive: true,isBack: true},
  }
]
