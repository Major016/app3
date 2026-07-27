import { registerFilter } from '@dataseed/amis';

import { BADGE_CONFIG_STATUS } from './constant';

/**
 * @description 过滤徽章状态
 * @param {number} status
 * @returns {string}
 */
registerFilter('badgeConfigStatusFilter', (status) => {
  return BADGE_CONFIG_STATUS[status];
});

/**
 * @description 判断日期是否大于7天 只计算日期部分 不计算时分秒
 * @param {string} createdAt
 * @returns {boolean}
 */
registerFilter('isExpiredFilter', (createdAt) => {
  // 获取当前时间
  const now = new Date();
  // 获取创建时间
  const createdTime = new Date(createdAt.split(' ')[0]);
  // 计算时间差
  const daysDiff = (now - createdTime) / (1000 * 60 * 60 * 24);
  // 判断时间差是否大于7天
  return daysDiff > 7;
});
