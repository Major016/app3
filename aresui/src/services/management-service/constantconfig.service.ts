import { managementService } from '~/config/server';
import { NetService } from '~/utils/net.service';
import { Inject, Debounce } from '~/core/decorator';

export class ConstantConfigService {
  @Inject(NetService)
  private netService: NetService;

  /**
   * 常量查询
   */
  // @Debounce()
  public queryConstant(data, page?, loading? ) {
    return this.netService.send({
      server: managementService.constantconfigController.queryConstant,
      data,
      page,
      loading,
    })
  }

  public getCallType() {
    return this.netService.send({
      server: managementService.constantconfigController.getCallType,
    })
  }

  /**
   * 并发数数查询
   */
  // @Debounce()
  public getMultiCallConcNo(data, page?) {
    return this.netService.send({
      server: managementService.constantconfigController.getMultiCallConcNo,
      data,
      page
    })
  }

  /**
   * 用户本日回款提示
   */
// @Debounce()
  public getSumTodayMoney(data, page?) {
    return this.netService.send({
      server: managementService.constantconfigController.getSumTodayMoney,
      data,
      page
    })
  }

  /**
   * 获取电话码列表
   */
  // @Debounce()
  public obtainPhoneCodeList(data) {
    return this.netService.send({
      server: managementService.constantconfigController.obtainPhoneCodeList,
      data
    })
  }
  /**
   * 北森员工查询
   */
  // @Debounce()
  public getInnerssoUser(data, page?) {
    return this.netService.send({
      server: managementService.constantconfigController.getInnerssoUser,
      data,
      page
    })
  }
  /**
   * 生命周期和性格测试查询
   */
  // @Debounce()
  public getFieldConfigs(data) {
    return this.netService.send({
      server: managementService.constantconfigController.getFieldConfigs,
      data,
    })
  }

  /**
   * 查询常量值
   */
  public queryByCode(data) {
    return this.netService.send({
      server: managementService.constantconfigController.queryByCode,
      data
    })
  }

  /**
   * 查询承诺还款留存天数
   */
  @Debounce()
  public getRetainedDays(data) {
    return this.netService.send({
      server: managementService.constantconfigController.getRetainedDays,
      data
    })
  }

  /**
   * 新增常量
   */
  @Debounce()
  public addConstant(data) {
    return this.netService.send({
      server: managementService.constantconfigController.addConstant,
      data
    })
  }

  /**
   * 编辑常量
   */
  @Debounce()
  public updateConstant(data) {
    return this.netService.send({
      server: managementService.constantconfigController.updateConstant,
      data
    })
  }

  /**
   * 删除常量
   */
  @Debounce()
  public delConstant(data) {
    return this.netService.send({
      server: managementService.constantconfigController.delConstant,
      data
    })
  }
}
