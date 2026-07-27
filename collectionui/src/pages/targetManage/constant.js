export const CODE = /^[a-zA-Z_]+$/;
export const INDEXNAME =
  /^[\u4e00-\u9fa5a-zA-Z0-9_\-\uff08\uff09\u3010\u3011]+$/;

export const indexSourceOptions = [
  {
    label: '指标中心',
    value: 'METRIC_SYS',
  },
  {
    label: '衍生指标',
    value: 'SYSTEM',
  },
  {
    label: '绩效宽表',
    value: 'JX_KB',
  },
  {
    label: '绩效目标',
    value: 'JX_MB',
  },
  {
    label: '绩效BASE',
    value: 'JX_BASE',
  },
  {
    label: '奖惩扣罚',
    value: 'JX_JCKF',
  },
];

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

export const indexTypeOptions = [
  {
    label: '数值',
    value: 'NUMBER',
  },
  {
    label: '文本',
    value: 'TEXT',
  },
  {
    label: '日期',
    value: 'DATE',
  },
];
