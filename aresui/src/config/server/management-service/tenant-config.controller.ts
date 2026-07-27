import { requestType } from "~/config/enum.config";

const SERVICE = "";
const CONTROLLER = "tenantController";

export default {
  // 租户配置列表
  tenantList: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "tenant/list",
    type: requestType.Post
  },

  // 租户新增
  tenantAdd: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "tenant/add",
    type: requestType.Post
  },

  // 租户修改
  tenantUpdate: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "tenant/update",
    type: requestType.Post
  },

  // 租户详情获取
  tenantDetail: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "tenant/get",
    type: requestType.Post
  }
};
