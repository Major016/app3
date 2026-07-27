import { requestType } from "~/config/enum.config";

const SERVICE = "";
const CONTROLLER = "workOrder";

export default {
  /**
   * @description: 数禾 - 客服工单列表查询
   */
  queryWorkOrderList: {
    service: SERVICE,
    controller: "workOrder",
    action: "queryWorkOrderList",
    type: requestType.Get
  },

  /**
   *
   */
  auditWorkOrder: {
    service: SERVICE,
    controller: "workOrder",
    action: "auditWorkOrder",
    type: requestType.Post
  },

  /**
   * @description: 工单转派用户查询
   */
  queryTransferUser: {
    ervice: SERVICE,
    controller: "workOrder",
    action: "queryTransferUser",
    type: requestType.Get
  },

  /**
   * @description: 工单转派
   */
  orderTransfer: {
    ervice: SERVICE,
    controller: "workOrder",
    action: "orderTransfer",
    type: requestType.Post
  },

  /**
   * @description: 历史工单详情查询
   */
  queryWorkOrderHistory: {
    ervice: SERVICE,
    controller: "workOrder",
    action: "queryWorkOrderHistory",
    type: requestType.Get
  },

  /**
   * @description 工单凭证查询
   */
  queryCertificateList: {
    ervice: SERVICE,
    controller: "workOrder",
    action: "queryCertificateList",
    type: requestType.Get
  },

  /**
   * @description 工单回复/工单踢退/工单处理-催收转办
   */
  handleOrder: {
    ervice: SERVICE,
    controller: "workOrder",
    action: "handleOrder",
    type: requestType.Post
  },

  /**
   * @description 工单回复/工单踢退/工单处理-投诉安抚
   */
  handleWorkOrder: {
    ervice: SERVICE,
    controller: "workOrder",
    action: "handleWorkOrder",
    type: requestType.Post
  },

  /**
   * @description: 停催号码明文查询
   */
  decodeContact: {
    ervice: SERVICE,
    controller: "workOrder",
    action: "decodeContact",
    type: requestType.Get
  },

  /**
   * @description: 工单外呼接口
   */
  saveCallRecordNumber: {
    ervice: SERVICE,
    controller: "workOrder",
    action: "saveCallRecordNumber",
    type: requestType.Post
  },

  /**
   * 工单获取联系人
   */
  queryContactPerson: {
    ervice: SERVICE,
    controller: "workOrder",
    action: "queryContactPerson",
    type: requestType.Get
  },

  /**
   * 工单编辑
   */
  editWorkOrder: {
    ervice: SERVICE,
    controller: "workOrder",
    action: "editWorkOrder",
    type: requestType.Post
  },
  //
  /**
   * 删除工单停催号码
   */
  deletestopMobile: {
    ervice: SERVICE,
    controller: "workOrder",
    action: "deletestopMobile",
    type: requestType.Post
  },
  /**
   * 查询工单详情
   */
  queryWorkOrder: {
    ervice: SERVICE,
    controller: "workOrder",
    action: "queryWorkOrder",
    type: requestType.Get
  },
  /**
   * 会话类型
   */
  qualitySessionType: {
    service: SERVICE,
    controller: "constantconfig/getConfig",
    action: "qualitySessionType",
    type: requestType.Get
  },
  /**
   * 作废
   */
  workCancel: {
    service: SERVICE,
    controller: "workOrder",
    action: "orderCancel",
    type: requestType.Post
  },

  /**
   * 创建质检单
   */
  createQuality: {
    service: SERVICE,
    controller: "workOrder",
    action: "quality/create",
    type: requestType.Get
  },
  /**
   * 获取订单详情接口
   */
  getOrderDetail: {
    service: SERVICE,
    controller: "workOrder",
    action: "get",
    type: requestType.Get
  },
  /**
   * 获取订单处理记录
   */
  getOrderRecordList: {
    service: SERVICE,
    controller: "workOrder",
    action: "handle/record/list",
    type: requestType.Post
  },
  /**
   * 工单处理各种下拉选项
   */
  getOrderEnums: {
    service: SERVICE,
    controller: "workOrder",
    action: "enum/get",
    type: requestType.Post
  },
  /**
   * 下载
   */
  downloadFile: {
    service: SERVICE,
    controller: "workOrder",
    type: requestType.Get
  }
};
