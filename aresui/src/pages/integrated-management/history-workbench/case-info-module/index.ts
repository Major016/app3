import Vue from "vue";
import HistoryCaseInfoTab from "./case-info-tab.vue";
// import UserInfoTab from './user-info-tab.vue';
import HistoryAssociatedOrderTab from "./associated-order-tab.vue";
import HistoryAppDataTab from "./app-data-tab.vue";
import HistoryLawyerLetterTab from "./lawyer-letter-tab.vue";
import HistoryNoteTab from "./note-tab.vue";
// import CreditTab from './credit-tab.vue';
// import Vue from "vue";
// import CustomerTab from './customer-tab.vue';
import HistoryPaymentTransactionTab from "./payment-transaction-tab.vue";

interface TabItem {
  name: string;
  label: string;
  id?: number;
}

export const components = {
  HistoryCaseInfoTab,
  HistoryAssociatedOrderTab,
  HistoryPaymentTransactionTab,
  HistoryAppDataTab,
  HistoryLawyerLetterTab,
  HistoryNoteTab,
};

const vm = new Vue();

const tabsRes: TabItem[] = [
  { name: "history-case-info-tab", label: "案件信息" },
  { name: "history-associated-order-tab", label: "关联订单" },
  { name: "history-payment-transaction-tab", label: "还款交易" },
  { name: "history-app-data-tab", label: "APP端数据" },
  { name: "history-lawyer-letter-tab", label: "电子律师函" },
];

let authTabsRes: TabItem[] = [];

const controlResource = vm.$store.state.controlResource;
const hasAuth = (tab) =>
  (controlResource || []).findIndex((x) => x.id === tab.id) > -1;

authTabsRes = [
  { name: "history-note-tab", label: "注记", id: 15001006 },
  { name: "risk-info-tab", label: "风险调额记录", id: 25147001075 },
].filter(hasAuth);

authTabsRes.map((item) => tabsRes.push(item));

export const tabs = tabsRes;
