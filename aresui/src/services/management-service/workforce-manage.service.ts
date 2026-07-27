import { managementService } from '~/config/server';
import { NetService } from '~/utils/net.service';
import { Inject, Debounce } from '~/core/decorator';
import { requestType } from '~/config/enum.config'

export class WorkforceService {
  @Inject(NetService)
  private netService: NetService;

  /**
   * 规则调用任务创建接口
   */
   public taskInfoCreate(data) {
     return this.netService.send({
       server: {
        service: '',
        controller: 'peopleManage/taskInfo',
        action: 'create',
        type: requestType.Post
       },
       data,
     })
   }

  /**
   * 排班查询
   */
  @Debounce()
  public findScheduling(data, page?) {
    return this.netService.send({
      server: managementService.workforceManageController.findScheduling,
      data,
      page,
      append: (page && page.pageSize) ? `findScheduling?page=${page.pageIndex - 1}&size=${page.pageSize}` : `findScheduling`
    })
  }

  /**
   * 排班设置
   */
  @Debounce()
  public saveScheduling(data) {
    return this.netService.send({
      server: managementService.workforceManageController.saveScheduling,
      data
    })
  }

  /**
   * 批量导入
   */
  @Debounce()
  public importSchedulingTemplate(data) {
    return this.netService.send({
      server: managementService.workforceManageController.importSchedulingTemplate,
      data,
      timeout: 5 * 60 * 1000
    })
  }

  /**
   * 导出
   */
  @Debounce()
  public exportSchedulingTemplate(data) {
    return this.netService.send({
      server: managementService.workforceManageController.exportSchedulingTemplate,
      data,
      responseType: 'blob'
    })
  }
  /**
   * 批量调整
   */
  @Debounce()
  public batchUpdateUsers(data) {
    return this.netService.send({
      server: managementService.workforceManageController.batchUpdateUsers,
      data,
    })
  }
}
