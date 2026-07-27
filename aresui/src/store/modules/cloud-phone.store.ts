export default {
  namespaced: true,
  state: {
    cloudPhoneUser: ""
  },
  mutations: {
    setCloudPhoneUser(state, val) {
      state.cloudPhoneUser = val ? val.toString() : "";
    }
  },
  getters: {},
  actions: {}
};
