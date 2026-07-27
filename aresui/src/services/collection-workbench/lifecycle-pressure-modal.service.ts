import { NetService } from "~/utils/net.service";
import { Inject } from "~/core/decorator";
import { Service } from "~/core/service";
import { requestType } from "~/config/enum.config";
import { workbenchController } from "~/config/server";

const SERVICE = "";
const CONTROLLER = "pressingKey";

export class LifecyclePressureModalService extends Service {
  @Inject(NetService)
  private netService: NetService;

  /**
   * 施压点月度汇总查询接口
   */
  public pressingKeyByMonth(data) {
    const server = {
      service: SERVICE,
      controller: CONTROLLER,
      action: "pressingKeyByMonth",
      type: requestType.Get,
    };

    return this.netService.send({
      server,
      data,
    });
  }

  /**
   * 施压点每日统计查询接口
   */
  public pressingKeyByDay(data) {
    const server = {
      service: SERVICE,
      controller: CONTROLLER,
      action: "pressingKeyByDay",
      type: requestType.Get,
    };
    
    return this.netService.send({
      server,
      data,
    });
  }
}
