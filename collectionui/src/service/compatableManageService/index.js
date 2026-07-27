import $http from '@lattebank/webadmin-http';

export function comparisonList(params) {
  return $http.get('/collectionmeasure/comparison/list', params);
}

export function comparisonAdd(params) {
  return $http.post('/collectionmeasure/comparison/add', params);
}

export function comparisonDetail(params) {
  return $http.get('/collectionmeasure/comparison/detail', params);
}

export function comparisonDelete(params) {
  return $http.get('/collectionmeasure/comparison/delete', params);
}

export function comparisonEdit(params) {
  return $http.post('/collectionmeasure/comparison/update', params);
}

// 获取业务线（tenantCode）选项
export function getTenantCodeOptions() {
  return $http.get('/collectionmeasure/badge/configure/get/user/tenantCode');
}
