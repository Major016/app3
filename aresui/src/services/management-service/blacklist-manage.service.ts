import { managementService } from '~/config/server';
import { NetService } from '~/utils/net.service';
import { Inject, Debounce } from '~/core/decorator';

export class BlacklistService {
  @Inject(NetService)
  private netService: NetService;

  /**
   * 红警名单查询
   */
  @Debounce()
  public queryBlacklist(data, page?) {
    return this.netService.send({
      server: managementService.blacklistManageController.queryBlacklist,
      data,
      page
    })
  }

  /**
   * 添加红警名单
   */
  @Debounce()
  public addBlacklist(data) {
    return this.netService.send({
      server: managementService.blacklistManageController.addBlacklist,
      data
    })
  }

  /**
   * 修改红警名单
   */
  @Debounce()
  public updateBlacklist(data) {
    return this.netService.send({
      server: managementService.blacklistManageController.updateBlacklist,
      data
    })
  }

  /**
   * 批量导入
   */
  @Debounce()
  public batchImport(data) {
    return this.netService.send({
      server: managementService.blacklistManageController.batchImport,
      data
    })
  }

  /**
   * 删除红警名单
   */
  @Debounce()
  public delBlacklist(data) {
    return this.netService.send({
      server: managementService.blacklistManageController.delBlacklist,
      data
    })
  }
}