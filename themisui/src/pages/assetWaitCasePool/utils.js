/* eslint-disable no-template-curly-in-string */

/**
 * 获取查询区域的数据
 */
export const getQueryObjectFun = (data) => {
  const { transferSubject, orderNos, uid, customerName } = data;
  const res = { transferSubject, customerName };
  if (orderNos) {
    res.orderNos = orderNos.split(',');
  }
  if (uid) {
    res.uid = uid.split(',');
  }
  return res;
};

/**
 * 判断页面查询条件是否为空值
 * @param {*} formValues  页面查询条件
 * @returns true:为空，false:不为空
 */
export const isQueryObjectEmpty = (formValues = {}) => {
  const { pageSize, pageNum, ...fields } = formValues;

  return Object.values(fields).every((value) => {
    if (Array.isArray(value)) {
      return value.length === 0;
    }
    return !value;
  });
};
