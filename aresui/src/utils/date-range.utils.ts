/**
 * 日期范围类型定义
 */
export enum DateRangeType {
  MEDIATION_WORKBENCH = 'mediation_workbench',  // 调解工作台
  COLLECTION_WORKBENCH = 'collection_workbench', // 催收工作台
}

/**
 * 各类型对应的30天来源值
 * from 参数对应 WORK_TYPE 枚举值：
 * - '0': TEL_PERSON (电催个人)
 * - '1': TEL_TEAM (电催团队)
 * - '2': OUTER_PERSON (委外个人)
 * - '3': OUTER_TEAM (委外团队)
 * - '99999': 历史案件
 * 参考：src/config/enum.config.ts
 */
const EXTENDED_RANGE_MAP: Record<DateRangeType, string[]> = {
  [DateRangeType.MEDIATION_WORKBENCH]: ['0', '1', '99999'],
  [DateRangeType.COLLECTION_WORKBENCH]: ['0', '1', '2', '3', '99999'],
};

/**
 * 根据类型和来源获取默认日期范围
 * @param type 日期范围类型
 * @param from 来源参数
 * @returns 日期范围天数
 */
export function getDefaultDateRange(type: DateRangeType, from: string): number {
  const extendedTypes = EXTENDED_RANGE_MAP[type];
  return extendedTypes.includes(from) ? 30 : 7;
}
