import { templateManagePrivate } from "~/config/server";
import { NetService } from "~/utils/net.service";
import { Inject, Debounce } from "~/core/decorator";
import { requestType } from "~/config/enum.config";

const SERVICE = "";
const CONTROLLER = "aiassist";

export class AiSupportStrategyConfigSericve {
  @Inject(NetService)
  private netService: NetService;

  /**
   * AI辅助策略复制
   */
  public getSystemParamByParamCode(data) {
    const server = {
      service: SERVICE,
      controller: "systemParamController",
      action: "getSystemParamByParamCode",
      type: requestType.Get
    };

    return this.netService.send({
      server,
      data,
      loading: true
    });
  }

  /**
   * AI辅助策略复制
   */
  public aiassistStrategyCopy(data) {
    const server = {
      service: SERVICE,
      controller: CONTROLLER,
      action: "strategy/copy",
      type: requestType.Get
    };

    return this.netService.send({
      server,
      data,
      loading: true
    });
  }

  /**
   * AI辅助策略更新
   */
  public aiassistStrategyUpdate(data) {
    const server = {
      service: SERVICE,
      controller: CONTROLLER,
      action: "strategy/update",
      type: requestType.Post
    };

    return this.netService.send({
      server,
      data,
      loading: true
    });
  }

  /**
   * AI辅助策略根据id查询
   */
  public aiassistStrategyGet(data) {
    const server = {
      service: SERVICE,
      controller: CONTROLLER,
      action: "strategy/get",
      type: requestType.Get
    };

    return this.netService.send({
      server,
      data,
      loading: true
    });
  }

  /**
   * AI辅助策略-获取AI外呼模版
   */
  public aiassistStrategyGetAiTemplate(data) {
    const server = {
      service: SERVICE,
      controller: CONTROLLER,
      action: "strategy/getAiTemplate",
      type: requestType.Get
    };

    return this.netService.send({
      server,
      data
    });
  }

  /**
   * AI辅助策略-新增
   */
  public aiassistStrategyAdd(data) {
    const server = {
      service: SERVICE,
      controller: CONTROLLER,
      action: "strategy/add",
      type: requestType.Post
    };

    return this.netService.send({
      server,
      data,
      loading: true
    });
  }

  /**
   * AI辅助策略查询
   */
  public aiassistStrategyQuery(data) {
    const server = {
      service: SERVICE,
      controller: CONTROLLER,
      action: "strategy/query",
      type: requestType.Post
    };

    return this.netService.send({
      server,
      data,
      loading: true
    });
  }

  /**
   * 号码类型
   */
  public aiassistConfigGetPhoneType(data) {
    const server = {
      service: SERVICE,
      controller: CONTROLLER,
      action: "config/getPhoneType",
      type: requestType.Get
    };

    return this.netService.send({
      server,
      data
    });
  }
}
