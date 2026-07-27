import { NetService } from "~/utils/net.service";
import { Inject, Debounce } from "~/core/decorator";
import { Service } from "~/core/service";
import { requestType } from "~/config/enum.config";
import { PromiseService } from '~/utils/request'

const SERVICE = "";

export class StrengthenNotary extends Service {
  @Inject(NetService)
  private netService: NetService;
  @Inject(PromiseService)
  private promiseService: PromiseService
  /**
   *  赋强公证查询
   */
  public queryNotaryList(data) {
    return this.netService.send({
      server: {
        service: SERVICE,
        controller: "notary/manage",
        action: "queryNotaryList",
        type: requestType.Post
      },
      data,
      loading: true
    });
  }

  /**
   *  材料补充
   */
  public replenishFileInfo(data) {
    return this.netService.send({
      server: {
        service: SERVICE,
        controller: "notary/manage",
        action: "replenishFileInfo",
        type: requestType.Post
      },
      data
    });
  }

  /**
   * 文件查阅
   */
  public queryFileInfoList(data) {
    return this.netService.send({
      server: {
        service: SERVICE,
        controller: "notary/manage",
        action: "queryFileInfoList",
        type: requestType.Get
      },
      data,
      loading: true
    });
  }

  public queryRepayPlan(data) {
    return this.netService.send({
      server: {
        service: SERVICE,
        controller: "notary/manage",
        action: "queryRepayPlan",
        type: requestType.Get
      },
      data
    });
  }

  public queryNotaryStatus(data) {
    return this.netService.send({
      server: {
        service: SERVICE,
        controller: "notary/manage",
        action: "queryNotaryStatus",
        type: requestType.Get
      },
      data
    });
  }

  public sendSms(data) {
    return this.netService.send({
      server: {
        service: SERVICE,
        controller: "notary/manage",
        action: "sendSms",
        type: requestType.Post
      },
      data,
      loading: true
    });
  }

  // 预览文件
  public queryFileInfo(data) {
    return this.netService.send({
      server: {
        service: SERVICE,
        controller: "notary/manage",
        action: "queryFileInfo",
        type: requestType.Get
      },
      responseType: "blob",
      data,
      loading: true
    });
  }

  public queryOrderInfoByCaseNumber(data) {
    return this.netService.send({
      server: {
        service: SERVICE,
        controller: "notary/apply",
        action: "queryOrderInfoByCaseNumber",
        type: requestType.Get
      },
      data,
      loading: true
    });
  }

  // 根据订单查询协议
  public queryContractByOrderNo(data) {
    return this.netService.send({
      server: {
        service: SERVICE,
        controller: "notary/apply",
        action: "queryContractByOrderNo",
        type: requestType.Get
      },
      data
    });
  }

  // 根据订单号选取协议
  public reconContract(data) {
    return this.netService.send({
      server: {
        service: SERVICE,
        controller: "notary/apply",
        action: "reconContract",
        type: requestType.Post
      },
      data
    });
  }

  // 生成还款明细
  public createRepayPlant(data) {
    return this.netService.send({
      server: {
        service: SERVICE,
        controller: "notary/apply",
        action: "createRepayPlant",
        type: requestType.Post
      },
      data
    });
  }

  //提交
  public apply(data) {
    return this.netService.send({
      server: {
        service: SERVICE,
        controller: "notary/apply",
        action: "apply",
        type: requestType.Post
      },
      data,
      loading: true
    });
  }

  // 获取本金余额-前端
  public queryOverdueAmount(data) {
    return this.netService.send({
      server: {
        service: SERVICE,
        controller: "notary/execute",
        action: "queryOverdueAmount",
        type: requestType.Get
      },
      data
    });
  }

  // 公证发起执行-前端
  public execute(data) {
    return this.promiseService.send({
      server: {
        service: SERVICE,
        controller: "notary/execute",
        action: "execute",
        type: requestType.Post
      },
      data,
      loading: true
    });
  }

  public queryRepayInfoList(data) {
    return this.netService.send({
      server: {
        service: SERVICE,
        controller: "notary/manage",
        action: "queryRepayInfoList",
        type: requestType.Get
      },
      data
    });
  }
}
