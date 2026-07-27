import { requestType } from '~/config/enum.config'

const SERVICE = 'domain-service'
const CONTROLLER = 'nameListEliminateStrategyController'

export default {
  /**
   * 客户列表
   */
  findNameListEliminateStrategyById: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'findNameListEliminateStrategyById',
    type: requestType.Get
  },
  /**
   * 客户号查账户信息
   */
  findCaseInfoByCustomerNo: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'findCaseInfoByCustomerNo',
    type: requestType.Get
  },
  /**
   * 账户号查账户信息
   */
  findCaseInfoByCaseNumber: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'findCaseInfoByCaseNumber',
    type: requestType.Get
  }
}