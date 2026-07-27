import $http from '@lattebank/webadmin-http';

export function uploadAttachment(params) {
  return $http.post('/collectionmeasure/fee/uploadAttachment', params);
}
