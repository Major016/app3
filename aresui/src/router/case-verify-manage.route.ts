// 核销案件池 

const CaseVerify = () => import('~/pages/case-verify-manage/case-verify.vue')

export default [
  {
    path: '/case-verify-manage/case-verify',
    name: 'case-verify',
    title: '核销案件',
    component: CaseVerify
  }
]
