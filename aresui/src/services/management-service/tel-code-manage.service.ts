import { managementService } from '~/config/server';
import { NetService } from '~/utils/net.service';
import { Inject, Debounce } from '~/core/decorator';
import { Service } from "~/core/service"
import { requestType } from '~/config/enum.config'

export class TelCodeManageService extends Service {
  @Inject(NetService)
  private netService: NetService;

  // 电话码tag
  public getPhoneCodeList(data) {
    return this.netService.send({
      server: {
        service: '',
        controller: 'phoneCode',
        action: 'getPhoneCodeList',
        type: requestType.Get
      },
      data,
    })
  }

  /**
   * 查询电话码列表
   */
  // @Debounce()
  public getTelCodeList(data, page?) {
    return this.netService.send({
      server: managementService.telCodeManageController.getTelCodeList,
      data,
      page
    })
  }
  /**
   * 查询电话码列表（新）
   */
  @Debounce()
  public queryReminder(data, page?) {
    return this.netService.send({
      server: managementService.telCodeManageController.queryReminder,
      data,
      page
    })
  }
  /**
   * 查询呼叫类型
   */
  @Debounce()
  public query(data, page?) {
    return this.netService.send({
      server: managementService.telCodeManageController.query,
      data,
      page
    })
  }

  /**
   * 新增 / 修改电话码
   */
  @Debounce()
  public updateTelCode(data) {
    return this.netService.send({
      server: managementService.telCodeManageController.updateTelCode,
      data
    })
  }
}
