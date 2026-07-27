import { PEMISSION_TYPE } from "~/config/enum.config";
/**
 * 电催，委外工作台的权限控制
 * @param path - 来源路径标识符，用于确定用户从哪个页面进入
 * @returns 返回一个包含权限按钮配置的对象
 */
 export function getAuthBtn(path: any) {
  // 定义默认的权限配置，适用于未匹配到特定路径的情况
  const defaultPermissions = {
    userInfo: -999999, // 用户信息查看权限
    as: -999999,       // 某个特定操作权限
    h: -999999,        // 操作权限 H
    i: -999999,        // 操作权限 I
    j: -999999,        // 操作权限 J
    k: -999999,        // 操作权限 K
    l: -999999,        // 操作权限 L
    m: -999999,        // 操作权限 M
    n: -999999,        // 操作权限 N
    o: -999999,        // 操作权限 O
    p: -999999,        // 操作权限 P
    q: -999999,        // 操作权限 Q
    r: -999999,        // 操作权限 R
    ph: -999999,       // 操作权限 PH
    mobileSms: -999999, // 短信发送权限
    cloudPhone: -999999, // 云电话拨打权限
    inputCloudPhone: -999999, // 云电话输入权限
    cloudSms: -999999, // 云短信发送权限
    wechatChat: -999999, // 微信聊天权限
    wechatGreeting: -999999, // 微信打招呼权限
    stopContact: -999999, // 停催联系人权限
    lostContactRepair: -999999, // 失联辅助权限
  };

  if (path === "0" || path === "9") {
    // 从电催个人案件池页面进入
    return {
      userInfo: 25156001032, // 用户信息查看权限
      as: 2022102101,       // 某个特定操作权限
      h: 20200108,          // 操作权限 H
      i: 20200109,          // 操作权限 I
      j: 20200110,          // 操作权限 J
      k: 20200111,          // 操作权限 K
      l: 20200112,          // 操作权限 L
      m: 20200113,          // 操作权限 M
      n: 20200114,          // 操作权限 N
      o: 20200115,          // 操作权限 O
      p: 20200116,          // 操作权限 P
      q: 20200117,          // 操作权限 Q
      r: 20200118,          // 操作权限 R
      ph: 20200121,         // 操作权限 PH
      mobileSms: 20200130,  // 短信发送权限
      cloudPhone: 251560010308, // 云电话拨打权限
      inputCloudPhone: 251560010309, // 云电话输入权限
      cloudSms: 251560010323, // 云短信发送权限
      wechatChat: 251560010350, // 微信聊天权限
      wechatGreeting: 251560010349, // 微信打招呼权限
      stopContact:  1152, // 停催联系人权限
      lostContactRepair: 1177, // 失联辅助权限（电催个人案件池）
    };
  } else if (path === "1") {
    // 从电催团队案件池页面进入
    return {
      userInfo: 25156001033, // 用户信息查看权限
      as: 2022102102,       // 某个特定操作权限
      h: 20300408,          // 操作权限 H
      i: 20300409,          // 操作权限 I
      j: 20300410,          // 操作权限 J
      k: 20300411,          // 操作权限 K
      l: 20300412,          // 操作权限 L
      m: 20300413,          // 操作权限 M
      n: 20300414,          // 操作权限 N
      o: 20300415,          // 操作权限 O
      p: 20300416,          // 操作权限 P
      q: 20300417,          // 操作权限 Q
      r: 20300418,          // 操作权限 R
      ph: 20300421,         // 操作权限 PH
      mobileSms: 20300430,  // 短信发送权限
      cloudPhone: 251560010310, // 云电话拨打权限
      inputCloudPhone: 251560010311, // 云电话输入权限
      cloudSms: 251560010322, // 云短信发送权限
      wechatChat: 251560010348, // 微信聊天权限
      wechatGreeting: 251560010347, // 微信打招呼权限
      stopContact:  1153, // 停催联系人权限
      lostContactRepair: 1178, // 失联辅助权限（电催团队案件池）
    };
  } else if (path === "2") {
    // 从委外个人案件池页面进入
    return {
      userInfo: 25156001036, // 用户信息查看权限
      as: 2022102105,       // 某个特定操作权限
      h: 2515600108,        // 操作权限 H
      i: 2515600109,        // 操作权限 I
      j: 2515600110,        // 操作权限 J
      k: 2515600111,        // 操作权限 K
      l: 2515600112,        // 操作权限 L
      m: 2515600113,        // 操作权限 M
      n: 2515600114,        // 操作权限 N
      o: 2515600115,        // 操作权限 O
      p: 2515600116,        // 操作权限 P
      q: 2515600117,        // 操作权限 Q
      r: 2515600118,        // 操作权限 R
      ph: 2515600121,       // 操作权限 PH
      mobileSms: 2515600140, // 短信发送权限
      cloudPhone: 251560010312, // 云电话拨打权限
      inputCloudPhone: 251560010313, // 云电话输入权限
      cloudSms: 251560010319, // 云短信发送权限
      wechatChat: 251560010346, // 微信聊天权限
      wechatGreeting: 251560010345, // 微信打招呼权限
      stopContact:  1150, // 停催联系人权限
      lostContactRepair: 1179, // 失联辅助权限（委外个人案件池）
    };
  } else if (path === "3") {
    // 从委外团队案件池页面进入
    return {
      userInfo: 25156001035, // 用户信息查看权限
      as: 2022102104,       // 某个特定操作权限
      h: 2515500308,        // 操作权限 H
      i: 2515500309,        // 操作权限 I
      j: 2515500310,        // 操作权限 J
      k: 2515500311,        // 操作权限 K
      l: 2515500312,        // 操作权限 L
      m: 2515500313,        // 操作权限 M
      n: 2515500314,        // 操作权限 N
      o: 2515500315,        // 操作权限 O
      p: 2515500316,        // 操作权限 P
      q: 2515500317,        // 操作权限 Q
      r: 2515500318,        // 操作权限 R
      ph: 2515500320,       // 操作权限 PH
      mobileSms: 2515500321, // 短信发送权限
      cloudPhone: 251560010314, // 云电话拨打权限
      inputCloudPhone: 251560010315, // 云电话输入权限
      cloudSms: 251560010320, // 云短信发送权限
      wechatChat: 251560010344, // 微信聊天权限
      wechatGreeting: 251560010343, // 微信打招呼权限
      stopContact:  1151, // 停催联系人权限
      lostContactRepair: 1180, // 失联辅助权限（委外团队案件池）
    };
  } else if (path === "4") {
    // 从综合管理-综合查询页面进入
    return {
      userInfo: 25156001037, // 用户信息查看权限
      as: 2022102103,       // 某个特定操作权限
      h: 1210100108,        // 操作权限 H
      i: 1210100109,        // 操作权限 I
      j: 1210100110,        // 操作权限 J
      k: 1210100111,        // 操作权限 K
      l: 1210100112,        // 操作权限 L
      m: 1210100113,        // 操作权限 M
      n: 1210100114,        // 操作权限 N
      o: 1210100115,        // 操作权限 O
      p: 1210100116,        // 操作权限 P
      q: 1210100117,        // 操作权限 Q
      r: 1210100118,        // 操作权限 R
      ph: 1210100121,       // 操作权限 PH
      mobileSms: 1210100125, // 短信发送权限
      cloudPhone: 251560010316, // 云电话拨打权限
      inputCloudPhone: 251560010317, // 云电话输入权限
      cloudSms: 251560010321, // 云短信发送权限
      wechatChat: 251560010342, // 微信聊天权限
      wechatGreeting: 251560010341, // 微信打招呼权限
      stopContact:  1154, // 停催联系人权限
      lostContactRepair: 1183, // 失联辅助权限（综合查询）
    };
  } else if (path === "5") {
    // 从综合管理-inbound查询页面进入
    return {
      ...defaultPermissions,
      h: 1210400108,        // 操作权限 H
      i: 1210400109,        // 操作权限 I
      j: 1210400110,        // 操作权限 J
      k: 1210400111,        // 操作权限 K
      l: 1210400112,        // 操作权限 L
      m: 1210400113,        // 操作权限 M
      n: 1210400114,        // 操作权限 N
      o: 1210400115,        // 操作权限 O
      p: 1210400116,        // 操作权限 P
      q: 1210400117,        // 操作权限 Q
      r: 1210400118,        // 操作权限 R
      ph: 1210400120,       // 操作权限 PH
      mobileSms: 1210400125, // 短信发送权限
    };
  } else if (path === "12") {
    // 业务跟进类消息列表 补充总结tab下进入
    return {
      ...defaultPermissions,
      as: 0,               // 某个特定操作权限
    };
  } else if (path === "INLETWIRE") {
    // 特定路径 INLETWIRE
    return {
      ...defaultPermissions,
      userInfo: 25156001039, // 用户信息查看权限
    };
  } else {
    // 默认情况，返回默认权限配置
    return defaultPermissions;
  }
}


