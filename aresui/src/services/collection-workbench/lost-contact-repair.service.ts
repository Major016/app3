import { Service } from "~/core/service";
import { NetService } from "~/utils/net.service";
import { Inject, Debounce } from "~/core/decorator";
import caseOperatorPageController from "~/config/server/domain-service/case-operator-page.controller";

/**
 * 失联修复服务
 */
export class LostContactRepairService extends Service {
  @Inject(NetService)
  private netService!: NetService;

  /**
   * 提交失联修复申请
   * @param caseNumber 客户号
   */
  @Debounce()
  public submitLostContact(caseNumber: string) {
    return this.netService.send({
      server: caseOperatorPageController.submitLostContact,
      data: {
        caseNumber
      }
    });
  }
}
