export default {
  namespaced: true,
  state: {
    sessionId: '',
    message: {},
    isAllowCall: false,
    isTwoStepTransfer: {
      isSecond: false,
      isThird: false,
    },
    hangupBtnIndex: 0,
    callType: 0,
    agentIsCalling: false,
    isExchange: false,
    connId: '',
    timer: {
      isStart: false,
      showStatus: ''
    },
    readonly: false,
    isLogin: '',
    isReady: '',
    autoSummaryInfo: {},
    isHangup: true,
    isEstablished: false,
    addRecordInfo: {},
    screenCallId: '', // 同屏辅助需要，记录callId
    incomingCallStauts: false, // 控制头部电话图标显示
    telCodeList: [],
    incomingInfo: {},
    callOuterFlag: false,
    isCalled: false, // 区分呼入和呼出是否需要自动弹出总结框
    hasSummary: false,// 呼入弹框是否有做总结
    outboundData: {}, // 一键外呼返回数据
    workRouter: false, // 一键外呼返回数据
    inboundWorkRouter: false,
    disposableCall: {},
    noAnswerCallId: undefined, // inbound进线列表callId
    isOneKeyCall: false, // 是否是一键多呼
    typeOfCall: false, // 呼入呼出类型
    circuit: undefined, // 区分呼出的是拨号1还是拨号2
    autoCaseNumber: '', // 记录推荐模式自动拨号的caseNumebr，判断是否重复自动拨号
    isCallReady: false, // 度言是否为可拨打电话状态
    aiChatMessageVisible: false, // ai聊天对话框是否显示
    aiChatMessageMiniVisible: false, // ai聊天对话框缩小图标是否显示
    aiRouteNo: '', // ai转人工路由号
    aiCallVisible: false, // ai辅助弹窗显示
    moreCallCircuitScene: '',
    aiAutoSummarySwitch: false, // ai自动总结开关   false是人工总结弹总结框   true是ai小结不弹总结框
    aiPlayBtnVisible: false, // ai剧本按钮是否展示
  },
  mutations: {
    setSessionId(state: { sessionId: any; }, sessionId: any) {
      localStorage.setItem('ares_sessionId', sessionId);
      state.sessionId = sessionId;
    },
    setMessage(state: { message: any; }, message: any) {
      console.log('setMessage:::', message)
      console.log('setMessage:::', JSON.stringify(message))
      state.message = message;
    },
    setIsAllowCall(state, val) {
      state.isAllowCall = val;
    },
    setIsTwoStepTransfer(state, val) {
      state.isTwoStepTransfer = val;
    },
    setHangupBtnIndex(state, val) {
      state.hangupBtnIndex = val;
    },
    setCallType(state, val) {
      state.callType = val;
    },
    setAgentIsCalling(state: { agentIsCalling: boolean; }, val: boolean) {
      state.agentIsCalling = val;
    },
    setIsExchange(state: { isExchange: boolean; }, val: boolean) {
      state.isExchange = val;
    },
    setConnId(state: { connId: string; }, connId: string) {
      state.connId = connId;
    },
    setTimer(state: any, obj: any) {
      state.timer = obj;
    },
    setIsReadonly(state: { readonly: boolean; }, val: boolean) {
      state.readonly = val
    },
    setIsLogin(state, val) {
      state.isLogin = val;
    },
    setIsReady(state, val) {
      state.isReady = val;
    },
    setAutoSummaryInfo(state, val) {
      state.autoSummaryInfo = val;
    },
    setIsHangup(state, val) {
      state.isHangup = val;
    },
    setIsEstablished(state, val) {
      state.isEstablished = val;
    },
    setRecordInfo(state, val = {}) {
      state.addRecordInfo = val;
    },
    setScreenCallId(state, val = {}) {
      state.screenCallId = val;
    },
    setIncomingCall(state, val) {
      state.incomingCallStauts = false;
      setTimeout(() => {
        state.incomingCallStauts = val;
      }, 1000)
    },
    setTelCodeList(state, val) {
      state.telCodeList = val;
    },
    setIncomingInfo(state, val) {
      window.$logReport(`setIncomingInfo 时的数据 ${JSON.stringify(val)}`)
      state.incomingInfo = val;
    },
    setCallOuterFlag(state, val) {
      state.callOuterFlag = val;
    },
    setIsCalled(state, val) {
      state.isCalled = val;
    },
    setIsCallReady(state: { isCallReady: boolean; }, val: boolean) {
      state.isCallReady = val
    },
    setIsOneKeyCall(state, val) {
      state.isOneKeyCall = val;
    },
    setHasSummary(state, val) {
      state.hasSummary = val;
    },
    setDisposableCall(state, val) {
      state.disposableCall = val;
    },
    setNoAnswerCallId(state, val) {
      state.noAnswerCallId = val;
    },
    setTypeOfCall(state, val) {
      state.typeOfCall = val;
    },
    setAiChatMessageVisible(state, val) {
      state.aiChatMessageVisible = val
    },
    setAiChatMessageMiniVisible(state, val) {
      state.aiChatMessageMiniVisible = val;
    },
    setAiCallVisible(state, val) {
      state.aiCallVisible = val;
    },
    setAiRouteNo(state, val) {
      state.aiRouteNo = val;
    },
    resetSFState(state) {
      state.sessionId = "";
      state.message = {};
      state.isAllowCall = false;
      state.isTwoStepTransfer = {
        isSecond: false,
        isThird: false,
      };
      state.hangupBtnIndex = 0;
      state.agentIsCalling = false;
      state.connId = "";
      state.timer = {
        isStart: false,
        showStatus: ""
      };
      state.readonly = false;
      state.isLogin = "";
      state.isReady = "";
      state.autoSummaryInfo = {};
      state.isHangup = false;
      state.isEstablished = false;
      state.addRecordInfo = {};
      state.incomingCallStauts = false;
      state.telCodeList = [];
      state.incomingInfo = {};
      state.callOuterFlag = false;
      state.isCalled = false;
      state.hasSummary = false;
      state.typeOfCall = false;
      state.isCallReady = false;
      state.aiChatMessageVisible = false;
      state.aiChatMessageMiniVisible = false;
      state.aiRouteNo = '';
      state.aiCallVisible = false;
      state.aiAutoSummarySwitch = false;
      state.aiPlayBtnVisible = false;
    },
    setOutboundData(state, val) {
      window.$logReport(` setOutboundData 时的数据 ${JSON.stringify(val)}`)
      state.outboundData = val
    },
    setWorkRouter(state, val) {
      state.workRouter = val
    },
    setInboundWorkRouter(state, val) {
      state.inboundWorkRouter = val
    },
    setCircuit(state, val) {
      state.circuit = val
    },
    setAutoCaseNumber(state, val) {
      state.autoCaseNumber = val;
    },
    setMoreCallCircuitScene(state, val) {
      state.moreCallCircuitScene = val;
    },
    setAiAutoSummarySwitch(state, val) {
      state.aiAutoSummarySwitch = val;
    },
    setAiPlayBtnVisible(state, val) {
      state.aiPlayBtnVisible = val;
    }
  },
  getters: {
    // 正在通话 的联系人ID
    contId(state) {
      const outboundData = state.outboundData
      const { contId } = outboundData;
      if (contId !== undefined && contId !== '') {
        return Number.parseInt(contId)
      } else {
        return NaN
      }
    },
  },
  actions: {

  }
}
