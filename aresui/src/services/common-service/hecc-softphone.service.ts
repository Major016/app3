import { commonService } from "~/config/server";
import { NetService } from "~/utils/net.service";
import { Inject, Debounce } from "~/core/decorator";
import { Service } from "~/core/service";

export class HeccSoftphoneService extends Service {
  @Inject(NetService)
  private netService: NetService;

  /**
   * 初始化Session
   * 废弃请使用 createCallSessionV2
   */
  @Debounce()
  public createCallSession() {
    return this.netService.send({
      server: commonService.heccSoftphoneController.createCallSession
    });
  }

  /**
   * 初始化Session V2
   * createCallSession 直接返回 sessionId 没有按照规范格式返回，会导致axios在拿到数据后调用json.parse导致数据类型出现问题
   */
  @Debounce()
  public createCallSessionV2() {
    return this.netService.send({
      server: commonService.heccSoftphoneController.createCallSessionV2
    });
  }

  /**
   * 结束Session
   */
  @Debounce()
  public closeCallSession(data) {
    return this.netService.send({
      server: commonService.heccSoftphoneController.closeCallSession,
      data
    });
  }

  /**
   * 发送http 心跳
   */
  @Debounce()
  public heartbeatSessionV2(data) {
    return this.netService.send({
      server: commonService.heccSoftphoneController.heartbeatSessionV2,
      data
    });
  }
  /**
   * 签入就绪未就绪签出操作接口
   */
  public operateAgentStatus(data) {
    return this.netService.send({
      server: commonService.heccSoftphoneController.operateAgentStatus,
      data,
    });
  }

  @Debounce()
  public offlineAgent(data) {
    return this.netService.send({
      server: commonService.heccSoftphoneController.offlineAgent,
      data,
    });
  }

  /**
   * 查询终端状态
   */
  @Debounce()
  public getAgentStatus(data) {
    return this.netService.send({
      server: commonService.heccSoftphoneController.getAgentStatus,
      append: data.sessionId,
      data
    });
  }

  /**
   * 保持 or 取消保持
   */
  @Debounce()
  public holdCall(data) {
    return this.netService.send({
      server: commonService.heccSoftphoneController.holdCall,
      data
    });
  }

  /**
   * 外呼
   */
  @Debounce()
  public singleCall(data) {
    return this.netService.send({
      server: commonService.heccSoftphoneController.singleCall,
      data
    });
  }
  /**
   * 挂断
   */
  @Debounce()
  public hangupCall(data) {
    return this.netService.send({
      server: commonService.heccSoftphoneController.hangupCall,
      data
    });
  }
}
