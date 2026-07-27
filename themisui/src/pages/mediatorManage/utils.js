/**
 * 根据文件名后缀和base64除去头的后半部分，返回拼好base64的字符串
 */
export const getFullBase64String = ({
  fileName,
  fileBase64: base64StringWithoutHeader,
} = {}) => {
  if (!fileName || !base64StringWithoutHeader) {
    return {
      fileName: '',
      fileBase64: '',
    };
  }

  // 提取文件后缀
  const fileExtension = fileName.split('.').pop().toLowerCase();

  // 确定MIME类型
  let mimeType;
  switch (fileExtension) {
    case 'png':
      mimeType = 'image/png';
      break;
    case 'jpg':
    case 'jpeg':
      mimeType = 'image/jpeg';
      break;
    default:
      break;
  }

  // 拼接完整的Base64字符串
  const fullBase64String = `data:${mimeType};base64,${base64StringWithoutHeader}`;

  return {
    fileName,
    fileBase64: fullBase64String,
  };
};

// 拆分数组，每两个一组
export const outputArray = (arr) => {
  return arr.reduce((acc, currentValue, index, array) => {
    if (index % 2 === 0) {
      acc.push({ Arr: [] });
    }
    acc[acc.length - 1].Arr.push({ fieldValueDesc: '', ...currentValue });
    return acc;
  }, []);
};
