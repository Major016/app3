import app from "~/config/app.config";
import store from "~/store";
import { SoftphoneService } from "~/services/common-service/softphone.service";
import { HeccSoftphoneService } from "~/services/common-service/hecc-softphone.service";
import { CommonService } from "~/utils/common.service";
import { StorageService } from "~/utils/storage.service";
import { Notification } from "element-ui";
import { AGENT_TYPE } from "~/config/enum.config";

const softphoneService = new SoftphoneService();
const heccSoftphoneService = new HeccSoftphoneService();

export let websocket: any;
const serverUrl: string = app.softphone.host;

// 坐席登录开始心跳检测start，坐席登出结束心跳检测stop
const heartCheck: any = {
  timeout: 7 * 1000,
  timer: null,
  start() {
    this.clear();
    heartCheck.send(`WSS 进入定时器前 发送心跳连接`);
    this.timer = setInterval(() => {
      heartCheck.send(`WSS 进入定时器后 发送心跳连接`);
    }, this.timeout);
  },
  send(msg) {
    if (websocket && websocket.readyState === 1) {
      const { agentId, agentType, realName, uid, userId, userName } = store?.state?.userData || {}
      const userLogData = { agentId, agentType, realName, uid, userId, userName };
      const sessionId = localStorage.getItem('ares_sessionId');
      if (agentType === AGENT_TYPE.HECC) {
        const agentDn = localStorage.getItem('ares_agentId')
        const heartObj = {
          scene: 'CALL_SESSION',
          msgType: 'HEARTBEAT',
          data: { operation: 'PING' },
          msgId: CommonService.uuid4(),
          sessionId,
          agentDn, // 分机号
        };
        websocket?.send(JSON.stringify(heartObj));
      } else if (store?.state?.userData?.agentType === AGENT_TYPE.GENESYS) {
        window.$logReport(`易迅发送心跳，userData:${JSON.stringify(userLogData)}，sessionId:${sessionId}，heartCheck`);
        websocket.send("heartCheck");
      }
    }
  },
  reset() {
    this.start();
  },
  clear() {
    if (this.timer) {
      clearInterval(this.timer);
    }
  },
  stop() {
    this.clear();
  }
};

export class Softphone {
  public isClosePage: boolean = false;

  constructor() {
    this.isClosePage = false;
  }

  public connect(sessionId: string) {
    if (!sessionId) {
      window.$logReport(`WSS sessionId不存在，无法创建socket连接`);
      return;
    }

    window.$logReport(`WSS 开始重新创建一个ws;sessionId is ${sessionId}`);
    try {
      if (websocket) {
        window.$logReport(`WSS 重新创建一个ws连接前关闭上一个ws; sessionId is ${sessionId}`);
        this.close(sessionId);
      }
      try {
        const protocolStr = document.location.protocol || "http:";
        let websocketUrl = "";
        if (store?.state?.userData?.agentType === AGENT_TYPE.HECC) {
          let domain = window.location.host;
          if (domain.includes('localhost')) {
            domain = 'moka.dmz.sit.caijj.net';
          }
          websocketUrl = `${protocolStr === "https:" ? "wss" : "ws"
            }://${domain}/aresui/hecc/${sessionId}`;
        } else {
          websocketUrl = `${protocolStr === "https:" ? "wss" : "ws"
            }://${serverUrl}/websocket/${sessionId}`;
        }
        console.log(websocketUrl, "websocketUrl");
        window.$logReport(`WSS new WebSocket; ${websocketUrl}`);

        websocket = new WebSocket(websocketUrl);
        window.$logReport(`WSS 已创建一个ws连接; sessionId:${sessionId}; websocketUrl:${websocketUrl} `);
      } catch (error) {
        console.log("new websocket 报异常~");
        window.$logReport(`WSS new websocket 报异常 is ${JSON.stringify(
            error
          )}; sessionId is ${sessionId}`);
      }
      websocket.onopen = event => {
        this.isClosePage = false;
        heartCheck.reset();
        console.log("WS连接成功:", event);
        console.log(`websocket onopen sessionId ${sessionId};`);
        window.$logReport(`WSS websocket onopen sessionId is ${sessionId};`);
      };
      websocket.onerror = event => {
        console.log("WS连接失败: ", event);
        window.$logReport(`WSS websocket onerror 报错; event信息:${JSON.stringify(
            event
          )};`);
      };
      websocket.onmessage = event => {
        try {
          const messageParse = JSON.parse(event?.data) || {};
          if (messageParse?.msgType !== 'HEARTBEAT') {
            window.$logReport(`WSS websocket onmessage 时该sessionId is ${sessionId};event信息
              data: ${event?.data};`);
            callback(event.data);
          }
        } catch (err) {
          window.$logReport(`WSS websocket onmessage 解析消息失败，sessionId is ${sessionId}; 错误信息: ${err}; 原始数据: ${event?.data}`);
        }
      };
      websocket.onclose = event => {
        console.log("ws断开", event);
        console.log("this.isClosePage: ", this.isClosePage);
        if (!this.isClosePage) {
          console.log("WSS断开后 准备开始新建连接");
          window.$logReport(`WSS 非主动触发的 websocket onclose 时该sessionId is ${sessionId};event信息
            code is ${event?.code};reason is ${event?.reason};wasClean is ${event?.wasClean};`);
          websocket = null;
          this.connect(sessionId);
        } else {
          window.$logReport(`WSS 关闭网页时websocket onclose时该sessionId is ${sessionId};event信息
            code is ${event?.code};reason is ${event?.reason};wasClean is ${event?.wasClean};`);
          websocket = null;
        }
      };
      window.onbeforeunload = () => {
        console.log("window.onbeforeunload");
        this.isClosePage = true;
        websocket?.close();
        websocket = null;
        this.clearHttpHeart();
        heartCheck.stop();
        window.$logReport(`[onbeforeunload事件]WSS 网页关闭的sessionId is ${sessionId}`);
      };
    } catch (err) {
      console.log(err);
      window.$logReport(`WSS 监听回调事件异常;`);
    }
  }

