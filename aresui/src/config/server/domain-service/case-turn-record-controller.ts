import { requestType } from "~/config/enum.config";

const SERVICE = "domain-service";

/**
 * 流转记录控制器
 */
export default {
  /**
   * 分页获取案件流水记录
   */
  getCaseTurnHistory: {
    service: SERVICE,
    controller: 'caseTurnRecord',
    action: "getCaseTurnHistory",
    type: requestType.Post
  },
  /**
   * 分页短信流水记录
   */
  smsRecordQuery: {
    service: SERVICE,
    controller: 'synthesizeQuery',
    action: "smsRecordQuery",
    type: requestType.Post
  },
  /**
   * 综合查询
   */
  caseSearch: {
    service: SERVICE,
    controller: 'synthesizeQuery',
    action: "",
    type: requestType.Post
  },
  /**
   * 综合查询 - 案件流水查询
   */
  queryCaseTurnRecord: {
    service: SERVICE,
    controller: 'synthesizeQuery',
    action: "queryCaseTurnRecord",
    type: requestType.Get
  },
  /**
   * 综合查询 - 注记
   */
  addCaseRemark: {
    service: SERVICE,
    controller: 'caseOperatorPageController',
    action: "addCaseRemark",
    type: requestType.Post
  },
  /**
   * 综合查询 -  inbound查询已处理
   */
  inBoundQuery: {
    service: SERVICE,
    controller: 'synthesizeQuery',
    action: "",
    type: requestType.Post
  },
  /**
   * 综合查询 -  inbound查询未处理
   */
  noAnswer: {
    service: SERVICE,
    controller: 'call',
    action: "noAnswer/list",
    type: requestType.Get
  },

  /**
   * 综合查询 - 历史客户列表查询
   */
  queryHistoryCustList: {
    service: SERVICE,
    controller: 'amqueHistoryController',
    action: "queryCustByReq",
    type: requestType.Get
  },
};
