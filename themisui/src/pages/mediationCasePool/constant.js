/* eslint-disable no-template-curly-in-string */

/** 分配方式 */
export const allotType = [
  {
    label: '案件均分优先，金额均分次之',
    value: 'NUM_AVG_NOSTOCK_RANDOM_SNAKE',
  },
  {
    label: '户数均分（切片算法不考虑存量）',
    value: 'NUMBER_AVERAGE_SLICE_NO_STOCK',
  },
];

/** 案件状态 */
export const caseStatusOptions = [
  // { label: '待审核', value: 'AUDIT' },
  { label: '已立案', value: 'FILING' },
  { label: '已结案', value: 'RESOLVED' },
  // { label: '已撤案', value: 'WITHDRAWN' },
  // { label: '已拒绝', value: 'REJECTED' },
  { label: '已过期', value: 'EXPIRED' },
  { label: '结案审批中', value: 'RESOLVED_APPLYING' },
  // { label: '留案审批中', value: 'LEAVE_APPLYING' },
  // { label: '撤案审批中', value: 'WITHDRAWN_APPLYING' },
];

/** 分案状态 */
export const allotStatusOptions = [
  { label: '待分配', value: 'UNALLOT' },
  { label: '已分配', value: 'ALLOT' },
];

/** 调解结果 */
export const medStatusOptions = [
  { label: '调解成功', value: 'SUCCESS' },
  { label: '调解失败', value: 'FAIL' },
];
