import { requestType } from '~/config/enum.config'

const SERVICE = 'domain-service'
const CONTROLLER = 'caseTagTypeApplyController'

export default {
  /**
   * 列表
   */
  getCaseTagApplyById: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'getCaseTagApplyById',
    type: requestType.Get
  }
}