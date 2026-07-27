/**
 * 接入阿里云 ARMS 前端监控服务
 */
import ArmsRum, { IBrowserConfig } from '@arms/rum-browser';
import type { RumEventBundle, RumEvent } from '@arms/rum-core';
import docCookies from './cookie';

const { NODE_ENV, VUE_APP_UI_RUNTIME_ENV, VUE_APP_ARMS_ENABLED, VUE_APP_ARMS_SAMPLE_RATE, VUE_APP_BUILD_VERSION } = process.env;

// 设置环境信息，参考值：'prod' | 'gray' | 'pre' | 'daily' | 'local'
const env = VUE_APP_UI_RUNTIME_ENV as 'local' | 'prod' | 'gray' | 'pre' | 'daily' | undefined || 'daily';

// 需要忽略的路径列表
const NEED_IGNORE_PATH_LIST = ['aresui_rcrai'];

/**
 * 自定义过滤逻辑 - 检查字符串是否包含需要忽略的路径
 * @param str 要检查的字符串（堆栈、文件路径、错误消息等）
 * @returns 是否需要忽略
 */
const shouldIgnore = (str: string): boolean => {
  if (!str) return false;
  return NEED_IGNORE_PATH_LIST.some(path => str.includes(path));
};

const getSessionInfo = () => {
  try {
    const sessionStr = localStorage.getItem('_arms_session');
    const uid = localStorage.getItem('_arms_uid');
    const last_login_user = localStorage.getItem('last_login_user_id') || {};

    if (!sessionStr) {
      return {
        arms_uid: uid || '',
        session_status: 'no_session',
        last_login_user
      };
    }

    const parts = sessionStr.split('-');
    return {
      session_id: parts[0],
      sampled: parts[1] !== '0',
      start_time: parseInt(parts[2] || '') || 0,
      last_time: parseInt(parts[3] || '') || 0,
      replay_sampled: parts[4] === '1',
      arms_uid: uid || '',
      last_login_user
    };
  } catch (e) {
    return null;
  }

}

// ARMS SDK 配置
export const armsConfig: IBrowserConfig = {
  appName: 'aresui',
  pid: 'ewawjsgsdv@4388477a792e5f1',
  endpoint: 'https://proj-xtrace-9a46be5b10ec99cfb1b081d556acc879-cn-hangzhou.cn-hangzhou.log.aliyuncs.com/rum/web/v2?workspace=default-cms-1512969405742003-cn-hangzhou&service_id=ewawjsgsdv@70ef64a9ace3b1ef63d3b',
  // 设置环境信息
  env,
  // 设置版本信息，格式：x.x.x_buildVersion
  version: VUE_APP_BUILD_VERSION || '1.0.0',
  // 设置路由模式
  spaMode: 'history',
  collectors: {
    // 页面性能指标监听开关，默认开启
    perf: true,
    // WebVitals指标监听开关，默认开启
    webVitals: true,
    // Ajax监听开关，默认开启
    api: true,
    // 静态资源开关，默认开启
    staticResource: true,
    // JS错误监听开关，默认开启
    jsError: true,
    // 控制台错误监听开关，默认关闭
    consoleError: false,
    // 用户行为监听开关，默认开启
    action: true,
  },
  // 链路追踪配置开关，默认关闭
  tracing: false,
  sessionConfig: {
    // 采样率（从环境变量读取）
    sampleRate: Number(VUE_APP_ARMS_SAMPLE_RATE || 1),
    maxDuration: 86400000, // Session最大持续时间，24小时
    overtime: 3600000, // Session超时时间，1小时
    storage: 'localStorage', // Session存储方式，默认localStorage
  },
  filters: {
    // 过滤异常
    exception: [
      // ResizeObserver 相关
      /ResizeObserver loop limit exceeded/,
      /ResizeObserver loop completed with undelivered notifications/,
      // 网络错误
      /Network Error/i,
      /Failed to fetch/i,
      /Load failed/i,
      /AbortError/i,
      // 脚本加载错误
      /Script error\.?$/i,
      /Loading chunk \d+ failed/i,
      // 浏览器扩展
      /chrome-extension:\/\//,
      /moz-extension:\/\//,
      // 常见无意义错误
      /Cannot read properties of undefined/,
      /Cannot read properties of null/,
      // 表单校验
      /Object captured as promise rejection with keys: errorFields/,
      /UnknownError/,
      /reading 'getComputedStyle'/,
      /SyntaxError "Unexpected token \)"/,
      // HTML 标签出现在 JSON 期望位置
      /Unexpected token '<'/,
      /\(reading 'startColumn'\)/,
      /TypeError "MyPeerConnection is not a constructor"/,
      /TypeError VueComponent.mouseMoveDocumentHandler/,
      /Cannot read properties of undefined \(reading 'offsetHeight'\)/,
      /_startTask is not defined/,
      /Request failed/,  // 以'Request failed'开头的error.message
      /Non-Error/,
      /ResizeObserver loop/,
      /ChunkLoadError/,
      /ResizeObserver loop limit exceeded/,
      /expected expression, got '<'/,     // HTML 响应解析错误
      /Cannot read properties of null \(reading 'startColumn'\)/,
      /"undefined" is not valid JSON/,
      /Cannot read properties of null \(reading 'click'\)/,
      /Cannot read properties of undefined \(reading 'click'\)/,
      /Cannot read properties of undefined \(reading 'innerText'\)/
    ],
    // 过滤资源或API
    resource: [
      // 匹配该目录下所有 JS 文件
      /\/aresui_rcrai\/.*\.js/i
    ],
  },
  /**
   * 上报前的回调函数
   * @param bundle RumEventBundle 事件包，包含 events 数组
   * @returns 返回处理后的 bundle，返回 null/undefined 则不上报
   */
  beforeReport: (bundle: RumEventBundle) => {
    // bundle.events 是事件数组，可能包含多种类型的事件
    const events = bundle?.events || [];
    // 获取 session 信息
    const sessionInfo = getSessionInfo();
    // 过滤掉需要忽略的异常事件
    const filteredEvents = events.filter((event: RumEvent) => {
      // 只处理异常类型的事件
      if (event?.event_type === 'exception') {
        const stack = String(event?.stack || '');
        const file = String(event?.file || '');
        const message = String(event?.message || '');
        // 检查堆栈、文件路径、错误消息是否包含需要忽略的路径
        if (shouldIgnore(stack) || shouldIgnore(file) || shouldIgnore(message)) {
          console.log('[ARMS] 过滤掉异常:', { stack, file, message });
          return false; // 过滤掉此事件
        }
      }
      return true; // 保留其他类型的事件
    })?.map(item => ({
      ...item,
      properties: {
        ...(item.properties || {}),
        ...sessionInfo,
      },
    }));

    // 如果所有事件都被过滤掉了，不上报
    if (filteredEvents.length === 0) {
      return null;
    }

    // 上报埋点（针对异常事件）
    filteredEvents.forEach((event: RumEvent) => {
      if (event.event_type === 'exception') {
        const traceData = {
          eventType: '$exception',
          type: 'jsException',
          timestamp: event.timestamp,
          eventId: event.event_id,
          errorType: event.event_type,
          errorMessage: event?.message,
          errorStack: event?.stack,
          errorFile: event?.file,
          errorProperties: event?.properties,
        };
        (window as any).$$TraceSdk?.trace?.(traceData);
      }
    });

    // 返回过滤后的 bundle
    bundle.events = filteredEvents;
    return bundle;
  },
  whiteScreen: {
    detectionRules: [
      {
        target: '#app',
        test_when: ['ERROR', 'LOAD'],
        delay: 1000 * 60 * 3, // 3分钟
        tester: 'SCREENSHOT',
        configOptions: {
          colorRange: ['#FFFFFF'],
        }
      }

    ]
  }
};

