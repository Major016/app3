/*
 * @Author: daizigang daizigang@lattebank.com
 * @Date: 2024-03-20 16:01:34
 * @LastEditors: daizigang daizigang@lattebank.com
 * @LastEditTime: 2024-06-05 13:47:18
 * @FilePath: /collectionui/src/utils/bignumber.js
 * @Description: 这是默认设置,请设置`customMade`, 打开koroFileHeader查看配置 进行设置: https://github.com/OBKoro1/koro1FileHeader/wiki/%E9%85%8D%E7%BD%AE
 */
import BigNumber from 'bignumber.js';

/**
 * @description: 金额计算 乘法
 * @param {*} value1
 * @param {*} value2
 * @return {*}
 */
export const bigTimesFn = (value1, value2) => {
  const x = new BigNumber(value1 && value1 !== undefined ? value1 : 0);
  const y = new BigNumber(value2 && value2 !== undefined ? value2 : 0);
  return Number(x.times(y));
};

/**
 * @description: 金额计算 减法
 * @param {*} value1
 * @param {*} value2
 * @return {*}
 */
export const bigMinusFn = (value1, value2) => {
  const x = new BigNumber(value1 && value1 !== undefined ? value1 : 0);
  const y = new BigNumber(value2 && value2 !== undefined ? value2 : 0);
  return Number(x.minus(y));
};

/**
 * @description: 金额计算 除法
 * @param {*} value1
 * @param {*} value2
 * @return {*}
 */
export const bigDivFn = (value1, value2) => {
  const x = new BigNumber(value1 && value1 !== undefined ? value1 : 0);
  const y = new BigNumber(value2 && value2 !== undefined ? value2 : 0);
  return Number(x.div(y));
};

/**
 * @description: 计算金额总合
 * @param {*} arr  处理数组
 * @param {*} value 累加的值
 * @return {*}
 */
export const bigSumFn = (arr, value) => {
  const sum = arr?.reduce((prev, cur) => {
    const handlePrev = new BigNumber(prev);
    const handleCur = new BigNumber(
      cur[value] && cur[value] !== undefined ? cur[value] : 0,
    );
    return handlePrev.plus(handleCur);
  }, 0);
  return sum;
};
