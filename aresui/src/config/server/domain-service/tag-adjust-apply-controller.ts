import { requestType } from '~/config/enum.config'

const SERVICE = 'domain-service'
const CONTROLLER = 'caseTagAdjustApplyController'

export default {
  /**
   * 列表
   */
  getApplyById: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'getApplyById',
    type: requestType.Get
  }
}