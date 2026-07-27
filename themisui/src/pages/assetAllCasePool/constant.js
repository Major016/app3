/* eslint-disable no-template-curly-in-string */
/*
 * @Author: daizigang daizigang@lattebank.com
 * @Date: 2024-06-11 17:27:33
 * @LastEditors: lushuaibing
 * @LastEditTime: 2024-11-15 18:18:31
 * @FilePath: /themisui/src/pages/assetAllCasePool/constant.js
 * @Description: 这是默认设置,请设置`customMade`, 打开koroFileHeader查看配置 进行设置: https://github.com/OBKoro1/koro1FileHeader/wiki/%E9%85%8D%E7%BD%AE
 */
/**
 *
 */
export const searchFields = {
  soldStartTime: '${soldTime[0]|default:undefined}', // 出让开始
  soldEndTime: '${soldTime[1]|default:undefined}', // 出让结束时间
  batchNo: '${batchNo|default:undefined}', // 批次号
  /** 订单号，精确查询 */
  orderNos: '${orderNos && SPLIT(orderNos, ",")|default:undefined}',
  uid: "${uid && SPLIT(uid, ',')|default:undefined}", // uid
  customerName: '${customerName|default:undefined}', // 客户姓名
  companyShortName: '${companyShortName|default:undefined}', // 公司简称
  caseStatus: '${caseStatus|default:undefined}',
  transferSubject: '${transferSubject|default:undefined}', // 债权
  packetStartTime: '${packetTime[0]|default:undefined}', // 封包开始时间
  packetEndTime: '${packetTime[1]|default:undefined}', // 封包结束时间
  tagStatus: '${tagStatus|default:undefined}', // 打标状态
};
/** 是否没有搜索条件表达式 */
export const isNoSearchExp =
  '${!soldTime && !batchNo && !orderNos && !uid && !customerName && !companyShortName && !caseStatus && !transferSubject && !packetTime && !tagStatus}';
/**
 * 公共参数字段
 */
export const commonParam = {
  soldEndTime: '${soldEndTime|default:undefined}',
  soldStartTime: '${soldStartTime|default:undefined}',
  batchNo: '${batchNo|default:undefined}',
  orderNos: '${orderNo && [orderNo]|default:undefined}',
  caseProcess: '${caseProcess|default:undefined}',
  tagStatus: '${tagStatus|default:undefined}',
  caseStatus: '${caseStatus|default:undefined}',
  companyShortName: '${companyShortName|default:undefined}',
  customerName: '${customerName|default:undefined}',
  uid: '${uid && SPLIT(uid, ",")|default:undefined}',
  transferSubject: '${transferSubject|default:undefined}',
  packetEndTime: '${packetEndTime|default:undefined}',
  packetStartTime: '${packetStartTime|default:undefined}',
};
/**
 * 公共批量参数
 */
export const commonBatchParam = {
  soldEndTime: '${formValues.soldEndTime|default:undefined}',
  soldStartTime: '${formValues.soldStartTime|default:undefined}',
  batchNo: '${formValues.batchNo|default:undefined}',
  orderNos: '${formValues.orderNos|default:undefined}',
  caseProcess: '${formValues.caseProcess|default:undefined}',
  tagStatus: '${formValues.tagStatus|default:undefined}',
  caseStatus: '${formValues.caseStatus|default:undefined}',
  companyShortName: '${formValues.companyShortName|default:undefined}',
  customerName: '${formValues.customerName|default:undefined}',
  uid: '${formValues.uid|default:undefined}',
  transferSubject: '${formValues.transferSubject|default:undefined}',
  packetEndTime: '${formValues.packetEndTime|default:undefined}',
  packetStartTime: '${formValues.packetStartTime|default:undefined}',
};

export const caseStatusOptions = [
  {
    label: '初始化',
    value: 'INIT',
  },
  // {
  //   label: '待出让',
  //   value: 'TO_BE_SOLD',
  // },
  {
    label: '待封包',
    value: 'WAIT_PACKET',
  },
  {
    label: '封包审批中',
    value: 'PACKET_APPLYING',
  },
  {
    label: '已封包',
    value: 'PACKET',
  },
  {
    label: '待发送债转短信',
    value: 'TO_SEND_TRANSFER_MSG',
  },
  {
    label: '出让审批中',
    value: 'SOLD_APPLYING',
  },
  {
    label: '已出让',
    value: 'SOLD',
  },
  {
    label: '已剔除',
    value: 'ELIMINATE',
  },
  {
    label: '已结清',
    value: 'SQUARE',
  },
];
/**
 * 打标状态
 */
export const TAG_STATUS = [
  {
    value: 'INIT',
    label: '待处理',
  },
  {
    value: 'PENDING',
    label: '处理中',
  },
  {
    value: 'SUCCESS',
    label: '打标成功',
  },
  {
    value: 'FAIL',
    label: '打标失败',
  },
];
/**
 * 打标类型
 */
export const TAG_TYPE = [
  {
    value: 'PRE_SOLD',
    label: '待出让',
  },
  {
    value: 'PRE_SOLD_REVERT',
    label: '待出让撤销',
  },
  {
    value: 'SOLD',
    label: '出让',
  },
];
