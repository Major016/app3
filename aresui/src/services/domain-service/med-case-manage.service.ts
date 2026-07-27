import { domainService } from "~/config/server";
import { NetService } from "~/utils/net.service";
import { Inject, Debounce } from "~/core/decorator";
import { Service } from "~/core/service";
import { requestType } from '~/config/enum.config';
export class MedCaseManageService extends Service {
  @Inject(NetService)
  private netService: NetService;

  // 客户标签
  public tagEffectiveNameList(data) {
    return this.netService.send({
      server: {
        service: "",
        controller: "userTag/effective",
        action: "name/list",
        type: requestType.Get
      },
      data,
    });
  }

  // 个人备注
  public addOrUpdateExtend(data) {
    return this.netService.send({
      server: {
        service: "",
        controller: "caseInfoRecordExtend",
        action: "addOrUpdateExtend",
        type: requestType.Post
      },
      data,
    });
  }

  /**
   * 手工分配 / 上传分配
   */
  public allotCase(data) {
    return this.netService.send({
      server: domainService.medCaseManageController.allotCase,
      data
    })
  }

  /**
   * 判断案件是否符合分配条件
   */
  public isCanAllot(data) {
    return this.netService.send({
      server: domainService.medCaseManageController.isCanAllot,
      data
    })
  }

  /**
   * 调解全部案件池查询列表
   */
  @Debounce(1000)
  public allCasePool(data, page?, sort?) {
    return this.netService.send({
      server: domainService.medCaseManageController.allCasePool,
      data,
      page,
      sort,
      append: (page && page.pageSize) ? `allCasePool?page=${page.pageIndex - 1}&size=${page.pageSize}` : `allCasePool`
    })
  }


  /**
   * 调解个人案件池查询列表
   */
  @Debounce(1000)
  public personalCasePoolNew(data, page?, sort?) {
    return this.netService.send({
      server: domainService.medCaseManageController.personalCasePoolNew,
      data,
      page,
      sort,
      append:
        page && page.pageSize
          ? `personalCasePool?page=${page.pageIndex - 1}&size=${page.pageSize}`
          : `personalCasePool`,
      loading: true
    });
  }

  /**
   * 调解团队案件池查询列表
   */
  @Debounce(1000)
  public teamCasePool(data, page?, sort?) {
    return this.netService.send({
      server: domainService.medCaseManageController.teamCasePool,
      data,
      page,
      sort,
      append: (page && page.pageSize) ? `teamCasePool?page=${page.pageIndex - 1}&size=${page.pageSize}` : `teamCasePool`,
      loading: true
    });
  }
}
