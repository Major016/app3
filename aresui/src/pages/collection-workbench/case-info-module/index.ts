import CaseInfoTab from "./case-info-tab.vue";
import UserInfoTab from "./user-info-tab.vue";
import AssociatedOrderTab from "./associated-order-tab.vue";
import AppDataTab from "./app-data-tab.vue";
import LawyerLetterTab from "./lawyer-letter-tab.vue";
import NoteTab from "./note-tab.vue";
import CreditTab from "./credit-tab.vue";
import Vue from "vue";
import CustomerTab from "./customer-tab.vue";
import PaymentTransactionTab from "~/pages/collection-workbench/flowing-module/payment-transaction-tab.vue";
import WorkOrderTab from "./workorder.vue";
import AddCharacteristics from "./add-characteristics.vue";
import UserInformTab from "./user-inform-tab/index.vue";
import RiskInfoTab from "./risk-info-tab/index.vue";
import StrengthenNotaryTab from "./strengthen-notary-tab/index.vue";


interface TabItem {
  name: string;
  label: string;
  id: number;
}

export const components = {
  StrengthenNotaryTab,
  RiskInfoTab,
  UserInformTab,
  CaseInfoTab,
  UserInfoTab,
  AssociatedOrderTab,
  PaymentTransactionTab,
  AppDataTab,
  LawyerLetterTab,
  NoteTab,
  CreditTab,
  CustomerTab,
  WorkOrderTab,
  AddCharacteristics
};

const vm = new Vue();
const type = vm.$common.getUrlParam("type");

let tabsRes: TabItem[] = [];
const controlResource = vm.$store.state.controlResource;
const hasAuth = tab =>
  (controlResource || []).findIndex(x => x.id === tab.id) > -1;

if (type === "OUTER") {
  tabsRes = [
    { name: "case-info-tab", label: "案件信息", id: 16001001, btnId: 234 },
    { name: "user-info-tab", label: "客户信息", id: 16001002, btnId: 236 },
    { name: "associated-order-tab", label: "关联订单", id: 16001003, btnId: 246 },
    { name: "add-characteristics", label: "客户画像", id: 160010010, btnId: 252 },
    { name: "payment-transaction-tab", label: "还款交易", id: 16001008, btnId: 254 },
    { name: "note-tab", label: "注记", id: 16001006, btnId: 264 },

    { name: "app-data-tab", label: "APP端数据", id: 16001004, btnId: 258 },
    { name: "lawyer-letter-tab", label: "电子律师函", id: 16001005, btnId: 260 },
    { name: "customer-tab", label: "客服小结", id: 16001009, btnId: 266 },
    { name: "workorder-tab", label: "历史工单", id: 25147001024, btnId: 270 },
    { name: "user-inform-tab", label: "影像资料", id: 25156001031, btnId: 278 },
    { name: "risk-info-tab", label: "风险调额记录", id: 25147001076, btnId: 289 },
    { name: "strengthen-notary-tab", label: "赋强公证", id: 251560010160, btnId: 293 }
  ].filter(hasAuth);
} else {
  tabsRes = [
    { name: "case-info-tab", label: "案件信息", id: 15001001, btnId: 234 },
    { name: "user-info-tab", label: "客户信息", id: 15001002, btnId: 236 },
    { name: "associated-order-tab", label: "关联订单", id: 15001003, btnId: 246 },
    { name: "add-characteristics", label: "客户画像", id: 150010010, btnId: 252 },
    { name: "payment-transaction-tab", label: "还款交易", id: 15001008, btnId: 254 },
    { name: "app-data-tab", label: "APP端数据", id: 15001004, btnId: 258 },
    { name: "lawyer-letter-tab", label: "电子律师函", id: 15001005, btnId: 260 },
    { name: "note-tab", label: "注记", id: 15001006, btnId: 264 },
    // { name: 'credit-tab', label: '客户画像', id: 15001007 },
    { name: "customer-tab", label: "客服小结", id: 15001009, btnId: 266 },
    { name: "workorder-tab", label: "历史工单", id: 25147001025, btnId: 270 },
    { name: "user-inform-tab", label: "影像资料", id: 25156001030, btnId: 278 },
    { name: "risk-info-tab", label: "风险调额记录", id: 25147001075, btnId: 289 },
    { name: "strengthen-notary-tab", label: "赋强公证", id: 251560010159, btnId: 293 }
  ].filter(hasAuth);
}
export const tabs = tabsRes;
