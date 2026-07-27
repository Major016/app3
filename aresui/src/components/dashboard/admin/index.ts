
const AdminModule = {
  CaseCityChart: () => import('./case-city-chart.vue'),
  CaseGroupChart: () => import('./case-group-chart.vue'),
  CaseRecordChart: () => import('./case-record-chart.vue'),
  CaseRepayChart: () => import('./case-repay-chart.vue'),
  InnerRankList: () => import('./inner-rank-list.vue'),
  OuterRankList: () => import('./outer-rank-list.vue'),
  CaseOverviewComponent: () => import('./case-overview-component.vue'),
  SystemNotice: () => import('./system-notice.vue'),
  WaitCaseChart: () => import('./wait-case-chart.vue')
}

export default AdminModule