const RulesCodeConfig = () => import('~/pages/division-manage/rules-code-config.vue')
const AssistRulesCodeConfig = () => import('~/pages/division-manage/assist-rules-code-config.vue')
const AllocationResult = () => import('~/pages/division-manage/allocation-result.vue')
const TestRun=()=>import('~/pages/division-manage/test-run.vue')
const EmptyRun=()=>import('~/pages/division-manage/empty-run.vue')
const EmptyRunDetail=()=>import('~/pages/division-manage/empty-run-detail.vue')
const BpoImoprt=()=>import('~/pages/division-manage/bpo-import.vue')

export default [
  {
    path: '/division-manage/rules-code-config',
    name: 'rules-code-config',
    component: RulesCodeConfig
  },{
    path: '/division-manage/assist-rules-code-config',
    name: 'assist-rules-code-config',
    component: AssistRulesCodeConfig
  }, {
    path: '/division-manage/allocation-result',
    name: 'allocation-result',
    component: AllocationResult
  }, {
    path: '/division-manage/test-run',
    name: 'test-run',
    component: TestRun
  }, {
    path: '/division-manage/empty-run',
    name: 'empty-run',
    component: EmptyRun
  }, {
    path: '/division-manage/empty-run-detail/:id',
    name: 'empty-run-detail',
    component: EmptyRunDetail,
    meta: { traceName: '流程空跑列表/查看明细' }
  }, {
    path: '/division-manage/bpo-import',
    name: 'bpo-import',
    component: BpoImoprt,
  }
]
