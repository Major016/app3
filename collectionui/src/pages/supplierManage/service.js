import $http from '@lattebank/webadmin-http';

export const getSupplierDetails = (params) => {
  return $http.get('/collectionmeasure/fee/supplier/details', params);
};

export const getSupplier = (supplierCode) => {
  return $http.get(`/collectionmeasure/fee/supplier/${supplierCode}`);
};
