import { requestType } from '~/config/enum.config'

const SERVICE = ''
const CONTROLLER = 'badge'

export default {
  /**
   * 获取徽章相关配置
   */
  getBadgeConfig: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'get/badge/config',
    type: requestType.Get
  },

  /**
   * 获取我佩戴的徽章
   */
  getMyAdornBadgeList: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'my/badge/adorn',
    type: requestType.Get
  },
  /**
   * 我的徽章墙
   */
  getMyBadgeList: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'my/badge/have',
    type: requestType.Get
  },
  /**
   * 领取徽章
   */
  onCollectBadge: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'get/badge',
    type: requestType.Get
  },
  /**
   * 佩戴/摘下徽章
   */
  updateBadgeAdornStatus: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'isAdorn/badge',
    type: requestType.Get
  },
  /**
   * 我的团队徽章墙
   */
  getTeamBadgeList: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'team/badge/have',
    type: requestType.Get
  },
  /**
   * 未获得的徽章
   */
  getNotHaveBadgeList: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'my/badge/not/have',
    type: requestType.Get
  },
  /**
   * 他人的徽章
   */
  getOthersBadgeList: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'others/badge/have',
    type: requestType.Get
  },
}
