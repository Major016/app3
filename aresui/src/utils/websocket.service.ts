import SockJS from "sockjs-client";
import Stomp from "stompjs";
import app from "~/config/app.config";
import store from "~/store";

const serverUrl = app.messageNotice.socket;
const server = app.url.server;

export class WebsocketNet {
  public timeout: number;
  public stompClient: any;
  public subscribeId: any;

  constructor() {
    this.timeout = 30000;
    this.stompClient = null;
  }
  public connect() {
    if ('WebSocket' in window) {
      if (!store.state.userData.id) {
        return console.log('store.state.userData.id 为空');
      }
      // 配置传输协议，排除 jsonp-polling 避免 _jp 错误
      const transports = ['websocket', 'xhr-streaming', 'xhr-polling'];
      const socket = new SockJS(server + 'websocket' + '?userId=' + store.state.userData.id, null, { transports });
      // 获取STOMP子协议的客户端对象
      this.stompClient = Stomp.over(socket);
      this.stompClient.debug = () => { };
      this.stompClient.connect({}, this.callbackSuccess.bind(this), this.callbackError.bind(this));
    } else {
      console.log("当前浏览器不支持websocket");
    }
  }

  /**
   * 连接成功回调
   */
  public callbackSuccess() {
    if (!this.stompClient.connected) return;
    this.subscribeId = this.stompClient.subscribe(`/user/queue/sendMessage`, msg => {
      try {
        const body = JSON.parse(msg.body);
        console.log('body:', body);
        if (body.messageType === "SYSTEM_NOTICE") { // 系统通知
          store.commit("workspace/updateSystemNoticeData", body.data);
        } else if (body.messageType === "TASK_NOTICE" && typeof body.data === "number") { // 任务通知
          console.log('TASK_NOTICE: ', body.data)
          store.commit("workspace/updateTaskNoticeData", body.data);
        } else if (body.messageType === "BUSINESS_NOTICE") { // 业务通知
          if (typeof body.data === "number") {
            store.commit("workspace/updatebBusinessNoticeData", body.data);
          } else if (Array.isArray(body.data) && body.data.length > 0) {
            if (body.messageSendType === "REAL_TIME") { // 实时消息
              store.commit("workspace/updatebBusinessNoticeList", [...body.data, ...store.state.workspace.businessNoticeList]);
            } else if(body.messageSendType === "HISTORY") { // 历史消息
              store.commit("workspace/updatebBusinessNoticeList", body.data);
            }
          }
        } else if (body.messageType === "AI_ASSIST_CALL_NOTICE") { // AI辅助通知
          store.commit("workspace/updateAiDotVisible", true);
        }
      } catch (err) {
        console.log(err);
      }
    }, err => console.log(err));
  }

  /**
   * 连接失败
   */
  public callbackError(err) {
    console.log('连接失败', err);
    if (process.env.NODE_ENV !== "development") {
      this.reconnect();
    }
  }

  /**
   * 断开重连
   */
  public reconnect() {
    console.log(process.env);
    let connected = false
    const reconInv = setInterval(() => {
      console.info('in interval' + Math.random())
      // 配置传输协议，排除 jsonp-polling 避免 _jp 错误
      const transports = ['websocket', 'xhr-streaming', 'xhr-polling'];
      const socket = new SockJS(server + 'websocket' + '?userId=' + store.state.userData.id, null, { transports })
      this.stompClient = Stomp.over(socket)
      this.stompClient.connect({}, () => {
        console.info('reconnected success')
        clearInterval(reconInv);
        connected = true;
        this.callbackSuccess.bind(this);
      }, () => {
        console.info('重连失败')
        console.info('connected:' + connected)
        if (connected) {
          console.info('connect .... what?')
        }
      })
    }, this.timeout)
  }

  /**
   * 关闭连接
   */
  public close() {
    if (this.stompClient) {
      if (this.stompClient.connected) {
        this.stompClient.disconnect(() => { })
      }
      if (this.subscribeId) {
        this.stompClient.unsubscribe(this.subscribeId);
        this.subscribeId = undefined;
      }
    }
  }

}
