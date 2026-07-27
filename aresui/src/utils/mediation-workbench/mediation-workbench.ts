/**
 * @description: 调解案件池相关方法
 */

import store from "~/store";
import { PEMISSION_TYPE } from "~/config/enum.config";

/**
 * 根据不同入口进来的有不同的权限
 * @param path  this.$route.query.from 路由参数
 * @returns
 */
export function getAuthBtn(path) {
  if (path === "0" || path === "9") {
    //从个人案件池页面进入
    return {
      media: 918, // 调解
      mediaClose: 919, // 调解结案
      a: 912, // 任务标记
      b: 913, // 标签调整
      c: 914, // 停调
      e: 915, // 添加注记
      f: 916, // 上一个案件
      g: 917, // 下一个案件
      sameSharing: 1077, // 同屏协助
      debtRepayment: 1157 // 协商还款
    };
  } else if (path === "1") {
    //从团队案件池页面进入
    return {
      media: 956, // 调解
      mediaClose: 957, // 调解结案
      a: 950, // 任务标记
      b: 951, // 标签调整
      c: 952, // 停调
      e: 953, // 添加注记
      f: 954, // 上一个案件
      g: 955, // 下一个案件
      sameSharing: 1078, // 同屏协助
      debtRepayment: 1158 // 协商还款
    };
  } else {
    return {
      media: -999999, // 调解
      mediaClose: -999999, // 调解结案
      a: -999999,
      b: -999999,
      c: -999999,
      d: -999999,
      e: -999999,
      f: -999999,
      g: -999999,
      sameSharing: -999999,
      debtRepayment: -999999
    };
  }
}

/**
 * 根据不同入口进来的有不同的权限
 * @param permission  this.$route.query.permission 路由参数
 * @returns
 */
export function getAuthBtnForPermission(permission) {
  if (permission === PEMISSION_TYPE.TEL_PERSONAL) {
    //从个人案件池页面进入
    return {
      debtRepayment: 1157 // 协商还款
    };
  } else if (permission === PEMISSION_TYPE.TEL_TEAM) {
    //从团队案件池页面进入
    return {
      debtRepayment: 1158 // 协商还款
    };
  } else {
    return {
      debtRepayment: -999999
    };
  }
}

export function getQueryPlainTextUrl(permission) {
  if (permission === PEMISSION_TYPE.TEL_PERSONAL) {
    //从电催个人案件池页面进入
    return "personal/";
  } else if (permission === PEMISSION_TYPE.TEL_TEAM) {
    //从电催团队案件池页面进入
    return "team/";
  }
  //  else if (permission === PEMISSION_TYPE.TEL_ALL) {
  //   //从电催全部案件池页面进入
  //   return "tel/all/";
  // } else if (permission === PEMISSION_TYPE.OUTER_PERSONAL) {
  //   //从委外个人案件池页面进入
  //   return "outer/personal/";
  // } else if (permission === PEMISSION_TYPE.OUTER_TEAM) {
  //   //从委外团队案件池页面进入
  //   return "outer/team/";
  // } else if (permission === PEMISSION_TYPE.COMPREHENSIVE_QUERY) {
  //   //从综合查询进入
  //   return "synthesize/";
  // } else if (permission === PEMISSION_TYPE.INBOUND_LIST) {
  //   //从进线列表进入
  //   return "inbound/";
  // }
  else {
    return "";
  }
}
