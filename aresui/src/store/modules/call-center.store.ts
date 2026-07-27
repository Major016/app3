export default {
  namespaced: true,
  state: {
    loginStatus: false,
    callNumber: "",
    callId: "",
    fileName: "",
    isHangUp: false
  },
  mutations: {
    updateLogin(state, status: boolean) {
      state.loginStatus = status;
    },
    updateCallNumber(state, callNum: string) {
      state.callNumber = callNum;
    },
    updateCallId(state, callId: string) {
      state.callId = callId;
    },
    updateCallFileName(state, fileName: string) {
      state.fileName = fileName;
    },
    updateIsHangUp(state, flag) {
      state.isHangUp = flag;
    }
  },
  actions: {
    reSet({ commit }) {
      commit("updateLogin", false);
      commit("updateCallNumber", "");
      commit("updateCallId", "");
      commit("updateCallFileName", "");
      commit("updateIsHangUp", false);
    },
    finished({ commit }) {
      commit("updateCallNumber", "");
      // commit("updateCallId", "");
      commit("updateCallFileName", "");
    }
  }
};
