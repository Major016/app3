import { workbenchController } from "~/config/server";
import { NetService } from "~/utils/net.service";
import { Inject, Debounce } from "~/core/decorator";

export class ConsultRepayService {
  @Inject(NetService)
  private netService: NetService;

  /**
   * 协商还款列表查询
   */
  @Debounce()
  public queryRepaymentList(data) {
    return this.netService.send({
      server: workbenchController.consultRepayController.queryRepaymentList,
      data,
      loading: true
    });
  }

  /**
   * 协商还款详情
   */
  @Debounce()
  public queryRepaymentDetail(data) {
    return this.netService.send({
      server: workbenchController.consultRepayController.queryRepaymentDetail,
      data,
      loading: true
    });
  }
  /**
   * 租户修改
   */
  @Debounce()
  public updateRepayment(data) {
    return this.netService.send({
      server: workbenchController.consultRepayController.updateRepayment,
      data,
      loading: true
    });
  }
}
