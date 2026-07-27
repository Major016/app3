import { domainService } from '~/config/server';
import { NetService } from '~/utils/net.service';
import { Inject, Debounce } from '~/core/decorator';
import { FilterService } from '~/utils/filter.service';

export class CaseAssistAntiFraudCaseStayService {
  @Inject(NetService)
  private netService: NetService;

  /**
   * 协催管理-反欺诈待分配
   */
  public queryAntiFraudList(data, page, sort) {
    return this.netService.send({
      server: domainService.caseAssistAntiFraudCaseStayCase.queryAntiFraudList,
      data: {
        caseNumber: data.caseNumber,
        personalName: data.personalName,
        mobileNo: data.mobileNo,
        idCard: data.idCard,
        areaId: data.areaId,
        customerCategory :data.customerCategory,
        overduePeriod :data.overduePeriod,
        addressDetail: data.addressDetail,
        overdueAmountMin :data.overdueAmount?data.overdueAmount.min:'',
        overdueAmountMax :data.overdueAmount?data.overdueAmount.max:'',
        overdueDaysMax: data.overdueDays?data.overdueDays.max:'',
        overdueDaysMin: data.overdueDays?data.overdueDays.min:'',
        turnSource: data.turnSource,
        productCategory: data.productCategory,
        createTimeStart: FilterService.dateRanageFormat(data.createTime).start,
        createTimeEnd: FilterService.dateRanageFormat(data.createTime).end,
        productName: data.productName,
        labelName:data.labelName
      },
      page,
      sort,
    });
  }

  /**
   * 协催管理-反欺诈待分配-预览
   */
  public previewCaseAssist(data) {
    return this.netService.send({
      server: domainService.caseAssistAntiFraudCaseStayCase.previewCaseAssist,
      data,
    });
  }

  /**
   * 协催管理-反欺诈待分配-确定
   */
  public confirmDistributeCase(data) {
    return this.netService.send({
      server: domainService.caseAssistAntiFraudCaseStayCase.distributeCaseAssist,
      data,
    });
  }

}
