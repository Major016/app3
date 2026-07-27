import { systemMonitoring } from "~/config/server";
import { NetService } from "~/utils/net.service";
import { Inject, Debounce } from "~/core/decorator";

export class DayOfMontoringService {
  @Inject(NetService)
  private netService: NetService;

  /**
   * 日批监控查询
   */
  @Debounce()
  public monitoring(data, page) {
    return this.netService.send({
      server: systemMonitoring.DayOfMonitoringController.monitoring,
      data,
      page,
      loading: true
    });
  }
  /**
   * 日批手动处理
   */
  @Debounce()
  public startManualJob() {
    return this.netService.send({
      server: systemMonitoring.DayOfMonitoringController.startManualJob,
      loading: true
    });
  }
  /**
   * 查询日批监控记录
   */
  @Debounce()
  public findManualLog(data, page) {
    return this.netService.send({
      server: systemMonitoring.DayOfMonitoringController.findManualLog,
      data,
      page,
      loading: true
    });
  }
  /**
   * 检查跑批状态
   */
  @Debounce()
  public checkjobStatus() {
    return this.netService.send({
      server: systemMonitoring.DayOfMonitoringController.checkjobStatus,
      loading: true
    });
  }
  /**
   * 数据恢复
   */
  @Debounce()
  public recoveryData() {
    return this.netService.send({
      server: systemMonitoring.DayOfMonitoringController.recoveryData,
      loading: true
    });
  }

  /**
   * 短信文件生成  - 执行Job
   */
  @Debounce()
  public manualDayBatchJob(data) {
    return this.netService.send({
      server: systemMonitoring.DayOfMonitoringController.manualDayBatchJob,
      data,
      loading:false,
    });
  }
  /**
   * 短信文件生成  - 结果查询
   */
  @Debounce()
  public manualDayBatchJobResult(data) {
    return this.netService.send({
      server: systemMonitoring.DayOfMonitoringController.manualDayBatchJobResult,
      data,
      loading:false,
    });
  }


}
