import { commonService } from "~/config/server";
import { NetService } from "~/utils/net.service";
import { Inject, Debounce } from "~/core/decorator";
import { Service } from "~/core/service";

export class CloudWechatService extends Service {
  @Inject(NetService)
  private netService: NetService;

  /**
   * 获取云微信的token
   */
  public getToken() {
    return this.netService.send({
      server: commonService.cloudWechatController.getToken
    });
  }

  /**
   * 云微信添加好友信息
   */
  public getAddFriendInfo(data) {
    return this.netService.send({
      server: commonService.cloudWechatController.getAddFriendInfo,
      data
    });
  }
  /**
   * 云微信给好友发信息参数
   */
  public getOpenFriendSessionInfo(data) {
    return this.netService.send({
      server: commonService.cloudWechatController.getOpenFriendSessionInfo,
      data
    });
  }

  /**
   * 查询当前用户云手机账号
   */
  public queryByUser() {
    return this.netService.send({
      server: commonService.cloudWechatController.queryByUser
    });
  }
   /**
    * 查询当前用户云手机账号
    */
  public queryMobileAccountByUser() {
      return this.netService.send({
        server: commonService.cloudWechatController.queryMobileAccountByUser
      });
  }
}
