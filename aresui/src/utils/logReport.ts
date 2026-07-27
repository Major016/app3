import store from '~/store';
import { StorageService } from './storage.service';

/**
 * 日志上报公共方法
 * 自动附加公共参数：realName, token, sessionId, windowName 等
 */
export function logReport(label: string, extraData?: Record<string, any>) {
  if (!window.$$TraceSdk) {
    console.warn('TraceSdk 未初始化');
    return;
  }

  if (typeof window.$$TraceSdk.trace !== 'function') {
    console.warn('TraceSdk.trace 不是一个函数');
    return;
  }

  // 获取公共参数
  const token = StorageService.getItem("userToken", StorageService.session);
  const tokenRaw = sessionStorage.getItem("userToken");
  const windowName = window.name;

  // 构建完整的日志内容
  const fullContent = `
${label};
realName: ${store.state?.userData?.realName};
token: ${token || "无法获取sessionStorage中的token"};
tokenRaw: ${tokenRaw || "[原生]无法获取sessionStorage中的token"};
storeToken: ${store.state.userToken};
userDataToken: ${store.state?.userData?.token};
sessionId: ${store.state?.softphone?.sessionId};
windowName: ${windowName};`;

  // 调用 TraceSdk
  try {
    window.$$TraceSdk.trace({
      label: fullContent,
      ...extraData
    });
  } catch (error) {
    console.warn('TraceSdk.trace 调用失败:', error);
  }
}
