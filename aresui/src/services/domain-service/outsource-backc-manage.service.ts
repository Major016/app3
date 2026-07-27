import { domainService, dataimpService } from '~/config/server'
import { NetService } from '~/utils/net.service'
import { Inject, Debounce } from "~/core/decorator";
import { FilterService } from '~/utils/filter.service';

export class OutsourceBackCService {
  @Inject(NetService)
  private netService: NetService
  /**
   * 归C案件池列表
   */
  public getCaseBackCPoolPageList(params,page,sort) {
    return this.netService.send({
      server: domainService.outsourceBackCManageController.getCaseSettlePoolPageList,
      data: {
        outBatch: params.outBatch,
        caseNumber: params.caseNumber,
        personalName: params.personalName,
        mobileNo: params.mobileNo,
        idCard: params.idCard,
        area: params.area,
        customerCategory: params.customerCategory,

        outAmountMax: params.outAmount?params.outAmount.max:'',
        outAmountMin: params.outAmount?params.outAmount.min:'',
        overduePeriod: params.overduePeriod,
        overdueDaysMax: params.overdueDays?params.overdueDays.max:'',
        overdueDaysMin: params.overdueDays?params.overdueDays.min:'',

        currentCollector: params.currentCollector,
        followupBack: params.followupBack,
        turnSource: params.turnSource,
        productCategory: params.productCategory,
        productName: params.productName,
        followInTimeMax:  FilterService.dateRanageFormat(params.followInTime).end,
        followInTimeMin:  FilterService.dateRanageFormat(params.followInTime).start,
        outId: params.outId,
        collectionStatus: 'OUTER_BANKC',
        labelName:params.labelName,
        caseMoneyMin:params.caseMoney?params.caseMoney.min:'',
        caseMoneyMax:params.caseMoney?params.caseMoney.max:'',
      },
      page,
      sort,
    })
  }
}
