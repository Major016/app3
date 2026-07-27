import TeleFlowingTab from "./tele-flowing-tab.vue";
import ActionFlowingTab from "./action-flowing-tab.vue";
import TransferFlowingTab from "./transfer-flowing-tab.vue";
import StopFlowingTab from "./stop-flowing-tab.vue";
import MessageFlowingTab from "./message-flowing-tab/index.vue";
import CollectionTab from "./collection-tab/index.vue";
import PaymentTransactionTab from "./payment-transaction-tab.vue";
import Vue from "vue";

export const componentsFlowing = {
  TeleFlowingTab,
  ActionFlowingTab,
  TransferFlowingTab,
  PaymentTransactionTab,
  StopFlowingTab,
  MessageFlowingTab,
  CollectionTab,
};

const vm = new Vue();
const type = vm.$common.getUrlParam("type");

const controlResource = vm.$store.state.controlResource;

const hasAuth = (tab) =>
  (controlResource || []).findIndex((x) => {
    return x.id === tab.id;
  }) > -1;

  const tabsRes: any = [
  { name: "mediation-tele-flowing-tab", label: "电话总结", id: 1014, btnId: 328 },
  { name: "mediation-action-flowing-tab", label: "行动流水", id: 1015, btnId: 334 },
  { name: "mediation-transfer-flowing-tab", label: "流转流水", id: 1016, btnId: 338 },
  { name: "mediation-stop-flowing-tab", label: "停调流水", id: 1017, btnId: 342 },
  { name: "mediation-message-flowing-tab", label: "短信流水", id: 1020, btnId: 346 },
  { name: "collection-tab", label: "催收记录", id: 1021, btnId: 346 },
].filter(hasAuth);

export const tabsFlowing = tabsRes;
