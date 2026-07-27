import SvgIcon from '~/components/common/svg-icon.vue'
import LabelItem from '~/components/common/label-item.vue'
import CommonTitle from '~/components/common/common-title.vue'
import LabelContainer from '~/components/common/label-container.vue'
import DataBox from '~/components/common/data-box.vue'
import DataForm from "~/components/common/data-form.vue"

import StrengthenNotaryTab from "~/pages/collection-workbench/case-info-module/strengthen-notary-tab/index.vue";
import RiskInfoTab from "~/pages/collection-workbench/case-info-module/risk-info-tab/index.vue";
import UserInformTab from "~/pages/collection-workbench/case-info-module/user-inform-tab/index.vue";
import CaseInfoTab from "~/pages/collection-workbench/case-info-module/case-info-tab.vue"
import UserInfoTab from '~/pages/collection-workbench/case-info-module/user-info-tab.vue';
import AssociatedOrderTab from '~/pages/collection-workbench/case-info-module/associated-order-tab.vue';
import AppDataTab from '~/pages/collection-workbench/case-info-module/app-data-tab.vue';
import LawyerLetterTab from '~/pages/collection-workbench/case-info-module/lawyer-letter-tab.vue';
import NoteTab from '~/pages/collection-workbench/case-info-module/note-tab.vue';
import CustomerTab from '~/pages/collection-workbench/case-info-module/customer-tab.vue';
import CreditTab from '~/pages/collection-workbench/case-info-module/credit-tab.vue';
import PaymentTransactionTab from '~/pages/collection-workbench/flowing-module/payment-transaction-tab.vue'
import WorkOrderTab from '~/pages/collection-workbench/case-info-module/workorder.vue'

import TeleFlowingTab from "~/pages/collection-workbench/flowing-module/tele-flowing-tab.vue";
import ActionFlowingTab from "~/pages/collection-workbench/flowing-module/action-flowing-tab.vue";
import TransferFlowingTab from "~/pages/collection-workbench/flowing-module/transfer-flowing-tab.vue";
import StopFlowingTab from "~/pages/collection-workbench/flowing-module/stop-flowing-tab.vue";
import MessageFlowingTab from "~/pages/collection-workbench/flowing-module/message-flowing-tab/index.vue";
import collectionTab from "~/pages/mediation-workbench/flowing-module/collection-tab/index.vue";
import AIFlowingTab from "~/pages/collection-workbench/flowing-module/AI-flowing-tab.vue";
import MediationTab from "~/pages/collection-workbench/flowing-module/mediation-tab/index.vue";
import HistoryPushDown from "~/pages/collection-workbench/flowing-module/history-push-down.vue";

import HistoryCaseInfoTab from "~/pages/integrated-management/history-workbench/case-info-module/case-info-tab.vue"
import HistoryAssociatedOrderTab from "~/pages/integrated-management/history-workbench/case-info-module/associated-order-tab.vue"
import HistoryPaymentTransactionTab from '~/pages/integrated-management/history-workbench/case-info-module/payment-transaction-tab.vue'
import HistoryAppDataTab from '~/pages/integrated-management/history-workbench/case-info-module/app-data-tab.vue'
import HistoryLawyerLetterTab from '~/pages/integrated-management/history-workbench/case-info-module/lawyer-letter-tab.vue'
import HistoryNoteTab from '~/pages/integrated-management/history-workbench/case-info-module/note-tab.vue'

import HistoryTeleFlowingTab from '~/pages/integrated-management/history-workbench/flowing-module/tele-flowing-tab.vue'
import HistorysPushDown from '~/pages/integrated-management/history-workbench/flowing-module/history-push-down.vue'
import HistoryOutresource from '~/pages/integrated-management/history-workbench/flowing-module/history-outresource.vue'
import HistoryAIFlowingTab from '~/pages/integrated-management/history-workbench/flowing-module/AI-flowing-tab.vue'

import AddCharacteristics from '~/pages/collection-workbench/case-info-module/add-characteristics.vue'

/**
 * 调解工作台
 */
import MediationAddCharacteristics from '~/pages/mediation-workbench/case-info-module/add-characteristics.vue'
import MediationCaseInfoTab from "~/pages/mediation-workbench/case-info-module/case-info-tab.vue"
import MediationUserInfoTab from '~/pages/mediation-workbench/case-info-module/user-info-tab.vue';
import MediationAssociatedOrderTab from '~/pages/mediation-workbench/case-info-module/associated-order-tab.vue';
import MediationNoteTab from '~/pages/mediation-workbench/case-info-module/note-tab.vue';
import MediationPaymentTransactionTab from '~/pages/mediation-workbench/flowing-module/payment-transaction-tab.vue'
import MediationRelatedCasesTab from '~/pages/mediation-workbench/case-info-module/related-cases-tab.vue'


