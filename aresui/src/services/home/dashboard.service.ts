import { dashboardService } from '~/config/server';
import { NetService } from '~/utils/net.service';
import { Inject, Debounce } from '~/core/decorator';

export class DashboardService {
  @Inject(NetService)
  private netService: NetService;

  /**
   * 查询驾驶舱url
   */
  public getUrlList(data) {
    return this.netService.send({
      server: dashboardService.DashboardController.getUrlList,
      data
    })
  }
  /**
   * 查询预测外呼数据
   */
  public getPredictCount(data) {
    return this.netService.send({
      server: dashboardService.DashboardController.getPredictCount,
      data
    })
  }
}
