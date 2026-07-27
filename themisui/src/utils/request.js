/* eslint-disable no-param-reassign */
import axios from 'axios';
import { history } from 'umi';

import download from './download';

const $http = axios.create();

const XHEADERS = ['content-disposition'];
const REG_INITIAL_X = /^x-/i;
const REG_ATTACHMENT = /attachment; filename="(.+)"/i;
const LOGIN_PATH = '/themisui/login';
const INVALID_CODE = 17000002;

$http.interceptors.request.use((config) => {
  const token = localStorage.getItem('x-themis-token');
  const userId = localStorage.getItem('x-themis-id');
  config.headers['x-themis-token'] = token;
  config.headers['x-themis-id'] = userId;

  return config;
});

$http.interceptors.response.use(
  (response) => {
    const { data, status, headers: fullHeaders } = response;
    if (typeof data === 'string') {
      return Promise.resolve({ status, data });
    } else {
      const headers = {};
      let hasHeaders = false;
      XHEADERS.forEach((h) => {
        if (fullHeaders[h]) {
          headers[h] = fullHeaders[h];
          hasHeaders = true;
        }
      });

      Object.keys(fullHeaders).forEach((h) => {
        if (REG_INITIAL_X.test(h)) {
          headers[h] = fullHeaders[h];
          hasHeaders = true;
        }
      });

      if (
        Object.prototype.hasOwnProperty.call(data, 'code') &&
        Object.prototype.hasOwnProperty.call(data, 'message')
      ) {
        data.status = status;
        if (hasHeaders) {
          data.headers = headers;
        }
        return Promise.resolve(data);
      } else {
        const resp = { code: 0, message: 'ok', status, data };
        if (hasHeaders) {
          resp.headers = headers;
        }
        return Promise.resolve(resp);
      }
    }
  },
  (error) => {
    const { data = {}, status } = error && error.response ? error.response : {};
    if (typeof data === 'string') {
      // eslint-disable-next-line prefer-promise-reject-errors
      return Promise.reject({ status, data, _response: error.response });
    } else {
      data.status = status;
      const rejectReason = { ...data, _response: error.response };
      return Promise.reject(rejectReason);
    }
  },
);

$http.interceptors.response.use(
  (resp) => Promise.resolve(resp),
  (err) => {
    const { _response, ...restData } = err || {};
    const { config } = _response || {};
    console.error(err);

    const { location } = window;
    const { pathname } = location;
    if (pathname !== LOGIN_PATH && err.code === INVALID_CODE) {
      history.push('/login');
    }

    // 读取配置 将reject promise 转换到 resolve promise
    // 返回原始的response 给上层应用处理。
    if (config && config.rejectedToFulfilled) {
      return Promise.resolve(_response);
    }
    return Promise.reject({ ...restData, ..._response });
  },
);

// sugar
$http._get = $http.get;

$http.get = function (endpoint, query = {}) {
  return $http._get(endpoint, { params: query });
};

$http._delete = $http.delete;

$http.delete = function (endpoint, query = {}) {
  return $http._delete(endpoint, { params: query });
};

// download
$http.download = function (endpoint, method, query = {}) {
  return $http({
    url: endpoint,
    method,
    params: query,
    responseType: 'blob',
  }).then(({ data: blob, headers }) => {
    const attachment = headers['content-disposition'] || '';
    const match = attachment.match(REG_ATTACHMENT);
    const matchName = match && decodeURIComponent(match[1]);
    const fileName =
      matchName || query.__ffn || endpoint.split('/').pop().split('?')[0];
    const mimeType = blob.type;
    download(blob, fileName, mimeType);
  });
};

$http.downloadFile = function (endpoint, method, query = {}) {
  return $http({
    url: endpoint,
    method,
    data: query,
    responseType: 'blob',
  })
    .then((res) => {
      if (res && res.status === 200 && res.data) {
        const { data, headers } = res;
        // // 切割出文件名
        const attachment = headers['content-disposition'] || '';
        const fileName = attachment
          ? attachment.split(`attachment;filename*=utf-8''`)[1]
          : data.fileName;

        const blob = new Blob([data], { type: headers['content-type'] });
        const dom = document.createElement('a');
        const downUrl = window.URL.createObjectURL(blob);
        dom.href = downUrl;
        dom.download = decodeURIComponent(fileName);
        dom.style.display = 'none';
        document.body.appendChild(dom);
        dom.click();
        dom.parentNode.removeChild(dom);
        window.URL.revokeObjectURL(endpoint);
      } else {
        console.error(res.message || '下载失败！');
      }
    })
    .catch((err) => {
      console.error(err || '下载失败！');
    });
};

// upload
$http.upload = $http.post;

export default $http;
