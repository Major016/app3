import { requestType } from '~/config/enum.config'

const SERVICE = ''
const CONTROLLER = 'PlcRedAlertController'

export default {
  /**
   * 红警名单查询
   */
  queryBlacklist: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'listRedalert',
    type: requestType.Get
  },
  /**
   * 添加红警名单
   */
  addBlacklist: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'saveRedAlert',
    type: requestType.Put
  },
  /**
   * 修改红警名单
   */
  updateBlacklist: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'modelRedAlert',
    type: requestType.Put
  },
  /**
   * 批量导入
   */
  batchImport: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'Import',
    type: requestType.Post
  },
  /**
   * 删除红警名单
   */
  delBlacklist: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'delredAlert',
    type: requestType.Put
  }
}