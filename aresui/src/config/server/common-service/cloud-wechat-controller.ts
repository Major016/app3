import { requestType } from "~/config/enum.config";

const SERVICE = "";
const CONTROLLER = "cloudMobileWechat";

export default {
  /**
   * getToken
   */
  getToken: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "getToken",
    type: requestType.Get
  },
  /**
   * 云微信添加好友信息
   */
  getAddFriendInfo: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "getAddFriendInfo",
    type: requestType.Post
  },
  /**
   * 云微信给好友发信息参数
   */
   getOpenFriendSessionInfo: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "getOpenFriendSessionInfo",
    type: requestType.Post
  },
  /**
   * 查询当前用户绑定云手机账号
   */
  queryByUser:{
    service: SERVICE,
    controller: 'cloudMobileAccount',
    action: "queryByUser",
    type: requestType.Get
  },
   /**
    * 查询当前用户绑定云手机账号，云手机重启与关机使用
    */
  queryMobileAccountByUser:{
      service: SERVICE,
      controller: 'cloudMobileAccount',
      action: "queryMobileAccountByUser",
      type: requestType.Get
  },
};
