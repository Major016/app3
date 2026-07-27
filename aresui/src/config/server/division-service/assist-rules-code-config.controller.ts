import { requestType } from '~/config/enum.config'

const SERVICE = ''
const CONTROLLER = 'caseQueueController'

export default {
  /**
   * 协催规则码列表查询
   */
  searchAssistRuleCodeList: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'assistRuleCode/list',
    type: requestType.Post
  },

  /**
   * 新增协催规则码
   */
  addAssistRuleCode: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'assistRuleCode/add',
    type: requestType.Post
  },

  /**
   * 编辑协催规则码
   */
  editAssistRuleCode: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'assistRuleCode/update',
    type: requestType.Post
  },

  /**
   * 协催规则码详情
   */
  getAssistRuleCodeDetails: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'assistRuleCode/get',
    type: requestType.Post
  },

  /**
   * 根据fieldName获取配置信息
   */
  getDistributionModeOptions: {
    service: SERVICE,
    controller: "constantconfig",
    action: "getConfig",
    type: requestType.Get,
  },
}
