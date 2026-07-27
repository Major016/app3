import $http from '@lattebank/webadmin-http';

export function queueObjectList(params) {
  return $http.get('/collectionmeasure/queue/queueObjectList', params);
}

export function indexinfoGenerateCode(params) {
  return $http.get('/collectionmeasure/indexinfo/generateCode', params);
}

export function constantConfigQueryConstantConfig(params) {
  return $http.get(
    '/collectionmeasure/constantConfig/queryConstantConfig',
    params,
  );
}
