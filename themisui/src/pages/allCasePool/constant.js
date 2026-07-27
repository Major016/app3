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
    label: '初始化',
    value: 'INIT',
  },
  {
    label: '待委案',
    value: 'TO_BE_ENTRUST',
  },
  {
    label: '待发送债转短信',
    value: 'TO_SEND_TRANSFER_MSG',
  },
  {
    label: '委案中',
    value: 'ENTRUSTED',
  },
  {
    label: '留案审批中',
    value: 'LEAVE_APPLYING',
  },
  {
    label: '待发送回购短信',
    value: 'TO_SEND_BUY_BACK_MSG',
  },
  {
    label: '已回收',
    value: 'RECYCLE',
  },
  {
    label: '已结清',
    value: 'SQUARE',
  },
  {
    label: '已剔除',
    value: 'ELIMINATE',
  },
];

export const tagStatus = [
  {
    label: '待处理',
    value: 'INIT',
  },
  {
    label: '处理中',
    value: 'PENDING',
  },
  {
    label: '打标成功',
    value: 'SUCCESS',
  },
  {
    label: '打标失败',
    value: 'FAIL',
  },
];

export const tagType = [
  {
    label: '诉讼中',
    value: 'LITIGATION',
  },
  {
    label: '诉讼撤销',
    value: 'LITIGATION_REVERT',
  },
];
