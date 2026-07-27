import { domainService } from '~/config/server';
import { NetService } from '~/utils/net.service';
import { Inject, Debounce } from '~/core/decorator';
import { requestType } from '~/config/enum.config';
import { PromiseService } from '~/utils/request'
export class CaseApplyRecordService {
  @Inject(NetService)
  private netService: NetService;
  @Inject(PromiseService)
  private promiseService: PromiseService

  /**
   * 小眼睛
   */
   public sensitiveDataGet(data) {
    return this.promiseService.send({
      server: {
        service: "",
        controller: "caseApplyRecord",
        action: "apply/sensitive/data/get",
        type: requestType.Get,
      },
      data,
      loading: true,
    });
  }

  /**
   * @description: 数禾 - 我的审批查询
   */
  public queryCaseApplyRecordList(data, page) {
    return this.netService.send({
      server: domainService.caseApplyRecordController.queryCaseApplyRecordList,
      data,
      loading: true,
      page,
    });
  }
  /**
   * @description: 数禾 - 我的审批 - 客户停催/解除审批详情查询
   */
  public getCaseStopRecord(data) {
    return this.netService.send({
      server: domainService.caseApplyRecordController.getCaseStopRecord,
      data,
      loading: true,
    });
  }
  /**
   * @description: 数禾 - 我的审批 - 委外审批详情查询
   */
  public getBatchRecord(data) {
    return this.netService.send({
      server: domainService.caseApplyRecordController.getBatchRecord,
      data,
      loading: true,
    });
  }
  /**
   * @description: 数禾 - 我的审批 - 审批
   */
  public dealApply(data) {
    return this.netService.send({
      server: domainService.caseApplyRecordController.dealApply,
      data,
      loading: true,
    });
  }
  /**
   * @description: 数禾 - 我的审批 - 审批历史
   */
  public queryApplyRecordHistoryList(data) {
    return this.netService.send({
      server: domainService.caseApplyRecordController.queryApplyRecordHistoryList,
      data,
    });
  }
  /**
   * 审批-审批查询
   */
  public queryAllApplyRecord(data, page, sort?) {
    return this.netService.send({
      server: domainService.caseApplyRecordController.queryAllApplyRecord,
      data,
      page,
      sort,
      loading: true,
    });
  }
  /**
   * 审批-我的申请
   */
   public queryMyApplyRecord(data, page, sort?) {
    return this.netService.send({
      server: domainService.caseApplyRecordController.queryMyApplyRecord,
      data,
      page,
      sort,
      loading: true,
    });
  }
  /**
   * 审批-我的审批-待处理
   */
   public queryApprovalPendingRecord(data, page, sort?) {
    return this.netService.send({
      server: domainService.caseApplyRecordController.queryApprovalPendingRecord,
      data,
      page,
      sort,
      loading: true,
    });
  }
  /**
   * 审批-我的审批-已处理
   */
   public queryApprovalHistory(data, page, sort?) {
    return this.netService.send({
      server: domainService.caseApplyRecordController.queryApprovalHistory,
      data,
      page,
      sort,
      loading: true,
    });
  }
  /**
   * 数禾 - 我的审批 - 客户标签调整审批详情
   */
  public getApplyByNo(data) {
    return this.netService.send({
      server: domainService.caseApplyRecordController.getApplyByNo,
      data,
      loading: true,
    });
  }
  /**
   * 数禾 - 我的审批 - 案件类型调整审批详情
   */
  public getCaseTagApplyByNo(data) {
    return this.netService.send({
      server: domainService.caseApplyRecordController.getCaseTagApplyByNo,
      data,
      loading: true,
    });
  }
  /**
   * 协催申请
   */
  @Debounce()
  public applyCaseAssist(data) {
    return this.netService.send({
      server: domainService.caseApplyRecordController.applyCaseAssist,
      data,
      loading: true,
    });
  }

  /**
   * 留案申请
   */
  @Debounce()
  public applyLeaveCase(data) {
    return this.netService.send({
      server: domainService.caseApplyRecordController.applyLeaveCase,
      data,
      loading: true
    });
  }
  /**
   * 抢案共享
   */
  @Debounce()
  public applyRobCaseShare(data) {
    return this.netService.send({
      server: domainService.caseApplyRecordController.applyRobCaseShare,
      data,
      loading: true,
    });
  }

  /**
   * 抢案申请
   * @param data
   */
  @Debounce()
  public applyRobCase(data) {
    return this.netService.send({
      server: domainService.caseApplyRecordController.applyRobCase,
      data,
      loading: true,
    })
  }


