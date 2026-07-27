import { domainService } from "~/config/server";
import { NetService } from "~/utils/net.service";
import { Inject } from "~/core/decorator";
import { Service } from "~/core/service";

export class CloudPhoneAccountService extends Service {
  @Inject(NetService)
  private netService: NetService;
  /**
   * @description: 查詢云手机账号列表
   */
  public mobileAccount(data) {
    return this.netService.send({
      server: domainService.cloudPhoneAccountController.mobileAccount,
      data: data.data,
      append: `list?page=${data.pageObj.pageNumber-1}&size=${data.pageObj.pageSize}`
    });
  }
  /**
   * @description: 云手机账号新增
   */
  public addMobileAccount(data) {
    return this.netService.send({
      server: domainService.cloudPhoneAccountController.addMobileAccount,
      data
    });
  }
  /**
   * @description: 云手机账号解绑
   */
  public removeMobileAccount(data) {
    return this.netService.send({
      server: domainService.cloudPhoneAccountController.removeMobileAccount,
      data
    });
  }
}
