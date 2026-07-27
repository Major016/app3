import axios from "axios";
import Qs from "qs";
import app from "~/config/app.config";
import store from "~/store";
import { loginPath } from "~/core/bootstrap/store.init";
import { StorageService } from "~/utils/storage.service";
import { SortService } from "~/utils/sort.service";
import { MessageBox, Loading, Notification } from "element-ui";
import router from "~/router";
import { commonService, domainService } from '~/config/server';
import { CommonService as utils } from '~/utils/common.service';
import { sortUrlMatch } from '~/utils/sort';
import { AGENT_TYPE } from "~/config/enum.config";
import { beforeunloadHandler } from "./duyan.service";

const getType = ["GET", "DELETE"]; // 使用GET请求类型
const errorMessage = '系统异常，请稍后重试.';
const env: any = process.env;
export class PromiseService {

  public static generateRequestUrl(
    {
      service,
      controller,
      action,
      url
    }: { service: string; controller: string; action?: string; url?: string },
    append?: string | string[],
    sort?
  ): string {
    // 自定义url优先级最高
    if (url) return url;
    // 进行url拼接
    if (controller) {
      let $appends: string[] = [];
      if (append) {
        $appends = typeof append === "string" ? [append] : append;
      }
      const urlHasService = [service, "api", controller, action, ...$appends]
      const urlNoService = ["api", controller, action, ...$appends]

      let targetUrl = (service === env.VUE_APP_SOFTPHONE_SERVER || service === env.VUE_APP_SOFTPHONE_SERVER_WSS || app.isSingleService === 'false') ? urlHasService.filter(x => x).join("/") : urlNoService.filter(x => x).join("/")
      // 开启排序
      if (sort) {
        if (Array.isArray(sort)) {
          targetUrl += (targetUrl.indexOf('?') > -1 ? sortUrlMatch(sort, '') : sortUrlMatch(sort, '?'))
        } else {
          targetUrl += (targetUrl.indexOf('?') > -1 ? (`${SortService.stringify(sort)}` ? `&${SortService.stringify(sort)}` : ``) : `?${SortService.stringify(sort)}`);
        }
      }
      const uid = store.state.userData.uid;
      if (targetUrl.indexOf('?') > -1) {
        targetUrl += uid ? `&p_u=${uid}` : '';
      } else {
        targetUrl += uid ? `?p_u=${uid}` : '';
      }
      return targetUrl;
    } else {
      throw new Error("server配置异常,请检查对应server配置");
    }
  }
  // 使用GET请求类型
  private axiosInstance;
  private userToken;
  private store;
  private loading: any = {};
  private requestParams;

  constructor() {
    this.axiosInstance = axios.create({
      baseURL: app.url.server,
      timeout: app.timeout,
      headers: {
        "Content-Type": "application/json",
        Accept: "application/json"
      }
    });
    this.axiosInstance.interceptors.request.use(config => this.requestIntercept(config));
    this.axiosInstance.interceptors.response.use(
      res => this.responseIntercept(res),
      err => this.catchHandle(this.requestParams, err)
    );
  }

  /**
   * 发送网络请求信息
   * @param options
   */
  public send(options: any) {
    let data = { ...options.data };
    let postData;
    let getData;
    const { server, append, sort, oldHeaders, page, loading, responseType, timeout } = options;
    const url = PromiseService.generateRequestUrl(
      server,
      append,
      sort
    );
    const requestType = server.type;
    const method = requestType || "GET";
    const headers = this.generateRequestHeader(oldHeaders, server);

    // 分页检测
    if (page) {
      data = { ...data, ...page.getConfig() };
    }
    // 判断参数类型
    getType.indexOf(method) > -1
      ? (getData = this.filterEmptyData(data))
      : (postData = data);

    if (requestType === 'POST' && postData && postData.urlid) { // post 添加 urlid query
      if (getData && typeof getData === 'object') {
        getData['urlid'] = postData.urlid;
      } else {
        getData = { urlid: postData.urlid };
      }
      delete postData.urlid;
    }
    const requestOptions = {
      method,
      url,
      headers,
      responseType,
      data: postData,
      params: getData,
      paramsSerializer: params =>
        Qs.stringify(params, {
          arrayFormat: "repeat",
          skipNulls: true,
          allowDots: true
        })
    };
    const isHeartUrl: boolean = url.includes('/heart/');
    if (timeout) requestOptions['timeout'] = timeout;
    if (url.includes('v2/me') && !isHeartUrl) {
      this.sendLog(url, requestOptions, `发送亿迅请求>>>>>>>`);
    }
    this.requestParams = { ...this.requestParams, ...options };
    return this.axiosInstance.request(requestOptions);
  }

