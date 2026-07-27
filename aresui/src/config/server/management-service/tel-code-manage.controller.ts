import { requestType } from '~/config/enum.config'

const SERVICE = ''
const CONTROLLER = 'phoneCode'

export default {
  /**
   * 查询电话码列表
   */
  getTelCodeList: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'obtainPhoneCodeList',
    type: requestType.Get
  },
  /**
   * 查询电话码列表（新）phoneCode/queryReminder
   */
  queryReminder: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'queryReminder',
    type: requestType.Get
  },
  /**
   * 查询呼叫类型
   */
  query: {
    service: SERVICE,
    controller: 'constantconfig',
    action: 'query',
    type: requestType.Get
  },
  /**
   * 新增 / 修改电话码
   */
  updateTelCode: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'addAndUpdatePhoneCode',
    type: requestType.Post
  }
}
