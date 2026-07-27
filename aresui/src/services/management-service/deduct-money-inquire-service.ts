import { managementService } from "~/config/server";
import { NetService } from "~/utils/net.service";
import { Inject, Debounce } from "~/core/decorator";
import { requestType } from "~/config/enum.config";

export class DeductMoneyInquireService {
  @Inject(NetService)
  private netService: NetService;

  /**
   * 数禾扣款类型
   */
  public getConfigDeductType() {
    return this.netService.send({
      server:  {
        service: '',
        controller: 'constantconfig',
        action: "getConfig/deductType",
        type: requestType.Get,
      },
    });
  }

  /**
   * 试算
   */
   @Debounce()
  public deductManualSingleTrial(data) {
    return this.netService.send({
      server:  {
        service: '',
        controller: 'deduct/manual/single',
        action: "trial/v2",
        type: requestType.Post,
      },
      data,
    });
  }

  @Debounce()
  public deductManualSingleTrialResult(data) {
    return this.netService.send({
      server:  {
        service: '',
        controller: 'deduct/manual/single',
        action: "trial/v2/result",
        type: requestType.Post,
      },
      data,
    });
  }


  /**
   * 扣款列表
   */
  @Debounce()
  public recordList(data) {
    return this.netService.send({
      server: managementService.deductMoneyInquireController.recordList,
      data,
      loading: true
    });
  }

  @Debounce()
  public manualFrontData(data) {
   return  this.netService.send({
    server:
      managementService.deductMoneyInquireController.manualFrontData,
    data,
  });
 }

 @Debounce()
  public manualFrontResultData(data) {
   return  this.netService.send({
    server:
      managementService.deductMoneyInquireController.manualFrontResultData,
    data,
  });
 }


 @Debounce()
 public manualPaymentFrontData(data) {
  return  this.netService.send({
    server:
      managementService.deductMoneyInquireController.manualFrontData,
    data,
  });
}

  /**
   * 扣款提交
   */
  @Debounce()
  public manualSingleFront(data) {
    return this.netService.send({
      server: managementService.deductMoneyInquireController.manualSingleFront,
      data,
    });
  }

   /**
    * 扣款提交结果
    */
    @Debounce()
    public manualSingleFrontResult(data) {
      return this.netService.send({
        server: managementService.deductMoneyInquireController.manualSingleFrontResult,
        data,
      });
    }

  /**
   * 扣款方式options
   */
  @Debounce()
  public deductWay(data) {
    return this.netService.send({
      server: managementService.deductMoneyInquireController.deductWay,
      data,
      loading: true
    });
  }

  /**
   * 扣款详情
   */
  @Debounce()
  public deductStatus(data) {
    return this.netService.send({
      server: managementService.deductMoneyInquireController.deductStatus,
      data,
      loading: true
    });
  }
}
