import CustInfo from './cust-info.vue';
import ProductInfo from './product-info.vue';
import ApplyDatumInfo from './apply-datum-info.vue';
import CreditReport from './credit-report.vue';
import PublicDebtInfo from './public-debt-info.vue';
import FixInfo from './fix-info.vue';
import CaseInfo from './case-info.vue';
import AnnexInfo from './annex-info.vue';
import RepaymentPlan from './repayment-plan.vue';
import EssentialInformation from './essential-information.vue'
import EntityInformation from './entity-information.vue'
import OverdueInformation from './overdue-information.vue'
import RepaymentInformation from './repayment-information.vue'
/**
 * 组件
 */
export const components = {
  CustInfo,
  ProductInfo,
  ApplyDatumInfo,
  CreditReport,
  PublicDebtInfo,
  FixInfo,
  CaseInfo,
  AnnexInfo,
  RepaymentPlan,
  EssentialInformation,
  EntityInformation,
  OverdueInformation,
  RepaymentInformation

}

/**
 * 案件信息业务组合
 */
export const tabs = [
  { name: 'essential-information', label: '账户基本信息' },
  { name: 'overdue-information', label: '账户逾期信息' },
  { name: 'entity-information', label: '实体信息' },
  { name: 'repayment-information', label: '还款信息' },
  // { name: "public-debt-info", label: "共债信息" },
  // { name: "fix-info", label: "修复信息" },
  // { name: "annex-info", label: "附件信息" },
  // { name: "cust-info", label: "客户信息" },
  // { name: "case-info", label: "案件信息" },
  // { name: "repayment-plan", label: "还款计划" },
  // { name: "product-info", label: "产品信息" },
  // { name: "pay-info", label: "还款明细" },
  // { name: "apply-datum-info", label: "申请材料信息" },
  // { name: "credit-report", label: "征信报告" },
  // { name: "annex-info", label: "附件信息" },
]
