
import shuHeLogo from '~/assets/images/common/shuhe-large.png'
import wanyinMediationLogo from '~/assets/images/common/mediationLogo-large.png'
import shuyuanMediationLogo from '~/assets/images/common/shuyuan-large.png'

// const customConfig = require("app-config");
const env: any = process.env;
const isMediationLogin = window.location.pathname === '/aresui/wanyinmediation' || window.location.pathname === '/aresui/shuyuanmediation'

/**
 * 获取当前租户的logo
 * @returns logo
 */
const getLoginLogo = () => {
  // 获取当前页面路径
  const pathname = window.location.pathname
  // 根据路径判断当前租户
  if (pathname === '/aresui/wanyinmediation') {
    return wanyinMediationLogo
  } else if (pathname === '/aresui/shuyuanmediation') {
    return shuyuanMediationLogo
  }
  return shuHeLogo
}
/**
 * 获取当前租户的tenantCode
 * @returns tenantCode
 */
const getTenantCode = () => {
  // 获取当前页面路径
  const pathname = window.location.pathname
  // 根据路径判断当前租户
  if (pathname === '/aresui/wanyinmediation') {
    return 'wytj'
  } else if (pathname === '/aresui/shuyuanmediation') {
    return 'sytj'
  }
  // 其他
  return ''
}

const appConfig = {
  isMediationLogin,
  tenantCode: getTenantCode(),
  logoSrc: getLoginLogo(),
  name: "阿瑞斯作业管理系统",
  version: "V4.5.0",
  url: {
    // server:'/api',
    server: env.VUE_APP_SERVER,
    collection: env.VUE_APP_COLLECTION_SERVER,
    attach: env.VUE_APP_ATTACH
  },

  messageNotice: {
    socket: env.VUE_APP_MESSAGE_SOCKET
  },
  softphone: {
    server: env.VUE_APP_SOFTPHONE_SERVER,
    host: env.VUE_APP_SOFTPHONE_HOST,
    perfix: env.VUE_APP_SOFTPHONE_PREFIX,
    forecastNumber: env.VUE_APP_FORECAST_NUMBER,
    aiToManualNumber: env.VUE_APP_AI_TO_MANUAL_NUMBER,
    aiIframeUrl: env.VUE_APP_AI_IFRAME_URL,
  },
  aoChuang:{
    clientUrl: env.VUE_APP_AOCHUANG_CLIENT_URL,
  },
  downloadFileName: {
    blackList: env.VUE_APP_BLFLILENAME,
    userManage: env.VUE_APP_USERFLNAME
  },
  callCenter: {
    socket: env.VUE_APP_CALLCENTER_SOCKET,
    entPhoneNo: env.VUE_APP_CALLCENTER_ENTPHONENO,
    skilld: env.VUE_APP_CALLCENTER_SKILLD
  },
  rabbitmq: {
    socket: env.VUE_APP_RABBITMQ_SOCKET,
    vhost: env.VUE_APP_RABBITMQ_VHOST,
    exchange: env.VUE_APP_RABBITMQ_EXCHANGE
  },
  jumpPath: env.VUE_APP_JUMPPATH,
  pathwayIp: env.VUE_APP_PATHWAY_IP,
  isSingleService: env.VUE_APP_SINGLR_SERVICE,
  timeout: 600000,
  debug: false, // env.ENV === 'dev',
  // 身份证号和手机号脱敏开关
  encryptSwitch: true
};

const protocolStr = document.location.protocol;
appConfig.softphone.server = protocolStr === "https:" ? env.VUE_APP_SOFTPHONE_SERVER_WSS : env.VUE_APP_SOFTPHONE_SERVER;
appConfig.softphone.host = protocolStr === "https:" ? env.VUE_APP_SOFTPHONE_HOST_WSS : env.VUE_APP_SOFTPHONE_HOST;

// 如果存在自定义配置则启用自定义配置
// if (customConfig && customConfig.enable) {
//   appConfig = { ...appConfig, ...customConfig.config };
// }

// (window || global).appConfig = appConfig;

export default appConfig;
