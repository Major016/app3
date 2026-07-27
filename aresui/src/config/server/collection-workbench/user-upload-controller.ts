import { requestType } from "~/config/enum.config";

const SERVICE = "";
const CONTROLLER = "userSupplement";

export default {
  /**
   * 获取事项类型-新增
   */
  queryListByParentParamCode: {
    service: SERVICE,
    controller: "constantconfig",
    action: "queryListByParentParamCode",
    type: requestType.Get,
  },

  /**
   * 发送用户通知
   */
  userSupplementSend: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "send",
    type: requestType.Post,
  },

  /**
   * 根据案件查询用户上传列表
   */
  userSupplementList: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "list",
    type: requestType.Get,
  },

  /**
   * 根据流水号查询用户上传资料详情
   */
  querySupplementInfo: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "querySupplementInfo",
    type: requestType.Get,
  },

  /**
   * 更新文本信息
   */
  updateSupplementData: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "updateSupplementData",
    type: requestType.Post,
  },

  /**
   * 查询影像件信息
   */
  queryImgBase64ByImgId: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "queryImgBase64ByImgId",
    type: requestType.Get,
  },

  /**
   * 删除影像件信息
   */
  updateImgStatus: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "updateImgStatus",
    type: requestType.Post,
  },
};
