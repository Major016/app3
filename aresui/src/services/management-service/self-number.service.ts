import { managementService } from '~/config/server';
import { NetService } from '~/utils/net.service';
import { Inject, Debounce } from '~/core/decorator';

export class SelfNumberService {
  @Inject(NetService)
  private netService: NetService;

  /**
   * 查询坐席号列表
   */
  @Debounce()
  public searchAgentList(data, page) {
    return this.netService.send({
      server: managementService.selfNumberController.searchAgentList,
      data,
      page,
      append: (page && page.pageSize) ? `listAgent?page=${page.pageIndex - 1}&size=${
        page.pageSize
      }` :  `listAgent` ,
    })
  }
  /**
   * 批量分配坐席号
   */
  @Debounce()
  public batchAllocate(data) {
    return this.netService.send({
      server: managementService.selfNumberController.batchAllocate,
      data
    })
  }
  /**
   * 批量移除坐席号
   */
  @Debounce()
  public batchRemove(data) {
    return this.netService.send({
      server: managementService.selfNumberController.batchRemove,
      data
    })
  }
}
