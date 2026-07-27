import { domainService } from '~/config/server'
import { NetService } from '~/utils/net.service'
import { Inject, Debounce } from "~/core/decorator";

export class SysTemplateService {

  @Inject(NetService)
  private netService: NetService

  /**
   * @description: 数禾 - 查询短信模板数据（列表）
   */
  public getTemplateData(data, page, sort) {
    return this.netService.send({
      server: domainService.smsTemplateController.getAllSmsTemplateInfo,
      data,
      page,
      loading: true,
      sort
    })
  }
  /**
   * @description: 数禾 - 删除短信模板
   */
  public deleteTemplateById(data) {
    return this.netService.send({
      server: domainService.smsTemplateController.delSmsTemplateInfo,
      data,
      loading: true,
    })
  }
  /**
   * @description: 数禾 - 新增短信模板
   */
  public addTemplateData(data) {
    return this.netService.send({
      server: domainService.smsTemplateController.addSmsTemplateInfo,
      data,
      loading: true,
    })
  }
  /**
   * @description: 数禾 - 编辑短信模板
   */
  public updateTemplateData(data) {
    return this.netService.send({
      server: domainService.smsTemplateController.updateSmsTemplateInfo,
      data,
      loading: true,
    })
  }
  /**
   * @description: 数禾 - 获取短信模板（下拉框）
   */
  public getAllSmsTemplate(data) {
    return this.netService.send({
      server: domainService.smsTemplateController.getAllSmsTemplate,
      data,
      loading: true,
    })
  }
  /**
   * @description: 数禾 - 拼接短信发送内容
   */
  public getAllSmsTemplateById(data) {
    return this.netService.send({
      server: domainService.smsTemplateController.getAllSmsTemplateById,
      data,
      loading: true,
    })
  }
  /**
   * @description: 数禾 - 发送短信
   */
  public sendSms(data) {
    return this.netService.send({
      server: domainService.smsTemplateController.sendSms,
      data,
      loading: true,
    })
  }
  /**
   * @description: 数禾 - 查询模板列表
   */
  public list(data) {
    return this.netService.send({
      server: domainService.smsTemplateController.list,
      data,
      loading: true,
    })
  }
   /**
    * @description: 云短信模板
    */
  public getCloudMobileSmsTemplate(data) {
    return this.netService.send({
      server: domainService.smsTemplateController.getCloudMobileSmsTemplate,
      data,
      loading: true,
    })
  }
}
