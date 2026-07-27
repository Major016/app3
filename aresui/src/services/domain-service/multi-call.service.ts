import { domainService } from "~/config/server";
import { NetService } from "~/utils/net.service";
import { Inject, Debounce } from "~/core/decorator";
import { FilterService } from "~/utils/filter.service";
import { Service } from "~/core/service";

export class MultiCallService extends Service {
  @Inject(NetService)
  private netService: NetService;
  /**
   * @description: 提交用户选择的号码类型筛选电话发送至亿讯
   */
  @Debounce()
  public findPersonalPhone(data) {
    return this.netService.send({
      server: domainService.multiCallController.findPersonalPhone,
      data,
      loading: true
    })
  }
  /**
   * @description: 查询拨打号码状态接口
   */
  public findTaskPhoneStatus() {
    return this.netService.send({
      server: domainService.multiCallController.findTaskPhoneStatus,
    })
  }
  /**
   * @description: 任务暂停、开始、结束、调整并发数
   */
  @Debounce()
  public modifyMulti(data) {
    return this.netService.send({
      server: domainService.multiCallController.modifyMulti,
      data,
      loading: true
    })
  }
  /**
   * @description: 拨打中电话状态
   */
  public updateMultiCallStatus(data) {
    return this.netService.send({
      server: domainService.multiCallController.updateMultiCallStatus,
      data
    })
  }
  /**
   * @description: 查询角色的号码类型
   */
    public getPhoneTypeAllByRole(data) {
      return this.netService.send({
        server: domainService.multiCallController.getPhoneTypeAllByRole,
        data
      })
    }

  /**
   * @description: 查询角色的号码类型
   */
    public getTenantByRole(data) {
    return this.netService.send({
      server: domainService.multiCallController.getTenantByRole,
      data
    })
  }
  /**
   * @description: 切换用户
   */
      public selectTenantByUid(data) {
      return this.netService.send({
        server: domainService.multiCallController.selectTenantByUid,
        data
      })
    }
  /**
   * @description: 设置角色和租户的关系
   */
   public setTenantAndRole(data) {
    return this.netService.send({
      server: domainService.multiCallController.setTenantAndRole,
      data
    })
  }
  /**
   * @description: 根据角色修改号码类型权限
   */
  public updatePhoneTypeByRole(data) {
    return this.netService.send({
      server: domainService.multiCallController.updatePhoneTypeByRole,
      data
    })
  }
}
