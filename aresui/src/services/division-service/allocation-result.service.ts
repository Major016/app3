import { divisionService } from '~/config/server'
import { NetService } from '~/utils/net.service'
import { Inject, Debounce } from "~/core/decorator";
import { Service } from "~/core/service"

export class AllocationResultService extends Service {
  @Inject(NetService)
  private netService: NetService

  /**
   * 查询分案结果列表
   */
  public getAllocaResList(data, page) {
    return this.netService.send({
      server: divisionService.AllocationResult.getAllocaResList,
      data,
      page
    })
  }
  /**
   * 查询试跑列表
   */
  public getAllTestRunList(data, page) {
    return this.netService.send({
      server: divisionService.AllocationResult.tryToRunTaskLog,
      data,
      page,
      loading: true
    })
  }
  /**
   * 试跑
   */
  public tryToRunForAllotCase(data) {
    return this.netService.send({
      server: divisionService.AllotCase.tryToRunForAllotCase,
      data
    })
  }
  /**
   * 日批手动处理 - 手动运行规则码
   */
  public manualRuleCode() {
    return this.netService.send({
      server: divisionService.AllotCase.manualRuleCode
    })
  }
  /**
   * 日批手动处理 - 补推预测外呼名单
   */
  public extrapushList(data) {
    return this.netService.send({
      server: divisionService.AllotCase.extrapushList,
      data
    })
  }
}
