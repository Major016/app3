import { requestType } from '~/config/enum.config'

const SERVICE = 'domain-service'
const CONTROLLER = 'deduct'

export default {

	/**
	 * 策略扣款
	 */
	deduct: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'strategy',
    type: requestType.Post
  },

	/**
	 * 策略扣款-获取剩余次数
	 */
	getDeductCount: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'strategy/left/count',
    type: requestType.Get
  },
}
