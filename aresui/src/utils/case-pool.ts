/**
 * @description: 案件池相关方法
 */

import store from "~/store";

export function getFilterField(path, caseType) {
  let filedName = ''
  let filedVal: any = ''
  switch(caseType) {
    case 'NEW':
      filedName = 'searchType'
      filedVal = 0
      break;
    case 'OLD':
      filedName = 'searchType'
      filedVal = 1
      break;
    case 'PTP':
      filedName = 'ptpCode'
      filedVal = 'PTP'
      break;
    case 'HR':
      filedName = 'inboundTag'
      filedVal = 1
      break;
    case 'RECOMMEND':
      filedName = 'source'
      filedVal = 'RECOMMEND'
      break;
    case 'YQ':
      filedName = 'searchType'
      filedVal = 2
      break;
    case 'HC':
      filedName = 'searchType'
      filedVal = 3
      break;

  }
  if (caseType === 'ALL') {
    store.commit('sort/setSingleFilterTab', path)
  } else {
    store.commit('sort/setFilterTab', { path, filedName, filedVal })
  }
}

export function getAuthBtn(path) {
  if(path === "0" || path === "9"){
    //从电催个人案件池页面、预测外呼进入
    return {
      a: 251560010229,
      b: 251560010230,
      screenSharingRecord: 1080,
    };
  } else if(path === "1"){
    //从电催团队案件池页面进入
    return {
      a: 251560010231,
      b: 251560010232,
      screenSharingRecord: 1081,
    };
  } else if(path === "6"){
    //从电催出催案件池页面进入
    return {
      a: 251560010233,
      b: 251560010234,
      screenSharingRecord:-999999,
    };
  } else if(path === "7"){
    //从电催全部案件池页面进入
    return {
      a: 251560010235,
      b: 251560010236,
      screenSharingRecord:-999999,
    };
  } else if(path === "2"){
    //从委外个人案件池页面进入
    return {
      a: 251560010237,
      b: 251560010238,
      screenSharingRecord: 1082,
    };
  } else if(path === "3"){
    //从委外团队案件池页面进入
    return {
      a: 251560010239,
      b: 251560010240,
      screenSharingRecord: 1083,
    };
  } else if(path === "4"){
    //从综合管理-综合查询页面进入
    return {
      a: 251560010241,
      b: 251560010242,
      screenSharingRecord:1086,
    };
  } else if(path === "10"){
    //从委外管理-委外客户列表页面进入
    return {
      a: 251560010249,
      b: 251560010250,
      screenSharingRecord:-999999,
    };
  } else if(path === "11"){
    //从委外管理-委外待分配池页面进入
    return {
      a: 251560010247,
      b: 251560010248,
      screenSharingRecord:-999999,
    };
  } else if(path === "INLETWIRE") {
    //从呼入处理-进线列表页面进入
    return {
      a: 251560010245,
      b: 251560010246,
      screenSharingRecord:1087,
    };
  } else {
    return {
      a: -999999,
      b: -999999,
      screenSharingRecord:-999999,
    };
  }
}

export function getMediaAuthBtn(path) {
  if(path === "0" || path === "9"){
    /**
     * 从个人案件池页面
     */
    return {
      a: 940,
      b: 941,
      screenSharingRecord:1084,
      as: 922, // 补充总结
    };
  } else if(path === "1"){
    /**
     * 从团队案件池页面进入
     */
    return {
      a: 988,
      b: 989,
      screenSharingRecord:1085,
      as: 960, // 补充总结
    };
  }  else if (path === "4") {
    //从综合管理-综合查询页面进入
    return {
      a:-999999,
      b:-999999,
      screenSharingRecord:-999999,
      as: 2022102103,
    };
  } else if(path === "7"){
    /**
     * 从全部案件池页面进入
     */
    return {
      a: 1002,
      b: 1003,
      screenSharingRecord:-999999,
      as:-999999,
    };
  } else {
    /**
     * 其他情况，无权限
     */
    return {
      a: -999999,
      b: -999999,
      screenSharingRecord:-999999,
      as:-999999,
    };
  }
}
