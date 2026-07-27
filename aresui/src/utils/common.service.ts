import appConfig from "~/config/app.config";
import { addDays } from "date-fns";
import clonedeep from "lodash.clonedeep";
import { StorageService } from "~/utils/storage.service";
import { v4 as UUID4 } from "uuid";
import CryptoJS from "crypto-js";
import shuHeLogo from "~/assets/images/common/shuhe.png";
import shuHeFavicon from "~/assets/images/common/shuheFavicon.png";
import mediationLogo from "~/assets/images/common/mediationLogo.png";
import mediationFavicon from "~/assets/images/common/mediationLogoFavicon.png";
import shuyuanLogo from "~/assets/images/common/shuyuanLogo.png";
import shuyuanIcon from "~/assets/images/common/shuyuanFavico.png";

const key = CryptoJS.enc.Utf8.parse("QAZWSXE/CR_VTGB_");
const iv = CryptoJS.enc.Utf8.parse("RFVEDCW/XQA_QWE_");
/**
 * 公共函数
 */
export class CommonService {
  /**
   * 获取菜单logo和title
   */
  public static getTenantImageAndTitle(tenantCode) {
    let tenantAppLogo = shuHeLogo;
    let tenantAppFavicon = shuHeFavicon;
    if (tenantCode === "wytj") {
      tenantAppLogo = mediationLogo;
      tenantAppFavicon = mediationFavicon;
    } else if (tenantCode === "sytj") {
      tenantAppLogo = shuyuanLogo;
      tenantAppFavicon = shuyuanIcon;
    }
    return {
      tenantAppLogo,
      tenantAppFavicon
    };
  }
  /**
   * 更新logo、favicon和title
   */
  public static updateTenantImageAndTitle(tenantCode) {
    const { tenantAppFavicon } = this.getTenantImageAndTitle(tenantCode);

    let link: HTMLLinkElement | null = document.querySelector(
      "link[rel~='icon']"
    );
    if (!link) {
      link = document.createElement("link");
      link.rel = "icon";
      document.getElementsByTagName("head")[0].appendChild(link);
    }
    link.href = tenantAppFavicon;
  }

  /**
   * 获取默认最近7天的日期范围
   * @param days 天数，默认为7天
   * @returns 返回包含 operatorAtMin 和 operatorAtMax 的对象
   */
  public static getDefaultDateRange(days: number = 7) {
    const endDate = new Date();
    const startDate = new Date();
    startDate.setDate(endDate.getDate() - (days - 1)); // 最近N天（包含今天）

    const formatDate = (date: Date) => {
      const year = date.getFullYear();
      const month = String(date.getMonth() + 1).padStart(2, '0');
      const day = String(date.getDate()).padStart(2, '0');
      return `${year}-${month}-${day}`;
    };

    return {
      operatorAtMin: `${formatDate(startDate)} 00:00:00`,
      operatorAtMax: `${formatDate(endDate)} 23:59:59`
    };
  }

  /**
   * 默认时间 为7天
   */
  public static defaultDate(state, days = 7, istime?) {
    const date = time => {
      const val = new Date(time);
      const Y = val.getFullYear();
      const M =
        val.getMonth() + 1 < 10
          ? "0" + (val.getMonth() + 1)
          : val.getMonth() + 1;
      const D = val.getDate() < 10 ? "0" + val.getDate() : val.getDate();

      if (state === "start" && !istime) {
        return Y + "-" + M + "-" + D + ` 00:00:00`;
      } else if (state === "start" && istime) {
        return Y + "-" + M + "-" + D;
      }

      if (
        state === "end" &&
        !istime &&
        (typeof days === "number" || typeof days === "string")
      ) {
        return Y + "-" + M + "-" + D + ` 23:59:59`;
      } else if (state === "end" && (istime || days)) {
        return Y + "-" + M + "-" + D;
      }
    };

    if (state === "start" && days) {
      const nowTimes = Date.now();
      const endTimes = nowTimes - 86400000 * days;
      return date(endTimes);
    } else if (state === "end") {
      const startTimes = Date.now();
      return date(startTimes);
    }
  }

  /**
   * UUID
   */
  public static uuid4() {
    return UUID4();
  }

  /**
   * 加密 caseNumber
   */
  public static Encrypt = word => {
    const srcs = CryptoJS.enc.Utf8.parse(word);
    const encrypted = CryptoJS.AES.encrypt(srcs, key, {
      iv,
      mode: CryptoJS.mode.CBC,
      padding: CryptoJS.pad.Pkcs7
    });
    return encrypted.ciphertext.toString().toUpperCase();
  };

