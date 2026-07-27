import { requestType } from "~/config/enum.config";

const SERVICE = "";
const CONTROLLER = "";

export default {
  /**
   * 施压点月度汇总查询接口
   */
  pressingKeyByMonth: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "pressingKeyByMonth",
    type: requestType.Get,
  },

  pressingKeyByDay: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "pressingKeyByDay",
    type: requestType.Get,
  },
};
