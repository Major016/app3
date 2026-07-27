/*
 * @Author: daizigang daizigang@lattebank.com
 * @Date: 2024-05-31 18:53:55
 * @LastEditors: daizigang daizigang@lattebank.com
 * @LastEditTime: 2024-06-12 10:59:41
 * @FilePath: /collectionui/src/pages/statementOfAccount/constant.js
 * @Description: 这是默认设置,请设置`customMade`, 打开koroFileHeader查看配置 进行设置: https://github.com/OBKoro1/koro1FileHeader/wiki/%E9%85%8D%E7%BD%AE
 */
export const NUM_PRICE = /^\d+(\.\d{1,3})?$/;

export const NUM_PRICE_TWO_0 = {
  mes: '请输入 > 0的数字，支持小数点后两位',
  reg: /^(0\.\d{1,2}|[1-9]\d*(\.\d{1,2})?)$/,
};

export const NUM = /^\d+$/;

export const statusOptions = [
  {
    label: '已作废',
    value: '0',
  },
  {
    label: '初始化',
    value: '1',
  },
  {
    label: '已计提',
    value: '2',
  },
  {
    label: '对账审批中',
    value: '3',
  },
  {
    label: '对账审批不通过',
    value: '4',
  },
  {
    label: '已对账',
    value: '5',
  },
  {
    label: '已纳入结算',
    value: '6',
  },
];

export const reconciliationFrequencyOptions = [
  {
    label: '手动',
    value: 'manual',
  },
  {
    label: '按日',
    value: 'byday',
  },
  {
    label: '按月',
    value: 'bymonth',
  },
];

/**
 * @description 业务类型 枚举
 */
export const SCENE_ENUM = /** @type {const} */ ({
  VOS: '线路',
  SMS: '短信',
  AI: 'AI语音',
  IVR: 'IVR',
  AI_SMS: 'AI短信',
  OUTER: '委外',
  LAW: '法诉',
  ALL: '全部',
});

/**
 * @description 跑数任务 枚举
 */
export const JOB_ENUM = /** @type {const} */ ({
  checkInfoImportJob: '账单明细生成',
  compensateFeeCheckInfoJob: '账单明细补偿',
  calculateStatementAccountJob: '对账单生成',
});
