import { domainService } from '~/config/server'
import { NetService } from '~/utils/net.service'
import { Inject, Debounce } from "~/core/decorator";
import { FilterService } from '~/utils/filter.service';
import { Service } from '~/core/service';

export class OutsourceReconciliationManageService extends Service{
  @Inject(NetService)
  private netService: NetService
  /**
   * 委外对账列表
   */
  public caseOutContrastList(data,page) {
    return this.netService.send({
      server: domainService.outsourceReconciliationManageController.caseOutContrastList,
      data:{
        outBatch:data.outBatch,
        caseNumber:data.caseNumber,
        checkStatus: data.checkStatus,
        entryTimeStart: FilterService.dateRanageFormat(data.entryTime).start,
        entryTimeEnd: FilterService.dateRanageFormat(data.entryTime).end,
        outId:data.outId,
      },
      page,
    })
  }
  /**
   * 调账
   */
  public accountAdjustment(data) {
    return this.netService.send({
      server: domainService.outsourceApplyRecordReconciliationController.accountAdjustment,
      data
    })
  }
  /**
   * 案件统计
   */
  public caseStatistics(data) {
    return this.netService.send({
      server: domainService.outsourceReconciliationManageController.caseStatistics,
      data
    })
  }
  /**
   * 对账单核对
   */
  public checkBill(fileId: string) {
    return this.netService.send({
      server: domainService.outsourceReconciliationManageController.checkBill,
      data: { fileId },
      loading: true
    })
  }

  /**
   * 根据委外方查询批次号下拉列表
   */
  public selectBatchNumberList(data) {
    return this.netService.send({
      server: domainService.outsourceReconciliationManageController.selectBatchNumberList,
      data
    })
  }

  /**
   * 根据委外方查询批次号下拉列表
   */
  public generatingBill(data) {
    return this.netService.send({
      server: domainService.outsourceReconciliationManageController.generatingBill,
      data
    })
  }

  /**
   * 委外管理-委外对账-对账单导出
   */
  public exportBills(data: any, loading?: boolean) {
    return this.netService.send({
      server: domainService.outsourceReconciliationManageController.exportBills,
      data,
      loading
    })
  }

  /*
   * 委外管理-委外对账-导入还款记录
   */
  public importRepaymentRecord(data) {
    return this.netService.send({
      server: domainService.outsourceReconciliationManageController.importRepaymentRecord,
      data
    })
  }


}
