import { requestType } from "~/config/enum.config";

const SERVICE = "";
const CONTROLLER = "deduct";

export default {
  // 扣款查询列表
  recordList: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "record/list",
    type: requestType.Post,
  },

  // 扣款前置数据查询
  manualFrontData: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "manual/single/front/data/v2",
    type: requestType.Post,
  },

   // 扣款前置数据查询
   manualFrontResultData: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "manual/single/front/data/v2/result",
    type: requestType.Post,
  },


  // 扣款提交
  manualSingleFront: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "manual/single/v2",
    type: requestType.Post,
  },

  // 扣款提交
  manualSingleFrontResult: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "manual/single/v2/result",
    type: requestType.Post,
  },

  // 扣款方式表单option
  deductWay: {
    service: SERVICE,
    controller: "constantconfig/getConfig",
    action: "deductWay",
    type: requestType.Get,
  },

  // 详情列表option
  deductStatus: {
    service: SERVICE,
    controller: "constantconfig/getConfig",
    action: "deductStatus",
    type: requestType.Get,
  },
};
