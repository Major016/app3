import { requestType } from '~/config/enum.config';

const SERVICE = '';
const CONTROLLER = 'smsTemplate/myTemplate';

export default {
  /**
   * 个人短信模板页面-查询模板列表
   */
  list: {
    service: SERVICE,
    controller: 'smsTemplate/privateTemplate',
    action: 'list',
    type: requestType.Get,
  },

  /**
   * 个人短信模板页面-提交个人短信模板申请
   */
  apply: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'apply',
    type: requestType.Post,
  },

  /**
   * 个人短信模板页面-新增or修改前查询是否达到限制的次数
   */
  check: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'check',
    type: requestType.Post,
  },

  /**
   * 个人短信模板页面-删除个人短信模版
   */
  delete: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'delete',
    type: requestType.Post,
  },
}
