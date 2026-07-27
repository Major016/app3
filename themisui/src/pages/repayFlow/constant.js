export const PAIDOFFFLAG_OPTIONS = [
  {
    label: '是',
    value: '1',
  },
  {
    label: '否',
    value: '0',
  },
];

export const STATUS_OPTIONS = [
  {
    label: '待核对',
    value: 'TO_BE_VERIFIED',
  },
  {
    label: '核对通过',
    value: 'VERIFIED_SUCCESS',
  },
  {
    label: '核对不通过',
    value: 'VERIFIED_FAIL',
  },
];

// 2位小数校验
export const TWO_FLOAT_NUMBER_VALIDATION = {
  reg: /^(0|[1-9]\d*)(\.\d{1,2})?$/,
  message: '请输入≥0正数，支持小数点后两位',
};