  /**
   * 协催留案申请
   */
  @Debounce()
  public applyAssistLeaveCase(data) {
    return this.netService.send({
      server: domainService.caseApplyRecordController.applyAssistLeaveCase,
      data,
      loading: true
    });
  }

  /**
   * 减免申请
   */
  @Debounce()
  public applyDerate(data) {
    return this.netService.send({
      server: domainService.caseApplyRecordController.applyDerate,
      data,
      loading: true,
    });
  }

  // /**
  //  * 留案申请
  //  */
  // @Debounce()
  // public dealApply(data) {
  //   return this.netService.send({
  //     server: domainService.caseApplyRecordController.dealApply,
  //     data,
  //     loading: true,
  //   });
  // }

  /**
   * 审批记录
   */
  public recordHistory(data) {
    return this.netService.send({
      server: domainService.caseApplyRecordController.recordHistory,
      data,
    });
  }

  public recordHistoryByTaskId(data) {
    return this.netService.send({
      server: domainService.caseApplyRecordController.recordHistoryByTaskId,
      data,
      loading: true,
    });
  }

  /**
   * 停催申请
   */
  @Debounce()
  public applyPauseCase(data) {
    return this.netService.send({
      server: domainService.caseApplyRecordController.applyPauseCase,
      data,
      loading: true
    });
  }

  /**
   * 提前流转申请
   */
  @Debounce()
  public applyTurnCase(model: any) {
    return this.netService.send({
      server: domainService.caseApplyRecordController.applyTurnCase,
      data: {
        applyCategory: 'TURN_CASE',
        caseIds: model.caseIds,
        turnGoal: model.turnSource,
        applyDescription: model.applyDescription,
        confirm: model.confirm,
      },
      loading: true,
    });
  }

  /**
   * 委外回收-申请流转申请
   */
  @Debounce()
  public applyCirculationCase(data) {
    return this.netService.send({
      server: domainService.caseApplyRecordController.applyCirculationCase,
      data,
      loading: true,
    });
  }
  /**
   * 人工划扣
   */
  @Debounce()
  public applyRepay(data) {
    return this.netService.send({
      server: domainService.caseApplyRecordController.applyRepay,
      data,
      loading: true,
    });
  }

  /**
   * 停催激活
   */
  @Debounce()
  public applyPauseCaseActive(data) {
    return this.netService.send({
      server: domainService.caseApplyRecordController.applyPauseCaseActive,
      data,
      loading: true
    });
  }

  /**
   * 审批类型设置列表
   */
  public checkApplyCategory(data) {
    return this.netService.send({
      server: domainService.caseApplyRecordController.checkApplyCategory,
      data,
      loading: true,
    });
  }

  /**
   * 通过ID获取账户案件详情
   */
  public getTagApplyById(data) {
    return this.netService.send({
      server: domainService.caseApplyRecordController.getApplyById,
      data,
      loading: true,
    });
  }

  /**
   * 获取我的审核记录
   */
  public getMyCaseApplyRecords(data, page, sort?) {
    return this.netService.send({
      server: domainService.caseApplyRecordController.getMyCaseApplyRecords,
      data,
      loading: true,
      page,
      sort,
    });
  }

  /**
   * 手动回收
   */
  public handRecover(data) {
    return this.netService.send({
      server: domainService.caseApplyRecordController.handRecover,
      data
    })
  }

  /**
   * 获取工作手机
   */
   public verifyInfos(data) {
    return this.netService.send({
      server: {
        service: "",
        controller: "workPhone",
        action: "verifyInfos",
        type: requestType.Post,
      },
      data,
    });
  }

  /**
   * 审批附件下载
   */
    public applyFileDownload(data) {
    return this.promiseService.send({
      server: {
        service: "",
        controller: "caseApplyRecord",
        action: "apply/file/download",
        type: requestType.Get,
      },
      data,
      responseType: "blob",
      loading: true,
    });
  }

  /**
   * 获取私有短信模板审批
   */
  public verifyInfo(data) {
    return this.netService.send({
      server: domainService.caseApplyRecordController.verifyInfo,
      append: `${data.applyNo}`
    })
  }
  /**
   * @description: 我的审批 - 私有审批详情
   */
   public applyDetail(data) {
    return this.netService.send({
      server: domainService.caseApplyRecordController.applyDetail,
      data,
      loading: true,
    });
  }
}
