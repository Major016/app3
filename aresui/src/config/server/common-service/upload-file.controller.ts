import { requestType } from "~/config/enum.config";

const SERVICE = "";
const CONTROLLER = "uploadFileController";

export default {
  /**
   * 新增联系人上传文件
   */
  uploadFileStandard: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "uploadFileStandard",
    type: requestType.Post
  },
  /**
   * 调解结案上传文件
   */
  commonUploadFile: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "commonUploadFile",
    type: requestType.Post
  },
  /**
   * 上传文件
   */
  upload: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "upload",
    type: requestType.Post
  },

  uploadLocalAll: {
    service: SERVICE,
    controller: "manualAllot",
    action: "uploadCaseNumberExcelAll",
    type: requestType.Post
  },
  /**
   * 电催管理 —— 上传解析excel（团队案件池）
   */
  uploadLocal: {
    service: SERVICE,
    controller: "manualAllot",
    action: "uploadCaseNumberExcel",
    type: requestType.Post
  },
  /**
   * 上传文件
   */
  getUploadFile: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "getUploadFile",
    type: requestType.Get
  },
  /**
   *
   */
  getAllUploadFileByIds: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "getAllUploadFileByIds",
    type: requestType.Get
  },
  /**
   * 获取文件流
   */
  getFileStreamById: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "getFileStreamById",
    type: requestType.Get
  },
  /**
   * 删除文件
   */
  deleteById: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "deleteById",
    type: requestType.Get
  },
  /**
   * 根据文件名下载文件
   */
  getFileByName: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "getFile",
    type: requestType.Get
  },
  /**
   * 根据文件名下载试跑文件
   */
  getRunFileByName: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "tryFileDownByOss",
    type: requestType.Get
  },
  /**
   * 上传
   */
  getImportSchedulingTemplate: {
    service: SERVICE,
    controller: "aresplus/peopleManage/ruleConfig",
    action: "importSchedulingTemplate",
    type: requestType.Post
  },

  attachment: {
    service: SERVICE,
    controller: "peopleManage/attachment",
    action: "upload",
    type: requestType.Post
  },

  replenishFileInfo: {
    service: "",
    controller: "notary/manage",
    action: "replenishFileInfo",
    type: requestType.Post
  },

  /**
   * 减免上传
   */
  uploadFile: {
    service: "",
    controller: "reduction",
    action: "uploadFile",
    type: requestType.Post
  },
  /**
   * 多个文件上传通用版
   */
  multipleCommonUploadFile: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "multiple/commonUploadFile",
    type: requestType.Post
  }
};
