import { requestType } from '~/config/enum.config';
import app from "~/config/app.config";

const SERVICE = app.softphone.server
const CONTROLLER = 'v2/me'

export default {
  /**
   * 初始化session
   */
  initSession: {
    service: SERVICE,
    controller: CONTROLLER,
    type: requestType.Post
  },
  /**
   * 结束Session
   */
  endSession: {
    service: SERVICE,
    controller: CONTROLLER,
    type: requestType.Post,
  },
  /**
   * 坐席登录
   */
  agentOnline: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'channel/voice',
    type: requestType.Post
  },
  // 客服小结table
  businessService: {
    service: '',
    controller: 'caseOperatorPageController/KFInboundRecord',
    action: '',
    type: requestType.Get
  },
  /**
   * 坐席登出
   */
  agentOffline: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'channel/voice',
    type: requestType.Post
  },
  /**
   * 坐席闲置
   */
  agentReady: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'channel/voice',
    type: requestType.Post
  },
  /**
   * 坐席置忙
   */
  agentNotReady: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'channel/voice',
    type: requestType.Post
  },
  /**
   * 呼叫发起
   */
  call: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'devices',
    type: requestType.Post
  },
  /**
   * 手机拨号
   */
  callWorkPhone: {
    service: '',
    controller: 'PlcCallRecordController',
    action: 'callWorkPhone',
    type: requestType.Post
  },
  /**
   * 脱敏呼叫
   */
  callEncodedial: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'devices',
    type: requestType.Post
  },
  /**
   * 呼叫应答
   */
  callAnswer: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'calls',
    type: requestType.Post
  },
  /**
   * 呼叫保持
   */
  callHold: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'calls',
    type: requestType.Post
  },
  /**
   * 呼叫取回
   */
  callRetrieve: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'calls',
    type: requestType.Post
  },
  /**
   * 呼叫挂断
   */
  callHangup: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'calls',
    type: requestType.Post
  },
  /**
   * 单步转接（呼叫转移）
   */
  singletransfer: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'calls',
    type: requestType.Post
  },
  /**
   * @deprecated 已废弃，使用 window.$logReport 代替
   * 添加日志/api/
   */
   addLog: {
    service: '',
    controller: 'manual',
    action: 'addLog',
    type: requestType.Post
  },
  /**
   * 发送http 心跳
   */
  sendSessionIdHeart: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'heart',
    type: requestType.Post,
  }
}