  //解密 caseNumber
  public static Decrypt = word => {
    const encryptedHexStr = CryptoJS.enc.Hex.parse(word);
    const srcs = CryptoJS.enc.Base64.stringify(encryptedHexStr);
    const decrypt = CryptoJS.AES.decrypt(srcs, key, {
      iv,
      mode: CryptoJS.mode.CBC,
      padding: CryptoJS.pad.Pkcs7
    });
    const decryptedStr = decrypt.toString(CryptoJS.enc.Utf8);
    return decryptedStr.toString();
  };

  /**
   * 响应体log
   */
  public static responseLog(data, state) {
    try {
      const now = new Date();
      const date = CommonService.formatDate("yyyy-mm-dd HH:MM:SS", now);
      const prevSessionId = state.softphone.sessionId;
      const curSessionId = data.sessionId;
      const userId = state.userData.id;
      const log = `发送初始化SessionId请求，用户ID：${userId}，时间: ${date}，时间戳：${now.getTime()}，当前存储的SessionId：${prevSessionId}，现在获取到的SessionId：${curSessionId}`;
      console.log(
        "%c%s",
        "color: #FF4500; background: #7FFF00; font-size: 15px;",
        log
      );
      const sessionIdLog = {
        tiem: now.getTime(),
        date,
        curSessionId,
        prevSessionId,
        userId
      };
      const sessionIdLogs = StorageService.getItem(
        "sessionIdLogs",
        StorageService.session
      );
      if (Array.isArray(sessionIdLogs)) {
        if (sessionIdLogs.length > 19) {
          sessionIdLogs.shift();
        }
        sessionIdLogs.push(sessionIdLog);
        StorageService.setItem(
          "sessionIdLogs",
          sessionIdLogs,
          StorageService.session
        );
      } else {
        StorageService.setItem(
          "sessionIdLogs",
          [sessionIdLog],
          StorageService.session
        );
      }
    } catch (err) {
      console.log(err);
    }
  }
  /**
   * 格式化时间
   */
  public static formatDate(fmt, date) {
    let newFmt = fmt;
    const opt = {
      "y+": date.getFullYear().toString(), // 年
      "m+": (date.getMonth() + 1).toString(), // 月
      "d+": date.getDate().toString(), // 日
      "H+": date.getHours().toString(), // 时
      "M+": date.getMinutes().toString(), // 分
      "S+": date.getSeconds().toString() // 秒
      // 有其他格式化字符需求可以继续添加，必须转化成字符串
    };
    const padStart = (str, ret) =>
      str && str.padStart ? str.padStart(ret[1].length, "0") : "";
    for (const k in opt) {
      if (opt.hasOwnProperty(k)) {
        const ret = new RegExp("(" + k + ")").exec(newFmt);
        if (ret) {
          newFmt = newFmt.replace(
            ret[1],
            ret[1].length === 1 ? opt[k] : padStart(opt[k], ret)
          );
        }
      }
    }
    return newFmt;
  }

  /**
   * 格式化时间YYYY-MM-DD
   */
  public static getDateString() {
    const date = new Date();
    const date2 =
      date.getFullYear() + "-" + (date.getMonth() + 1) + "-" + date.getDate();
    return date2;
  }

  /**
   * 获取当前时间的年月日时分秒格式
   * @returns 格式: yyyy-mm-dd HH:MM:SS
   */
  public static getCurrentDateTime(): string {
    return this.formatDate('yyyy-mm-dd HH:MM:SS', new Date());
  }

  /**
   * 通过正则匹配获取当前页面的url中的参数
   */
  public static getUrlParam(name) {
    const reg = new RegExp("(^|&)" + name + "=([^&]*)(&|$)");
    const r = window.location.search.substr(1).match(reg);
    let strValue = "";
    if (r != null) {
      strValue = unescape(r[2]);
    }
    return strValue;
  }

  /**
   * 返回此时系统的年月日数组
   */
  public static getDate() {
    const myDate = new Date();
    return [myDate.getFullYear(), myDate.getMonth() + 1, myDate.getDate()];
  }

  /**
   * 返回此时系统或传入时间对象的年月日数组补零
   */
  public static getDateAddZero(hasDate?) {
    const myDate = hasDate ? hasDate : new Date();
    let month: number | string = myDate.getMonth() + 1;
    month = month < 10 ? `0${month}` : month;
    let date: number | string = myDate.getDate();
    date = date < 10 ? `0${date}` : date;
    return [myDate.getFullYear(), month, date];
  }

