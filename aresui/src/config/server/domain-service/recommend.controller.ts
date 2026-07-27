import { requestType } from '~/config/enum.config'

const SERVICE = 'domain-service'
const CONTROLLER = 'recommend'

export default {
  /**
   * 获取推荐案件
   */
  getPollCase: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'pollCase',
    type: requestType.Get
  },

  /**
   * 点赞/取消点赞
   */
  like: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'case/like',
    type: requestType.Put
  },

  /**
   * 获取点赞状态
   */
  likeStatus: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'case/likeStatus',
    type: requestType.Get
  },

  /**
   * 收藏
   */
  collect: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'case/save',
    type: requestType.Post
  },

  /**
   * 释放案件锁定状态
   */
  release: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'case/release',
    type: requestType.Put
  },

  /**
   * 动作流水
   */
  saveAction: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'action/save',
    type: requestType.Post
  },

  /**
   * 案件保活
   */
  heartBeat: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'case/heartBeat',
    type: requestType.Get,
    name: 'heartBeat'
  },
}