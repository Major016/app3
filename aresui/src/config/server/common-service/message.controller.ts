import { requestType } from '~/config/enum.config'

const SERVICE = ''
const CONTROLLER = 'msgNotice'

export default {
  /**
   * 获取流程类消息列表
   */
  getAllNotice: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'getAllNotice',
    type: requestType.Get
  },
  /**
   * 查看流程类消息详情（同时设为已读）
   */
  getNoticeById: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'getNoticeById',
    type: requestType.Get
  },
  /**
   * 标记流程类消息为已读
   */
  updateNoticeStatus: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'updateNoticeStatus',
    type: requestType.Put
  },
  /**
   * 一键已读
   */
   updateMatchNoticeStatus: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'updateMatchNoticeStatus',
    type: requestType.Put
  },
  /**
   * 新增（编辑）系统广播
   */
  saveSystemNotice: {
    service: SERVICE,
    controller: 'systemNotice',
    action: 'saveSystemNotice',
    type: requestType.Post
  },
  /**
   * 查看系统广播
   */
  getSystemNoticeById: {
    service: SERVICE,
    controller: 'systemNotice',
    action: 'getSystemNoticeById',
    type: requestType.Get
  },
  /**
   * 发布（终止）广播
   */
  updateSystemNoticeStatus: {
    service: SERVICE,
    controller: 'systemNotice',
    action: 'updateSystemNoticeStatus',
    type: requestType.Put
  },
  /**
   * 查询广播
   */
  getSystemNotice: {
    service: SERVICE,
    controller: 'systemNotice',
    action: 'getSystemNotice',
    type: requestType.Get
  }
}
