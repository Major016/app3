import { domainService } from '~/config/server'
import { NetService } from '~/utils/net.service'
import { Inject, Debounce } from "~/core/decorator";

export class QueueLogService {
  @Inject(NetService)
  private netService: NetService

  /**
   * 分页查询队列信息
   */
  public getAll(data, page, sort) {
    return this.netService.send({
      server: domainService.queueLogController.getAll,
      data,
      page,
      sort,
    })
  }
}