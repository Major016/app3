import { ScopedContext } from '@dataseed/amis';

// 校验密码
export const validatePassword = (rule, value, callback) => {
  if (!(value.length >= 8 && value.length <= 12)) {
    // callback(new Error('请输入6-20位密码'));
    return Promise.reject(new Error('请输入8-12位密码'));
  }
  if (
    /^(?![A-Za-z]+$)(?![A-Z\d]+$)(?![A-Z\W]+$)(?![a-z\d]+$)(?![a-z\W]+$)(?![\d\W]+$)\S{8,12}$/.test(
      value,
    )
  ) {
    // callback();
    return Promise.resolve();
  } else {
    return Promise.reject(
      new Error('密码必须含有"字母大小写"、"数字以及特殊字符"任三种类型'),
    );
    // callback(
    //   new Error(
    //     '密码必须含有"英文字母"、"数字"、"特殊符号"中的任意两种，请重新输入',
    //   ),
    // );
  }
};

// 千分位
export const regexHandleNum = (num) => {
  return String(num).replace(/\B(?=(\d{3})+(?!\d))/g, ','); // 3是千分位，4是万分位
};

export const setStorageKey = (key, value) => {
  sessionStorage.setItem(key, value);
};

export const getStorageKey = (key) => {
  return sessionStorage.getItem(key);
};

export const clearUrlParams = () => {
  let url = window.location.href;
  if (url.indexOf('?') !== -1) {
    url = url.replace(/(\?|#)[^'"]*/, '');
    window.history.replaceState({}, 0, url);
  }
};

// 获取amis组件实例
export const getComponentInstance = (componentId) => {
  const scopedContext = ScopedContext;
  return scopedContext?._currentValue?.getComponentById(componentId);
};

// 重载amis组件
export const reloadComponent = (componentId) =>
  getComponentInstance(componentId)?.reload?.();

// amis组件 setData
export const setComponentData = (componentId, data) =>
  getComponentInstance(componentId)?.props?.store?.updateData?.(data);

// amis组件 getData
// 更新后获取最新数据用setTimeout包裹
export const getComponentData = (componentId, name) =>
  getComponentInstance(componentId)?.props?.data?.[name];

// 移除对象中的空值
export const removeEmptyValues = (data) => {
  const result = { ...data };
  for (const item in result) {
    if (result[item] === '' || !result[item]) {
      result[item] = undefined;
    }
  }
  return result;
};
