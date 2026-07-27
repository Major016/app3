import { requestType } from '~/config/enum.config'

const SERVICE = 'domain-service'

const CONTROLLER = 'caseQueueController'
export default {
    /**
     * 外包-设置经办
     */
    viewOrgOutMessage: {
      service: SERVICE,
      controller: CONTROLLER,
      action: 'viewOrgOutMessage',
      type: requestType.Get,
    },
    /**
     * 外包-设置经办 提交
     */
    handlerSettingOrgout: {
      service: SERVICE,
      controller: CONTROLLER,
      action: 'handlerSettingOrgout',
      type: requestType.Post,
    },
    /**
     * 队列管理 - 设置经办 - 历史注记
     */
    getHandleRemarksByQueueId: {
      service: SERVICE,
      controller: CONTROLLER,
      action: 'getHandleRemarksByQueueId',
      type: requestType.Get,
    },
    /**
     * 队列管理 - 队列修改记录 - 队列历史注记
     */
    getQueueSignHis: {
      service: SERVICE,
      controller: CONTROLLER,
      action: 'getQueueSignHis',
      type: requestType.Get,
    },
    /**
     * 团队案件池-转派-设置经办
     */
     handlerSettingTemp: {
      service: SERVICE,
      controller: CONTROLLER,
      action: 'handlerSettingTemp',
      type: requestType.Post,
    },
    /**
     * 团队案件池-转派-获取经办
     */
     getHandlerSettingTemp: {
      service: SERVICE,
      controller: CONTROLLER,
      action: 'getHandlerSettingTemp',
      type: requestType.Get,
    },
}