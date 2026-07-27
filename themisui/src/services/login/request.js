import { useRequest } from 'umi';

import $http from '@/utils/request';

export const useLoginReq = (args) =>
  useRequest((params) => $http.post(`${CONTEXT_PATH}system/login`, params), {
    manual: true,
    throwOnError: true,
    ...args,
  });

/**
 *
 * 登录预校验
 */
export const loginCheck = (data) => {
  return $http.post(`${CONTEXT_PATH}system/login/check`, data);
};

export const codeGenerate = () => {
  return $http.get(`${CONTEXT_PATH}system/valid/code/generate`);
};

/**
 *
 * @returns 人脸识别预校验
 */
export const faceRecognizeCheck = (data) => {
  return $http.post(`${CONTEXT_PATH}system/face/recognize/check`, data);
};

/**
 *
 * @returns 查询人脸授权协议
 */
export const faceRecognizeAgreement = () => {
  return $http.get(`${CONTEXT_PATH}system/face/recognize/agreement`);
};

/**
 *
 * @returns 获取人脸识别发起Url
 */
export const faceRecognizeUrl = (data) => {
  return $http.post(`${CONTEXT_PATH}system/face/recognize/url`, data);
};
