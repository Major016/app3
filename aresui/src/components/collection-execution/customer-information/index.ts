
import CustomerDetails from './customer-details.vue'
import BasicInformationCustomers from './basic-information-customers.vue'
import BasicInformationCompany from './basic-information-company.vue'
import CompanyDetails from './company-details.vue'
export const components = {
  CustomerDetails,
  BasicInformationCustomers,
  BasicInformationCompany,
  CompanyDetails
}

export const tabs = [
  {
    label: '客户基本信息',
    name: "basic-information-customers",
    type: 'PERSONAL'
  },
  {
    label: '客户详细信息',
    name: "customer-details",
    type: 'PERSONAL'

  },
  {
    label: '企业基本信息',
    name: "basic-information-company",
    type: 'ENTERPRISE'
  },
  {
    label: '企业详细信息',
    name: "company-details",
    type: 'ENTERPRISE'
  },
]

