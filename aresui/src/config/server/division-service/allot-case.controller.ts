import { requestType } from '~/config/enum.config'

const SERVICE = ''
const CONTROLLER = 'allotCase'

export default {
  /**
   * 试跑
   */
  tryToRunForAllotCase: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'tryToRunForAllotCase',
    type: requestType.Get
  },
  /**
   * 日批手动处理 - 手动运行规则码
   */
  manualRuleCode: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'manualRuleCode',
    type: requestType.Get
  },
  /**
   * 日批手动处理 - 补推预测外呼名单
   */
  extrapushList: {
    service: SERVICE,
    controller: "caseStopService",
    action: 'extrapushList',
    type: requestType.Post
  }
}