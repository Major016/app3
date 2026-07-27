import { addRule } from '@dataseed/amis';

/**
 * @description 验证徽章代码是否为大小写字母、数字、半角符号
 * @param {string} values
 * @param {string} value
 * @returns {boolean}
 */
addRule(
  'alphaNumHalfWidthSymbols',
  (values, value) => {
    if (/^[\x21-\x7E]+$/.test(value)) {
      return true;
    }
    return false;
  },
  '不是有效的徽章代码',
);
/**
 * @description 校验是否为数值类型（整数或小数）
 * @param {string} values
 * @param {string} value
 * @returns {boolean}
 */
addRule(
  'isNumber',
  (values, value) => {
    if (value && !isNaN(value)) {
      return true;
    }
    return false;
  },
  '不是有效的数值类型',
);