  public close(sessionId?) {
    window.$logReport(`WSS 网页关闭重连时触发close事件;websocket ==> ${websocket ? websocket.readyState : "websocket为null"
        };`);

    if (websocket) {
      this.isClosePage = true;
      websocket?.close();
      websocket = null;
    }
    heartCheck.stop();
  }

  public getLatestSessionId({ sessionId, userData, desc }) {
    if (!userData || !userData.agentExt) {
      return;
    }
    if (userData.agentType === AGENT_TYPE.HECC) {
      // 自研呼叫中心
      heccSoftphoneService.createCallSessionV2().subscribe(res => {
        if (!res || !res.success) {
          Notification.error("初始化sessionId失败，请重新登录或刷新页面");
          window.$logReport(`${desc}，hecc初始化获取sessionId失败，当前sessionId:${sessionId}，userData:${JSON.stringify(
              userData
            )}，res:${res}`);
          return;
        }
        const newsessionId = res.data.sessionId;
        store.commit("softphone/setSessionId", newsessionId);
        // Notification.error("200---"+res);
        window.$logReport(`${desc}，hecc初始化获取sessionId成功，原sessionId:${sessionId}，当前sessionId:${newsessionId}，userData:${JSON.stringify(
            userData
          )}`);
        this.sendSessionIdHeart(
          {
            sessionId: newsessionId,
            msg: "ping",
            agentId: userData.agentId
          },
          newsessionId,
          userData
        );
        this.connect(newsessionId);
      });
    } else {
      // 易迅
      const params = {
        operationName: "StartContactCenterSession",
        channels: ["voice"],
        dn: userData.agentExt,
        place: userData.agentExt,
        loginCode: userData.agentId,
        isVerify: 0,
        isForceLogin: 0,
        queue: "",
        siteName: "WH",
        sessionId
      };
      softphoneService.initSession(params).subscribe(res => {
        if (res.result !== 0) {
          Notification.error("初始化sessionId失败，请重新登录或刷新页面");
          window.$logReport(`${desc} HTTP gensyswss 初始化获取sessionId失败 当前sessionId is ${sessionId}`);
          return;
        }
        const newsessionId = res.data.sessionId;
        // Notification.error("244---"+newsessionId);
        store.commit("softphone/setSessionId", newsessionId);
        window.$logReport(`${desc} HTTP gensyswss 初始化获取sessionId成功 原sessionId为 ${sessionId} 当前sessionId为 ${newsessionId}`);

        this.sendSessionIdHeart(
          {
            sessionId: newsessionId,
            msg: "ping",
            agentId: userData.agentId
          },
          newsessionId,
          userData
        );
        this.connect(newsessionId);
      });
    }
  }

