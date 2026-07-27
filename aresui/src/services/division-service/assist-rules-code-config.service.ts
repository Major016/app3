import { divisionService } from '~/config/server'
import { NetService } from '~/utils/net.service'
import { Inject } from "~/core/decorator";
import { Service } from "~/core/service"

export class AssistRulesCodeConfigService extends Service {
  @Inject(NetService)
  private netService: NetService

  /**
   * 协催规则码列表查询
   */
  public searchAssistRuleCodeList(data) {
    return this.netService.send({
      server: divisionService.AssistRulesCodeConfig.searchAssistRuleCodeList,
      data,
      // page
    })
  }

  /**
   * 新增协催规则码
   */
  public addAssistRuleCode(data) {
    return this.netService.send({
      server: divisionService.AssistRulesCodeConfig.addAssistRuleCode,
      data
    })
  }

  /**
   * 编辑协催规则码
   */
  public editAssistRuleCode(data) {
    return this.netService.send({
      server: divisionService.AssistRulesCodeConfig.editAssistRuleCode,
      data
    })
  }

  /**
   * 协催规则码详情
   */
  public getAssistRuleCodeDetails(data) {
    return this.netService.send({
      server: divisionService.AssistRulesCodeConfig.getAssistRuleCodeDetails,
      data
    })
  }

  /**
   * 根据fieldName获取配置信息
   */
  public getDistributionModeOptions() {
    return this.netService.send({
      server: divisionService.AssistRulesCodeConfig.getDistributionModeOptions,
      append: 'assistRuleCodeDistributionMode',
    })
  }
}
