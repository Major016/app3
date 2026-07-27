/* eslint-disable */
/**
 * $ npm install downloadjs@1.4.7
 *
 * https://github.com/rndme/download
 */

module.exports = function download(data, strFileName, strMimeType) {
  var self = window, // this script is only for browsers anyway...
    defaultMime = 'application/octet-stream', // this default mime also triggers iframe downloads
    mimeType = strMimeType || defaultMime,
    payload = data,
    url = !strFileName && !strMimeType && payload,
    anchor = document.createElement('a'),
    toString = function (a) {
      return String(a);
    },
    MyBlob = self.Blob || self.MozBlob || self.WebKitBlob || toString,
    fileName = strFileName || 'download',
    blob,
    reader;
  MyBlob = MyBlob.call ? MyBlob.bind(self) : Blob;

  blob =
    payload instanceof MyBlob
      ? payload
      : new MyBlob([payload], { type: mimeType });

  function saver(url, winMode) {
    if ('download' in anchor) {
      //html5 A[download]
      anchor.href = url;
      anchor.setAttribute('download', fileName);
      anchor.className = 'download-js-link';
      anchor.innerHTML = 'downloading...';
      anchor.style.display = 'none';
      document.body.appendChild(anchor);
      setTimeout(function () {
        anchor.click();
        document.body.removeChild(anchor);
        if (winMode === true) {
          setTimeout(function () {
            self.URL.revokeObjectURL(anchor.href);
          }, 250);
        }
      }, 66);
      return true;
    }

    throw new Error('CHROME ONLY');
  }

  // if (navigator.msSaveBlob) { // IE10+ : (has Blob, but not a[download] or URL)
  //   return navigator.msSaveBlob(blob, fileName);
  // }

  if (self.URL) {
    // simple fast and modern way using Blob and URL:
    saver(self.URL.createObjectURL(blob), true);
  } else {
    throw new Error('CHROME ONLY');
  }
  return true;
};
