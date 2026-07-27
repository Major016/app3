import { requestType } from '~/config/enum.config';

const SERVICE = '';
const CONTROLLER = 'caseApplyRecordController';
const CONTROLLER1 = 'caseApplyRecord';

export default {
  /**
   * @description: 数禾 - 我的审批查询
   */
  queryCaseApplyRecordList: {
    service: SERVICE,
    controller: CONTROLLER1,
    action: 'queryCaseApplyRecordList',
    type: requestType.Get,
  },
  /**
   * @description: 数禾 - 我的审批 - 客户停催/解除审批详情查询
   */
  getCaseStopRecord: {
    service: SERVICE,
    controller: CONTROLLER1,
    action: 'getCaseStopRecord',
    type: requestType.Get,
  },
  /**
   * @description: 数禾 - 我的审批 - 委外审批详情查询
   */
  getBatchRecord: {
    service: SERVICE,
    controller: CONTROLLER1,
    action: 'getBatchRecord',
    type: requestType.Get,
  },
  /**
   * @description: 数禾 - 我的审批 - 审批
   */
  dealApply: {
    service: SERVICE,
    controller: CONTROLLER1,
    action: 'dealApply',
    type: requestType.Post,
  },
  /**
   * @description: 数禾 - 我的审批 - 审批历史
   * @param {*}
   */
  queryApplyRecordHistoryList: {
    service: SERVICE,
    controller: CONTROLLER1,
    action: 'queryApplyRecordHistoryList',
    type: requestType.Get,
  },
  /**
   * 审批查询列表
   */
   queryAllApplyRecord: {
    service: SERVICE,
    controller: CONTROLLER1,
    action: 'queryAllApplyRecord',
    type: requestType.Get,
  },
  /**
   * 我的申请列表
   */
   queryMyApplyRecord: {
    service: SERVICE,
    controller: CONTROLLER1,
    action: 'queryMyApplyRecord',
    type: requestType.Get,
  },
  /**
   * 我的审批-待处理列表
   */
   queryApprovalPendingRecord: {
    service: SERVICE,
    controller: CONTROLLER1,
    action: 'queryApprovalPendingRecord',
    type: requestType.Get,
  },
  /**
   * 我的审批-已处理列表
   */
   queryApprovalHistory: {
    service: SERVICE,
    controller: CONTROLLER1,
    action: 'queryApprovalHistory',
    type: requestType.Get,
  },
  /**
   * @description: 数禾 - 我的审批 - 客户标签调整审批详情
   * @param {*}
   */
  getApplyByNo: {
    service: SERVICE,
    controller: 'caseTagAdjustApply',
    action: 'getApplyByNo',
    type: requestType.Get,
  },
  /**
   * @description: 数禾 - 我的审批 - 案件类型调整审批详情
   * @param {*}
   */
  getCaseTagApplyByNo: {
    service: SERVICE,
    controller: 'caseTagTypeApply',
    action: 'getCaseTagApplyByNo',
    type: requestType.Get,
  },
  /**
   * 协催申请
   */
  applyCaseAssist: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'applyCaseAssist',
    type: requestType.Post,
  },
  /**
   * 留案申请
   */
  applyLeaveCase: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'applyLeaveCase',
    type: requestType.Post,
  },
  /**
   * 抢案共享
   */
  applyRobCaseShare: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'applyRobCaseShare',
    type: requestType.Post,
  },

  applyRobCase: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'applyRobCase',
    type: requestType.Post
  },
  /**
   * 留案申请
   */
  applyDerate: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'applyDerate',
    type: requestType.Post,
  },
  /**
   * 协催留案申请
   */
  applyAssistLeaveCase: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'applyAssistLeaveCase',
    type: requestType.Post,
  },

  /**
   * 审批记录
   */
  recordHistory: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'recordHistory',
    type: requestType.Get,
  },
  recordHistoryByTaskId: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'recordHistoryByTaskId',
    type: requestType.Get,
  },

  /**
   * 停催申请
   */
  applyPauseCase: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'applyPauseCase',
    type: requestType.Post,
  },
  /**
   * 委外回收-申请流转申请
   */
  applyCirculationCase: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'applyCirculationCase',
    type: requestType.Post,
  },

  /**
   * 提前流转申请
   */
  applyTurnCase: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'applyTurnCase',
    type: requestType.Post,
  },

  /**
   * 人工划扣
   */
  applyRepay: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'applyRepay',
    type: requestType.Post,
  },

  /**
   * 停催激活
   */
  applyPauseCaseActive: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'applyPauseCaseActive',
    type: requestType.Post,
  },
  /**
   * 检查审批流
   */
  checkApplyCategory: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'checkApplyCategory',
    type: requestType.Post
  },
  /**
   * 检查审批流
   */
  getApplyById: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'getAccountApplyDetails',
    type: requestType.Get
  },
  /**
   * 获取我的审核记录
   */
  getMyCaseApplyRecords: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'getMyCaseApplyRecords',
    type: requestType.Get,
  },
  /**
   * 手动回收
   */
  handRecover: {
    service: SERVICE,
    controller: 'caseApplyRecord',
    action: 'handRecover',
    type: requestType.Post
  },
  /**
   * 手动回收
   */
  verifyInfo: {
    service: SERVICE,
    controller: 'smsTemplate/myTemplate',
    action: 'verifyInfo',
    type: requestType.Get
  },
  /**
   * 我的审批 - 私有审批详情
   */
  applyDetail: {
    service: SERVICE,
    controller: CONTROLLER1,
    action: 'apply/detail',
    type: requestType.Get,
  },
};
