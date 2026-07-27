import { requestType } from '~/config/enum.config';

const SERVICE = '';
const CONTROLLER = 'telCaseManageController';

export default {
  /**
   * @description: 信用卡还款记录查询
   */
  creditCardInfoQuery: {
    service: SERVICE,
    controller: 'collectionHistory',
    action: 'creditCardInfoQuery',
    type: requestType.Post
  },
  /**
   * @description: 还款交易信息查询（新）
   */
  queryDeductBill: {
    service: SERVICE,
    controller: 'caseOperatorPageController',
    action: 'queryDeductBill',
    type: requestType.Post
  },
  /**
   * @description: 还款交易信息查询
   */
  repaymentInfoQuery: {
    service: SERVICE,
    controller: 'collectionHistory',
    action: 'repaymentInfoQuery',
    type: requestType.Post
  },
  /**
   * @description: 还款交易流水
   */
  deductBillQuery: {
    service: SERVICE,
    controller: 'collectionHistory',
    action: 'deductBillQuery',
    type: requestType.Post
  },
  /**
   * @description: 还款交易查询（新）
   */
  queryRepayApply: {
    service: SERVICE,
    controller: 'caseOperatorPageController',
    action: 'queryRepayApply',
    type: requestType.Post
  },
  /**
   * @description: 还款交易查询
   */
  applyInfoQuery: {
    service: SERVICE,
    controller: 'collectionHistory',
    action: 'applyInfoQuery',
    type: requestType.Post
  },

  /**
   * 手工分配 / 上传分配
   */
  allotCase: {
    service: SERVICE,
    controller: 'manualAllot',
    action: 'allotCase',
    type: requestType.Post
  },
  /**
   * 判断案件是否符合分配条件
   */
  isCanAllot: {
    service: SERVICE,
    controller: 'manualAllot',
    action: 'toJudge',
    type: requestType.Post
  },
  /**
   * 电催全部案件池查询列表
   */
  allCasePool: {
    service: SERVICE,
    controller: CONTROLLER,
    action: '',
    type: requestType.Post,
  },
  /**
   * 电催个人案件池查询列表
   */
  personalCasePool: {
    service: SERVICE,
    controller: CONTROLLER,
    action: '',
    type: requestType.Post,
  },
  /**
   * 电催个人案件池查询列表（新）
   */
     personalCasePoolNew: {
      service: SERVICE,
      controller: CONTROLLER,
      action: '',
      type: requestType.Post,
    },
  /**
   * 电催团队案件池查询列表
   */
  teamCasePool: {
    service: SERVICE,
    controller: CONTROLLER,
    action: '',
    type: requestType.Post,
  },
  /**
   * 出催案件池查询列表
   */
  settleCasePool: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'settleCasePool',
    type: requestType.Get,
  },
  /**
   * 查询客户号是否在个人案件池
   */
  queryCaseNumberStatue: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'queryCaseNumberStatue',
    type: requestType.Get,
  },
  /**
   * 查询是否可进入工作台
   */
  msgInComeQueryCasePool: {
    service: SERVICE,
    controller: 'outSourceCase',
    action: 'msgInComeQueryCasePool',
    type: requestType.Post,
  },

  // ----------------------------------------aresui ⬆--------------------------------------------
  /**
   * 电催待分配查询列表
   */
  waitDistribution: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'waitDistribution',
    type: requestType.Get,
  },

  /**
   * 电催案件待分配手动分案预览
   */
  telCaseManualDistribution: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'telCaseManualDistribution',
    type: requestType.Post,
  },
  /**
   * 电催案件待分配手动分案确定分案
   */
  confirmDistributeCase: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'confirmDistributeCase',
    type: requestType.Post,
  },
  /**
   * 停催案件池查询列表
   */
  pauseCasePool: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'pauseCasePool',
    type: requestType.Get,
  },

  /**
   * 回收案件池查询列表
   */
  recoverCasePool: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'recoverCasePool',
    type: requestType.Get,
  },

  /**
   * 归C案件池查询列表
   */
  returnCCasePool: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'returnCCasePool',
    type: requestType.Get,
  },

  /**
   * 电催案件手动分案预览
   */
  reviewDistributeCase: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'reviewDistributeCase',
    type: requestType.Post,
  },

  /**
   * 案件回收
   */
  returnCase: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'returnCase',
    type: requestType.Post,
  },

  /**
   * 移入电催待分配
   */
  moveToWaitDistribution: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'moveToWaitDistribution',
    type: requestType.Post,
  },
  /**
   * 个人案件池查询列表逾期总金额
   */
  personalCasePoolAmount: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'personalCasePoolAmount',
    type: requestType.Get
  },
  /**
   * 出催案件池查询列表逾期总金额
   */
  settleCasePoolAmount: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'settleCasePoolAmount',
    type: requestType.Get
  },
  /**
   * 团队案件池查询列表逾期总金额
   */
  teamCasePoolAmount: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'teamCasePoolAmount',
    type: requestType.Get
  },
  /**
   * 待分配案件池分案查询所选案件中的部门剩余催收天数的最小值
   */
  getRemainingPartCollectionDays: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'getRemainingPartCollectionDays',
    type: requestType.Get
  },
  /**
   * 委托方回收
   */
  dealManualPartReturnCase: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'dealManualPartReturnCase',
    type: requestType.Post,
  },
  /**
   * 转派获取选择的金额合计
   */
  transferCaseAmount: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'transferCaseAmount',
    type: requestType.Post
  },
  /**
   * 根据队列类型获取全部生效队列
   */
  findQueuesByQueueType: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'findQueuesByQueueType',
    type: requestType.Post
  },
  /**
   * 手工停呼
   */
  caseStop: {
    service: SERVICE,
    controller: "caseStopService",
    action: "caseStop",
    type: requestType.Post
  },
  /**
   * 查询已处理进线列表
   */
  queryDealRecords: {
    service: SERVICE,
    controller: 'PlcCallRecordController',
    action: 'queryDealRecords',
    type: requestType.Post
  },
  /**
   * 查询未处理进线列表
   */
  unqueryDealRecords: {
    service: SERVICE,
    controller: 'call',
    action: 'noAnswer/list',
    type: requestType.Post
  },
};
