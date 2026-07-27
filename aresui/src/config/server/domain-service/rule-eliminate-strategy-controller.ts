import { requestType } from '~/config/enum.config'

const SERVICE = 'domain-service'
const CONTROLLER = 'ruleEliminateStrategyController'

export default {
  /**
   * 列表
   */
  getTagApplyById: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'queryRuleEliminateStrategyLog',
    type: requestType.Get
  }
}