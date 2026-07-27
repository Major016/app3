export const fileBase64Download = (name, base64) => {
  const binaryString = window.atob(base64);
  const binaryLen = binaryString.length;
  const bytes = new Uint8Array(binaryLen);
  for (let i = 0; i < binaryLen; i++) {
    const ascii = binaryString.charCodeAt(i);
    bytes[i] = ascii;
  }

  const fileName = decodeURIComponent(name);
  const blob = new Blob([bytes]);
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
