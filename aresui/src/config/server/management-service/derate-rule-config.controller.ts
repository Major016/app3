import { requestType } from "~/config/enum.config";

const SERVICE = "";
const CONTROLLER = "reduction";

export default {
  // 上传
  uploadFile: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "/month/data",
    type: requestType.Post,
  },

  //下载模版
  getFile: {
    service: SERVICE,
    controller: "uploadFileController",
    action: "getFile",
    type: requestType.Get,
  },

  // 减免规则列表
  derateRuleList: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "rule/list",
    type: requestType.Post,
  },

  // 减免记录列表
  derateRecordList: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "record/list",
    type: requestType.Get,
  },

  //调整范围options
  adjustmentRangeOptions: {
    service: SERVICE,
    controller: "constantconfig",
    action: "getConfig/reductionAdjustmentRange",
    type: requestType.Get,
  },

  //调整分类options
  adjustmentCategoryOptions: {
    service: SERVICE,
    controller: "constantconfig",
    action: "getConfig/reductionAdjustmentCategory",
    type: requestType.Get,
  },

  //状态options
  statusOptions: {
    service: SERVICE,
    controller: "constantconfig",
    action: "getConfig/reductionRecordStatus",
    type: requestType.Get,
  },

  // 减免规则新增
  derateRuleAdd: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "rule",
    type: requestType.Post,
  },

  //减免规则修改
  derateRuleEdit: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "",
    type: requestType.Put,
  },

  //减免规则删除
  derateRuleDel: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "",
    type: requestType.Delete,
  },

  //减免规则详情
  derateRuleDetail: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "",
    type: requestType.Get,
  },

  // 客户评级获取方式
  getServiceGrade: {
    service: SERVICE,
    controller: "constantconfig",
    action: "",
    type: requestType.Get,
  },

 // 客户评级获取方式 新
  getAccountDataV2: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "account/data/v2",
    type: requestType.Get,
  },

  // 工作台-案件信息
  queryCaseDetailInfo: {
    service: SERVICE,
    controller: "caseOperatorPageController",
    action: "queryCaseDetailInfo",
    type: requestType.Get,
  },
};
