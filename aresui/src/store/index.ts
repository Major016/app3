import Vue from "vue";
import Vuex from "vuex";
import state from "./state";
import mutations from "./mutations";
import actions from "./actions";
import getters from "./getters";
import createPersistedState from "vuex-persistedstate";

// 引入模块
import Workspace from "./modules/workspace.store";
import MessageCollection from "./modules/message-collection.store";
import SystemManage from "./modules/system-manage.store";
import CaseManage from "./modules/case-manage.store";
import CaseAllot from "./modules/case-allot.store";
import CollectionExecution from "./modules/collection-execution.store";
import CallCenter from "./modules/call-center.store";
import CollectionWorkbench from "./modules/collection-workbench.store";
import MediationWorkbench from "./modules/mediation-workbench.store";
import Softphone from "./modules/softphone.store";
import WorkCall from "./modules/work-call.store";
import CaseBack from "./modules/case-back.store";
import Sort from "./modules/sort.store";
import CloudPhone from "./modules/cloud-phone.store";

Vue.use(Vuex);

const filterList = ["ready", "layout"];

const store = new Vuex.Store({
  // 子模块
  modules: {
    workspace: Workspace,
    "message-collection": MessageCollection,
    "system-manage": SystemManage,
    "case-manage": CaseManage,
    "case-allot": CaseAllot,
    "collection-execution": CollectionExecution,
    "call-center": CallCenter,
    "collection-workbench": CollectionWorkbench,
    "mediation-workbench": MediationWorkbench,
    "softphone": Softphone,
    "workCall": WorkCall,
    "case-back": CaseBack,
    "sort": Sort,
    "cloudPhone": CloudPhone
  },
  state,
  getters,
  mutations,
  actions,
  plugins: [
    // 持久化存储插件
    createPersistedState({
      key: "vuex",
      reducer: (state, paths) => {
        return { ...state, ready: false, layout: "default" };
      },
      storage: sessionStorage,
      filter: ({ type, payload }) => {
        return !filterList.includes(type);
      }
    })
  ]
});

export default store;