  /**
   * 请求拦截
   */
  private requestIntercept(config) {
    const { page, loading } = this.requestParams;
    if (loading) {
      this.loading = Loading.service({
        fullscreen: true,
        lock: true,
        text: ""
      });
    }
    return config;
  }

  /**
   * 响应拦截
   */
  private responseIntercept(res) {
    let { data } = res;
    const { config } = res;
    const bol = /api\/v2\/me$/.test(config.url) && data && data.data && data.data.sessionId;
    if (bol) {
      utils.responseLog(data.data, store.state);
    }
    if (data.result === 503) {
      Notification.error(data.description)
      return;
    }
    const { page, loading } = this.requestParams;
    // 关闭等待
    if (loading) {
      setTimeout(() => {
        this.loading.close();
      }, 500);
    }
    // 分页数据处理
    if (page && data.content) {
      page.update(data);
      data = data.content;
    }
    const { responseURL } = res.request;
    const isHeartUrl: boolean = responseURL.includes('/heart/');
    if (responseURL.includes('v2/me') && !isHeartUrl) {
      this.sendLog(responseURL, data, `亿迅响应请求>>>>>>>>`);
    }
    if (Object.prototype.toString.call(data) === "[object Object]") {
      return { ...data, observerNext: true };
    } else {
      return data;
    }
  }

  /**
   * 全局发送日志追踪
   */
  private sendLog(url, param: any = {}, kind?) {
    const token = this.getToken();
    const { data, params } = param;
    const content = {
      content: kind ? `${kind}的url: ${url}` : `全局发送日志LOG_NetService > sendLog > url: ${url}`,
      p_u: store.state.userData.uid,
      data,
      params
    };
    if (token) {
      window.$logReport(JSON.stringify(content))
    }
  }

  /**
   * 生成头部信息
   */
  private generateRequestHeader(headers, server): object {
    const token = this.getToken();
    const notToken = server.service === app.softphone.server;
    if (token && !notToken) {
      return {
        "X-UserToken": token,
        ...headers
      };
    } else {
      return headers || {};
    }
  }

  /**
   * 过滤空数据
   * @param data
   */
  private filterEmptyData(data) {
    Object.entries(data)
      .filter(([key, value]) => {
        // 过滤空字符串
        if (value === undefined || value === "") {
          return true;
        }

        // 过滤空数组
        if (
          value instanceof Array &&
          (value.length === 0 || value.every(x => x === ""))
        ) {
          return true;
        }
      })
      .forEach(([key, value]) => {
        delete data[key];
      });
    return data;
  }

  /**
   * 异常处理
   */
  private catchHandle(options, ex) {
    const { response, request } = ex;
    const { data, status } = response || {};
    // 错误信息
    console.log("ex==> at request service", data || ex);

    if (options.loading) {
      setTimeout(() => {
        this.loading.close();
      }, 500);
    }

    // 人案案件保活接口禁止暴露异常
    if (options?.server?.name === domainService.recommendController.heartBeat.name) return;

    window.$logReport(`接口异常信息：${data ? JSON.stringify(data) : JSON.stringify(ex)}`)

    // 无请求或无响应时抛出统一异常
    if (!response || !request) {
      Notification.error(errorMessage);
      return;
    }

    const httpCode = status ? status + '' : '';
    if ((httpCode[0] === '4' || httpCode[0] === '5') && data) {
      if (status === 403 && this.isLogout(options.skipAuth)) {
        return;
      }

      const { message } = data || {};
      if (message) {
        Notification.error(message);
      } else if (status === 422) {
        Notification.error(data);
      }
    }

    // 断开websocket消息通知
    store.dispatch("closeTaskWS");
    return Promise.reject(data || ex);
  }

  /**
   * 403是否返回登录页
   */
  private isLogout(skipAuth) {
    if (window.location.pathname === loginPath) {
      return true
    }
    if (!store.state.tokenExpire) {
      store.commit("updateTokenExpire", true);
      if (!skipAuth) {
        this.loginTimeOut();
        return true;
      }
    }
    return false;
  }

  /**
   * 登录超时异常处理
   */
  private loginTimeOut() {
    router.push("/").then(() => {
      window.$logReport('[request请求的403弹窗]http请求报403，提示用户重新登录')

      MessageBox.alert("用户登录过期,请重新登录", "提示", {
        confirmButtonText: "知道了",
        callback: () => {
          window.removeEventListener('beforeunload', beforeunloadHandler);
          window.location.reload();
        }
      });
    });
  }

  /**
   * 获取 token
   */
  private getToken() {
    const token = StorageService.getItem("userToken", StorageService.session);
    const storeToken = store.state.userToken;
    const userDataToken = store.state?.userData?.token;

    return token || storeToken || userDataToken;
  }
}
