/**
 * @description 过滤对象中的空字符串，null 目前不支持嵌套
 * @param {object} data
 * @returns {Record<string, string>}
 */
export function filterObjectToCompact(data) {
  const filterValues = [null, '', undefined];
  const newObj = {};
  Object.entries(data).forEach(([key, value]) => {
    if (!filterValues.includes(value)) {
      if (Array.isArray(value) && value.length === 0) {
        // 什么也不做
      } else {
        newObj[key] = value;
      }
    }
  });
  // @ts-ignore
  return newObj;
}
/**
 *
 * @param {*} data 要过滤的对象
 * @param {*} keys 要保留的键
 * @returns {Record<string, string>}
 * @returns
 */
export function pickObject(data, keys) {
  return keys.reduce((r, k) => {
    // 过滤掉空值
    if (k in data && data[k] !== null && data[k] !== undefined) {
      r[k] = data[k];
    }
    return r;
  }, {});
}

/**
 * @description: 根据接口返回下载文件
 * @param {*} res
 * @return {*}
 */
export const fileDownload = (res) => {
  const { headers } = res;
  // 切割出文件名
  const attachment = headers['content-disposition'] || '';
  // 切割出文件名
  const fileName = attachment
    ? attachment.split(`attachment;filename*=utf-8''`)[1]
    : 'download.xlsx';
  // 创建blob对象
  const blob = new Blob([res.data]);
  const fileReader = new FileReader();
  fileReader.readAsDataURL(blob);
  // 读取blob对象
  fileReader.onload = (e) => {
    // 创建a标签
    const a = document.createElement('a');
    a.download = decodeURIComponent(fileName);
    a.href = e.target?.result;
    // 添加到body
    document.body.appendChild(a);
    // 点击下载
    a.click();
    // 删除a标签
    document.body.removeChild(a);
  };
};
