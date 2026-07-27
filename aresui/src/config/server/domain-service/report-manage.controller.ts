import { requestType } from '~/config/enum.config'

const SERVICE = 'domain-service'
const CONTROLLER = 'reportController'
export default {
  /**
   * 回款统计报表
   */
  getAllRepaymentReportData: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'getAllRepaymentReportData',
    type: requestType.Get
  },
  /**
   * 每日催收统计
   */
  queryCollectDataDays: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'queryCollectDataDays',
    type: requestType.Get
  },
  /**
   * 流水报表导出
   */
  exportReport: {
    service: 'report-service',
    controller: CONTROLLER,
    action: 'exportReport',
    type: requestType.Post
  }

}