  /**
   * 获取以某时间偏移之后的日期数组
   * @param offset 偏移量 (天)
   * @param currentDate 基准日期,不传则为当前日期
   */
  public static getDateArrayOnOffset(
    offset: number = 0,
    currentDate?: Date
  ): Date[] {
    currentDate = currentDate || new Date();
    const beforeDate = addDays(currentDate, offset);
    return [beforeDate, currentDate];
  }

  public static base64ConvertBlob(dataURI = "", mimeString?): Blob {
    const date = dataURI.split(",")[1];
    // const newStr = date.replace('-', '+').replace(/_/g, '/');
    let byteString = "";

    try {
      byteString = atob(date);
    } catch (err) {
      console.log(err);
    }

    if (!mimeString) {
      mimeString = dataURI
        .split(",")[0]
        .split(":")[1]
        .split(";")[0];
    } else {
      mimeString =
        mimeString +
        "/" +
        dataURI
          .split(",")[0]
          .split(":")[1]
          .split(";")[0]
          .split("/")[1];
    }

    const ab = new ArrayBuffer(byteString.length);
    const ia = new Uint8Array(ab);
    for (let i = 0; i < byteString.length; i++) {
      ia[i] = byteString.charCodeAt(i);
    }
    return new Blob([ab], { type: mimeString });
  }

  /**
   * 下载文件
   */
  public static downloadFile(url, filename: string = "") {
    const a = document.createElement("a");
    const attrDownload = document.createAttribute("download");
    attrDownload.value = filename;
    a.attributes.setNamedItem(attrDownload);
    a.href = url;
    a.click();
  }
  /**
   * 批量下载文件
   * @param pathList 需要下载的文件列表，需要包含 url,filename
   */
  public static downloadAll(pathList) {
    const download = async () => {
      for (const path of pathList) {
        await new Promise<void>(reslove => {
          CommonService.downloadFile(path.url, path.filename);
          setTimeout(() => {
            reslove();
          }, 100);
        });
      }
    };
    download();
  }
  /**
   * 下载文件
   */
  public static downloadImage(url, filename: string = "") {
    return new Promise((reslove, reject) => {
      const img = new Image();
      img.onload = () => {
        // 创建接受image的canvas
        const canvas = document.createElement("canvas");
        canvas.width = img.naturalWidth;
        canvas.height = img.naturalHeight;
        // 获取canvas
        const ctx: any = canvas.getContext("2d");
        ctx.drawImage(img, 0, 0);
        // 得到图片的base64编码数据
        const base64 = canvas.toDataURL("application/png");
        const blob = CommonService.base64ConvertBlob(base64, "application");
        const aTag = document.createElement("a");

        const objectURL = URL.createObjectURL(blob);
        aTag.href = objectURL;
        aTag.click();
        URL.revokeObjectURL(objectURL);
      };

      const appUrl: any = appConfig.url;

      if (appUrl.image) {
        img.setAttribute("crossOrigin", appUrl.image);
      }

      img.src = url;
    });
  }

  /**
   * 下载文件流
   * @param data
   * @param downloadName
   */
  public static downloadFileByStream(data, downloadName) {
    if (!data) {
      return;
    }
    try {
      const url = window.URL.createObjectURL(
        new Blob([data], {
          type:
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
        })
      );
      const link = document.createElement("a");
      link.href = url;
      link.setAttribute("download", downloadName);
      link.click();
    } catch (error) {
      console.error(error);
    }
  }

  /**
   * 优先级数据
   */
  public static priorityList() {
    const arr: any = [];
    for (let i = 1; i < 100; i++) {
      arr.push({
        label: String(i),
        value: i
      });
    }
    return arr;
  }

  /**
   * 浏览器类型判断
   */
  public static _mime(option, value) {
    const mimeTypes = navigator.mimeTypes;
    for (const mt in mimeTypes) {
      if (mimeTypes[mt][option] === value) {
        return true;
      }
    }
    return false;
  }
  public static getBrowserType() {
    const ua = navigator.userAgent.toLowerCase();
    const is360 = CommonService._mime(
      "type",
      "application/vnd.chromium.remoting-viewer"
    );
    const isOpera = ua.indexOf("Opera") > -1;
    if (isOpera) {
      return "opera";
    } else if (
      ua.indexOf("compatible") > -1 &&
      ua.indexOf("MSIE") > -1 &&
      !isOpera
    ) {
      return "ie";
    } else if (ua.indexOf("firefox") !== -1) {
      return "firefox";
    } else if (ua.indexOf("safari") !== -1 && ua.indexOf("Version") !== -1) {
      return "safari";
    } else if (ua.indexOf("chrome") > 1 && is360) {
      return "360";
    } else if (ua.indexOf("chrome") > 1) {
      return "chrome";
    }
  }

