import HistoryTeleFlowingTab from './tele-flowing-tab.vue';
import HistorysPushDown from './history-push-down.vue';
import HistoryOutresource from './history-outresource.vue';
import HistoryAIFlowingTab from './AI-flowing-tab.vue'
import Vue from "vue";

export const componentsFlowing = {
  HistoryTeleFlowingTab,
  HistorysPushDown,
  HistoryOutresource,
  HistoryAIFlowingTab
}

const vm = new Vue();
const type = vm.$common.getUrlParam("type");

let tabsRes: any = [];

tabsRes = [
  { name: 'history-tele-flowing-tab', label: '电话码流水' },
  { name: 'historys-push-down', label: 'AMQ催收记录' },
  { name: 'history-outresource', label: '历史委外' },
  { name: 'history-AI-flowing-tab', label: 'AI催记' },
]

export const tabsFlowing = tabsRes
