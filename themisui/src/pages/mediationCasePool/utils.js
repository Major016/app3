/* eslint-disable no-template-curly-in-string */

import moment from 'moment';

/**
 * 下拉查询返回值过滤
 * @param {*} value 需要处理的值
 * @returns 返回去除前后空格和空值后的值
 */
export const selectArrayFilter = (value) => {
  const res = value
    ?.split(',')
    .filter((item) => item)
    .map((item) => item.trim());

  return res?.length ? res : '';
};

// 输入框多行时
export const multiInputFilter = (value) => {
  const res = value
    ?.split('\n')
    .filter((item) => item)
    .map((item) => item.trim());

  return res?.length ? res : '';
};

/**
 * 日期范围最大最小值格式化
 * @param {*} value
 * @param {*} isMax 是否取最大值
 */
export const dateRangeFmtMinMax = (value, isMax = false, isTime = false) => {
  if (value) {
    if (isTime) {
      return isMax ? value[1] : value[0];
    }

    return isMax
      ? moment(value[1]).endOf('day').format('YYYY-MM-DD HH:mm:ss')
      : moment(value[0]).startOf('day').format('YYYY-MM-DD HH:mm:ss');
  }
  return value;
};

/** 页面查询条件(非实时，点击查询后使用) */
export const getQueryObject = () => ({
  /** 调解案件号，精确查询 */
  medNo: '${medNo}',

  /** 申请方姓名，精确查询 */
  applyName: '${applyName}',

  /** 被申请方姓名，精确查询 */
  respondentName: '${respondentName}',

  /** 客户唯一标识，最大100个 */
  channelCustNs: '${channelCustNs|multiInputFilter}',

  /** 案件状态 */
  caseStatus: '${caseStatus|selectArrayFilter}',

  /** 调解状态 */
  medStatus: '${medStatus|selectArrayFilter}',

  /** 调解中心 */
  medCenterCode: '${medCenterCode}',

  /** 分案状态 */
  allotStatus: '${allotStatus|selectArrayFilter}',

  /** 调解员姓名，精确查询 */
  medOperatorName: '${medOperatorName}',

  /** 申请调解金额，最小值(包含) */
  medMoneyMin: '${medMoneyMin}',
  /** 申请调解金额，最大值(包含) */
  medMoneyMax: '${medMoneyMax}',

  /** 调解受理日期开始(包含) */
  medAcceptDateStart: '${medAcceptDate|dateRangeFmtMinMax}',
  /** 调解受理日期结束(包含) */
  medAcceptDateEnd: '${medAcceptDate|dateRangeFmtMinMax:true}',

  /** 调解立案日期开始(包含) */
  medFilingDateStart: '${medFilingDate|dateRangeFmtMinMax}',
  /** 调解立案日期结束(包含) */
  medFilingDateEnd: '${medFilingDate|dateRangeFmtMinMax:true}',

  /** 调解截止日期开始(包含) */
  medExpiryDateStart: '${medExpiryDate|dateRangeFmtMinMax}',
  /** 调解截止日期结束(包含) */
  medExpiryDateEnd: '${medExpiryDate|dateRangeFmtMinMax:true}',

  /** 每页大小 */
  pageSize: '${perPage}',
  /** 页码 */
  pageNum: '${page}',
});

/** 整理页面查询条件，返回处理好的数据 */
export const getQueryObjectFun = (data) => {
  const {
    medNo,
    applyName,
    respondentName,
    channelCustNs,
    caseStatus,
    medStatus,
    medCenterCode,
    allotStatus,
    medOperatorName,
    medMoneyMin,
    medMoneyMax,
    medAcceptDate,
    medFilingDate,
    medExpiryDate,
    perPage,
    page,
  } = data;

  // 调解受理日期
  const medAcceptDateStart = dateRangeFmtMinMax(medAcceptDate);
  const medAcceptDateEnd = dateRangeFmtMinMax(medAcceptDate, true);

  // 调解立案日期
  const medFilingDateStart = dateRangeFmtMinMax(medFilingDate);
  const medFilingDateEnd = dateRangeFmtMinMax(medFilingDate, true);

  // 调解截止日期
  const medExpiryDateStart = dateRangeFmtMinMax(medExpiryDate);
  const medExpiryDateEnd = dateRangeFmtMinMax(medExpiryDate, true);

  return {
    /** 调解案件号，精确查询 */
    medNo,
    /** 申请方姓名，精确查询 */
    applyName,
    /** 被申请方姓名，精确查询 */
    respondentName,
    /** 客户唯一标识，最大100个 */
    channelCustNs: multiInputFilter(channelCustNs),
    /** 案件状态 */
    caseStatus: selectArrayFilter(caseStatus),
    /** 调解状态 */
    medStatus: selectArrayFilter(medStatus),
    /** 调解中心 */
    medCenterCode,
    /** 分案状态 */
    allotStatus: selectArrayFilter(allotStatus),
    /** 调解员姓名，精确查询 */
    medOperatorName,
    /** 申请调解金额，最小值(包含) */
    medMoneyMin,
    /** 申请调解金额，最大值(包含) */
    medMoneyMax,

    /** 调解受理日期开始(包含) */
    medAcceptDateStart,
    /** 调解受理日期结束(包含) */
    medAcceptDateEnd,

    /** 调解立案日期开始(包含) */
    medFilingDateStart,
    /** 调解立案日期结束(包含) */
    medFilingDateEnd,

    /** 调解截止日期开始(包含) */
    medExpiryDateStart,
    /** 调解截止日期结束(包含) */
    medExpiryDateEnd,

    /** 每页大小 */
    pageSize: perPage,
    /** 页码 */
    pageNum: page,
  };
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
