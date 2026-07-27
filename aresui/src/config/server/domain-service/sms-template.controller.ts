import { requestType } from '~/config/enum.config'

const SERVICE = 'domain-service'
const CONTROLLER = 'smsTemplate'

export default {

  getAllSmsTemplateInfo: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'getAllSmsTemplateInfo',
    type: requestType.Get
  },

  delSmsTemplateInfo: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'delSmsTemplateInfo',
    type: requestType.Post
  },

  addSmsTemplateInfo: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'addSmsTemplateInfo',
    type: requestType.Post
  },

  updateSmsTemplateInfo: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'updateSmsTemplateInfo',
    type: requestType.Post
  },
  /**
   * @description: 获取短信模板
   */
  getAllSmsTemplate: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'getAllSmsTemplate',
    type: requestType.Get
  },
  /**
   * @description: 拼接短信发送内容
   */
  getAllSmsTemplateById: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'getAllSmsTemplateById',
    type: requestType.Post
  },
  /**
   * @description: 拼接短信发送内容
   */
  sendSms: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'sendSms',
    type: requestType.Post
  },
  /**
   * @description: 查询模板列表
   */
  list: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'myTemplate/list',
    type: requestType.Get
  },
  /**
   * @description: 云短信模板
   */
   getCloudMobileSmsTemplate: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'getCloudMobileSmsTemplate',
    type: requestType.Get
  },
}
