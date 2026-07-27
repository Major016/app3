import { domainService } from "~/config/server";
import { NetService } from "~/utils/net.service";
import { Inject } from "~/core/decorator";
import { Service } from "~/core/service";

export class PhoneAccountService extends Service {
  @Inject(NetService)
  private netService: NetService;
  /**
   * @description: 查詢手机账号列表
   */
  public mobileAccount(data) {
    return this.netService.send({
      server: domainService.phoneAccountController.mobileAccount,
      data,
      append: [`list?pageNumber=${data.pageNumber}&pageSize=${data.pageSize}`]
    })
  }
  /**
   * @description: 查詢手机账号新增
   */
  public createRole(data) {
    return this.netService.send({
      server: domainService.phoneAccountController.createRole,
      data
    })
  }
  /**
   * @description: 查詢手机账号编辑
   */
  public editRole(data) {
    return this.netService.send({
      server: domainService.phoneAccountController.editRole,
      data
    })
  }
  /**
   * @description: 查詢手机账号删除
   */
  public deleteRole(id) {
    return this.netService.send({
      server: domainService.phoneAccountController.deleteRole,
      append: id
    })
  }
  /**
   * @description: 查詢手机账号批量删除
   */
  public deleteListRole(data) {
    return this.netService.send({
      server: domainService.phoneAccountController.deleteListRole,
      append: data.ids
    })
  }
  /**
   * @description: 查詢手机账号批量导入校验
   */
  public checkFile(data) {
    return this.netService.send({
      server: domainService.phoneAccountController.checkFile,
      data,
    })
  }
  /**
   * @description: 查詢手机账号批量导入
   */
  public batchSave(data) {
    return this.netService.send({
      server: domainService.phoneAccountController.batchSave,
      data,
    })
  }
  /**
   * @description: 查詢员工列表
   */
  public getAllByUserName(data) {
    return this.netService.send({
      server: domainService.phoneAccountController.getAllByUserName,
      data,
    })
  }
  /**
   * @description: 查詢所有员工基本信息
   */
  public getAllUserBaseInfo(data) {
    return this.netService.send({
      server: domainService.phoneAccountController.getAllUserBaseInfo,
      data,
    })
  }

   /**
    * @description: 根据用户名搜索用户列表
    */
  public getUserInfoByUserName(data) {
    return this.netService.send({
      server: domainService.phoneAccountController.getUserInfoByUserName,
      data,
    })
  }
  /**
   * @description: 查詢供应商列表
   */
  public getMobileSupplier(data) {
    return this.netService.send({
      server: domainService.phoneAccountController.getMobileSupplier,
      data,
    })
  }
  /**
   * @description: 下载手机模版
   */
  public getMobileAccountTemplateFile(data) {
    return this.netService.send({
      server: domainService.phoneAccountController.getMobileAccountTemplateFile,
      data,
    })
  }

}
