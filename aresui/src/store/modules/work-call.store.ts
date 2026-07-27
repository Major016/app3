export default {
  namespaced: true,
  state: {
    dialog: { workcall: false, workbench: false },
    dataSet: {},
    concurrency: 0,
    hideIcon: false, // header处图标 （判断工作台上一个、下一个）
    showClose: false, // 外呼电话列表关闭按钮
    isEnd: true, // 外呼任务是否结束
    isCall: false, // 是否通话中
    showBackIcon: true, // 是否显示返回按钮
    selectionRow: null, // 一键多呼面板高亮行
    circuitSceneSourceList: [],
    resetTelSummary:'', // 重置且刷新电话总结列表
  },
  mutations: {
    setDialogWorkcall(state, val) {
      state.dialog.workcall = val;
    },
    setDialogWorkbench(state, val) {
      state.dialog.workbench = val;
    },
    setDataSet(state, val) {
      state.dataSet = val
    },
    setConcurrency(state, val) {
      state.concurrency = val
    },
    setHideIcon(state, val) {
      state.hideIcon = val
    },
    showBackIcon(state, val) {
      state.showBackIcon = val
    },
    setShowClose(state, val) {
      state.showClose = val
    },
    setIsEnd(state, val) {
      state.isEnd = val
    },
    setIsCall(state, val) {
      state.isCall = val
    },
    setSelectionRow(state, val) {
      state.selectionRow = val
    },
    setCircuitSceneSourceList(state, val) {
      state.circuitSceneSourceList = val
    },
    setResetTelSummary(state, val) {
      state.resetTelSummary = val
    }
  },
  getters: {

  },
  actions: {

  }
}