  public sendSessionIdHeart(params = {}, sessionId = "", userData: any = {}) {
    try {
      this.clearHttpHeart();
      const heartIntervalId = setInterval(() => {
        if (!websocket) {
          this.clearHttpHeart();
          return;
        }
        console.log("sendSessionIdHeart, sessionId: ", sessionId);
        if (userData.agentType === AGENT_TYPE.HECC) {
          // 自研呼叫中心
          heccSoftphoneService
            .heartbeatSessionV2({ sessionId })
            .subscribe(res => {
              if (typeof res === "number") {
                store.commit('softphone/setIsLogin', false);
                store.commit('softphone/setIsReady', false);
                window.$logReport(`HTTP hecc心跳检测通知失败，sessionId is ${sessionId}，userData:${JSON.stringify(
                    userData
                  )}`);
                if (store.state?.softphone?.isLogin) {
                  heccSoftphoneService.operateAgentStatus({ operateStatus: 'OFFLINE', sessionId }).subscribe(res => {
                    if (typeof res === "number") {
                      window.$logReport('http心跳异常导致主动签出');
                    }
                  })
                }
                return;
              }
            });
        } else {
          softphoneService
            .sendSessionIdHeart(params, sessionId)
            .subscribe(res => {
              if (!res || res.result !== 0) {
                window.$logReport(`HTTP gensyswss 心跳检测通知失败 sessionId is ${sessionId}`);
                return;
              }

              if (res.data?.reason !== "current") {
                store.commit("softphone/setIsLogin", false);
                store.commit("softphone/setIsReady", false);
                if (res?.data.reason === "logout") {
                  store.commit("softphone/setIsAllowCall", false);
                }

                if (store.state?.softphone?.isLogin) {
                  softphoneService.agentOffline({}, sessionId).subscribe(() => {
                    window.$logReport("http心跳异常导致主动签出");
                  });
                }
                return;
              }
              // Notification.error("327---"+res.data?.sessionId);
              store.commit("softphone/setSessionId", res.data?.sessionId);
            });
        }
      }, 7 * 1000);
      StorageService.setItem(
        "sessionIdHeartIntervalId",
        heartIntervalId,
        StorageService.local
      );
    } catch (error) {
      window.$logReport(`HTTP gensyswss send sessionId heart ${error}`);
    }
  }
  public clearHttpHeart() {
    const heartIntervalId = StorageService.getItem(
      "sessionIdHeartIntervalId",
      StorageService.local
    );
    if (heartIntervalId) {
      clearInterval(parseInt(heartIntervalId || "0"));
    }
  }
}

function callback(msg: any) {
  try {
    const messageParse = JSON.parse(msg);
    let message = { ...messageParse };
    if (store?.state?.userData?.agentType === AGENT_TYPE.HECC) {
      message = {
        ...messageParse,
        messageType: messageParse?.data?.messageType,
        eventType: messageParse?.msgType,
        CS_TRANSFER_TYPE: messageParse?.data?.userData?.CS_TRANSFER_TYPE,
      };
      //  TODO:  测试无caseNumber的情况
      //  delete message.data.userData.caseNumber
      // TODO:  测试caseNumber在贷后不存在的情况
      // message.data.userData.caseNumber ='123123213';
    }
    if (message.referenceId) {
      retrunAckMsg(message.referenceId);
    }
    if (message?.msgType !== 'HEARTBEAT') {
      store.commit("softphone/setMessage", message);
    }
    if (message.messageType === "AgentStatusChangedMessage") {
      const agentState = message.eventType;
      if (agentState === "EVENT_AGENT_LOGIN") {
        heartCheck.reset();
      } else if (
        ["EVENT_AGENT_LOGOUT", "EVENT_AGENT_CHANGE_ERROR"].includes(agentState)
      ) {
        heartCheck.stop();
      }
    }
  } catch (err) {
    console.log(err);
  }
}

function retrunAckMsg(refId) {
  const message = {
    EventName: "EventAck",
    referenceId: refId
  };
  window.$logReport(`WSS retrunAckMsg ${refId};
    ${websocket ? websocket.readyState : "websocket为null"}`);
  if (websocket && websocket.readyState === 1) {
    websocket.send(JSON.stringify(message));
  }
}

export function websocketNull() {
  websocket = null;
}
