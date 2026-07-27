import {domainService} from '~/config/server'
import { NetService } from '~/utils/net.service'
import { Inject, Debounce } from "~/core/decorator";

export class CaseOutRecordController {

  @Inject(NetService)
  private netService: NetService

  /**
   * 下载电催根据模板
   */
  @Debounce()
  public downLoadMobileUrge() {
    return this.netService.send({
      server: domainService.caseOutRecordController.downLoadMobileUrge,
    }) 
  }
  /**
   * 下载外访根据模板
   */
  @Debounce()
  public downLoadOutVisit() {
    return this.netService.send({
      server: domainService.caseOutRecordController.downLoadOutVisit,
    }) 
  }
}
