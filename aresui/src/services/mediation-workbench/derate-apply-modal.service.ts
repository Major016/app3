import { NetService } from "~/utils/net.service";
import { Inject } from "~/core/decorator";
import { Service } from "~/core/service";
import { requestType } from "~/config/enum.config";
import { workbenchController } from "~/config/server";

const SERVICE = "";
const CONTROLLER = "reduction";

export class DerateApplyModalService extends Service {
  @Inject(NetService)
  private netService: NetService;

  /**
   * 短信重试
   */
  public signSmsSend(data) {
    const server = {
      service: SERVICE,
      controller: CONTROLLER,
      action: "contract/sms/send",
      type: requestType.Post
    };

    return this.netService.send({
      server,
      data,
      loading: true
    });
  }

  /**
   * 下载
   */
  public downloadFile(data) {
    const server = {
      service: SERVICE,
      controller: CONTROLLER,
      action: "downloadFile",
      type: requestType.Get
    };

    return this.netService.send({
      server,
      data,
      responseType: "blob",
      loading: true
    });
  }

  /**
   * 减免新列表
   */
  public getApplyRecord(data) {
    const server = {
      service: SERVICE,
      controller: CONTROLLER,
      action: "getApplyRecord",
      type: requestType.Post
    };

    return this.netService.send({
      server,
      data,
      loading: true
    });
  }

  /**
   * 枚举
   */
  public getEnumConfig(data) {
    const server = {
      service: SERVICE,
      controller: CONTROLLER,
      action: "getEnumConfig",
      type: requestType.Get
    };

    return this.netService.send({
      server,
      data,
      loading: true
    });
  }

  /**
   * 获取减免额度
   */
  public getAmount(data) {
    const server = {
      service: SERVICE,
      controller: CONTROLLER,
      action: "getAmount",
      type: requestType.Post
    };

    return this.netService.send({
      server,
      data,
      loading: true
    });
  }

  /**
   * 试算
   */
  public trial(data) {
    const server = {
      service: SERVICE,
      controller: CONTROLLER,
      action: "trial",
      type: requestType.Post
    };

    return this.netService.send({
      server,
      data,
      loading: true
    });
  }

  /**
   * 申请
   */
  public apply(data) {
    const server = {
      service: SERVICE,
      controller: CONTROLLER,
      action: "apply",
      type: requestType.Post
    };

    return this.netService.send({
      server,
      data,
      loading: true
    });
  }
}
