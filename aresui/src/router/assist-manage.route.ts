const AssistCisitWaitDistribution = () => import('~/pages/assist-manage/assist-visit-wait-distribution.vue');
const AssistVisitTeamCollection = () => import('~/pages/assist-manage/assist-visit-team-collection.vue');
const AssistVisitCollection = () => import('~/pages/assist-manage/assist-visit-collection.vue');
const AssistTelWaitDistribution = () => import('~/pages/assist-manage/assist-tel-wait-distribution.vue');
const AssistTelCollection = () => import('~/pages/assist-manage/assist-tel-collection.vue');
const AssistTelTeamCollection = () => import('~/pages/assist-manage/assist-tel-team-collection.vue');
const AssistLegalWaitDistribution = () => import('~/pages/assist-manage/assist-legal-wait-distribution.vue');
const AssistLegalCollection = () => import('~/pages/assist-manage/assist-legal-collection.vue');
const AssistLegalTeamCollection = () => import('~/pages/assist-manage/assist-legal-team-collection.vue');
// const AssistVisitStay = () => import('~/pages/assist-manage/assist-visit-stay.vue');
// const AssistCase = () => import('~/pages/assist-manage/assist-case.vue');
// const AssistAntiFraudSurveyCase = () => import('~/pages/assist-manage/assist-anti-fraud-survey-case.vue');
// const AssistAntiFraudCaseStay = () => import('~/pages/assist-manage/assist-anti-fraud-case-stay.vue');

export default [
  {
    path: '/assist-manage/assist-tel-wait-distribution',
    name: 'assist-tel-wait-distribution',
    component: AssistTelWaitDistribution,
  },
  {
    path: '/assist-manage/assist-tel-collection',
    name: 'assist-tel-collection',
    component: AssistTelCollection,
  },
  {
    path: '/assist-manage/assist-tel-team-collection',
    name: 'assist-tel-team-collection',
    component: AssistTelTeamCollection,
  },
  {
    path: '/assist-manage/assist-visit-wait-distribution',
    name: 'assist-visit-wait-distribution',
    component: AssistCisitWaitDistribution,
  },
  {
    path: '/assist-manage/assist-visit-collection',
    name: 'assist-visit-collection',
    component: AssistVisitCollection,
  },
  {
    path: '/assist-manage/assist-visit-team-collection',
    name: 'assist-visit-team-collection',
    component: AssistVisitTeamCollection,
  },
  {
    path: '/assist-manage/assist-legal-wait-distribution',
    name: 'assist-legal-wait-distribution',
    component: AssistLegalWaitDistribution,
  },
  {
    path: '/assist-manage/assist-legal-collection',
    name: 'assist-legal-collection',
    component: AssistLegalCollection,
  },
  {
    path: '/assist-manage/assist-legal-team-collection',
    name: 'assist-legal-team-collection',
    component: AssistLegalTeamCollection,
  },
  // {
  //   path: '/assist-manage/assist-visit-stay',
  //   name: 'assist-visit-stay',
  //   component: AssistVisitStay,
  // },
  // {
  //   path: '/assist-manage/assist-case',
  //   name: 'assist-case',
  //   component: AssistCase,
  // },
  // {
  //   path: '/assist-manage/assist-anti-fraud-case-stay',
  //   name: 'assist-anti-fraud-case-stay',
  //   component: AssistAntiFraudCaseStay,
  // },
  // {
  //   path: '/assist-manage/assist-anti-fraud-survey-case',
  //   name: 'assist-anti-fraud-survey-case',
  //   component: AssistAntiFraudSurveyCase,
  // },

];
