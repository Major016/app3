import $http from '@lattebank/webadmin-http';

export function finalStatement(params) {
  return $http.get(`/collectionmeasure/fee/finalStatement/${params.code}`);
}
