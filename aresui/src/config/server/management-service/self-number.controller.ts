import { requestType } from "~/config/enum.config";

const SERVICE = "";
const CONTROLLER = "PlcUserHccController";

export default {
  /**
   * 查询坐席号列表
   */
  searchAgentList: {
    service: SERVICE,
    controller: CONTROLLER,
    type: requestType.Post,
    name: "listagent"
  },
  /**
   * 批量分配坐席号
   */
  batchAllocate: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "batchAllocate",
    type: requestType.Post
  },
  /**
   * 批量移除坐席号
   */
  batchRemove: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "batchRemove",
    type: requestType.Post
  }
};
