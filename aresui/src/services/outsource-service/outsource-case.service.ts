import { outsourceServeice } from "~/config/server";
import { NetService } from "~/utils/net.service";
import { Inject, Debounce, Dependencies } from "~/core/decorator";
import { Service } from "~/core/service";

export class OutsourceCaseService extends Service {
  @Inject(NetService)
  private netService: NetService;

  /**
   * 委外待分配池查询
   */
  @Debounce()
  public tobeDistributedForOutSource(data, page) {
    return this.netService.send({
      server:
        outsourceServeice.OutsourcePoolController.tobeDistributedForOutSource,
      data,
      page,
      append: (page && page.pageSize) ? `tobeDistributedForOutSource?page=${page.pageIndex - 1}&size=${
        page.pageSize
      }` : `tobeDistributedForOutSource`
    });
  }

  /**
   * 按批次查询公司
   */
  @Debounce()
  public sourceCompanies(data, page?) {
    return this.netService.send({
      server: outsourceServeice.OutsourcePoolController.sourceCompanies,
      data,
      page
    });
  }

  /**
   * 查询客户和欠款总金额
   */
  @Debounce()
  public teamPoolCaseAndAmount(data) {
    return this.netService.send({
      server: outsourceServeice.OutsourcePoolController.teamPoolCaseAndAmount,
      data
    });
  }

  /**
   * 分配试算
   */
  @Debounce()
  public outSourceAllot(data) {
    return this.netService.send({
      server: outsourceServeice.OutsourcePoolController.outSourceAllot,
      data
    });
  }

  /**
   * 分配确认
   */
  @Debounce()
  public outSourceAllotConfirm(data) {
    return this.netService.send({
      server: outsourceServeice.OutsourcePoolController.outSourceAllotConfirm,
      data
    });
  }

  /**
   * 生成委外文件
   */
  @Debounce()
  public syncOutsourceFile(data) {
    return this.netService.send({
      server: outsourceServeice.OutsourcePoolController.syncOutsourceFile,
      data
    });
  }

  /**
   * 查询委外批次列表
   */
  @Debounce()
  public viewOutSourceBatchRecord(data, page) {
    return this.netService.send({
      server:
        outsourceServeice.OutsourcePoolController.viewOutSourceBatchRecord,
      data,
      page,
      append: (page && page.pageSize) ? `viewOutSourceBatchRecord?page=${page.pageIndex - 1}&size=${
        page.pageSize
      }` : `viewOutSourceBatchRecord`
    });
  }

  /**
   * 查询委外客户列表
   */
  @Debounce()
  public viewOutSourceCustomer(data, page?) {
    return this.netService.send({
      server: outsourceServeice.OutsourcePoolController.viewOutSourceCustomer,
      data,
      page,
      append: (page && page.pageSize) ? `viewOutSourceCustomer?page=${page.pageIndex - 1}&size=${
        page.pageSize
      }` : `viewOutSourceCustomer`
    });
  }

  /**
   * 全量留案/收回 outSourceCase/customerOperationBatch
   */
  @Debounce()
  public customerOperationBatch(data) {
    return this.netService.send({
      server: outsourceServeice.OutsourcePoolController.customerOperationBatch,
      data
    });
  }
  /**
   * 日期校验h
   */
  @Debounce()
  public customerOperationBatchPre(data) {
    return this.netService.send({
      server:
        outsourceServeice.OutsourcePoolController.customerOperationBatchPre,
      data
    });
  }

  /**
   * 委外客户列表 - 客户总数和欠款总金额
   */
  @Debounce()
  public customerCaseAndAmount(data) {
    return this.netService.send({
      server: outsourceServeice.OutsourcePoolController.customerCaseAndAmount,
      data
    });
  }

  /**
   * 委外客户 - 留案/收回
   */
  @Debounce()
  public customerOperation(data) {
    return this.netService.send({
      server: outsourceServeice.OutsourcePoolController.customerOperation,
      data
    });
  }

  /**
   * 委外 - 团队案件池
   */
  @Debounce(1000)
  public outSourceTeamCasePool(data, page?, sort?) {
    return this.netService.send({
      server: outsourceServeice.OutsourcePoolController.outSourceTeamCasePool,
      data,
      page,
      append: (page && page.pageSize) ?  `outSourceTeamCasePool?page=${page.pageIndex - 1}&size=${
        page.pageSize
      }` : `outSourceTeamCasePool`,
      sort
    });
  }

  /**
   * 委外 - 团队案件池 - 手工分配
   */
  @Debounce()
  public outerManualAllot(data) {
    return this.netService.send({
      server: outsourceServeice.OutsourcePoolController.outerManualAllot,
      data
    });
  }

  /**
   * 委外 - 团队案件池 - 手动回收
   */
  @Debounce()
  public cancelAllot(data) {
    return this.netService.send({
      server: outsourceServeice.OutsourcePoolController.cancelAllot,
      data,
      loading: true,
    });
  }

  /**
   * 委外 - 个人案件池查询
   */
  @Debounce(1000)
  public viewOutSourcePersonageCasePool(data, page, sort?) {
    return this.netService.send({
      server:
        outsourceServeice.OutsourcePoolController
          .viewOutSourcePersonageCasePool,
      data,
      page,
      append: (page && page.pageSize) ? `viewOutSourcePersonageCasePool?page=${page.pageIndex - 1}&size=${
        page.pageSize
      }` :  `viewOutSourcePersonageCasePool` ,
      sort
    });
  }

  /**
   * 委外 - 全部案件池查询
   */
  @Debounce(1000)
  public viewOutSourceAllCasePool(data, page, sort?) {
    return this.netService.send({
      server:
        outsourceServeice.OutsourcePoolController.viewOutSourceAllCasePool,
      data,
      page,
      append: (page && page.pageSize) ? `?page=${page.pageIndex - 1}&size=${page.pageSize}` : ``,
      sort
    });
  }
}