export function getPermissions(permission) {
    const tempObj = {
      phoneNumber: -999999,  // 联系人区域，电话号码
    };
    if (permission === PEMISSION_TYPE.TEL_PERSONAL) {
      //从电催个人案件池页面进入
      return {
        phoneNumber: 25156001021,
      };
    } else if (permission === PEMISSION_TYPE.TEL_TEAM) {
      //从电催团队案件池页面进入
      return {
        phoneNumber: ['25156001022', '202006'],
      };
    } else if (permission === PEMISSION_TYPE.TEL_ALL) {
      //从电催全部案件池页面进入
      return {
        phoneNumber: ['25156001023', '202007'],
      };
    } else if (permission === PEMISSION_TYPE.OUTER_PERSONAL) {
      //从委外个人案件池页面进入
      return {
        phoneNumber: 25149001001,
      };
    } else if (permission === PEMISSION_TYPE.OUTER_TEAM) {
      //从委外团队案件池页面进入
      return {
        phoneNumber: ['25149001002', '202008'],
      };
    } else if (permission === PEMISSION_TYPE.COMPREHENSIVE_QUERY) {
      //从综合查询进入
      return {
        phoneNumber: ['2515600131', '202009'] ,
      };
    } else if (permission === PEMISSION_TYPE.INBOUND_LIST) {
      //从进线列表进入
      return {
        phoneNumber: 1138,
      };
    }  else {
      return {
        ...tempObj,
      };
    }
}
