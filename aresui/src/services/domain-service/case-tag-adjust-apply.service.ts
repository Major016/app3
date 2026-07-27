import { domainService } from '~/config/server'
import { NetService } from '~/utils/net.service'
import { Inject, Debounce } from "~/core/decorator";


export class CaseTagAdjustApplyServer {
  @Inject(NetService)
  private netService: NetService

  /**
   * 列表
   */
  public getTagApplyById(data) {
    return this.netService.send({
      server: domainService.caseTagAdjustApplyController.getApplyById,
      data,
      loading: true,
    })
  }
}
