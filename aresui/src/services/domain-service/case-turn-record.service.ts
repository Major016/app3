import { domainService } from "~/config/server";
import { NetService } from "~/utils/net.service";
import { CollectionService } from "~/utils/collection.service";
import { Inject, Debounce } from "~/core/decorator";

export class CaseTurnRecordService {
  @Inject(NetService)
  private netService: NetService;

  @Inject(CollectionService)
  private CollectionService: CollectionService;

  /**
   * 综合管理 - 案件流水查询
   */
  public queryCaseTurnRecord(data, page) {
    return this.netService.send({
      server: domainService.caseTurnRecordController.queryCaseTurnRecord,
      data,
      loading: true,
      page
    })
  }
  /**
   * 综合管理 - 短信流水查询
   */
  public smsRecordQuery(data, page) {
    return this.netService.send({
      server: domainService.caseTurnRecordController.smsRecordQuery,
      data,
      loading: true,
      page
    })
  }
  /**
   * 综合管理 - 综合查询
   */
  public caseSearch(data, page) {
    return this.netService.send({
      server: domainService.caseTurnRecordController.caseSearch,
      data,
      loading: true,
      page,
      append: (page && page.pageSize) ? `caseSearch?page=${page.pageIndex - 1}&size=${page.pageSize}` : `caseSearch`
    })
  }
  /**
   * 综合管理 - 综合查询 - 注记
   */
  public addCaseRemark(data) {
    return this.netService.send({
      server: domainService.caseTurnRecordController.addCaseRemark,
      data,
      loading: true,
    })
  }
  /**
   * 综合管理 - inBound查询已处理
   */
  public inBoundQuery(data, page) {
    return this.netService.send({
      server: domainService.caseTurnRecordController.inBoundQuery,
      data,
      loading: true,
      page,
      append:  (page && page.pageSize) ? `inBoundQuery?page=${page.pageIndex - 1}&size=${page.pageSize}` : `inBoundQuery` 
    })
  }
  /**
   * 综合管理 - inBound查询未处理
   */
  public noAnswer(data, page) {
    return this.netService.send({
      server: domainService.caseTurnRecordController.noAnswer,
      data,
      loading: true,
      page
    })
  }

  /**
   * 综合管理- 历史客户列表查询
   */
  public queryHistoryCustList(data, page, type='new') {
    return this.netService.send({
      server: domainService.caseTurnRecordController.queryHistoryCustList,
      data,
      loading: true,
      page,
      type
    })
  }
}
