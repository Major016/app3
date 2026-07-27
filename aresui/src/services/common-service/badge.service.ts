import {commonService} from '~/config/server'
import { NetService } from '~/utils/net.service'
import { Inject, Debounce } from "~/core/decorator";

export class BadgeService {

  @Inject(NetService)
  private netService: NetService

  /**
   * 获取徽章相关配置
   */
  @Debounce()
  public getBadgeConfig(data) {
    return this.netService.send({
      server: commonService.badgeController.getBadgeConfig,
      data,
    })
  }

  /**
   * 获取我佩戴的徽章
   */
  @Debounce()
  public getMyAdornBadgeList() {
    return this.netService.send({
      server: commonService.badgeController.getMyAdornBadgeList,
    })
  }
  /**
   * 我的徽章墙
   */
  public getMyBadgeList() {
    return this.netService.send({
      server: commonService.badgeController.getMyBadgeList,
    })
  }
  /**
   * 领取徽章
   */
  public onCollectBadge(data) {
    return this.netService.send({
      server: commonService.badgeController.onCollectBadge,
      data
    })
  }
  /**
   * 佩戴/摘下徽章
   */
  public updateBadgeAdornStatus(data) {
    return this.netService.send({
      server: commonService.badgeController.updateBadgeAdornStatus,
      data
    })
  }
  /**
   * 我的团队徽章墙
   */
  public getTeamBadgeList() {
    return this.netService.send({
      server: commonService.badgeController.getTeamBadgeList,
    })
  }
  /**
   * 未获得的徽章
   */
  public getNotHaveBadgeList() {
    return this.netService.send({
      server: commonService.badgeController.getNotHaveBadgeList,
    })
  }
  /**
   * 他人的徽章
   */
  public getOthersBadgeList(data) {
    return this.netService.send({
      server: commonService.badgeController.getOthersBadgeList,
      data
    })
  }
}
