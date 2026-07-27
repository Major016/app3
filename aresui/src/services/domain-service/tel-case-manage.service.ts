import { domainService } from "~/config/server";
import { NetService } from "~/utils/net.service";
import { Inject, Debounce } from "~/core/decorator";
import { Service } from "~/core/service";
import { requestType } from '~/config/enum.config';
export class TelCaseManageService extends Service {
  @Inject(NetService)
  private netService: NetService;

  // 全量扣款 查询
  public batchFrontData(data) {
    return this.netService.send({
      server: {
        service: "",
        controller: "deduct/manual",
        action: "batch/front/data",
        type: requestType.Get
      },
      data,
      loading: true
    });
  }

  // 全量扣款 提交
  public batchFrontDataSubmit(data) {
    return this.netService.send({
      server: {
        service: "",
        controller: "deduct/manual",
        action: "batch",
        type: requestType.Post
      },
      data,
      loading: true
    });
  }

  // 队列接口
  public queueNameRuleCodeList(data) {
    return this.netService.send({
      server: {
        service: "",
        controller: "queue/queueName",
        action: "ruleCode/list",
        type: requestType.Get
      },
      data,
    });
  }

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
   * @description: 信用卡还款记录查询
   */
  public creditCardInfoQuery(data, page) {
    return this.netService.send({
      server: domainService.telCaseManageController.creditCardInfoQuery,
      data,
      page
    })
  }
  /**
   * @description: 还款交易信息查询（新）
   */
  public queryDeductBill(data) {
    return this.netService.send({
      server: domainService.telCaseManageController.queryDeductBill,
      data
    })
  }
  /**
   * @description: 还款交易信息查询
   */
  public repaymentInfoQuery(data) {
    return this.netService.send({
      server: domainService.telCaseManageController.repaymentInfoQuery,
      data
    })
  }
  /**
   * @description: 还款交易流水
   */
  public deductBillQuery(data, page) {
    return this.netService.send({
      server: domainService.telCaseManageController.deductBillQuery,
      data,
      page
    })
  }
  /**
   * @description: 还款交易查询（新）
   */
  public queryRepayApply(data) {
    return this.netService.send({
      server: domainService.telCaseManageController.queryRepayApply,
      data
    })
  }
  /**
   * @description: 还款交易查询
   */
  public applyInfoQuery(data, page) {
    return this.netService.send({
      server: domainService.telCaseManageController.applyInfoQuery,
      data,
      page
    })
  }
  /**
   * 手工分配 / 上传分配
   */
  public allotCase(data) {
    return this.netService.send({
      server: domainService.telCaseManageController.allotCase,
      data
    })
  }

  /**
   * 判断案件是否符合分配条件
   */
  public isCanAllot(data) {
    return this.netService.send({
      server: domainService.telCaseManageController.isCanAllot,
      data
    })
  }

  /**
   * 电催全部案件池查询列表
   */
  @Debounce(1000)
  public allCasePool(data, page?, sort?) {
    return this.netService.send({
      server: domainService.telCaseManageController.allCasePool,
      data,
      page,
      sort,
      append: (page && page.pageSize) ? `allCasePool?page=${page.pageIndex - 1}&size=${page.pageSize}` : `allCasePool`
    })
  }

  /**
   * 电催待分配查询列表
   */
  public waitDistribution(data, page?, sort?) {
    return this.netService.send({
      server: domainService.telCaseManageController.waitDistribution,
      data,
      page,
      sort
    });
  }

  /**
   * 电催个人案件池查询列表
   */
  @Debounce(1000)
  public personalCasePool(data, page?, sort?) {
    return this.netService.send({
      server: domainService.telCaseManageController.personalCasePool,
      data,
      page,
      sort,
      append: (page && page.pageSize) ? `personalCasePool?page=${page.pageIndex - 1}&size=${page.pageSize}` : `personalCasePool`,
      loading: true
    });
  }

  /**
   * 电催个人案件池查询列表(新)
   */
   @Debounce(1000)
   public personalCasePoolNew(data, page?, sort?) {
     return this.netService.send({
       server: domainService.telCaseManageController.personalCasePoolNew,
       data,
       page,
       sort,
       append:
         page && page.pageSize
           ? `personalCasePoolV2?page=${page.pageIndex - 1}&size=${page.pageSize}`
           : `personalCasePoolV2`,
       loading: true
     });
   }

  /**
   * 电催团队案件池查询列表
   */
  @Debounce(1000)
  public teamCasePool(data, page?, sort?) {
    return this.netService.send({
      server: domainService.telCaseManageController.teamCasePool,
      data,
      page,
      sort,
      append: (page && page.pageSize) ? `teamCasePool?page=${page.pageIndex - 1}&size=${page.pageSize}` : `teamCasePool`,
      loading: true
    });
  }

