import axios from "axios";
import Qs from "qs";
import app from "~/config/app.config";
import store from "~/store";
import { loginPath } from "~/core/bootstrap/store.init";
import { Observable, empty } from "rxjs";
import { StorageService } from "~/utils/storage.service";
import { SortService } from "~/utils/sort.service";
import { MessageBox, Loading, Notification } from "element-ui";
import router from "~/router";
// import NProgress from "nprogress";
import { commonService } from '~/config/server'
import { CommonService as utils } from '~/utils/common.service'
import { AGENT_TYPE } from "~/config/enum.config";
import { beforeunloadHandler } from "./duyan.service";

const getType = ["GET", "DELETE"]; // 使用GET请求类型
const errorMessage = {
  systemError: "系统异常，请稍后重试.",
  serverError: "服务端异常,请稍后重试.",
  netError: "服务端连接异常，请检查服务端状态."
};
const env: any = process.env;

export class CollectionService {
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
      const urlHasService = [service, controller, action, ...$appends]
      const urlNoService = [controller, action, ...$appends]

      let targetUrl = (service === env.VUE_APP_SOFTPHONE_SERVER || service === env.VUE_APP_SOFTPHONE_SERVER_WSS || app.isSingleService === 'false') ? urlHasService.filter(x => x).join("/") : urlNoService.filter(x => x).join("/")
      // 开启排序
      if (sort) {
        targetUrl += (targetUrl.indexOf('?') > -1 ? (`${SortService.stringify(sort)}` ? `&${SortService.stringify(sort)}` : ``) : `?${SortService.stringify(sort)}`);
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

  constructor() {
    this.axiosInstance = axios.create({
      baseURL: app.url.collection,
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

  /**
   * 发送网络请求信息
   * @param param0
   */
  public send(options: any): Observable<any> {
    let data = { ...options.data };
    let postData;
    let getData;
    const url = CollectionService.generateRequestUrl(
      options.server,
      options.append,
      options.sort
    );
    const requestType = options.server.type;
    const method = requestType || "GET";
    const headers = this.generateRequestHeader(options.headers, options.server);

    // 分页检测
    if (options.page) {
      data = { ...data, ...options.page.getConfigNews() };
    }
    // 判断参数类型
    getType.indexOf(method) > -1
      ? (getData = this.filterEmptyData(data))
      : (postData = data);

    if (options.loading) {
      this.loading = Loading.service({
        fullscreen: true,
        lock: true,
        text: ""
      });
    }

    // 创建待观察对象
    const observable = Observable.create(observer => {
      // NProgress.start();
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
      if (options.timeout) requestOptions['timeout'] = options.timeout;
      this.axiosInstance
        .request(requestOptions)
        .then(({ data }) => {
          // NProgress.done();
          // 分页数据处理
          if (options.page && data.content) {
            options.page.update(data);
            data = data.content;
          }
          // 关闭等待
          if (options.loading) {
            setTimeout(() => {
              this.loading.close();
            }, 500);
          }
          if (Object.prototype.toString.call(data) === "[object Object]") {
            observer.next({ ...data, observerNext: true });
          } else {
            observer.next(data);
          }
        })
        .catch(this.catchHandle(options, observer, requestOptions));
    });

    return observable;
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

   // 退出云微信
   private exitAoChuang() {
    if((window as any).AoChuang?.clientUrl && store.state.aochuangLogin){
      store.commit("updateAochuangLogin", false);
      console.log('登录过期，AoChuang.logout() 退出');
      (window as any).AoChuang?.logout?.();
    }
    (window as any).AoChuang?.removeClientHandle?.();
    (window as any).AoChuang?.destroy?.();
 }
  /**
   * 异常处理
   */
  private catchHandle(options, observer, requestOptions) {
    // NProgress.done();
    return ex => {
      const { response, request } = ex;
      const { data, status } = response || {};
      // 错误信息
      console.log("ex==> at collection service: ", data || ex);

      window.$logReport(`接口异常信息：${data ? JSON.stringify(data) : JSON.stringify(ex)};uuid:${requestOptions?.headers?.['X-UUID']};`)

      if (!ex.response) {
        Notification.error(errorMessage.netError);
        return empty();
      }

      const error: any = {
        msg: "",
        params: "",
        data,
      };

      if (options.loading) {
        setTimeout(() => {
          this.loading.close();
        }, 500);
      }

      // 逻辑异常检测
      if (!ex.response && !ex.request) {
        error.msg = ex.message;
        error.params = ex.stack;
        console.error(ex.stack);
        Notification.error(errorMessage.systemError);
        return empty();
      }

      // 网络异常检测
      if (!ex.response && ex.request) {
        error.msg = errorMessage.netError;
      }

      if (ex.response) {
        error.msg = errorMessage.netError;
        // 错误类型检测
        switch (ex.response?.data?.status) {
          case 400: {
            const data: any = ex.response.data || {};
            error.msg = "";
            if (Array.isArray(data.errors)) {
              data.errors.forEach(x => {
                if (x.defaultMessage) {
                  Notification.error(x.defaultMessage);
                }
              });
              error.params = data.errors.join(";");
            }
            break;
          }
          case 403: {
            if (window.location.pathname === loginPath) {
              return true
            }
            if (!options.skipAuth && !store.state.tokenExpire) {
              store.commit("updateTokenExpire", true);
              this.exitAoChuang();
              try {
                router.push("/").then(() => {
                  window.$logReport('[collection.service]http请求 报403 提示用户重新登录')

                  MessageBox.alert("用户登录过期,请重新登录", "提示", {
                    confirmButtonText: "知道了",
                    callback: () => {
                      window.removeEventListener('beforeunload', beforeunloadHandler);
                      window.location.reload();
                    }
                  });
                });
              } catch (err) {
                console.log(err);
              }
              return;
            }
            break;
          }
          case 409: {
            Notification.error(ex.response?.data?.message);
            break;
          }
          case 422: {
            Notification.error(ex.response?.data?.message);
            break;
          }
          case 500: {
            Notification.error(ex.response?.data?.message || errorMessage.serverError);
            break;
          }
        }
      }

      // 断开websocket消息通知
      store.dispatch("closeTaskWS");

      observer.next(ex.response?.status);

      observer.error(error);
    };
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
