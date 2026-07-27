export const MONTH = /^([1-9]|[1-2]\d|3[01])$/;

export const processTypeOptions = [
  {
    label: '公式',
    value: 'CUSTOM_GC',
  },
  {
    label: '排名',
    value: 'CUSTOM_PM',
  },
  {
    label: '系数',
    value: 'CUSTOM_DZ',
  },
  {
    label: '统计',
    value: 'CUSTOM_TJ',
  },
  {
    label: '系统',
    value: 'SYSTEM',
  },
];

export const taskStatusOptions = [
  {
    label: '处理中',
    value: 'PROCESSING',
  },
  {
    label: '成功',
    value: 'SUCCESS',
  },
  {
    label: '失败',
    value: 'FAIL',
  },
];

export const taskStatus1Options = [
  {
    label: '初始化',
    value: 'INIT',
  },
  {
    label: '处理中',
    value: 'PROCESSING',
  },
  {
    label: '成功',
    value: 'SUCCESS',
  },
  {
    label: '失败',
    value: 'FAIL',
  },
];

export const statusOptions = [
  {
    label: '启用',
    value: 'ENABLE',
  },
  {
    label: '停用',
    value: 'DISABLE',
  },
];
