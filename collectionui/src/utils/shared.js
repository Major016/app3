/**
 * @typedef {{label: string, value: any}} Option
 */

/**
 * @description 把对象转为options
 * @template {object} T
 * @param {T} data -用来转换的对象
 * @param {(data:[string, unknown])=>Option} [transform] -可选 处理方法
 * @returns { Array<Option>}
 * @example
 * createOptions({a: 1, b: 2}) //[{label: 1，value:"a"}, {label:2, value: "b"}]
 */
export function createOptions(data, transform) {
  return Object.entries(data).map((item) => {
    const [itemKey, itemValue] = item;
    return transform
      ? transform(item)
      : {
          label: itemValue,
          value: itemKey,
        };
  });
}
