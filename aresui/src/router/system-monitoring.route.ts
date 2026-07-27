const DayOfMonitoring=()=>import('~/pages/system-monitoring/day-of-monitoring.vue')
const PersonManagementTask=()=>import('~/pages/system-monitoring/person-management-task.vue')
const DailyBatchManualProcessing=()=>import('~/pages/system-monitoring/daily-batch-manual-processing.vue')

export default [
  {
    // 日批监控
    path: '/system-monitoring/day-of-monitoring',
    name: 'day-of-monitoring',
    component: DayOfMonitoring
  },
  {
    // 日批手动处理
    path: '/system-monitoring/daily-batch-manual-processing',
    name: 'daily-batch-manual-processing',
    component: DailyBatchManualProcessing
  },
  {
    // 人员管理执行
    path: '/system-monitoring/person-management-task',
    name: 'person-execute',
    component: PersonManagementTask
  }
]
