const createDataInfoExcelService = () => import("~/services/dataimp-service/data-import-excel-info.service")
export default {
  namespaced: true,
  state: {
    caseAllotOrg: null, // 案件分配机构列表
    clientList: [], // 委托方列表
    batchList: [], // 批次号列表
    caseAllotUser: [], //案件分配用户Id
  },
  getters: {},
  mutations: {
    // 更新批次号列表
    updateBatchList(state, data) {
      state.batchList = data
    }
    // 案件分配机构列表
    // updateCaseAllotOrg(state, data) {
    //   state.caseAllotOrg = data
    // },
    // 案件分配用户Id
    // updateCaseAllotUser(state, data) {
    //   state.caseAllotUser = data
    // }
  },
  actions: {
    /**
     * 获取批次号列表
     */
    async getBatchList({ state, commit }) {
      try {
        const { DataImportExcelInfoService = { getInstance: () => {} } } = await createDataInfoExcelService()
        const instance = DataImportExcelInfoService.getInstance();
        if (instance && instance.getAllBatchNumbers) {
          instance.getAllBatchNumbers().subscribe(data => {
            commit("updateBatchList", data)
          });
        }
      } catch(err) {
        console.log(err);
      }
    }
  }


}
