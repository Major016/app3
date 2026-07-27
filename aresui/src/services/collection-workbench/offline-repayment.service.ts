import { workbenchController } from "~/config/server";
import { NetService } from "~/utils/net.service";
import { Inject, Debounce } from "~/core/decorator";
import { Service } from "~/core/service";
import { requestType } from "~/config/enum.config";
import { PromiseService } from "~/utils/request";

export class OfflineRepaymentService extends Service {
  @Inject(NetService)
  private netService: NetService;
  @Inject(PromiseService)
  private promiseService: PromiseService;

  /**
   * @description: 线下还款预约
   * @param {*} data
   * @return {*}
   */

  public getCustomerInfo(data) {
    return this.promiseService.send({
      server: {
        service: "",
        controller: "repay",
        action: "offline/case/get",
        type: requestType.Get
      },
      data,
    });
  }

  /**
   * @description: 线下还款预约-银行卡流水查询
   * @param {*} data
   * @return {*}
   */
  public getChargeList(data) {
    return this.promiseService.send({
      server: {
        service: "",
        controller: "repay",
        action: "offline/charge/list",
        type: requestType.Post
      },
      data,
      loading: true
    });
  }

  /**
   * @description: 线下还款预约-明细
   * @param {*} data
   * @return {*}
   */
  public getOfflineInfo(data) {
    return this.promiseService.send({
      server: {
        service: "",
        controller: "repay",
        action: "offline/get",
        type: requestType.Get
      },
      data,
      loading:  true
    });
  }

  /**
   * @description: 线下还款预约-全部待还计划查询接口-订单类
   * @param {*} data
   * @return {*}
   */

  public getOrderList(data) {
    return this.promiseService.send({
      server: {
        service: "",
        controller: "repay",
        action: "offline/order/get",
        type: requestType.Get
      },
      data,
    });
  }

  /**
   * @description: 线下还款预约-全部待还计划查询接口-账单类
   * @param {*} data
   * @return {*}
   */
  public getEnjoyList(data) {
    return this.promiseService.send({
      server: {
        service: "",
        controller: "repay",
        action: "offline/enjoy/get",
        type: requestType.Get
      },
      data,
    });
  }

  /**
   * @description: 线下还款预约-全部待还计划查询接口-订单类-试算
   * @return {*}
   */

  public trailOrder(data) {
    return this.promiseService.send({
      server: {
        service: "",
        controller: "repay",
        action: "offline/order/trail",
        type: requestType.Post
      },
      data,
    });
  }

  /**
   * @description: 线下还款预约-全部待还计划查询接口-账单类-试算
   * @return {*}
   */
  public trailEnjoy(data) {
    return this.promiseService.send({
      server: {
        service: "",
        controller: "repay",
        action: "offline/enjoy/trail",
        type: requestType.Post
      },
      data,
    });
  }

  /**
   * @description: 线下还款预约-全部待还计划查询接口-订单类-提交
   * @return {*}
   */

  public orderApply(data) {
    return this.promiseService.send({
      server: {
        service: "",
        controller: "repay",
        action: "offline/order/apply",
        type: requestType.Post
      },
      data,
    });
  }

  /**
   * @description: 线下还款预约-全部待还计划查询接口-账单类-提交
   * @return {*}
   */

  public enjoyApply(data) {
    return this.promiseService.send({
      server: {
        service: "",
        controller: "repay",
        action: "offline/enjoy/apply",
        type: requestType.Post
      },
      data,
    });
  }

  /**
   * @description: 线下还款预约-全部待还计划查询接口-订单类-提交-结果
   * @return {*}
   */
  public orderApplyResult(data) {
    return this.promiseService.send({
      server: {
        service: "",
        controller: "repay",
        action: "offline/order/apply/result",
        type: requestType.Get,
      },
      data,
    });
  }


  /**
   * @description: 线下还款预约-全部待还计划查询接口-账单类-提交-结果
   * @return {*}
   */
  public enjoyApplyResult(data) {
    return this.promiseService.send({
      server: {
        service: "",
        controller: "repay",
        action: "offline/enjoy/apply/result",
        type: requestType.Get
      },
      data,
    });
  }

  /**
   * @description: 线下还款预约-置为失效
   * @return {*}
   */
  public setValid(data) {
    return this.promiseService.send({
      server: {
        service: "",
        controller: "repay",
        action: "offline/cancel",
        type: requestType.Post
      },
      data,
      loading: true
    });
  }

  /**
   * @description: 线下还款预约-预约列表
   * @return {*}
   */
  public getAppoinmentList(data) {
    return this.promiseService.send({
      server: {
        service: "",
        controller: "repay",
        action: "offline/list",
        type: requestType.Post
      },
      data,
      loading: true
    });
  }


}
