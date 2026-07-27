export const fileDownload = (res) => {
  const { headers = {} } = res;
  // 切割出文件名
  const attachment =
    headers['content-disposition'] || headers['Content-Disposition'] || '';

  let fileName = attachment
    ? attachment.split(`attachment;filename=`)[1]
    : undefined;

  if (fileName === undefined) {
    fileName = attachment.split(`attachment;filename*=utf-8''`)[1];
  }

  fileName = decodeURIComponent(fileName);

  const blob = new Blob([res.data]);
  const fileReader = new FileReader();
  fileReader.readAsDataURL(blob);
  fileReader.onload = (e) => {
    const a = document.createElement('a');
    a.download = fileName;
    a.href = e.target?.result;
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);
  };
};
