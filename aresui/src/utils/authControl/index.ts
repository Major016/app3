/**
 * checkBox：协商还款 勾选判断
 * isShowJmcheckBoxText：减免赋强公证文字
 * isShowJmcheckBox：减免是否支持勾选赋强公证
 */

export const authControl = type => {
  switch (type) {
    // 电催-个人
    case "0":
    case "9":
      return {
        checkBox: 11000002,
        isShowJmcheckBoxText: 11000012,
        isShowJmcheckBox: 11000013
      };
    // 电催-团队
    case "1":
      return {
        checkBox: 11000004,
        isShowJmcheckBoxText: 11000014,
        isShowJmcheckBox: 11000015
      };
    // 委外-个人
    case "2":
      return {
        checkBox: 11000008,
        isShowJmcheckBoxText: 11000018,
        isShowJmcheckBox: 11000019
      };
    // 委外-团队
    case "3":
      return {
        checkBox: 11000006,
        isShowJmcheckBoxText: 11000016,
        isShowJmcheckBox: 11000017
      };
    // 综合管理-综合查询
    case "4":
      return {
        checkBox: 11000010,
        isShowJmcheckBoxText: 11000020,
        isShowJmcheckBox: 11000021
      };
    //电催作业-出催案件池
    case "6":
      return {
        checkBox: -999999,
        isShowJmcheckBoxText: -999999,
        isShowJmcheckBox: -999999
      };
    // 电催作业-全部案件池
    case "7":
      return {
        checkBox: -999999,
        isShowJmcheckBoxText: -999999,
        isShowJmcheckBox: -999999
      };
    // 委外管理-委外客户列表
    case "10":
      return {
        checkBox: -999999,
        isShowJmcheckBoxText: -999999,
        isShowJmcheckBox: -999999
      };
    // 委外管理-委外待分配池
    case "11":
      return {
        checkBox: -999999,
        isShowJmcheckBoxText: -999999,
        isShowJmcheckBox: -999999
      };
    // 呼入处理-进线列表
    case "INLETWIRE":
      return {
        checkBox: -999999,
        isShowJmcheckBoxText: -999999,
        isShowJmcheckBox: -999999
      };
    default:
      return {
        checkBox: -999999,
        isShowJmcheckBoxText: -999999,
        isShowJmcheckBox: -999999
      };
  }
};
