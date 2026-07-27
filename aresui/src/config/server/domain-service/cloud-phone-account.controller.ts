import { requestType } from "~/config/enum.config";

const SERVICE = "";

export default {
  /**
   * @description: 手机账号列表查询
   */
  mobileAccount: {
    service: SERVICE,
    controller: "cloudMobileAccount",
    type: requestType.Post
  },

  /**
   * @description: 手机账号列表批量导入校验
   */
  importFile: {
    service: SERVICE,
    controller: "cloudMobileAccount",
    action: "import",
    type: requestType.Post
  },

  /**
   * @description: 云手机账号新增
   */
  addMobileAccount: {
    service: SERVICE,
    controller: "cloudMobileAccount",
    action: "add",
    type: requestType.Post
  },

  /**
   * @description: 云手机账号解绑
   */
  removeMobileAccount: {
    service: SERVICE,
    controller: "cloudMobileAccount",
    action: "remove",
    type: requestType.Post
  }
};
