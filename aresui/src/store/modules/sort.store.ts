export default {
  namespaced: true,
  state: {
    // multiSort、filterTab 设置为 [] 可避开永久化存储，用法依旧同 {}
    multiSort: [], // 单字段、多字段排序
    recommendField: [], // 推荐排序
    filterTab: [], // 筛选 tab 排序
  },
  mutations: {
    setMultiSort(state, { path, sort }) {
      state.multiSort[path] = sort
    },
    resetMultiSort(state) {
      state.multiSort = []
    },
    setRecommend(state, field) {
      state.recommendField = field
    },
    resetRecommend(state) {
      state.recommendField = []
    },
    setFilterTab(state, { path, filedName, filedVal }) {
      state.filterTab[path] = { [filedName]: filedVal }
    },
    setSingleFilterTab(state, path) {
      if (state.filterTab[path]) state.filterTab[path] = {}
    },
    resetFilterTab(state) {
      state.filterTab = []
    },
  },
  actions: {}
};
  