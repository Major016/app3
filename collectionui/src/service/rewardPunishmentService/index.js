import $http from '@lattebank/webadmin-http';

export function queryConstantConfig(params) {
  return $http.get(
    '/collectionmeasure/constantConfig/queryConstantConfig',
    params,
  );
}
