export default {
  namespaced: true,
  state: {
    nextCaseInfo: {},
    caseInfo: {},
    caseEventType: '',
    enterRoute: '', // 工作台的入口路径，保证返回的准确性
    specialSceneType: '',
    isSpeicalCase: false , // 特殊敏感案件
    callEventType: '',
  },
  mutations: {
    /**
     * 上一个案件、下一个案件信息维护
     * @param state
     * @param val
     */
    setBaseCaseInfo(state, val) {
      state.nextCaseInfo = val;
    },
    setCaseInfo(state, val) {
      state.caseInfo = val
    },
    setCaseEventType(state, val) {
      state.caseEventType = val
    },
    setEnterRoute(state, val) {
      state.enterRoute = val
    },
    setSpecialSceneType(state, val) {
      state.specialSceneType = val
    },
    setIsSpeicalCase(state, val) {
      state.isSpeicalCase = val
    },
    setCallEventType(state, val) {
      state.callEventType = val
    },
  },
  getters: {

  },
  actions: {

  }
}
