// 委外诉讼管理
const LawsuitManage = () => import('~/pages/outsource-manage/lawsuit-manage.vue')
const OutsourceLawsuitManage = () => import('~/pages/outsource-manage/outsource-lawsuit-manage.vue')


export default [
  {
    path: '/outer-stay/lawsuit-manage',
    name: 'lawsuit-manage',
    component: LawsuitManage
  },
  {
    path:'/outer-stay/outsource-lawsuit-manage',
    name:'outsource-lawsuit-manage',
    component:OutsourceLawsuitManage
  }
]