/**
 * 设置 ARMS 用户标识
 * @param userId 用户 ID，如果不传则从 cookie 中读取 ARES_USER_ID
 * @param userName 用户名称（可选）
 */
export const setArmsUserId = ({ userId, userName }: { userId?: string, userName?: string })=> {
  try {
    const uid = userId || docCookies.getItem('ARES_USER_ID');
    // 获取用户真实姓名（从 sessionStorage 中的 vuex 数据读取）
    let realName = '';
    try {
      const vuexData = sessionStorage.getItem('vuex');
      if (vuexData) {
        const state = JSON.parse(vuexData);
        realName = state?.userData?.realName || '';
      }
    } catch (error) {
      console.error('[ARMS] 获取用户真实姓名失败:', error);
    }
    const name = userName || realName;
    if (uid && (window as any).AresuiArmsRum) {
      // 使用 ARMS SDK 的 setConfig 方法设置用户信息
      (window as any).AresuiArmsRum.setConfig('user', {
        tags: uid,
        name,
      });
      console.log('[ARMS] 已设置用户标识:', uid, name);
    }
  } catch (error) {
    console.error('[ARMS] 设置用户标识失败:', error);
  }
};

/**
 * 初始化 ARMS 监控
 */
let _initialized = false;
const initArms = () => {
  console.log('Process env 环境变量:', process.env);

  if (_initialized || (window as any).AresuiArmsRum) {
    console.warn('[ARMS] 已初始化，跳过重复调用');
    return;
  }

  // 在 development 和 dev 环境下不初始化
  if (NODE_ENV === 'development' || VUE_APP_UI_RUNTIME_ENV === 'dev') {
    console.log('[ARMS] 开发环境，跳过初始化');
    return;
  }

  // 如果监控未启用，则不初始化
  if (!VUE_APP_ARMS_ENABLED) {
    console.log('[ARMS] 监控未启用');
    return;
  }

  _initialized = true;  // 同步设置，立即生效，杜绝竞态

  try {
    // 初始化 ARMS
    ArmsRum.init(armsConfig);

    // 将 ArmsRum 实例挂载到 window 上，方便后续使用
    (window as any).AresuiArmsRum = ArmsRum;

    // 尝试设置用户标识（如果此时已登录）
    setArmsUserId({});

    console.log('[ARMS] 前端监控初始化成功');
  } catch (error) {
    _initialized = false;  // 初始化失败时允许重试
    console.error('[ARMS] 前端监控初始化失败:', error);
  }
};

export default initArms;

