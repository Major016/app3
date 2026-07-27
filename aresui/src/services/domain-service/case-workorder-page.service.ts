import { Service } from "~/core/service";
import { NetService } from "~/utils/net.service";
import { Inject, Debounce } from "~/core/decorator";
import { domainService } from "~/config/server";
import { PromiseService } from "~/utils/request";
import { requestType } from "~/config/enum.config";

export class CaseWorkorderPageService extends Service {
  @Inject(NetService)
  private netService: NetService;
  @Inject(PromiseService)
  private promiseService: PromiseService;

  /**
   * @description: 后缀动态取值
   * @param {*} data
   * @return {*}
   */

  public constantconfigGetConfig(data) {
    return this.promiseService.send({
      server: {
        service: "",
        controller: "constantconfig/getConfig",
        action: data,
        type: requestType.Get
      }
    });
  }

  /**
   * @description 客服工单列表查询
   */
  public queryWorkOrderList(data, page?) {
    return this.netService.send({
      server: domainService.caseWorkorderController.queryWorkOrderList,
      data,
      page,
      loading: true
    });
  }

  /**
   * @param data
   * @param page
   * @returns
   */
  public auditWorkOrder(data) {
    return this.netService.send({
      server: domainService.caseWorkorderController.auditWorkOrder,
      data,
      loading: true
    });
  }

  /**
   * @description 工单转派用户查询
   */
  public queryTransferUser(data, page) {
    return this.netService.send({
      server: domainService.caseWorkorderController.queryTransferUser,
      data,
      page,
      loading: true
    });
  }

  /**
   * @description 工单转派
   */
  public orderTransfer(data) {
    return this.netService.send({
      server: domainService.caseWorkorderController.orderTransfer,
      data,
      loading: true
    });
  }

  /**
   * @description 历史工单详情查询
   */

  public queryWorkOrderHistory(data, page?) {
    return this.netService.send({
      server: domainService.caseWorkorderController.queryWorkOrderHistory,
      data,
      page,
      loading: true
    });
  }

  /**
   * @description 工单凭证查询
   */

  public queryCertificateList(data, page?) {
    return this.netService.send({
      server: domainService.caseWorkorderController.queryCertificateList,
      data,
      page,
      loading: true
    });
  }

  /**
   * @desciption 工单回复/工单踢退/工单处理-催收转办
   */

  public handleOrder(data) {
    return this.netService.send({
      server: domainService.caseWorkorderController.handleOrder,
      data,
      loading: true
    });
  }

  /**
   * @desciption 工单回复/工单踢退/工单处理-投诉安抚
   */

  public handleWorkOrder(data) {
    return this.netService.send({
      server: domainService.caseWorkorderController.handleWorkOrder,
      data,
      loading: true
    });
  }

  /**
   * @desciption 停催号码明文查询
   */
  public decodeContact(data) {
    return this.netService.send({
      server: domainService.caseWorkorderController.decodeContact,
      data,
      loading: true
    });
  }
  /**
   * @desciption 外呼接口
   */
  public saveCallRecordNumber(data) {
    return this.netService.send({
      server: domainService.caseWorkorderController.saveCallRecordNumber,
      data,
      loading: true,
      timeout: 3000,
      timeoutFuseSwitch: true
    });
  }
  /**
   * @desciption 工单获取联系人
   */
  public queryContactPerson(data) {
    return this.netService.send({
      server: domainService.caseWorkorderController.queryContactPerson,
      data,
      loading: true
    });
  }
  /**
   * @desciption 工单编辑
   */
  public editWorkOrder(data) {
    return this.netService.send({
      server: domainService.caseWorkorderController.editWorkOrder,
      data,
      loading: true
    });
  }
  /**
   * @desciption 删除工单停催号码
   */
  public deletestopMobile(data) {
    return this.netService.send({
      server: domainService.caseWorkorderController.deletestopMobile,
      data,
      loading: true
    });
  }
  /**
   * @desciption 查询工单详情
   */
  public queryWorkOrder(data) {
    return this.netService.send({
      server: domainService.caseWorkorderController.queryWorkOrder,
      data,
      loading: true
    });
  }
  /**
   * 获取会话类型列表
   */
  // @Debounce()
  public qualitySessionType() {
    return this.netService.send({
      server: domainService.caseWorkorderController.qualitySessionType
    });
  }
  /**
   * 作废 接口
   */
  public workCancel(data) {
    return this.netService.send({
      server: domainService.caseWorkorderController.workCancel,
      data,
      loading: true
    });
  }
  /**
   * 创建质检单 接口
   */
  public createQuality(data) {
    return this.netService.send({
      server: domainService.caseWorkorderController.createQuality,
      data,
      loading: true
    });
  }

  /**
   * @desciption 获取工单详情
   */
  public getOrderDetail(data) {
    return this.netService.send({
      server: domainService.caseWorkorderController.getOrderDetail,
      data,
      loading: true
    });
  }

  /**
   * @desciption 工单处理历史详情
   */
  public getOrderRecordList(data) {
    return this.netService.send({
      server: domainService.caseWorkorderController.getOrderRecordList,
      data,
      loading: true
    });
  }

  /**
   * @desciption 工单处理各种下拉选项
   */
  public getOrderEnums(data) {
    return this.netService.send({
      server: domainService.caseWorkorderController.getOrderEnums,
      data,
      loading: true
    });
  }
  /**
   * @desciption 工单处理的下载文件
   */
  public downloadFile(data) {
    return this.netService.send({
      server: domainService.caseWorkorderController.downloadFile,
      append: `download?fileIdEn=${data.fileIdEn}`,
      responseType: "blob",
      loading: true
    });
  }
}
