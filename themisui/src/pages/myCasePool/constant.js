export const transferSubjectOptions = [
  {
    label: '中禾信',
    value: 'ZHONGHEXIN',
  },
  {
    label: '数禾',
    value: 'SHUHE',
  },
];

export const batchStatusOptions = [
  {
    label: '诉讼',
    value: '诉讼',
    children: [
      {
        label: '诉前保全',
        value: '诉前保全',
      },
      {
        label: '诉前调解',
        value: '诉前调解',
      },
      {
        label: '材料准备',
        value: '材料准备',
      },
      {
        label: '司法确认/赋强公证',
        value: '司法确认/赋强公证',
      },
      {
        label: '申请立案',
        value: '申请立案',
      },
      {
        label: '已立案',
        value: '已立案',
      },
      {
        label: '诉中保全',
        value: '诉中保全',
      },
      {
        label: '庭前调解',
        value: '庭前调解',
      },
      {
        label: '已开庭',
        value: '已开庭',
      },
      {
        label: '已判决',
        value: '已判决',
      },
      {
        label: '已撤诉',
        value: '已撤诉',
      },
      {
        label: '已结案',
        value: '已结案',
      },
      {
        label: '已执行',
        value: '已执行',
      },
    ],
  },
  {
    label: '仲裁',
    value: '仲裁',
    children: [
      {
        label: '仲裁调解',
        value: '仲裁调解',
      },
      {
        label: '仲裁材料准备',
        value: '仲裁材料准备',
      },
      {
        label: '申请仲裁',
        value: '申请仲裁',
      },
      {
        label: '仲裁司法确认/赋强公证',
        value: '仲裁司法确认/赋强公证',
      },
      {
        label: '仲裁立案',
        value: '仲裁立案',
      },
      {
        label: '裁中调解',
        value: '裁中调解',
      },
      {
        label: '已出裁',
        value: '已出裁',
      },
      {
        label: '仲裁执行',
        value: '仲裁执行',
      },
      {
        label: '仲裁撤案',
        value: '仲裁撤案',
      },
      {
        label: '仲裁结案',
        value: '仲裁结案',
      },
    ],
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

export const caseStatusOptions = [
  {
    label: '委案中',
    value: 'ENTRUSTED',
  },
  {
    label: '已结清',
    value: 'SQUARE',
  },
  {
    label: '留案审批中',
    value: 'LEAVE_APPLYING',
  },
];

// 分配状态枚举
export const allotStatusMap = {
  ALLOT: '已分配',
  UNALLOT: '未分配',
};

export const bussinessModelOptions = [
  {
    label: '诉讼',
    value: 'LITIGATION',
  },
  {
    label: '仲裁',
    value: 'ARBITATION',
  },
];

export const templateOptions = [
  {
    label: '诉前保全',
    value: 'LITIGATION_PRESERVATION',
  },
  {
    label: '诉前调解',
    value: 'LITIGATION_MEDIATION',
  },
  {
    label: '司法确认/赋强公证',
    value: 'JUDICIAL_NEGOTIATE',
  },
  {
    label: '材料准备',
    value: 'STORES_RESERVE',
  },
  {
    label: '申请立案',
    value: 'APPLY_FOR_FILING',
  },
  {
    label: '已立案',
    value: 'REGISTERED',
  },
  {
    label: '诉中保全',
    value: 'PRESERVATION_IN_LITIGATION',
  },
  {
    label: '庭前调解',
    value: 'PRE_COURT_MEDIATION',
  },
  {
    label: '已开庭',
    value: 'TRIAL_HAS_BEEN_HELD',
  },
  {
    label: '已判决',
    value: 'ADJUDGED',
  },
  {
    label: '已撤诉',
    value: 'RESCINDED',
  },
  {
    label: '已执行',
    value: 'EXECUTED',
  },
];

export const arbitationTemplateOptions = [
  {
    label: '仲裁调解',
    value: 'ARB_MEDIATION',
  },
  {
    label: '仲裁材料准备',
    value: 'ARB_STORES_RESERVE',
  },
  {
    label: '申请仲裁',
    value: 'ARB_APPLY',
  },
  {
    label: '仲裁司法确认/赋强公证',
    value: 'ARB_JUDICIAL_NEGOTIATE',
  },
  {
    label: '仲裁立案',
    value: 'ARB_REGISTERED',
  },
  {
    label: '裁中调解',
    value: 'ARB_IN_MEDIATION',
  },
  {
    label: '已出裁',
    value: 'ARB_POSTED',
  },
  {
    label: '仲裁执行',
    value: 'ARB_EXECUTED',
  },
  {
    label: '仲裁撤案',
    value: 'ARB_DISMISS',
  },
  // {
  //   label: '仲裁结案',
  //   value: 'ARB_CLOSED',
  // },
];

export const ONE_TO_SIXTY_PERIODS = {
  reg: /^(?:[1-9]|[1-5][0-9]|60)$/,
  message: '请输入1-60的期数',
};