  /**
   * 字符串左补零
   */
  public static padLeft(
    num: number | string,
    length: number,
    ch: string = "0"
  ): string {
    let date: string = (num || "").toString();
    for (let index: number = date.length; index < length; index++) {
      date = ch + date;
    }
    return date;
  }

  /**
   * 字符串左补零
   */
  public static padRight(
    num: number | string,
    length: number,
    ch: string = "0"
  ): string {
    let date: string = (num || "").toString();
    for (let index: number = date.length; index < length; index++) {
      date += "0";
    }
    return date;
  }

  /**
   * datePick控件日期限制 默认小于当前日期
   * @param type 大于当前日期: 0,小于当前日期:< 0
   * @param includeT 是否包含当天
   */
  public static datePickDisabledDate(
    type: number = -1,
    includeT: boolean = false
  ) {
    const disabledDate = (date: Date) => {
      if (type) {
        if (type > 0) {
          if (
            includeT &&
            date.getTime() ===
            new Date(new Date().toLocaleDateString()).getTime()
          ) {
            return true;
          }
          const yesterDay: number = new Date().setHours(-24);
          return date < new Date(yesterDay);
        } else {
          if (
            includeT &&
            date.getTime() ===
            new Date(new Date().toLocaleDateString()).getTime()
          ) {
            return true;
          }
          return date > new Date();
        }
      } else {
        return false;
      }
    };
    return { disabledDate };
  }
  // datePick控件日期限制 不能选择当前日期
  public static datePickDisabledNoToday() {
    const disabledDate = (date: Date) => {
      return date.getTime() < Date.now();
    };
    return { disabledDate };
  }

  // 禁用未来日期，只能选择今天及以前的日期
  public static datePickDisabledNoFuture() {
    const disabledDate = (date: Date) => {
      return date.getTime() > Date.now();
    };
    return { disabledDate };
  }


  /**
   * datePick控件日期限制 默认小于当前日期
   * @param endDate 自定义结束日期
   * @param type 大于当前日期: 0,小于当前日期:< 0
   */
  public static datePickDisabledDateCustomer(endDate: Date, type: number = -1) {
    const disabledDate = (date: Date) => {
      const userEndDateTime = new Date(endDate).getTime() - 1000 * 60 * 60 * 24;
      if (type) {
        return type > 0
          ? date.getTime() < userEndDateTime
          : date.getTime() > userEndDateTime;
      } else {
        return false;
      }
    };
    return { disabledDate };
  }

  /**
   * 对象赋值
   * @param target
   * @param resource
   */
  public static revertData(target: any, resource: any) {
    if (!target || !resource) return;
    Object.keys(target).forEach(key => {
      const value = resource[key];
      if (!value) return;
      if (target[key] instanceof Array) {
        target[key] = value.map(v => ({ ...v }));
      }
      if (typeof target[key] === "string") {
        target[key] = value;
      }
    });
  }

  /**
   *
   * @param value
   */
  public static isNotValue(value) {
    return value === undefined || value === null;
  }

  /**
   * 获取时间范围
   */
  public static getDiffTime(start, end) {
    const endTime = end ? end : new Date().getTime();
    const timestamp = (endTime - start) / 1000;
    const hour = Math.trunc(timestamp / 3600);
    const minute = Math.trunc((timestamp - hour * 3600) / 60);
    const second = Math.trunc(timestamp % 60);
    return `${hour}时${minute}分${second}秒`;
  }

  /**
   * 时分秒计时器
   */
  public static durationTimer(data: any) {
    let time: string = "";
    let num = 0;
    return setInterval(() => {
      let hours: any = "";
      let minute: any = "";
      let second: any = "";
      num++;

      hours = Math.floor(num / 3600);
      minute = Math.floor((num - hours * 3600) / 60);
      second = Math.floor(num - hours * 3600 - minute * 60);

      hours < 10 ? (hours = `0${hours}`) : (hours = "");
      minute < 10 ? (minute = `0${minute}`) : (minute = "");
      second < 10 ? (second = `0${second}`) : (second = "");

      parseInt(hours) >= 1
        ? (time = `${hours}:${minute}:${second}`)
        : (time = `${minute}:${second}`);
      data.duration = time;
    }, 1000);
  }

