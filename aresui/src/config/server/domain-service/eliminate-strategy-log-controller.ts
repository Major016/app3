import { requestType } from '~/config/enum.config'

const SERVICE = 'domain-service'
const CONTROLLER = 'eliminateStrategyLogController'

export default {
  /**
   * 查询策略运行明细
   */
  queryRecordDetailList: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'queryRecordDetailList',
    type: requestType.Get
  },
  /**
   * 查询策略运行日志
   */
  queryStrategyRecordList: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'queryStrategyRecordList',
    type: requestType.Get
  },
}