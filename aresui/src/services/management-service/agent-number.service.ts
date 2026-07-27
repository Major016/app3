import { managementService } from '~/config/server';
import { NetService } from '~/utils/net.service';
import { Inject, Debounce } from '~/core/decorator';

export class AgentNumberService {
  @Inject(NetService)
  private netService: NetService;

  /**
   * 查询坐席号列表
   */
  @Debounce()
  public searchAgentList(data, page) {
    return this.netService.send({
      server: managementService.agentNumberController.searchAgentList,
      data,
      page,
      append: (page && page.pageSize) ? `listagent?page=${page.pageIndex - 1}&size=${
        page.pageSize
      }` :  `listagent` ,
    })
  }
  /**
   * 批量分配坐席号
   */
  @Debounce()
  public batchAllocation(data) {
    return this.netService.send({
      server: managementService.agentNumberController.batchAllocation,
      data
    })
  }
  /**
   * 批量移除坐席号
   */
  @Debounce()
  public batchRemove(data) {
    return this.netService.send({
      server: managementService.agentNumberController.batchRemove,
      data
    })
  }
}
