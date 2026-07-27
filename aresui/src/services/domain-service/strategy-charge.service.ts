import { domainService } from '~/config/server'
import { NetService } from '~/utils/net.service'
import { Inject, Debounce } from "~/core/decorator";

export class StrategyService {
  @Inject(NetService)
  private netService: NetService

  /**
   * 策略扣款
   */
  @Debounce()
  public deduct(data) {
    return this.netService.send({
      server: domainService.strategy.deduct,
      data,
    })
  }

  /**
   * 策略扣款-获取剩余次数
   */
  public getDeductCount(data, append) {
    return this.netService.send({
      server: domainService.strategy.getDeductCount,
      data,
      append,
    })
  }
}
