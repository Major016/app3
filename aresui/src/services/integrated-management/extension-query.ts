import { NetService } from "~/utils/net.service";
import { Inject } from "~/core/decorator";
import { Service } from "~/core/service";
import { requestType } from "~/config/enum.config";
import { workbenchController } from "~/config/server";

const SERVICE = "";
const CONTROLLER = "negotiate";

export class IntegratedManagement extends Service {
  @Inject(NetService)
  private netService: NetService;

  /**
   * 赋强公证异常
   */
  public repaymentNotaryRetry(data) {
    const server = {
      service: SERVICE,
      controller: CONTROLLER,
      action: "repayment/notary/retry",
      type: requestType.Post
    };

    return this.netService.send({
      server,
      data,
      loading: true
    });
  }

  /**
   * 发送短信
   */
  public repaymentSmsSend(data) {
    const server = {
      service: SERVICE,
      controller: CONTROLLER,
      action: "repayment/sms/send",
      type: requestType.Post
    };

    return this.netService.send({
      server,
      data,
      loading: true
    });
  }

  /**
   * 提交
   */
  public repaymentSubmit(data) {
    const server = {
      service: SERVICE,
      controller: CONTROLLER,
      action: "repayment/submit",
      type: requestType.Post
    };

    return this.netService.send({
      server,
      data
    });
  }

  /**
   * 上传
   */
  public repaymentUpload(data) {
    const server = {
      service: SERVICE,
      controller: CONTROLLER,
      action: "repayment/upload",
      type: requestType.Post
    };

    return this.netService.send({
      server,
      data
    });
  }

  /**
   * 协商还款-协商还款试算分期
   */
  public negotiateRepaymentTrialPlan(data) {
    const server = {
      service: SERVICE,
      controller: CONTROLLER,
      action: "repayment/trial/plan",
      type: requestType.Post
    };

    return this.netService.send({
      server,
      data,
      loading: true
    });
  }

  /**
   * 协商还款-协商还款试算订单
   */
  public negotiateRepaymentTrialOrder(data) {
    const server = {
      service: SERVICE,
      controller: CONTROLLER,
      action: "repayment/trial/order",
      type: requestType.Post
    };

    return this.netService.send({
      server,
      data,
      loading: true
    });
  }

  /**
   * 协商还款申请展示
   */
  public negotiateRepaymentRepayment(data) {
    const server = {
      service: SERVICE,
      controller: CONTROLLER,
      action: "repayment/apply/view",
      type: requestType.Get
    };

    return this.netService.send({
      server,
      data,
      loading: true
    });
  }

  /**
   * 协商还款申请查询
   */
  public negotiateRepaymentQuery(data) {
    const server = {
      service: SERVICE,
      controller: CONTROLLER,
      action: "repayment/list",
      type: requestType.Post
    };

    return this.netService.send({
      server,
      data,
      loading: true
    });
  }

  /**
   * 协商还款申请详情
   */
  public negotiateRepaymentDetail(data) {
    const server = {
      service: SERVICE,
      controller: CONTROLLER,
      action: "repayment/detail",
      type: requestType.Get
    };

    return this.netService.send({
      server,
      data,
      loading: true
    });
  }
}
