/**
 * 对象里面的空数字、字符串替换成undefined
 * @param object
 */
export const nullStringToUndefined = (object) => {
  if (!object) return {};
  const obj = {};
  [...Object.keys(object)].forEach(i => {
    if (object[i] === '') return;
    if (object[i] instanceof Array && object[i].length === 0) return;
    obj[i] = object[i];
  });
  return obj;
}
