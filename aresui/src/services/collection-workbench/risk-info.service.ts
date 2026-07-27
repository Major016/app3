import { NetService } from "~/utils/net.service";
import { Inject, Debounce } from "~/core/decorator";
import { Service } from "~/core/service";
import { requestType } from "~/config/enum.config";

const SERVICE = "";
const CONTROLLER = "workbench/risk";

export class RiskInfo extends Service {
  @Inject(NetService)
  private netService: NetService;

  /**
   * 风险调额信息列表
   */
  public adjustmentList(data) {
    return this.netService.send({
      server: {
        service: SERVICE,
        controller: CONTROLLER,
        action: "adjustment/list",
        type: requestType.Post,
      },
      data,
      loading: true,
    });
  }

  /**
   * 三项搜索项的下拉框枚举值
   */
  public fieldConfig() {
    return this.netService.send({
      server: {
        service: SERVICE,
        controller: CONTROLLER,
        action: "adjustment/field/config",
        type: requestType.Get,
      },
    });
  }
}
