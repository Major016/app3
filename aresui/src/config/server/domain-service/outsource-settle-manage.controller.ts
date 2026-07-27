import { requestType } from '~/config/enum.config'

const SERVICE = 'domain-service'

const CONTROLLER = 'caseSettlePoolController'
export default {
    /**
     * 结清案件池
     */
    getCaseSettlePoolPageList: {
      service: SERVICE,
      controller: CONTROLLER,
      action: 'getCasePoolPageList',
      type: requestType.Get
    },
  }
  