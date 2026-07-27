export const sumDimensionality = [
  {
    label: "欠款总金额",
    value: "TOTAL_AMOUNT",
  },
  {
    label: "逾期总金额",
    value: "OVERDUE_AMOUNT",
  },
  {
    label: "欠款总本金",
    value: "TOTAL_UNPAID_PRINCIPAL",
  },
];

export const mediationSumDimensionality = [
  {
    label: "申请调解金额",
    value: "MEDIATION_APPLY_AMOUNT",
  },
];

// 协催分案-资源的机构类型 枚举，要与机构树的枚举保持一致
export const ruleCategoryOptions = [
  {
    code: 'TEL',
    name: '电催'
  },
  {
    code: 'OUTER',
    name: '委外'
  },
  {
    code: 'AI',
    name: 'AI'
  },
  {
    code: 'MEDIATION',
    name: '调解'
  },
];

export const schedulingTypeOptions = [
  {
    value: 'SCHEDULING_ONLY',
    label: '仅限排班'
  },
  {
    value: 'SCHEDULING_INCLUDE',
    label: '包含排班'
  },
  {
    value: 'NO_LIMIT',
    label: '不设限'
  },
];

export const ruleCodeStatusOptions = [
  {
    label: "启用",
    value: "ENABLED",
  },
  {
    label: "停用",
    value: "DISABLED",
  },
];
