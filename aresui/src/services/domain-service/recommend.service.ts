import { domainService } from '~/config/server'
import { NetService } from '~/utils/net.service'
import { Inject, Debounce } from "~/core/decorator";
import { PromiseService } from '~/utils/request'

export class RecommendService {
  @Inject(NetService)
  private netService: NetService
  @Inject(PromiseService)
  private promiseService: PromiseService

  /**
   * 获取推荐案件
   */
  @Debounce(3000)
  public getPollCase(append) {
    return this.netService.send({
      server: domainService.recommendController.getPollCase,
      append,
    })
  }

  /**
   * 点赞/取消点赞
   */
  public like(data) {
    return this.netService.send({
      server: domainService.recommendController.like,
      data
    })
  }

  /**
   * 获取点赞状态
   */
  public likeStatus(append) {
    return this.netService.send({
      server: domainService.recommendController.likeStatus,
      append,
    })
  }


  /**
   * 收藏
   */
  public collect(data) {
    return this.netService.send({
      server: domainService.recommendController.collect,
      data
    })
  }

  /**
   * 释放案件锁定状态
   */
  public release(data) {
    return this.netService.send({
      server: domainService.recommendController.release,
      data
    })
  }

  /**
   * 动作流水
   */
  public saveAction(data) {
    return this.netService.send({
      server: domainService.recommendController.saveAction,
      data
    })
  }

  /**
   * 案件保活
   */
  public heartBeat(append) {
    return this.promiseService.send({
      server: domainService.recommendController.heartBeat,
      append
    })
  }
}