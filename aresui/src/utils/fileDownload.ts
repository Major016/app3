export const fileDownload = (res, name) => {
  const fileName = decodeURIComponent(name);

  const blob = new Blob([res]);
  const fileReader = new FileReader();
  fileReader.readAsDataURL(blob);
  fileReader.onload = e => {
    const a: any = document.createElement("a");
    a.download = fileName;
    a.href = e.target?.result;
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);
  };
};
