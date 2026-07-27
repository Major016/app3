import { requestType } from "~/config/enum.config";
import app from "~/config/app.config";

const SERVICE = "";
const CONTROLLER = "HccAgentStatusController";
const CALLCONTROLLER = "HccCallModelController";

export default {
  /**
   * 创建session
   */
  createCallSession: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "createCallSession",
    type: requestType.Post
  },
  /**
   * 创建session V2
   */
  createCallSessionV2: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "createCallSessionV2",
    type: requestType.Post
  },
  /**
   * 结束Session
   */
  closeCallSession: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "loginCloseCallSession",
    type: requestType.Get
  },

  /**
   * 发送http 心跳
   */
   heartbeatSessionV2: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "heartbeatSessionV2",
    type: requestType.Get
  },

  /**
   * 签入就绪未就绪签出操作接口
   */
  operateAgentStatus: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "operateAgentStatus",
    type: requestType.Post
  },
  /**
   * 退出时，签出操作接口，不需要token
   */
   offlineAgent: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "offlineAgent",
    type: requestType.Get
  },
  /**
   * 查询终端状态
   */
  getAgentStatus: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "getAgentStatus",
    type: requestType.Get
  },
  /**
   * 查询终端状态
   */
  holdCall: {
    service: SERVICE,
    controller: CALLCONTROLLER,
    action: "holdCall",
    type: requestType.Post
  },
  /**
   * 点呼
   */
  singleCall: {
    service: SERVICE,
    controller: CALLCONTROLLER,
    action: "singleCall",
    type: requestType.Post
  },
  /**
   * 挂断
   */
  hangupCall: {
    service: SERVICE,
    controller: CALLCONTROLLER,
    action: "hangupCall",
    type: requestType.Post
  }
};
