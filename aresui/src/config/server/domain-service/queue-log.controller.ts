import { requestType } from '~/config/enum.config'

const SERVICE = 'domain-service'

const CONTROLLER = 'queueLogController'
export default {
    /**
     * 案件队列日志-分页查询日志信息
     */
    getAll:{
      service: SERVICE,
      controller: CONTROLLER,
      action: 'getAll',
      type: requestType.Get
    }
}