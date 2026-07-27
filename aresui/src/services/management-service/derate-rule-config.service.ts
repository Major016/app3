import { managementService } from "~/config/server";
import { NetService } from "~/utils/net.service";
import { Inject, Debounce } from "~/core/decorator";

export class RuleConfigService {
  @Inject(NetService)
  private netService: NetService;

  /**
   * 客户评级获取方式
   */
  public getServiceGrade(data) {
    return this.netService.send({
      server: managementService.derateRuleConfigController.getServiceGrade,
      append: `query?parentParamCode=${data}`,
    });
  }

  /**
   * 减免规则列表
   */
  @Debounce()
  public getRuleConfigList(data) {
    return this.netService.send({
      server: managementService.derateRuleConfigController.derateRuleList,
      data,
    });
  }

  /**
   * 减免记录列表
   */
  @Debounce()
  public getRecordList(data) {
    return this.netService.send({
      server: managementService.derateRuleConfigController.derateRecordList,
      data,
      loading: true,
    });
  }

  /**
   * 调整范围options
   */
  @Debounce()
  public adjustmentRangeOptions(data) {
    return this.netService.send({
      server:
        managementService.derateRuleConfigController.adjustmentRangeOptions,
      data,
    });
  }

  /**
   * 调整分类options
   */
  @Debounce()
  public adjustmentCategoryOptions(data) {
    return this.netService.send({
      server:
        managementService.derateRuleConfigController.adjustmentCategoryOptions,
      data,
    });
  }

  /**
   * 状态options
   */
  @Debounce()
  public statusOptions(data) {
    return this.netService.send({
      server: managementService.derateRuleConfigController.statusOptions,
      data,
    });
  }

  /**
   * 减免规则新增
   */
  @Debounce()
  public ruleConfigAdd(data) {
    return this.netService.send({
      server: managementService.derateRuleConfigController.derateRuleAdd,
      data,
    });
  }

  /**
   * 减免规则编辑
   */
  @Debounce()
  public ruleConfigEdit(data, id) {
    return this.netService.send({
      server: managementService.derateRuleConfigController.derateRuleEdit,
      data,
      append: `rule/${id}`,
    });
  }

  /**
   * 减免规则删除
   */
  @Debounce()
  public ruleConfigDel(id) {
    return this.netService.send({
      server: managementService.derateRuleConfigController.derateRuleDel,
      append: `rule/${id}`,
    });
  }

  /**
   * 减免规则详情
   */
  @Debounce()
  public ruleConfigDetail(id) {
    return this.netService.send({
      server: managementService.derateRuleConfigController.derateRuleDetail,
      append: `rule/${id}`,
    });
  }



  /**
   * 客户评级获取方式--新
   */
  @Debounce()
  public getAccountDataV2(data) {
    return this.netService.send({
      server: managementService.derateRuleConfigController.getAccountDataV2,
      data,
    });
  }

  /**
   * 工作台-案件信息
   */
  @Debounce()
  public queryCaseDetailInfo(data) {
    return this.netService.send({
      server: managementService.derateRuleConfigController.queryCaseDetailInfo,
      data,
    });
  }
}
