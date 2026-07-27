export default {
  namespaced: true,
  state: {
    caseBackDialog: false,
    customName: '',
    customTel: 0,
    routeQuery: {}, // 路由跳转携带参数
    backCaseInfo: {},
    backReadonly: false,
    backEstablished: false,
    backWorkRouter: false, // 一键外呼返回数据
    backInboundWorkRouter: false,
    backCaseType: '',
  },
  mutations: {
    setDialog(state, dialog: boolean) {
      state.caseBackDialog = dialog;
    },
    setName(state, name: string) {
      state.customName = name;
    },
    setTel(state, tel: number) {
      state.customTel = tel;
    },
    setRoute(state, ROUTE: object) {
      state.routeQuery = { ...ROUTE };
    },
    setBackCaseInfo(state, info: object) {
      state.backCaseInfo = { ...info };
    },
    setBackReadonly(state, readonly: boolean) {
      state.readonly = readonly;
    },
    setBackEstablished(state, estable: boolean) {
      state.backEstablished = estable;
    },
    setBackWorkRouter(state, workRouter: boolean) {
      state.backWorkRouter = workRouter;
    },
    setBackInboundWorkRouter(state, inbound: boolean) {
      state.backInboundWorkRouter = inbound;
    },
    setBackCaseType(state, caseType: string) {
      state.backCaseType = caseType;
    },
  },
  actions: {
    showCase({ commit }, { row, name, query, path }) {
      commit("setDialog", true);
      commit("setName", name);
      commit("setTel", typeof row === 'object' ? row.contValue : row);
      commit("setRoute", query);
    },
    closeCase({ commit }) {
      commit("setDialog", false);
      commit("setName", '');
      commit("setTel", '');
      commit("setRoute", {});
    },
    // 设置工作台状态
    setWorkState({ commit }, { info, readonly, estable, workRouter, inbound, caseType }) {
      commit("setBackCaseInfo", info);
      commit("setBackReadonly", readonly);
      commit("setBackEstablished", estable);
      commit("setBackWorkRouter", workRouter);
      commit("setBackInboundWorkRouter", inbound);
      commit("setBackCaseType", caseType);
    },
  }
};
  