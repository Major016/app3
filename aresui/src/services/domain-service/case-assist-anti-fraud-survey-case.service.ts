import { domainService } from '~/config/server';
import { NetService } from '~/utils/net.service';
import { Inject, Debounce } from '~/core/decorator';
import { FilterService } from '~/utils/filter.service';

export class CaseAssistAntiFraudSurveyCaseService {
  @Inject(NetService)
  private netService: NetService;

  /**
   * 协催管理-反欺诈调查案件
   */
  public queryAntiFraudCaseList(data, page, sort) {

    return this.netService.send({
      server: domainService.caseAssistAntiFraudSurveyCase.queryAntiFraudCaseList,
      data: {
        caseNumber: data.caseNumber,
        personalName: data.personalName,
        mobileNo: data.mobileNo,
        idCard: data.idCard,
        areaId: data.areaId,
        overdueAmountMin: data.overdueAmount?data.overdueAmount.min:'',
        overdueAmountMax: data.overdueAmount?data.overdueAmount.max:'',
        customerCategory: data.customerCategory,
        overduePeriod: data.overduePeriod,
        addressDetail: data.addressDetail,
        overdueDaysMax: data.overdueDays?data.overdueDays.max:'',
        overdueDaysMin: data.overdueDays?data.overdueDays.min:'',
        turnSource: data.turnSource,
        productCategory: data.productCategory,
        createTimeStart: FilterService.dateRanageFormat(data.createTime).start,
        createTimeEnd: FilterService.dateRanageFormat(data.createTime).end,
        productName: data.productName,
        surveyResults: data.surveyResults,
        labelName:data.labelName
      },
      page,
      sort,
    });
  }

  /**
   * 协催管理-反欺诈调查案件-设置调查结果
   */
  public setAntiFraudCaseByCaseId(data) {
    return this.netService.send({
      server: domainService.caseAssistAntiFraudSurveyCase.setAntiFraudCaseByCaseId,
      data,
    });
  }

  /**
   * 查看反欺诈设置纪录
   */
  public getCheatDetails(caseAssistId: string) {
    return this.netService.send({
      server: domainService.caseAssistAntiFraudSurveyCase.getCheatDetails,
      data: {
        caseAssistId
      }
    });
  }
}
