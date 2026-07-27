import { requestType } from '~/config/enum.config'

const SERVICE = ''
const CONTROLLER = 'caseQueueController'

export default {
  /**
   * 查询规则码配置列表
   */
  searchRulesCodeList: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'getAllRule',
    type: requestType.Post
  },
  calculatePercentByDeptList: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'calculatePercentByDeptList',
    type: requestType.Post
  },
  /**
   * 批量查询未匹配规则码
   */
  getAllRuleNotMatch: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'getAllRuleNotMatch',
    type: requestType.Post
  },
  /**
   * 新增试跑 - 规则码下拉框
   */
  allRuleCodes: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'allRuleCodes',
    type: requestType.Get
  },
  /**
   * 所有规则码
   */
  getAllRuleCodes: {
    service: SERVICE,
    controller: 'caseQueueController',
    action: 'getAllRuleCodes',
    type: requestType.Get
  },
  /**
   * 作业方式枚举
   */
  ruleCategoryOptions: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'ruleCategoryOptions',
    type: requestType.Get
  },
  /**
   * 批量新增规则码
   */
  batchUpdate: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'batchUpdate',
    type: requestType.Post
  },
  /**
   * 新增规则码
   */
  addRulesCode: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'add',
    type: requestType.Post
  },
  /**
   * 编辑规则码
   */
  editRulesCode: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'update',
    type: requestType.Post
  },
  /**
   * 配置资源
   */
  configResource: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'handlerSetting',
    type: requestType.Post
  }
}
