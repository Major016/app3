import { requestType } from "~/config/enum.config";

const SERVICE = "";
const CONTROLLER = "outSourceCase";

export default {
  /**
   * 委外待分配池查询
   */
  tobeDistributedForOutSource: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "",
    type: requestType.Post
  },
  /**
   * 按批次查询公司
   */
  sourceCompanies: {
    service: SERVICE,
    controller: "outSource",
    action: "sourceCompanies",
    type: requestType.Get
  },
  /**
   * 查询客户和欠款总金额
   */
  teamPoolCaseAndAmount: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "teamPoolCaseAndAmount",
    type: requestType.Post
  },
  /**
   * 分配试算
   */
  outSourceAllot: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "outSourceAllot",
    type: requestType.Post
  },
  /**
   * 分配确认
   */
  outSourceAllotConfirm: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "outSourceAllotConfirm",
    type: requestType.Post
  },
  /**
   * 查询委外批次列表
   */
  viewOutSourceBatchRecord: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "",
    type: requestType.Post
  },
  /**
   * 生成委外文件
   */
  syncOutsourceFile: {
    service: SERVICE,
    controller: "outsourceSync",
    action: "syncOutsourceFile",
    type: requestType.Post
  },
  /**
   * 查询委外客户列表
   */
  viewOutSourceCustomer: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "",
    type: requestType.Post
  },
  /**
   * 全量留案/收回 outSourceCase/customerOperationBatch
   */
  customerOperationBatch: {
    service: SERVICE,
    controller: "outSourceCase",
    action: "customerOperationBatch",
    type: requestType.Post
  },
  /**
   * 日期校验outSourceCase/customerOperationBatchPre
   */
  customerOperationBatchPre: {
    service: SERVICE,
    controller: "outSourceCase",
    action: "customerOperationBatchPre",
    type: requestType.Post
  },
  /**
   * 委外客户列表 - 客户总数和欠款总金额
   */
  customerCaseAndAmount: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "customerCaseAndAmount",
    type: requestType.Post
  },
  /**
   * 委外客户 - 留案/收回
   */
  customerOperation: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "customerOperation",
    type: requestType.Post
  },
  /**
   * 委外 - 团队案件池
   */
  outSourceTeamCasePool: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "",
    type: requestType.Post
  },
  /**
   * 委外 - 团队案件池 - 手工分配
   */
  outerManualAllot: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "outerManualAllot",
    type: requestType.Post
  },
  /**
   * 委外 - 团队案件池 - 手动回收
   */
  cancelAllot: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "cancelAllot",
    type: requestType.Post
  },
  /**
   * 委外 - 个人案件池查询
   */
  viewOutSourcePersonageCasePool: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "",
    type: requestType.Post
  },
  /**
   * 委外 - 全部案件池查询
   */
  viewOutSourceAllCasePool: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "outSourceAllCasePool",
    type: requestType.Post
  }
};
