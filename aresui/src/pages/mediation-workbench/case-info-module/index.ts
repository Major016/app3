import CaseInfoTab from "./case-info-tab.vue";
import UserInfoTab from "./user-info-tab.vue";
import AssociatedOrderTab from "./associated-order-tab.vue";
import NoteTab from "./note-tab.vue";
import AddCharacteristics from "./add-characteristics.vue";
import Vue from "vue";
import PaymentTransactionTab from "./payment-transaction-tab.vue";
import RelatedCasesTab from "./related-cases-tab.vue";


interface TabItem {
  name: string;
  label: string;
  id: number;
}

export const components = {
  CaseInfoTab,
  UserInfoTab,
  AssociatedOrderTab,
  PaymentTransactionTab,
  NoteTab,
  AddCharacteristics,
  RelatedCasesTab,
};

const vm = new Vue();
const type = vm.$common.getUrlParam("type");

const controlResource = vm.$store.state.controlResource;
const hasAuth = tab =>
  (controlResource || []).findIndex(x => x.id === tab.id) > -1;

 const tabsRes: TabItem[] = [
  { name: "mediation-case-info-tab", label: "案件信息", id: 1006, btnId: 234 },
  { name: "mediation-user-info-tab", label: "客户信息", id: 1007, btnId: 236 },
  { name: "mediation-associated-order-tab", label: "关联订单", id: 1008, btnId: 246 },
  { name: "mediation-add-characteristics", label: "客户画像", id: 1009, btnId: 252 },
  { name: "mediation-payment-transaction-tab", label: "还款交易", id: 1010, btnId: 254 },
  { name: "mediation-note-tab", label: "注记", id: 1011, btnId: 264 },
  { name: "mediation-related-cases-tab", label: "关联案件", id: 1012, btnId: 293 }
].filter(hasAuth);
export const tabs = tabsRes;
