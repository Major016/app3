// 欺诈调查
const AssistAntiFraudCaseStay = () => import('~/pages/assist-manage/assist-anti-fraud-case-stay.vue')
const AssistAntiFraudSurveyCase = () => import('~/pages/assist-manage/assist-anti-fraud-survey-case.vue')


export default [
  {
    path: '/assist-fraud/assist-anti-fraud-case-stay',
    name: 'assist-anti-fraud-case-stay',
    component: AssistAntiFraudCaseStay //待分配案件
  },
  {
    path:'/assist-fraud/assist-anti-fraud-survey-case',
    name:'assist-anti-fraud-survey-case',
    component:AssistAntiFraudSurveyCase // 欺诈调查
  }
]
