import { requestType } from '~/config/enum.config'

const SERVICE = ''
const CONTROLLER = 'schedulingController'

export default {
  /**
   * 排班查询
   */
  findScheduling: {
    service: SERVICE,
    controller: CONTROLLER,
    action: '',
    type: requestType.Post
  },
  /**
   * 排班设置
   */
  saveScheduling: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'saveScheduling',
    type: requestType.Post
  },
  /**
   * 批量导入
   */
  importSchedulingTemplate: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'importSchedulingTemplate',
    type: requestType.Post
  },
  /**
   * 导出
   */
  exportSchedulingTemplate: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'exportSchedulingTemplate',
    type: requestType.Post
  },
  /**
   * 批量调整
   */
  batchUpdateUsers: {
    service: SERVICE,
    controller: 'userController',
    action: 'batchUpdateUsers',
    type: requestType.Post
  }
}