  /**
   * 生成树型结构数据
   * @param list 包含id 和 pid 的线性数据
   * @param options 数据项配置 配置 keyName: 主键名称,parentKeyName: 父级键名称
   */
  public static generateTreeData(
    list: any[] = [],
    options?: { keyName: string; parentKeyName: string; sortKey?: string }
  ): any[] {
    if (!list) {
      return [];
    }
    const sourceList = clonedeep(list);
    // key
    const keyName = options ? options.keyName : "id";
    // parentKey
    const parentKeyName = options ? options.parentKeyName : "pid";
    // sort
    const sortKeyName = options ? options.sortKey : undefined;
    /**
     * 用当前节点去生成他的children节点
     * @param any node
     */
    const fun = (node: any) => {
      // 用找到的孩子节点去递归查找孙子节点
      let children = sourceList.filter(x => x[parentKeyName] === node[keyName]);
      if (sortKeyName) {
        children = children.sort((e1, e2) => e1[sortKeyName] - e2[sortKeyName]);
      }

      if (children.length) {
        node.children = children;
        children.map(fun);
      }
      return node;
    };
    // 如果有排序则根据排序键进行排序
    let rootList = CommonService.findRoot(sourceList, keyName, parentKeyName);

    if (sortKeyName) {
      rootList = rootList.sort((e1, e2) => e1[sortKeyName] - e2[sortKeyName]);
    }
    const treeData = rootList.map(fun);
    return treeData;
  }

  /**
   * 获取同屏辅助的域名
   */
  public static getOriginScreenSharing() {
    const origin = window.location.origin;
    const originMap = {
      prod: "https://b.caijj.net/",
      sit: "https://b.sit.caijj.net/",
      dev: "https://b.dev.caijj.net/",
      localhost: "https://b.sit.caijj.net/"
    };

    const defaultOrigin = "https://b.caijj.net/";
    const newOrigin = Object.entries(originMap).reduce((acc, [key, value]) => {
      return origin.indexOf(key) !== -1 ? value : acc;
    }, defaultOrigin);
    return newOrigin;
  }

  /**
   * 设置同屏协助的sessionStorage
   * @param val
   */
  public static setShareSharingStorge(val) {
    window.sessionStorage.setItem("same_screen_session_key", val);
  }

  /**
   * 获取同屏协助的sessionStorage
   * @returns
   */
  public static getShareSharingStorge() {
    return window.sessionStorage.getItem("same_screen_session_key");
  }

  public static heccHandleCallTimeResultData(handleCallTimeResult) {
    let newHandleCallTimeResult = { ...handleCallTimeResult };
    const { virtualCode } = handleCallTimeResult;
    if (virtualCode) {
      const virtualCodeList = virtualCode?.split('-');
      const newVirtualCode = virtualCodeList.length >= 1 ? virtualCodeList[1] : '';
      const circuitPrefix = virtualCode?.split('-')?.[0];
      newHandleCallTimeResult = {
        ...newHandleCallTimeResult,
        virtualCode: newVirtualCode,
        circuitPrefix
      }
    }
    return newHandleCallTimeResult;
  }
  /**
   * 查找数据源的所有根节点
   * @param dataList 要查找的数据
   * @param keyName 节点ID 标识
   * @param parentKey 节点父ID 标识
   */
  private static findRoot(
    dataList: any[] = [],
    keyName: string,
    parentKey: string
  ): any[] {
    dataList = Array.isArray(dataList) ? dataList : [];
    const resultList = dataList.filter(x => !x[parentKey]);

    try {
      dataList.filter(x => !!x[parentKey]).forEach(findParent);
    } catch (error) {
      console.log("error", error);
    }

    /**
     * 递归找最终的root节点
     * @param 要去查找的节点
     */
    function findParent(currentNode: any) {
      /**
       * 用父ID去找自己的父亲节点
       * 如果找到说明这个节点不是最终的祖先节点
       * 否则这个节点就是祖先节点
       */
      const parent = dataList.find(k => k[keyName] === currentNode[parentKey]);
      if (!parent) {
        if (resultList.indexOf(currentNode) < 0) {
          resultList.push(currentNode);
        }
      } else {
        findParent(parent);
      }
    }
    return resultList;
  }



}