  /**
   * 回收案件池查询列表
   */
  public recoverCasePool(data, page?, sort?) {
    return this.netService.send({
      server: domainService.telCaseManageController.recoverCasePool,
      data,
      page,
      sort
    });
  }

  /**
   * 结清案件池查询列表
   */
  @Debounce(1000)
  public settleCasePool(data, page?, sort?) {
    return this.netService.send({
      server: domainService.telCaseManageController.settleCasePool,
      data,
      page,
      sort
    });
  }

  /**
   * 结清案件池查询列表
   */
  public pauseCasePool(data, page?, sort?) {
    return this.netService.send({
      server: domainService.telCaseManageController.pauseCasePool,
      data,
      page,
      sort
    });
  }

  /**
   * 归C案件池查询列表
   */
  public returnCCasePool(data, page?, sort?) {
    return this.netService.send({
      server: domainService.telCaseManageController.returnCCasePool,
      data,
      page,
      sort
    });
  }

  /**
   * 电催案件待分配手动分案预览
   */
  public telCaseManualDistribution(data) {
    return this.netService.send({
      server: domainService.telCaseManageController.telCaseManualDistribution,
      data
    });
  }
  /**
   * 电催案件待分配手动分案确定分案
   */
  public confirmDistributeCase(data) {
    return this.netService.send({
      server: domainService.telCaseManageController.confirmDistributeCase,
      data
    });
  }

  /**
   * 电催案件手动分案预览
   */
  public reviewDistributeCase(data) {
    return this.netService.send({
      server: domainService.telCaseManageController.reviewDistributeCase,
      data
    });
  }

  /**
   * 案件回收
   */
  public returnCase(data) {
    return this.netService.send({
      server: domainService.telCaseManageController.returnCase,
      data
    });
  }

  /**
   * 移入电催待分配
   */
  public moveToWaitDistribution(data) {
    return this.netService.send({
      server: domainService.telCaseManageController.moveToWaitDistribution,
      data
    });
  }

  /**
   * 个人案件池查询列表逾期总金额
   */
  public personalCasePoolAmount(data) {
    return this.netService.send({
      server: domainService.telCaseManageController.personalCasePoolAmount,
      data,
    });
  }

  /**
   * 出催案件池查询列表逾期总金额
   */
  public settleCasePoolAmount(data) {
    return this.netService.send({
      server: domainService.telCaseManageController.settleCasePoolAmount,
      data,
    });
  }
  /**
   * 团队案件池查询列表逾期总金额
   * @param data
   */
  public teamCasePoolAmount(data) {
    return this.netService.send({
      server: domainService.telCaseManageController.teamCasePoolAmount,
      data
    });
  }

  /**
   * 待分配案件池分案查询所选案件中的部门剩余催收天数的最小值
   * @param data
   */
  public getRemainingPartCollectionDays(data) {
    return this.netService.send({
      server: domainService.telCaseManageController.getRemainingPartCollectionDays,
      data: {
        caseIds: data
      }
    });
  }

  /**
   * 委托方回收
   */
  public dealManualPartReturnCase(data) {
    return this.netService.send({
      server: domainService.telCaseManageController.dealManualPartReturnCase,
      data
    });
  }
  /**
   * 转派获取选择的金额合计
   */
  public transferCaseAmount(data) {
    return this.netService.send({
      server: domainService.telCaseManageController.transferCaseAmount,
      data
    });
  }
  /**
   * 根据队列类型获取全部生效队列
   */
  public findQueuesByQueueType() {
    return this.netService.send({
      server: domainService.telCaseManageController.findQueuesByQueueType,
    });
  }
  /**
   * 手工停呼
   */
  public caseStop(data) {
    return this.netService.send({
      server: domainService.telCaseManageController.caseStop,
      data
    })
  }

  /**
   * 查询已处理进线列表
   */
  @Debounce()
  public queryDealRecords(data) {
    return this.netService.send({
      server: domainService.telCaseManageController.queryDealRecords,
      data
    });
  }

  /**
   * 查询未处理进线列表
   */
  @Debounce()
  public unqueryDealRecords(data) {
    return this.netService.send({
      server: domainService.telCaseManageController.unqueryDealRecords,
      data
    });
  }

  /**
   * 查询客户号是否在个人案件池
   */
  @Debounce()
  public queryCaseNumberStatue(data) {
    return this.netService.send({
      server: domainService.telCaseManageController.queryCaseNumberStatue,
      data
    })
  }

  /**
   * 查询是否可进入工作台
   */
  public msgInComeQueryCasePool(data) {
    return this.netService.send({
      server: domainService.telCaseManageController.msgInComeQueryCasePool,
      data,
    });
  }
}