import MediationTeleFlowingTab from "~/pages/mediation-workbench/flowing-module/tele-flowing-tab.vue";
import MediationTransferFlowingTab from "~/pages/mediation-workbench/flowing-module/transfer-flowing-tab.vue";
import MediationActionFlowingTab from "~/pages/mediation-workbench/flowing-module/action-flowing-tab.vue";
import MediationStopFlowingTab from "~/pages/mediation-workbench/flowing-module/stop-flowing-tab.vue";
import MediationMessageFlowingTab from "~/pages/mediation-workbench/flowing-module/message-flowing-tab/index.vue";
/**
 * 注册全局自定义组件
 */
export const registerComponent = Vue => {
  Vue.component('svg-icon', SvgIcon)
  Vue.component('label-item', LabelItem)
  Vue.component('label-container', LabelContainer)

  Vue.component('data-box', DataBox)
  Vue.component('data-form', DataForm)
  Vue.component('common-title', CommonTitle)

  Vue.component('case-info-tab', CaseInfoTab)
  Vue.component('user-info-tab', UserInfoTab)
  Vue.component('associated-order-tab', AssociatedOrderTab)
  Vue.component('add-characteristics', AddCharacteristics)
  Vue.component('app-data-tab', AppDataTab)
  Vue.component('lawyer-letter-tab', LawyerLetterTab)
  Vue.component('note-tab', NoteTab)
  Vue.component('customer-tab', CustomerTab)
  Vue.component('risk-info-tab', RiskInfoTab)
  Vue.component('strengthen-notary-tab', StrengthenNotaryTab)
  Vue.component('user-inform-tab', UserInformTab)
  Vue.component('credit-tab', CreditTab)
  Vue.component('payment-transaction-tab', PaymentTransactionTab)
  Vue.component('workorder-tab', WorkOrderTab)

  Vue.component('mediation-case-info-tab', MediationCaseInfoTab)
  Vue.component('mediation-user-info-tab', MediationUserInfoTab)
  Vue.component('mediation-associated-order-tab', MediationAssociatedOrderTab)
  Vue.component('mediation-add-characteristics',  MediationAddCharacteristics)
  Vue.component('mediation-note-tab', MediationNoteTab)
  Vue.component('mediation-payment-transaction-tab', MediationPaymentTransactionTab)
  Vue.component('mediation-related-cases-tab', MediationRelatedCasesTab)
  Vue.component('mediation-tele-flowing-tab', MediationTeleFlowingTab)
  Vue.component('mediation-transfer-flowing-tab', MediationTransferFlowingTab)
  Vue.component('mediation-action-flowing-tab', MediationActionFlowingTab)
  Vue.component('mediation-stop-flowing-tab', MediationStopFlowingTab)
  Vue.component('mediation-message-flowing-tab', MediationMessageFlowingTab)

  Vue.component('tele-flowing-tab', TeleFlowingTab)
  Vue.component('action-flowing-tab', ActionFlowingTab)
  Vue.component('transfer-flowing-tab', TransferFlowingTab)
  Vue.component('stop-flowing-tab', StopFlowingTab)
  Vue.component('message-flowing-tab', MessageFlowingTab)
  Vue.component('collection-tab', collectionTab)
  Vue.component('AI-flowing-tab', AIFlowingTab)
  Vue.component('mediation-tab', MediationTab)
  Vue.component('history-push-down', HistoryPushDown)

  Vue.component('history-case-info-tab', HistoryCaseInfoTab)
  Vue.component('history-associated-order-tab', HistoryAssociatedOrderTab)
  Vue.component('history-payment-transaction-tab', HistoryPaymentTransactionTab)
  Vue.component('history-app-data-tab', HistoryAppDataTab)
  Vue.component('history-lawyer-letter-tab', HistoryLawyerLetterTab)
  Vue.component('history-note-tab', HistoryNoteTab)

  Vue.component('history-tele-flowing-tab', HistoryTeleFlowingTab)
  Vue.component('historys-push-down', HistorysPushDown)
  Vue.component('history-outresource', HistoryOutresource)
  Vue.component('history-AI-flowing-tab', HistoryAIFlowingTab)

}
