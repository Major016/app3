import { requestType } from '~/config/enum.config'

const SERVICE = 'domain-service'
const CONTROLLER = 'userTagController'

export default {
  /**
   * 列表
   */
  getTagApplyById: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'getTagApplyById',
    type: requestType.Get
  }
}