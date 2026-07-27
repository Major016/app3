import { requestType } from "~/config/enum.config";

const SERVICE = "";
const CONTROLLER = "CaseFollowupRecordController";

export default {
  /**
   * 告知ares当前通话是否已接通
   */
  isConnected: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "isConnected",
    type: requestType.Post,
  },
  /**
   * 是否跳转历史查询
   */
  queryAsrTextResult: {
    service: SERVICE,
    controller: "PlcCallRecordController",
    action: "queryAsrTextResult",
    type: requestType.Get,
  },

  /**
   * 是否跳转历史查询
   */
  boolChargePath: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "",
    type: requestType.Get,
  },

  /**
   * 催记补充记录列表
   */
  queryFellowUpRecordRepairList: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "",
    type: requestType.Post,
  },

  /**
   * 总结流水
   */
  querySumming: {
    service: SERVICE,
    controller: "caseOperatorPageController",
    action: "caseFollowupRecord",
    type: requestType.Get,
  },

  /**
   * 调解记录-电话记录
   */
  queryColFindMedSumming: {
    service: SERVICE,
    controller: "caseOperatorPageController",
    action: "caseFollowupRecord/colFindMed",
    type: requestType.Get,
  },
  /**
   * 历史催记
   */
  queryHistory: {
    service: SERVICE,
    controller: "collectionHistory",
    action: "queryHistory",
    type: requestType.Post,
  },
  /**
   * 历史催记录音
   */
  queryRecord: {
    service: SERVICE,
    controller: "collectionHistory",
    action: "queryRecord",
    type: requestType.Get,
  },
  /**
   * 行动流水
   */
  queryAction: {
    service: SERVICE,
    controller: "caseOperatorPageController",
    action: "queryCaseAction",
    type: requestType.Get,
  },
  /**
   * 流转流水
   */
  getCaseTurnHistory: {
    service: SERVICE,
    controller: "caseTurnRecordController",
    action: "getCaseTurnHistory",
    type: requestType.Get,
  },
  /**
   * 新增总结
   */
  addfollowup: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "addfollowup",
    type: requestType.Post,
  },
  /**
   * 更新总结
   */
   updFollowUp: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "updateFollowup",
    type: requestType.Post,
  },
  /**
   * 自动总结
   */
  autoFollowup: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "AutomaticSummary",
    type: requestType.Post,
  },
  /**
   * 渠道催记（原AI催记）智催平台接口
   */
  queryAiCallRecord: {
    service: SERVICE,
    controller: "collectionHistory",
    action: "queryAiCallRecord",
    type: requestType.Post,
  },
  /**
   * 委外催记流水查询
   */
  queryOutSourceAiFollowup: {
    service: SERVICE,
    controller: "collectionHistory",
    action: "queryOutSourceAiFollowup",
    type: requestType.Get,
  },
  /**
   * 根据fieldName获取配置信息
   */
  getConfig: {
    service: SERVICE,
    controller: "constantconfig/getConfig",
    action: "aiCallRecordCommunicationResult",
    type: requestType.Get,
  },
  /**
   * 呼入弹屏总结
   */
  incomingFollowup: {
    service: SERVICE,
    controller: "PlcFollowupIncomingController",
    action: "addplcincoming",
    type: requestType.Post,
  },
  /**
   * 历史用户数据下催记
   */
  addfollowupHistory: {
    service: SERVICE,
    controller: "amqueHistoryController",
    action: "addfollowup",
    type: requestType.Post,
  },
  /**
   * 获取ai总结开关
   */
  queryAiSummarySwitch: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "aiSummarySwitch",
    type: requestType.Get,
  },
};
