import { managementService } from "~/config/server";
import { NetService } from "~/utils/net.service";
import { Inject, Debounce } from "~/core/decorator";

export class TenantConfigService {
  @Inject(NetService)
  private netService: NetService;

  /**
   * 租户列表
   */
  @Debounce()
  public getTenantConfigList(data) {
    return this.netService.send({
      server: managementService.tenantConfigController.tenantList,
      data,
      loading: true
    });
  }

  /**
   * 租户新增
   */
  @Debounce()
  public tenantAdd(data) {
    return this.netService.send({
      server: managementService.tenantConfigController.tenantAdd,
      data,
      loading: true
    });
  }
  /**
   * 租户修改
   */
  @Debounce()
  public tenantUpdate(data) {
    return this.netService.send({
      server: managementService.tenantConfigController.tenantUpdate,
      data,
      loading: true
    });
  }

  /**
   * 租户详情获取
   */
  @Debounce()
  public tenantDetail(data) {
    return this.netService.send({
      server: managementService.tenantConfigController.tenantDetail,
      data,
      loading: true
    });
  }
}
