import { templateManagePrivate } from "~/config/server";
import { NetService } from "~/utils/net.service";
import { Inject, Debounce } from "~/core/decorator";
import { requestType } from "~/config/enum.config";

const SERVICE = "";
const CONTROLLER = "aiassist";

export class AiParameterConfigurationConfig {
  @Inject(NetService)
  private netService: NetService;

  /**
   * AI辅助策略选案提交
   */
  public aiassistOperateStrategySubmit(data) {
    const server = {
      service: SERVICE,
      controller: CONTROLLER,
      action: "operate/strategySubmit",
      type: requestType.Post
    };

    return this.netService.send({
      server,
      data,
      loading: true
    });
  }

  /**
   * AI辅助策略选案试算
   */
  public aiassistOperateStrategyTry(data) {
    const server = {
      service: SERVICE,
      controller: CONTROLLER,
      action: "operate/strategyTry",
      type: requestType.Post
    };

    return this.netService.send({
      server,
      data
    });
  }

  /**
   * AI辅助策略选案
   */
  public aiassistOperateStrategy(data) {
    const server = {
      service: SERVICE,
      controller: CONTROLLER,
      action: "operate/strategy",
      type: requestType.Post
    };

    return this.netService.send({
      server,
      data,
      loading: true
    });
  }

  /**
   * AI辅助手工选案提交
   */
  public aiassistOperateManualSubmit(data) {
    const server = {
      service: SERVICE,
      controller: CONTROLLER,
      action: "operate/manualSubmit",
      type: requestType.Post
    };

    return this.netService.send({
      server,
      data,
      loading: true
    });
  }

  /**
   * AI辅助手工选案
   */
  public aiassistOperateManual(data) {
    const server = {
      service: SERVICE,
      controller: CONTROLLER,
      action: "operate/manual",
      type: requestType.Post
    };

    return this.netService.send({
      server,
      data,
      loading: true
    });
  }

  /**
   * AI辅助配置复制
   */
  public aiassistOperateGetOptType(data) {
    const server = {
      service: SERVICE,
      controller: CONTROLLER,
      action: "operate/getOptType",
      type: requestType.Post
    };

    return this.netService.send({
      server,
      data,
      loading: true
    });
  }

  /**
   * AI辅助配置复制
   */
  public aiassistConfigCopy(data) {
    const server = {
      service: SERVICE,
      controller: CONTROLLER,
      action: "config/copy",
      type: requestType.Get
    };

    return this.netService.send({
      server,
      data,
      loading: true
    });
  }

  /**
   * AI辅助配置更新
   */
  public aiassistConfigUpdate(data) {
    const server = {
      service: SERVICE,
      controller: CONTROLLER,
      action: "config/update",
      type: requestType.Post
    };

    return this.netService.send({
      server,
      data,
      loading: true
    });
  }

  /**
   * 更新详情
   */
  public aiassistConfigGet(data) {
    const server = {
      service: SERVICE,
      controller: CONTROLLER,
      action: "config/get",
      type: requestType.Get
    };

    return this.netService.send({
      server,
      data,
      loading: true
    });
  }

  /**
   * AI辅助配置新增
   */
  public aiassistConfigAdd(data) {
    const server = {
      service: SERVICE,
      controller: CONTROLLER,
      action: "config/add",
      type: requestType.Post
    };

    return this.netService.send({
      server,
      data,
      loading: true
    });
  }

  /**
   * 根据选案模式和号码类型获取AI策略
   */
  public aiassistConfigGetStrategys(data) {
    const server = {
      service: SERVICE,
      controller: CONTROLLER,
      action: "config/getStrategys",
      type: requestType.Post
    };

    return this.netService.send({
      server,
      data,
      loading: true
    });
  }

  /**
   * AI辅助获取队列列表（搜索）
   */
  public constantconfigQuery(data) {
    const server = {
      service: "",
      controller: "constantconfig",
      action: "query",
      type: requestType.Get
    };

    return this.netService.send({
      server,
      data
    });
  }

  /**
   * AI辅助获取队列列表
   */
  public aiassistConfigGetQueue(data) {
    const server = {
      service: SERVICE,
      controller: CONTROLLER,
      action: "config/getQueue",
      type: requestType.Post
    };

    return this.netService.send({
      server,
      data,
      loading: true
    });
  }

  /**
   * AI辅助配置查询
   */
  public aiassistConfigQuery(data) {
    const server = {
      service: SERVICE,
      controller: CONTROLLER,
      action: "config/query",
      type: requestType.Post
    };

    return this.netService.send({
      server,
      data,
      loading: true
    });
  }
}
