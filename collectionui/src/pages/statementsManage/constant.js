/**
 * 数字，支持负数、小数点后2位
 */
export const REGEX = /^-?\d+(\.\d{1,2})?$/;

export const statusOptions = [
  {
    label: '待结算',
    value: '1',
  },
  {
    label: '已结算',
    value: '2',
  },
];

export const statementStandardOptions = [
  {
    label: '以甲方为准',
    value: '1',
  },
  {
    label: '以供应商为准',
    value: '2',
  },
];
