export const SAVEMONEY = /^(0|[1-9]\d*)(\.\d{1,2})?$/;

export const NUM = /^[1-9]\d*$/;

export const rembursementOptions = [
  {
    label: '一次性还款',
    value: '一次性还款',
  },
  {
    label: '分期还款',
    value: '分期还款',
  },
];

export const statusOptions = [
  {
    label: '调解中',
    value: '调解中',
  },
  {
    label: '调解失败',
    value: '调解失败',
  },
  {
    label: '调解成功',
    value: '调解成功',
  },
];

export const fileTypeOptions = [
  {
    label: '身份证正面',
    value: 'ID_CARD_FRONT',
  },
  {
    label: '身份证反面',
    value: 'ID_CARD_BACK',
  },
  {
    label: '借款合同',
    value: 'LOAN_CONTRACT',
  },
  {
    label: '担保合同',
    value: 'GUARANTEE_CONTRACT',
  },
  {
    label: '放款凭证',
    value: 'LOAN_CERTIFICATE',
  },
  {
    label: '代偿凭证',
    value: 'COMPENSATION_CERTIFICATE',
  },
];

// 诉讼的案件进展
export const litigationOptions = [
  '诉前保全',
  '诉前调解',
  '材料准备',
  '司法确认/赋强公证',
  '申请立案',
  '已立案',
  '已撤诉',
  '庭前调解',
  '已开庭',
  '诉中保全',
  '已判决',
  '已执行',
  '已结案',
];

// 仲裁的案件进展
export const arbitrationOptions = [
  '仲裁调解',
  '仲裁材料准备',
  '申请仲裁',
  '仲裁司法确认/赋强公证',
  '仲裁立案',
  '裁中调解',
  '已出裁',
  '仲裁执行',
  '仲裁撤案',
  '仲裁结案',
];
