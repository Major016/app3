import { requestType } from '~/config/enum.config'

const SERVICE = ''
const CONTROLLER = 'PlcUserAgentRecordController'

export default {
  /**
   * 查询坐席号列表
   */
  searchAgentList: {
    service: SERVICE,
    controller: CONTROLLER,
    type: requestType.Post,
    name: 'listagent'
  },
  /**
   * 批量分配坐席号
   */
  batchAllocation: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'Batchallocation',
    type: requestType.Post
  },
  /**
   * 批量移除坐席号
   */
  batchRemove: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'Batchdelreclined',
    type: requestType.Put
  }
}
