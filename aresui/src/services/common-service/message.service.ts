import { commonService } from '~/config/server'
import { NetService } from '~/utils/net.service'
import { Inject, Debounce } from "~/core/decorator";
import { Service } from '~/core/service';

export class MessageService extends Service {
  @Inject(NetService)
  private netService: NetService;

  /**
   * 获取流程类消息列表
   */
  @Debounce()
  public getAllNotice(data, page) {
    return this.netService.send({
      server: commonService.messageController.getAllNotice,
      data,
      page
    })
  }

  /**
   * 查看流程类消息详情（同时设为已读）
   */
  @Debounce()
  public getNoticeById(data) {
    return this.netService.send({
      server: commonService.messageController.getNoticeById,
      data
    })
  }

  /**
   * 标记流程类消息为已读、删除消息
   */
  @Debounce()
  public updateMatchNoticeStatus(data) {
    return this.netService.send({
      server: commonService.messageController.updateMatchNoticeStatus,
      data
    })
  }

  /**
   * 一键已读
   */
   @Debounce()
   public updateNoticeStatus(data) {
     return this.netService.send({
       server: commonService.messageController.updateNoticeStatus,
       data
     })
   }

  /**
   * 新增（编辑）系统广播
   */
  @Debounce()
  public saveSystemNotice(data) {
    return this.netService.send({
      server: commonService.messageController.saveSystemNotice,
      data
    })
  }

  /**
   * 查看系统广播
   */
  @Debounce()
  public getSystemNoticeById(data) {
    return this.netService.send({
      server: commonService.messageController.getSystemNoticeById,
      data
    })
  }

  /**
   * 发布（终止）广播
   */
  @Debounce()
  public updateSystemNoticeStatus(data) {
    return this.netService.send({
      server: commonService.messageController.updateSystemNoticeStatus,
      data
    })
  }

  /**
   * 查询广播
   */
  @Debounce()
  public getSystemNotice(data, page) {
    return this.netService.send({
      server: commonService.messageController.getSystemNotice,
      data,
      page
    })
  }
}
