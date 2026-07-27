import { divisionService } from '~/config/server'
import { NetService } from '~/utils/net.service'
import { Inject } from "~/core/decorator";
import { Service } from "~/core/service"

export class RulesCodeConfigService extends Service {
  @Inject(NetService)
  private netService: NetService

  /**
   * 查询规则码配置列表
   */
  public searchRulesCodeList(data, page) {
    // TODO: 后期统一改下page拼接
    const pageConfig = page.getConfig()
    const searchRulesCodeList = divisionService.RulesCodeConfig.searchRulesCodeList
    return this.netService.send({
      server: {
        ...searchRulesCodeList,
        action: `${searchRulesCodeList.action}?page=${pageConfig.page}&size=${pageConfig.size}`
      },
      data,
      page
    })
  }
  public calculatePercentByDeptList(data) {
    return this.netService.send({
      server: divisionService.RulesCodeConfig.calculatePercentByDeptList,
      data
    })
  }

  /**
   * 批量查询未匹配到的规则码
   */
  public getAllRuleNotMatch(data, page) {
    return this.netService.send({
      server: divisionService.RulesCodeConfig.getAllRuleNotMatch,
      data,
      page
    })
  }

  /**
   * 获取规则码 - 下拉框
   */
  public getAllRulesCodeList() {
    return this.netService.send({
      server: divisionService.RulesCodeConfig.allRuleCodes,
    })
  }
  /**
   * 获取所有规则码
   */
  public getAllRuleCodes() {
    return this.netService.send({
      server: divisionService.RulesCodeConfig.getAllRuleCodes,
    })
  }
  /**
   * 获取作业方式枚举
   */
  public getRuleCategoryOptions() {
    return this.netService.send({
      server: divisionService.RulesCodeConfig.ruleCategoryOptions,
    })
  }

  /**
   * 批量新增规则码
   */
  public batchUpdate(data) {
    return this.netService.send({
      server: divisionService.RulesCodeConfig.batchUpdate,
      data
    })
  }
  /**
   * 新增规则码
   */
  public addRulesCode(data) {
    return this.netService.send({
      server: divisionService.RulesCodeConfig.addRulesCode,
      data
    })
  }

  /**
   * 编辑规则码
   */
  public editRulesCode(data) {
    return this.netService.send({
      server: divisionService.RulesCodeConfig.editRulesCode,
      data
    })
  }

  /**
   * 配置资源
   */
  public configResource(data) {
    return this.netService.send({
      server: divisionService.RulesCodeConfig.configResource,
      data
    })
  }
}
