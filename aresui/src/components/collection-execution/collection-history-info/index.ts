import TelephoneActionHistory from "./telephone-action-history.vue";
import ApplyHistory from "./apply-history.vue";
import CirculationHistory from "./circulation-history.vue";
import RecordHistory from "./record-history.vue";
import VisitActionHistory from "./visit-action-history.vue";
import LegalUrgeHistory from "./legal-urge-history.vue";
import OutgoingWarehousingHistory from "./outgoing-warehousing-history.vue";
import VisitAnnex from "./visit-annex.vue";
import RepayRecords from "./repay-records.vue";
import TeleWater from "./tele-water.vue";
import FollowUpRecord from './follow-up-record.vue'
import CaseHistory from './case-history.vue'
import LightChannelSendingRecord from './light-channel-sending-record.vue'
import ShortMessageHistory from './short-message-history.vue'
import MailHistory from './mail-history.vue'
import AppHistory from './app-history.vue'
import WechatHistory from './wechat-history.vue'
/**
 * 组件
 */
export const components = {
  TelephoneActionHistory,
  ApplyHistory,
  CirculationHistory,
  RecordHistory,
  VisitActionHistory,
  // VisitAnnex,
  RepayRecords,
  TeleWater,
  LegalUrgeHistory,
  OutgoingWarehousingHistory,
  FollowUpRecord,
  CaseHistory,
  LightChannelSendingRecord,
  ShortMessageHistory,
  MailHistory,
  AppHistory,
  WechatHistory
};

/**
 * 历史纪录业务组合
 */
export const tabs = [
  // {
  //   label: '电催总结记录',
  //   name: "tele-water"
  // },
  // {
  //   label: "电催行动记录",
  //   name: "telephone-action-history"
  // },
  // {
  //   label: "外访行动记录",
  //   name: "visit-action-history"
  // },
  // {
  //   label: "法务行动记录",
  //   name: "legal-urge-history"
  // },
  // {
  //   label: "流转记录",
  //   name: "circulation-history"
  // },
  // {
  //   label: "通话记录",
  //   name: "record-history"
  // },
  // {
  //   label: "申请记录",
  //   name: "apply-history"
  // },
  // {
  //   label: "出入库记录",
  //   name: "outgoing-warehousing-history"
  // },
  // {
  //   label: "回款记录",
  //   name: "repay-records"
  // },
  {
    label: "跟进记录",
    name: "follow-up-record"
  },
  {
    label: "案件历史轨迹",
    name: "case-history"
  },
  {
    label: "审批记录",
    name: "apply-history"
  },
  // {
  //   label: "轻渠道发送记录",
  //   name: "light-channel-sending-record"
  // },
  {
    label: "短信记录",
    name: "short-message-history"
  },
  // {
  //   label: "邮件记录",
  //   name: "mail-history"
  // },
  // {
  //   label: "APP记录",
  //   name: "app-history"
  // },
  // {
  //   label: "微信记录",
  //   name: "wechat-history"
  // },
]
