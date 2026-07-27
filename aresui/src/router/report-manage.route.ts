
const RepaymentReport = () => import('~/pages/report-manage/repayment-report.vue')
const CollectDaysReport = () => import('~/pages/report-manage/collect-days-report.vue')
const PerformanceReport = () => import('~/pages/report-manage/performance-report.vue')
const WarehousingVehicleReport = () => import('~/pages/report-manage/warehousing-vehicle-report.vue')
const CommissionReport = () => import('~/pages/report-manage/commission-report.vue')
export default [
  {
    path: '/report-manage/repayment-report',
    title: '回款统计',
    name: 'repayment-report',
    component: RepaymentReport
  },
  {
    path: '/report-manage/performance-report',
    title: '绩效报表',
    name: 'performance-report',
    component: PerformanceReport
  },
  {
    path: '/report-manage/warehousing-vehicle-report',
    title: '入库车辆报表',
    name: 'warehousing-vehicle-report',
    component: WarehousingVehicleReport
  },
  {
    path: '/report-manage/commission-report',
    title: '佣金报表',
    name: 'commission-report',
    component: CommissionReport
  },
]
