import { ScopedContext } from '@dataseed/amis';

// 获取amis组件实例
export const getComponentInstance = (componentId) => {
  const scopedContext = ScopedContext;
  return scopedContext?._currentValue?.getComponentById(componentId);
};

export const reloadComponent = (id) => {
  const scopedContext = ScopedContext;
  const service = scopedContext?._currentValue?.getComponentById(id);
  typeof service?.reload === 'function' && service?.reload();
};

// amis组件 setData
export const setComponentData = (componentId, data) =>
  getComponentInstance(componentId)?.props?.store?.updateData?.(data); // <data,tag,replace>
