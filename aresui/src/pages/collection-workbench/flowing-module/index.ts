import TeleFlowingTab from "./tele-flowing-tab.vue";
import ActionFlowingTab from "./action-flowing-tab.vue";
import TransferFlowingTab from "./transfer-flowing-tab.vue";
import StopFlowingTab from "./stop-flowing-tab.vue";
import MessageFlowingTab from "./message-flowing-tab/index.vue";
import HistoryPushDown from "./history-push-down.vue";
import PaymentTransactionTab from "./payment-transaction-tab.vue";
import AIFlowingTab from "./AI-flowing-tab.vue";
import MediationTab from "./mediation-tab/index.vue";
import Vue from "vue";

export const componentsFlowing = {
  TeleFlowingTab,
  ActionFlowingTab,
  TransferFlowingTab,
  PaymentTransactionTab,
  StopFlowingTab,
  MessageFlowingTab,
  HistoryPushDown,
  AIFlowingTab,
  MediationTab
};

const vm = new Vue();
const type = vm.$common.getUrlParam("type");

let tabsRes: any = [];
const controlResource = vm.$store.state.controlResource;

const hasAuth = (tab) =>
  (controlResource || []).findIndex((x) => {
    if (tab.label === "短信流水" && type === "OUTER") {
      return [16004007, 2023030803, 251560010286, 251560010324].includes(x.id)
    } else if (tab.label !== "短信流水") {
      return x.id === tab.id;
    } else {
      return [2023030801, 15004007, 251560010285, 251560010325].includes(x.id)
    }
  }) > -1;

if (type === "OUTER") {
  tabsRes = [
    { name: "tele-flowing-tab", label: "电话总结", id: 16004001, btnId: 328 },
    { name: "action-flowing-tab", label: "行动流水", id: 16004003, btnId: 334 },
    { name: "transfer-flowing-tab", label: "流转流水", id: 16004005, btnId: 338 },
    { name: "stop-flowing-tab", label: "停催流水", id: 16004006, btnId: 342 },
    { name: "message-flowing-tab", label: "短信流水", btnId: 346 },
    { name: "history-push-down", label: "AMQ催收记录", id: 16004008, btnId: 355 },
    { name: "AI-flowing-tab", label: "渠道催记", id: 16004009, btnId: 360 },
    { name: "mediation-tab", label: "调解记录", id: 1033, btnId: 360 },
  ].filter(hasAuth);
} else {
  tabsRes = [
    { name: "tele-flowing-tab", label: "电话总结", id: 15004001, btnId: 328 },
    { name: "action-flowing-tab", label: "行动流水", id: 15004003, btnId: 334 },
    { name: "transfer-flowing-tab", label: "流转流水", id: 15004005, btnId: 338 },
    { name: "stop-flowing-tab", label: "停催流水", id: 15004006, btnId: 342 },
    { name: "message-flowing-tab", label: "短信流水", btnId: 346 },
    { name: "history-push-down", label: "AMQ催收记录", id: 15004008, btnId: 355 },
    { name: "AI-flowing-tab", label: "渠道催记", id: 15004009, btnId: 360 },
    { name: "mediation-tab", label: "调解记录", id: 1028, btnId: 360 },
  ].filter(hasAuth);
}

export const tabsFlowing = tabsRes;
