const createReminderMessageService = () => import("~/services/common-service/reminder-message.service");
import { ReminderMessageType } from "~/utils/reminder.service";

// let nextTick = Promise.resolve();

export default {
  namespaced: true,
  state: {
    unReadCount: 0,
    legalUnReadCount: 0, // 法务未读消息数量
    taskList: [],
    messageBoxVisible: false,
    messageLegalBoxVisible: false,
    breadCrumbPathList: [], // 面包屑层级
    isMessageShow: false,
    systemNoticeData: [], // 系统通知
    taskNoticeData: 0, // 任务通知
    businessNoticeData: 0, // 业务通知
    businessNoticeList: [], // 业务通知 —— 最近5条数据
    aiDotVisible: false, // ai辅助红点
    paymenDeductionDialog: { // 人工扣款面板弹窗
      visible:false
    },
    workbenchPayment:{

    }
  },
  mutations: {
    updateWorkbenchPayment(state, value) {
      state.workbenchPayment = value;
    },
    updatePaymenDeductionDialog(state, value) {
      state.paymenDeductionDialog = value;
    },

    updateMessageBoxVisible(state, visible) {
      state.messageBoxVisible = visible;
    },

    updateLegalMessageBoxVisible(state, visible) {
      state.messageLegalBoxVisible = visible;
    },

    updateTaskList(state, list) {
      state.taskList = list;
    },
    updatedIsMessageShow(state, visible) {
      state.isMessageShow = visible;
    },
    /**
     * 更新未读消息数
     * @param state
     * @param count
     */
    updateUnReadCount(state, count) {
      state.unReadCount = count;
    },

    updateLegalUnReadCount(state, count) {
      state.legalUnReadCount = count;
    },

    getBreadcrumbPathList(state, matchedRouter) {
      console.log("bread", matchedRouter);
    },

    updateSystemNoticeData(state, data) {
      state.systemNoticeData = data;
    },

    updateTaskNoticeData(state, data) {
      state.taskNoticeData = data;
    },

    updatebBusinessNoticeData(state, data) {
      state.businessNoticeData = data;
    },

    updateAiDotVisible(state, val) {
      state.aiDotVisible = val;
    },

    /**
     * 更新最近五条通知
     */
    updatebBusinessNoticeList(state: any, data: any = []) {
      state.businessNoticeList = data
    },

    resetWorkspaceState(state) {
      state.systemNoticeData = []; // 系统通知
      state.taskNoticeData = 0; // 任务通知
      state.businessNoticeData = 0; // 业务通知
      state.businessNoticeList = []; // 业务通知 —— 最近5条数据
      state.aiDotVisible = false; // ai辅助红点
    }
  },
  actions: {
    /**
     * 查询未读消息树
     */
    async updateUnReadCount({ commit, rootState }) {
      try {
        const { ReminderMessageService = { getInstance: () => { } } } = await createReminderMessageService();
        const instance = ReminderMessageService.getInstance();
        if (rootState.userToken && instance && instance.getUnReadCount) {
          instance
            .getUnReadCount()
            .subscribe(count => commit("updateUnReadCount", count));
          commit("updateUnReadCount", 0);
        }
      } catch (err) {
        console.log(err);
      }
    },

    async updateLegalUnReadCount({ commit, rootState }) {
      try {
        const { ReminderMessageService = { getInstance: () => { } } } = await createReminderMessageService();
        const instance = ReminderMessageService.getInstance();
        if (rootState.userToken && instance && instance.getUnReadCount) {
          instance
            .getUnReadCount(ReminderMessageType.LegalTaskMessage)
            .subscribe(count => commit("updateLegalUnReadCount", count));
          commit("updateLegalUnReadCount", 0);
        }
      } catch (err) {
        console.log(err);
      }
    }
  }
};
