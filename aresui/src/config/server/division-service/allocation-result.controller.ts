import { requestType } from '~/config/enum.config'

const SERVICE = ''
const CONTROLLER = 'taskLogController'

export default {
  /**
   * 查询分案结果列表
   */
  getAllocaResList: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'getAll',
    type: requestType.Get
  },
  /**
   * 查询试跑列表
   */
  tryToRunTaskLog: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'tryToRunTaskLog',
    type: requestType.Get
  },
}