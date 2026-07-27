import { requestType } from '~/config/enum.config';
import app from "~/config/app.config";

const SERVICE = ''
const CONTROLLER = 'caseOperatorPageController'
const WORKBENCH_CONTROLLER = 'workbench'

export default {
  /**
   * 明文信息查看
   */
  queryPlainText: {
    service: SERVICE,
    controller: WORKBENCH_CONTROLLER,
    action: '',
    type: requestType.Post
  },
  /**
   * 检查案件黑名单
   */
  queryCheckBlackCase: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'black/check',
    type: requestType.Post
  },

  /**
   * 案件信息
   */
  queryCaseDetailInfo: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'queryCaseDetailInfo',
    type: requestType.Get
  },
  /**
   * 案件信息 - 客户标签
   */
  getCaseTags: {
    service: SERVICE,
    controller: 'caseTagAdjustApply',
    action: 'getCaseTags',
    type: requestType.Get
  },
  /**
   * 客户信息
   */
  queryPersonalInfo: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'queryPersonalInfo',
    type: requestType.Get
  },
  /**
   * 客户银行卡信息
   */
  queryDesensitizationCardList: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'queryDesensitizationCardList',
    type: requestType.Get
  },
  queryNotDesensitizationCard: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'queryNotDesensitizationCard',
    type: requestType.Get
  },
  /**
   * 查询详细信息caseOperatorPageController/queryPersonalInfo/noSensitive
   */
  noSensitive: {
    service: SERVICE,
    controller: 'caseOperatorPageController/queryPersonalInfo',
    action: 'noSensitive',
    type: requestType.Post
  },
  /**
   * 关联订单（全部）
   */
   loanAllList: {
    service: SERVICE,
    controller: 'loan',
    action: 'all/list',
    type: requestType.Post
  },
  /**
   * 关联订单（入催）
   */
   loanInList: {
    service: SERVICE,
    controller: 'loan',
    action: 'in/list',
    type: requestType.Post
  },
  /**
   * 关联订单
   */
  queryLoanInfoList: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'queryLoanInfoList',
    type: requestType.Get
  },
  /**
   * 还款计划详情
   */
  stagePlans: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'stagePlans',
    type: requestType.Get
  },
  /**
   * app端数据
   */
  queryApp: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'queryApp',
    type: requestType.Get
  },
  /**
   * 电子律师函
   */
  lawyerLetterList: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'lawyerLetterList',
    type: requestType.Get
  },
  /**
   * 注记
   */
  caseRemark: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'caseRemark',
    type: requestType.Get
  },
  // 最近案件注记查询
  queryRecentCaseRemark: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'queryRecentCaseRemark',
    type: requestType.Get,
  },
  /**
   * 征信查询
   */
  credit: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'credit',
    type: requestType.Get
  },
  /**
   * 查询联系人
   */
  personalContacts: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'personalContacts',
    type: requestType.Get
  },
  /**
   * 走策略的联系人
   */
   personalContactsByNumberStrategy: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'personalContactsByNumberStrategy',
    type: requestType.Get
  },

  /**
   * 查询手机号码
   */
  decodeContact: {
    service: SERVICE,
    controller: CONTROLLER,
    action: '',
    type: requestType.Post
  },
  /**
   * 查询红警名单/停催联系人明文电话
   */
  redAndStopDecodeContact: {
    service: SERVICE,
    controller: CONTROLLER,
    action: '',
    type: requestType.Get
  },
  /**
   * 新增电话
   */
  addPersonalContact: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'addPersonalContact',
    type: requestType.Post
  },
  /**
   * 新增注记
   */
  addCaseRemark: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'addCaseRemark',
    type: requestType.Post
  },
  /**
   * 下一个案件（查询下一个客户号）
   */
  queryNextCaseInfo: {
    service: SERVICE,
    controller: 'telCaseManageController',
    action: 'queryNextCaseInfo',
    type: requestType.Post
  },
  /**
   * 下一个案件（查询下一个客户号） —— 委外
   */
  queryNextCaseInfoOuter: {
    service: SERVICE,
    controller: 'outSourceCase',
    action: 'queryNextCaseInfo',
    type: requestType.Get
  },
  /**
   * 下一个案件（查询下一个客户号） —— 综合
   */
   queryNextCaseInfoSynthesize: {
    service: SERVICE,
    controller: 'synthesizeQuery',
    action: 'queryNextCaseInfo',
    type: requestType.Post
  },
  /**
   * 自定义任务标记
   */
  caseInfoHandWorkCode: {
    service: SERVICE,
    controller: 'caseInfoController',
    action: 'caseInfoHandWorkCode',
    type: requestType.Post
  },
  medCommon: {
   service: SERVICE,
   controller: 'workbench',
   action: 'med',
   type: requestType.Post
 },
 /**
  * AI剧本状态信息
  */
  queryAiPlayStatus: {
    service: SERVICE,
    controller: 'aiScript',
    action: 'query/status',
    type: requestType.Post
  },
  /**
   * AI剧本列表查询(script截断30字符)
   */
  queryAiPlayList:{
    service: SERVICE,
    controller: 'aiScript',
    action: 'query/list',
    type: requestType.Post
  },

  /**
   * AI剧本详情查询
   */
  queryAiPlayDetail:{
    service: SERVICE,
    controller: 'aiScript',
    action: 'query/detail',
    type: requestType.Post
  },

}
