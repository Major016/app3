import { workbenchController } from '~/config/server'
import { NetService } from '~/utils/net.service'
import { Inject, Debounce } from "~/core/decorator"
import { Service } from '~/core/service'

export class HistoryWorkbenchService extends Service {
  @Inject(NetService)
  private netService: NetService


  /**
   * 客户明细查询
   */
  public queryHistoryCaseInfo(data) {
    return this.netService.send({
      server: workbenchController.historyWorkbenchController.queryHistoryCaseInfo,
      data
    })
  }

  /**
   * 客户订单查询
   */
  public queryCustLoanDetail(data) {
    return this.netService.send({
      server: workbenchController.historyWorkbenchController.queryCustLoanDetail,
      data
    })
  }

  /**
   * 客户注记查询
   */
  public queryCustMarkDetail (data) {
    return this.netService.send({
      server: workbenchController.historyWorkbenchController.queryCustMarkDetail,
      data
    })
  }

  /**
   * 客户历史催记查询
   */
  public queryCollectionHistoryCustDetail (data) {
    return this.netService.send({
      server: workbenchController.historyWorkbenchController.queryCollectionHistoryCustDetail,
      data
    })
  }

  /**
   * 客户历史委外查询
   */
  public queryOutHistoryCustDetail (data) {
    return this.netService.send({
      server: workbenchController.historyWorkbenchController.queryOutHistoryCustDetail,
      data
    })
  }

  /**
   * 客户联系人查询
   */
  public queryCustPhoneDetail (data) {
    return this.netService.send({
      server: workbenchController.historyWorkbenchController.queryCustPhoneDetail,
      data
    })
  }
}
