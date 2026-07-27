import { commonService } from "~/config/server";
import { NetService } from "~/utils/net.service";
import { Inject, Debounce } from "~/core/decorator";
import { Service } from "~/core/service";
import store from "~/store";
import { CollectionService } from "~/utils/collection.service";
import { StorageService } from "~/utils/storage.service";

export class SoftphoneService extends Service {
  @Inject(NetService)
  private netService: NetService;
  @Inject(CollectionService)
  private collectionService: CollectionService;


  public getToken() {
    return this.netService.send({
      server: commonService.cloudWechatController.getToken
    });
  }


  /**
   * 初始化Session
   */
  public initSession(data) {
    return this.netService.send({
      server: commonService.softphoneController.initSession,
      data
    });
  }

  /**
   * 结束Session
   */
  public endSession(data, sessionId) {
    return this.netService.send({
      server: commonService.softphoneController.endSession,
      data,
      append: sessionId
    });
  }

  /**
   * 坐席登录
   */
  @Debounce()
  public agentOnline(data, sessionId) {
    return this.netService.send({
      server: commonService.softphoneController.agentOnline,
      data,
      append: [sessionId, "online"]
    });
  }

  @Debounce()
  public businessService(data) {
    return this.netService.send({
      server: commonService.softphoneController.businessService,
      data,
      append:'list'
    });
  }

  /**
   * 坐席登出
   */
  @Debounce()
  public agentOffline(data, sessionId) {
    return this.netService.send({
      server: commonService.softphoneController.agentOffline,
      data,
      append: [sessionId, "offline"]
    });
  }

  /**
   * 坐席闲置（就绪）
   */
  public agentReady(data, sessionId) {
    return this.netService.send({
      server: commonService.softphoneController.agentReady,
      data,
      append: [sessionId, "ready"]
    });
  }

  /**
   * 坐席置忙（未就绪）
   */
  public agentNotReady(data, sessionId) {
    return this.netService.send({
      server: commonService.softphoneController.agentNotReady,
      data,
      append: [sessionId, "notready"]
    });
  }

  /**
   * 呼叫发起
   * @param data
   * @param sessionId
   * @returns
   */
  @Debounce()
  public call(data, sessionId) {
    return this.netService.send({
      server: commonService.softphoneController.call,
      data,
      append: [sessionId, "calls/dial"]
    });
  }

  /**
   * 手机拨号
   */
  @Debounce()
  public callWorkPhone(data, sessionId) {
    return this.netService.send({
      server: commonService.softphoneController.callWorkPhone,
      data
    });
  }

  /**
   * 脱敏呼叫
   */
  @Debounce()
  public callEncodedial(data, sessionId) {
    return this.netService.send({
      server: commonService.softphoneController.callEncodedial,
      data,
      append: [sessionId, "calls/encodedial"]
    });
  }

  /**
   * 呼叫应答
   */
  @Debounce()
  public callAnswer(data, sessionId) {
    return this.netService.send({
      server: commonService.softphoneController.callAnswer,
      data,
      append: [sessionId, "answer"]
    });
  }

  /**
   * 呼叫保持
   */
  @Debounce()
  public callHold(data, sessionId) {
    return this.netService.send({
      server: commonService.softphoneController.callHold,
      data,
      append: [sessionId, "hold"]
    });
  }

  /**
   * 呼叫取回
   */
  @Debounce()
  public callRetrieve(data, sessionId) {
    return this.netService.send({
      server: commonService.softphoneController.callRetrieve,
      data,
      append: [sessionId, "retrieve"]
    });
  }

  /**
   * 呼叫挂断
   */
  @Debounce()
  public callHangup(data, sessionId) {
    return this.netService.send({
      server: commonService.softphoneController.callHangup,
      data,
      append: [sessionId, "hangup"]
    });
  }

  /**
   * 呼叫转接
   */
  @Debounce()
  public singletransfer(data, sessionId) {
    return this.netService.send({
      server: commonService.softphoneController.singletransfer,
      data,
      append: [sessionId, "singletransfer"]
    });
  }

  /**
   * 添加日志
   */
  public addLog(data) {
    const token = StorageService.getItem("userToken", StorageService.session);
    const tokenRaw = sessionStorage.getItem("userToken");
    const windowName = window.name;

    return this.collectionService.send({
      server: commonService.softphoneController.addLog,
      data: {
        content: `
        ${data.content};
        realName: ${store.state?.userData?.realName};
        token: ${token || "无法获取sessionStorage中的token"};
        tokenRaw: ${tokenRaw || "[原生]无法获取sessionStorage中的token"};
        storeToken: ${store.state.userToken};
        userDataToken: ${store.state?.userData?.token};
        sessionId: ${store.state?.softphone?.sessionId};
        windowName: ${windowName};`
      },
      skipAuth: true
    });
  }

  /**
   * 发送sessionId http 心跳
   */
  @Debounce()
  public sendSessionIdHeart(data, sessionId) {
    window.$logReport(`HTTP gensyswss 发送sessionId保活心跳时 sessionId is ${sessionId}`);
    return this.netService.send({
      server: commonService.softphoneController.sendSessionIdHeart,
      data,
      append: sessionId
    });
  }
}
