import axios from "axios";
import Qs from "qs";
import isEqual from 'lodash.isequal'
import app from "~/config/app.config";
import store from "~/store";
import { loginPath } from "~/core/bootstrap/store.init";
import { Observable, empty } from "rxjs";
import { StorageService } from "~/utils/storage.service";
import { SortService } from "~/utils/sort.service";
import { MessageBox, Loading, Notification } from "element-ui";
import router from "~/router";
import { commonService, managementService } from '~/config/server'
import { CommonService as utils } from '~/utils/common.service'
import { sortUrlMatch } from '~/utils/sort';
import { AGENT_TYPE } from "~/config/enum.config";
import { beforeunloadHandler } from "./duyan.service";

const getType = ["GET", "DELETE"]; // 使用GET请求类型
const errorMessage = '系统异常，请稍后重试.';
const env: any = process.env;
export class NetService {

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
      if (targetUrl.indexOf('?') > -1) {
        targetUrl += store.state.userData.uid ? `&p_u=${store.state.userData.uid}` : '';
      } else {
        targetUrl += store.state.userData.uid ? `?p_u=${store.state.userData.uid}` : '';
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
  private url: string;

  constructor() {
    this.axiosInstance = axios.create({
      baseURL: app.url.server,
      timeout: app.timeout,
      headers: {
        "Content-Type": "application/json",
        Accept: "application/json"
      }
    });
    this.axiosInstance.interceptors.request.use(function (config) {
      return config;
    });
    this.axiosInstance.interceptors.response.use(function (res) {
      const bol = /api\/v2\/me$/.test(res.config.url) && res.data && res.data.data && res.data.data.sessionId;
      if (bol) {
        utils.responseLog(res.data.data, store.state);
      }
      return res;
    });
  }

  public setGlobalLoading(options:any){
    if(options.start){
      this.loading = Loading.service({
        fullscreen: true,
        lock: true,
        text: ""
      });
    }else{
        this.loading.close()
    }
  }

  /**
   * 发送网络请求信息
   * @param param0
   */
  public send(options: any): Observable<any> {
    let data = { ...options.data };
    let postData;
    let getData;
    const url = NetService.generateRequestUrl(
      options.server,
      options.append,
      options.sort
    );
    const requestType = options.server.type;
    const method = requestType || "GET";
    const headers = this.generateRequestHeader(options.headers, options.server);

    // 分页检测
    if (options.page) {
      data = { ...data, ...options.page.getConfig() , ...options.page.getConfigNews()};
    }

    // 判断参数类型
    getType.indexOf(method) > -1
      ? (getData = this.filterEmptyData(data))
      : (postData = data);

    if (options.loading) {
      this.url = url;
      this.loading = Loading.service({
        fullscreen: true,
        lock: true,
        text: ""
      });
    }

    // 创建待观察对象
    const observable = Observable.create(observer => {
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
        responseType: options.responseType,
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
      if (options.timeout) requestOptions['timeout'] = options.timeout;
      if (url.includes('v2/me') && !isHeartUrl) {
        this.sendLog(url, requestOptions, `发送亿迅请求>>>>>>>`);
      }
      this.axiosInstance
        .request(requestOptions)
        .then(({ data }) => {
          if (data.result === 503) {
            Notification.error(data.description)
            return
          }

          // 分页数据处理
          if (options?.server?.name === 'listagent') {
            // 针对坐席号管理搜索接口特殊处理
            options.page.update(data?.data);
          } else if (options.page && data.content) {
            options.page.update(data);
            data = data.content;
          }
          // 关闭等待
          if (options.loading) {
            setTimeout(() => {
              // 若当前处于loading中的URL与要关闭的url不一致，则先不关闭
              if (this.url === url) {
                this.loading.close();
              }
            }, 500);
          }
          if (Object.prototype.toString.call(data) === "[object Object]") {
            observer.next({ ...data, observerNext: true });
          } else {
            observer.next(data);
          }
          if (url.includes('v2/me') && !isHeartUrl) {
            this.sendLog(url, data, `亿迅响应请求>>>>>>>>`);
          }
        })
        .catch(this.catchHandle(options, observer, requestOptions));
    });

    return observable;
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
    const uuidHeaders = { ...headers, "X-UUID": utils.uuid4() };

    if (token && !notToken) {
      return {
        "X-UserToken": token,
        ...uuidHeaders
      };
    } else {
      return uuidHeaders || {};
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
  private catchHandle(options, observer, requestOptions) {
    return ex => {
      const { response, request } = ex;
      const { data, status } = response || {};
      // 错误信息
      console.log("ex==> at net service", data || ex);

      if (options.loading) {
        setTimeout(() => {
          if (this.url === requestOptions.url) {
            this.loading.close();
          }
        }, 500);
      }

      if (ex.code === 'ECONNABORTED' && options.timeoutFuseSwitch) {
        // 部分接口如果开启超时熔断开关，超时时toast提示：请求超时，请稍后再试！，不再走后续流程
        Notification.error('请求超时，请稍后再试！');
        observer.next(500);

        const error: any = {
          msg: ex.message,
          params: ex.stack,
          data,
        };
        observer.error(error);
        return;
      }

      // 无请求无响应时抛出统一异常
      if (!response || !request) {
        Notification.error(errorMessage);
        return;
      }

      const httpCode = status ? status + '' : '';
      if ((httpCode[0] === '4' || httpCode[0] === '5') && data) {
        if (status === 403 && this.isLogout(options.skipAuth)) {
          const isSumTodayMoney = isEqual(options.server, managementService.constantconfigController.getSumTodayMoney)
          if (isSumTodayMoney) {
            const error: any = {
              msg: ex.message,
              params: ex.stack,
              data,
            };
            observer.error(error);
          }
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
      observer.next(ex.response?.status);

      const error: any = {
        msg: ex.message,
        params: ex.stack,
        data,
      };
      observer.error(error);
    };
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
      window.$logReport('[net请求的403弹窗]http请求报403，提示用户重新登录')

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
