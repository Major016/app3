<!-- 头部用户信息 -->
<template>
  <section class="component work-user">
    <!-- 移除头像，换成工具条or未签到 -->
    <div class="user-photo-wrapper">
      <!-- :close-delay="100000000" -->
      <el-popover placement="bottom" trigger="hover" v-if="!isDuyanAgent" >
        <div  class="toolbar-container">
            <div class="toolbar-warpper" data-area-id="421">
              <div :class="['toolbar-item', {'option-left': agentState == 'login', 'option-right': agentState == 'logout'}]">
                <div :class="['btns', 'btns-left', {active: agentState == 'login', disabled: agentState !== '' && agentState !== 'logout'}]" @click="changeAgentState('login')" data-btn-id="479">
                  <svg-icon :iconName="agentState == 'login' ? 'login-white' : 'login'" class="btns-icon"></svg-icon>
                  <div class="label">签入</div>
                </div>
                <div :class="['btns', 'btns-right', {active: agentState == 'logout', disabled: !(agentState == 'login' && readyState == 'notReady')}]" @click="changeAgentState('logout')" data-btn-id="480">
                  <svg-icon :iconName="agentState == 'logout' ? 'logout-white' : 'logout'" class="btns-icon"></svg-icon>
                  <div class="label">签出</div>
                </div>
              </div>
              <div :class="['toolbar-item', {'option-left': readyState == 'ready', 'option-right': readyState == 'notReady'}]">
                <div :class="['btns', 'btns-left', {active: readyState == 'ready', disabled: !(agentState == 'login' && readyState == 'notReady')}]" @click="changeReadyState('ready')" data-btn-id="481">
                  <svg-icon :iconName="readyState == 'ready' ? 'ready-white' : 'ready'" class="btns-icon"></svg-icon>
                  <div class="label">就绪</div>
                </div>
                <div :class="['btns', 'btns-right', {active: readyState == 'notReady', disabled: !(agentState == 'login' && readyState == 'ready') }]" @click="changeReadyState('notReady')" data-btn-id="482">
                  <svg-icon :iconName="readyState == 'notReady' ? 'notReady-white' : 'notReady'" class="btns-icon"></svg-icon>
                  <div class="label">未就绪</div>
                </div>
              </div>
              <div class="toolbar-item toolbar-item-single" data-btn-id="483">
                <div :class="['btns', {active: isCanHold, disabled: !agentIsCalling}]" @click="holdOrRetrieve">
                  <svg-icon :iconName="getIconName('callHold')" class="btns-icon-single"></svg-icon>
                  <div class="label">{{holdOrRetrieveState == 'hold' ? '呼叫保持' : '呼叫取回'}}</div>
                </div>
              </div>
              <div class="toolbar-item toolbar-item-single" data-btn-id="484">
                <div :class="['btns', {active: isCanForwarding, disabled: !agentIsCalling}]" @click="callForwarding">
                  <svg-icon :iconName="isCanForwarding ? 'callForwarding-highlight' : 'callForwarding'" class="btns-icon-single"></svg-icon>
                  <div class="label">呼叫转移</div>
                </div>
              </div>
              <div class="toolbar-item toolbar-item-right">
                <div>账号名：{{userData.realName }}</div>
                <div>供应商：{{agentTypeNames[userData.agentType] || '' }}</div>
                <div>分机号：{{userData.agentExt}}</div>
                <div>坐席号：{{userData.agentId}}</div>
              </div>
            </div>
            <div class="derate-user-info-popover" v-if="!userData.isMediationTenant">
               <derate-user-info :derateUserInfoData="derateUserInfoData" @updDerateUserInfoData="updDerateUserInfoData" :refreshLoading="refreshLoading" />
            </div>
      </div>
      <img slot="reference" src="../../assets/images/common/user-photo.png" alt="#">
      </el-popover>

      <a data-btn-id="522" class="alarm-lamp-wrapper" v-if="violationData && violationData.level">
          <el-popover
            placement="bottom"
            popper-class="alarm-lamp-popover"
            width="200"
            trigger="hover">
            <div>
                {{violationData.finalWgxName}}
            </div>
               <svg-icon slot="reference"  iconName="alarm-lamp-low" v-if="violationData.level == '1'" iconSize="23"></svg-icon>
                <svg-icon  slot="reference"  iconName="alarm-lamp-middle"  v-else-if="violationData.level == '2'" iconSize="23"></svg-icon>
                <svg-icon  slot="reference"  iconName="alarm-lamp-high"  v-else-if="violationData.level == '3'"  iconSize="23"></svg-icon>
          </el-popover>
        </a>
    </div>

    <div id="ctiIframe" v-if="isDuyanAgent && duyanAgentInfo.token">
      <div id="ctiIframeContent"></div>
    </div>
    <span v-if="isDuyanAgent && !duyanAgentInfo.token">未签到 --</span>
    <span>{{userData && userData.handCode}}{{userData.realName ? ' | ' + userData.realName : ''}}</span>
    <template v-if="!isDuyanAgent">
      <span v-show="isStart"> | </span>
      <span>{{showStatus}} {{duration}}</span>
    </template>
    <ai-chat-message ref="ai-chat-message" :caseInfo="aiChatCaseInfo" :asrInfos="aiChatAsrInfos" />
    <work-phone-operate :workPhoneNumber="userData.workPhoneNumber" :cloudPhoneUser="cloudPhoneUser"/>
    <el-dropdown @command="choseTenant" v-if="userData.selectTenant">
      <span class="tenant" v-if="showTenant">{{ userData.selectTenant.tenantName }}</span>
      <span class="tenant-disabled" v-else>{{ userData.selectTenant.tenantName }}</span>
      <!--防止报错不展示 -->
      <el-dropdown-menu slot="dropdown" v-if="!showTenant">
          <el-dropdown-item></el-dropdown-item>
      </el-dropdown-menu>
      <el-dropdown-menu slot="dropdown" v-if="showTenant">
        <el-dropdown-item
          v-for="tenant in userData.ownTenants"
          :key="tenant.tenantCode"
          :command="tenant"
        >
        {{ tenant.tenantName }}
       </el-dropdown-item>
      </el-dropdown-menu>
    </el-dropdown>
    <span class="tenant" v-else>-&nbsp;&nbsp;-</span>
  </section>
</template>

<script lang="ts">
import Vue from 'vue';
import Component from 'vue-class-component';
import { State, Getter, Mutation, namespace } from 'vuex-class';
import { Watch, Prop } from 'vue-property-decorator';
import { format as DateFormat } from "date-fns";
import SvgIcon from "~/components/common/svg-icon.vue";
import { Dependencies } from "~/core/decorator";
import { SoftphoneService } from '~/services/common-service/softphone.service';
import { HeccSoftphoneService } from '~/services/common-service/hecc-softphone.service';
import { WorkUserInfoService } from '~/services/common-service/work-user-info.service';
import {  WORK_TYPE, CALL_TYPE, CALL_ASSIST_TYPE, AGENT_TYPE, PEMISSION_TYPE ,AGENT_TYPE_NAME } from "~/config/enum.config";
import { getNewAgentStatus } from "~/utils/call-center/call-help";
import { CollectionWorkbenchService } from "~/services/collection-workbench/collection-workbench.service";
import { RuleConfigService } from "~/services/management-service/derate-rule-config.service";
import { CaseFollowSpaceController } from '~/services/collection-workbench/case-follow-space.service';
import workPhoneOperate from './work-phone-operate.vue';
import aiChatMessage from './ai-chat-message.vue';
import app from "~/config/app.config";
import { MultiCallService } from '~/services/domain-service/multi-call.service';
import { DuyanService, beforeunloadHandler } from '~/utils/duyan.service'
import { CommonService } from '~/utils/common.service'
import { Message } from 'element-ui';
import DerateUserInfo from '~/components/workspace/derate-user-info.vue';

interface SummaryParams {
  connId?: string;
  callId?: string;
  contId?: string;
  caseNumber?: string;
}

const SoftphoneMutations = namespace('softphone');
const SoftphoneModule = namespace('softphone');
const CollectionWorkbenchStore = namespace('collection-workbench');
const caseBack = namespace("case-back");
const cloudPhoneModule = namespace('cloudPhone');
const WorkCallModule = namespace("workCall");


@Component({
  name: 'work-user-info',
  components: {
    workPhoneOperate,
    SvgIcon,
    aiChatMessage,
    DerateUserInfo
  }
})
export default class WorkUserInfo extends Vue {
  @Dependencies(SoftphoneService)
  private softphoneService: SoftphoneService;
  @Dependencies(HeccSoftphoneService)
  private heccSoftphoneService: HeccSoftphoneService;
  @Dependencies(WorkUserInfoService) private workUserInfoService: WorkUserInfoService;
  @Dependencies(CollectionWorkbenchService) private collectionWorkbenchService: CollectionWorkbenchService;
  @Dependencies(MultiCallService) private multiCallService: MultiCallService;
  @Dependencies(CaseFollowSpaceController)
  private caseFollowSpaceService: CaseFollowSpaceController;
   @Dependencies(RuleConfigService) private ruleConfigService: RuleConfigService;

  @State private userData: any;
  @Getter private duyanAgentInfo: any;

  @cloudPhoneModule.State private cloudPhoneUser;
  @SoftphoneMutations.State private sessionId: string;
  @SoftphoneMutations.State private agentIsCalling: boolean;
  @SoftphoneMutations.State private connId;
  @SoftphoneMutations.State private timer;
  @SoftphoneMutations.State private isLogin: any;
  @SoftphoneMutations.State private isReady: any;
  @SoftphoneMutations.State private message: any;
  @SoftphoneMutations.State private addRecordInfo;
  @SoftphoneMutations.State private isCalled;
  @SoftphoneMutations.State private callType;
  @SoftphoneMutations.State private hasSummary;
  @SoftphoneMutations.State private isExchange;
  @SoftphoneMutations.State private callOuterFlag;
  @SoftphoneMutations.State private circuit;
  @SoftphoneMutations.State private isCallReady;
  @SoftphoneMutations.State private aiRouteNo;
  @SoftphoneMutations.State private isTwoStepTransfer;
  @SoftphoneMutations.State private aiAutoSummarySwitch;

  @SoftphoneMutations.Mutation private setIsExchange;
  @SoftphoneMutations.Mutation private setIsAllowCall;
  @SoftphoneMutations.Mutation private setCallType;
  @SoftphoneMutations.Mutation private setIsTwoStepTransfer;
  @SoftphoneMutations.Mutation private setIsLogin;
  @SoftphoneMutations.Mutation private setIsReady;
  @SoftphoneMutations.Mutation private setConnId;
  @SoftphoneMutations.Mutation private setAgentIsCalling;
  @SoftphoneMutations.Mutation private setIsHangup;
  @SoftphoneMutations.Mutation private setIsEstablished;
  @SoftphoneMutations.Mutation private setIncomingCall;
  @SoftphoneMutations.Mutation private setIncomingInfo;
  @SoftphoneMutations.Mutation private setIsCalled;
  @SoftphoneMutations.Mutation private setIsOneKeyCall;
  @SoftphoneMutations.Mutation private setHasSummary;
  @SoftphoneMutations.Mutation private setOutboundData;
  @SoftphoneMutations.Mutation private setCallOuterFlag;
  @SoftphoneMutations.Mutation private setTypeOfCall;
  @SoftphoneMutations.Mutation private setAiChatMessageVisible;
  @SoftphoneMutations.Mutation private setAiChatMessageMiniVisible;
  @SoftphoneMutations.Mutation private setAiCallVisible;
  @SoftphoneModule.Mutation private setRecordInfo;
  @SoftphoneModule.Mutation private setNoAnswerCallId;
  @SoftphoneModule.Mutation private setHangupBtnIndex;
  @WorkCallModule.Mutation private setResetTelSummary;
  @CollectionWorkbenchStore.Mutation private setCallEventType;
  @Mutation private updateUserData;
  @caseBack.Action private closeCase;

  @Prop({ type: Object, required: false })
  private violationData;

  private agentState: string = '';
  private newMessage: any = {};
  private readyState: string = '';
  private holdOrRetrieveState: string = 'hold';
  private isCanHold: boolean = false;
  private isCanForwarding: boolean = false;
  private isStart: boolean = false;
  private showStatus: string = '';
  private duration: string = '';
  private durationTimer: any = null;
  private isEstablished: boolean = false;
  private isOneKeyCallFlag: boolean = false;
  private incomingInfo: any = {};
  private agentWorkMode: string = ''; // 坐席未就绪原因，工作模式区分
  private callOutNo: any = ''; // 客服转接号码
  private showTenant: boolean = true; // 是否展示租户切换下拉列表，非案件池页面时展示（false)，案件池页面不展示（true）。
  private isConnectTimter: ReturnType<typeof setTimeout>;
  private aiChatCaseInfo: any = {};
  private aiChatAsrInfos: any = [];
  private agentTypeNames = AGENT_TYPE_NAME;
  private consultMessage = {}; // 咨询的incall message

  private derateUserInfoData: any = {};
  private refreshLoading = false;

  @Watch('message', { deep: true }) private updateMessage(newMessage) {
    const eventType = newMessage?.eventType;
    const messageType = newMessage?.messageType;
    if(eventType === 'EVENT_DNOUTOFSERVICE') {
      this.$message.error('话机异常，请重新注册软电话软件');
    }else if(eventType === 'EVENT_AGENT_CHANGE_ERROR') {
      this.$message.error('坐席状态变更异常');
    }else if (messageType === 'AgentStatusChangedMessage') {
      this.onAgentStatusChanged(newMessage);
    } else if (['CallStateChangeMessage','VoiceCallStateChangeMessage'].includes(messageType)) {
      this.onVoiceCallStateChanged(newMessage);
    } else if (messageType === 'ErrorMessage') {
      this.callMessageError(newMessage);
    }
  }

  @Watch('isLogin')
  private updateLoginState(newIsLogin, oldIsLogin) {
    window.$logReport(`${this.userData?.agentType } 坐席签入状态变化: ${oldIsLogin} -> ${newIsLogin}`);
    this.refreshToolBarStatus();
  }

  @Watch('isReady')
  private updateReadyState(newIsReady, oldIsReady) {
    window.$logReport(`${this.userData?.agentType } 坐席就绪状态变化: ${oldIsReady} -> ${newIsReady}`);
    this.refreshToolBarStatus();
  }


  private updateIsAllowCall() {
    this.setIsAllowCall(!!(this.isLogin && this.isReady));
  }

  /**
   * 推荐-每进入一个案件若未签入则自动签入
   */
  @Watch('$route.query', { deep: true }) private updateAgent(newMessage) {
    //  callType 10 表示智能推荐
    if (this.$route.query.callType === '10' && (!this.isLogin || !this.isReady)) {
        this.refreshAresSession()
        .then(() => {
          this.changeAgentState('login');
        })
        .catch((err) => console.error(err))
    }
  }

  @Watch('$route', { deep: true }) private updateRouter(route) {
    //
    this.showTenant = route.name !== 'collection-workbench' && route.name !== 'history-workbench' && route.name !== 'mediation-workbench'
  }

  // 租户切换
  @Watch('userData.selectTenant.tenantName') private updateTenantName() {
    this.closeCase(); // 去除案件返回按钮
  }

  private get getIconName() {
    return (type: string) => {
        if (type !== 'callHold') return; // 确保只处理 callHold 类型
        const iconMap = {
          hold: this.isCanHold ? 'play-highlight' : 'play',
          retrieve: this.isCanHold ? 'pause-highlight' : 'pause'
        };
        return iconMap[this.holdOrRetrieveState];
     }
  }

  private get isDuyanAgent() {
    return this.userData.agentType === AGENT_TYPE.DUYAN
  }

  private get isHeccAgent() { // 判断是否是自研呼叫中心
    return this.userData.agentType === AGENT_TYPE.HECC
  }


  private created() {
    this.refreshToolBarStatus();
    const RouteName = this.$route.name
    this.showTenant = RouteName !== 'collection-workbench' && RouteName !== 'history-workbench' && RouteName !== 'mediation-workbench'
  }

   private getDerateUserInfo() {
     this.updDerateUserInfoData(false)
  }

  private mounted() {
    // 初始化度言sdk
    if (this.isDuyanAgent) {
      const duyanSdkIns = new DuyanService(this.duyanAgentInfo);
      duyanSdkIns.init();
    }
   if (this.userData && this.sessionId && this.isHeccAgent) {
       // 获取桌席的状态
      this.heccSoftphoneService.getAgentStatus({ sessionId: this.sessionId }).subscribe(res => {
          if(res === 'Logout'){ // 签出 未就绪
            this.onAgentStatusChanged({eventType:'EVENT_AGENT_LOGOUT'})
          }else if(res === 'Ready'){// 签入 就绪
            this.onAgentStatusChanged({eventType:'EVENT_AGENT_READY'})
          }else if(res === 'NotReady'){ // 签入 未就绪
            this.onAgentStatusChanged({eventType:'EVENT_AGENT_NOT_READY'})
          }
        });
    }
    this.getDerateUserInfo();
  }

  // 获取当前用户可减免的信息
  //  bool 为true表示是用户手动点击刷新，为false表示是一进页面自动请求的不用提示
  private updDerateUserInfoData(bool){
    this.refreshLoading = true;
    this.ruleConfigService.getAccountDataV2({}).subscribe((aRes) => {
      if(aRes){
          this.derateUserInfoData = { data:aRes }
          if(bool){
            this.$message.success("刷新成功");
          }
      }
      this.refreshLoading = false;
    });
  }

  private beforeDestroy() {
    this.clearInterval();
    clearTimeout(this.isConnectTimter);
    if (this.isDuyanAgent && this.isCallReady) {
      window.removeEventListener('beforeunload', beforeunloadHandler);
    }
  }

  private isConnectEvent(message) {
    let params: SummaryParams = {};
     if(this.isHeccAgent){ // 自研
       params.connId = message?.data?.callUuid;
       params.callId = message?.data?.userData?.businessCallIdFs;
       if(message?.data?.callType === 'SSG'){
          params.callId = message?.data?.userData?.callId;
       }
     }else{
        const {
          connId,
          userData: { es_ssg_outbounddata, caseid },
        } = message;
        params = connId ? { ...params, connId } : { ...params };
        if (caseid && caseid !== "{}") {
          const caseData = JSON.parse(caseid);
          params = caseData.callId
            ? { ...params, callId: caseData.callId }
            : { ...params };
        }
        if (es_ssg_outbounddata && es_ssg_outbounddata !== "{}") {
          const msgData = JSON.parse(es_ssg_outbounddata);
          params = msgData.callId
            ? { ...params, callId: msgData.callId }
            : { ...params };
        }
        if (message.userData) {
          const msgUser = message.userData;
          params = msgUser.callId
            ? { ...params, callId: msgUser.callId }
            : { ...params };
        }
     }

    this.isConnectTimter = setTimeout(() => {
      const { connId,callId } =params;
      this.caseFollowSpaceService.isConnected({connId, callId})
        .subscribe((res) => {
          const { callId, code } = res;
          if (code === "1000" && callId) {
            console.log("callID:..", callId);
          }
        });
    }, 2000);
  }

  private refreshToolBarStatus() {
    this.agentState = this.isLogin === true ? 'login' : this.isLogin === false ? 'logout' : '';
    this.readyState = this.isReady === true ? 'ready' : this.isReady === false ? 'notReady' : '';
    if (this.agentState === 'login' && this.readyState === "ready") {
      this.getAgentStatusTime("1");
    } else if (this.agentState === "logout" && this.readyState === "notReady") {
      this.getAgentStatusTime("0");
    } else if (this.agentState === "login" && this.readyState === "notReady") {
      this.getAgentStatusTime("4");
    } else {
      this.getAgentStatusTime("0");
    }
  }

  // 座席状态发生变化触发此函数（如Ready、NotReady）
  private onAgentStatusChanged(message: any) {
    const eventType = message?.eventType;
    let eventTypeName = "";
    console.log('onAgentStatusChanged-座席状态变化:', eventType);
    if (eventType === 'EVENT_AGENT_LOGOUT') {
      this.getAgentStatusTime("0");
      this.setIsLogin(false);
      this.setIsReady(false);
      this.setIsAllowCall(false);
      eventTypeName = "签出";
    } else if (eventType === 'EVENT_AGENT_LOGIN') {
      this.setIsLogin(true);
      eventTypeName = "签入";
    } else if (eventType === 'EVENT_AGENT_NOT_READY') {
      this.agentWorkMode = message?.agentWorkMode;
      this.getAgentStatusTime("4");
      this.setIsLogin(true);
      this.setIsReady(false);
      this.setIsAllowCall(false);
      eventTypeName = "未就绪";
    } else if (eventType === 'EVENT_AGENT_READY') {
      this.getAgentStatusTime("1");
      this.setIsLogin(true);
      this.setIsReady(true);
      this.setIsAllowCall(true);
      eventTypeName = "就绪";
    }
    this.refreshToolBarStatus();
    window.$logReport(`HTTP ${this.userData?.agentType } onAgentStatusChanged亿迅座席状态(${eventTypeName}) ==> sessionId is ${this.sessionId}; message is ${JSON.stringify(message)}`);
  }

  private createSession(message: any) {
    if (this.userData.callAssistType === CALL_ASSIST_TYPE.SYNC_ASSIST) {
          console.log('start createAssistSession......');
          const { userData, connId, callUuid, data ={} } = message;
          // 自研，callId,点呼时，取bizCallId，一键多呼取callId，ai转人工取businessCallIdFs，三者不会同时存在，同时存在也是同一个值
          let reqData:any = {}
          if(this.isHeccAgent){
              reqData = { callId: data?.userData?.bizCallId || data?.userData?.callId || data?.userData?.businessCallIdFs, callUuid: data?.callUuid ,connId: data?.callUuid}
              if(data.callType === 'INBOUND'){// 呼入的时候，不需要传callId
                 reqData.callId = ''
              }
          }else{
              reqData = { callId: userData?.callId, callUuid, connId }
          }

          window.$logReport(`${this.userData?.agentType } start createAssistSession ${reqData?.callUuid}`);
          this.collectionWorkbenchService.createAssistSession(reqData).subscribe((res) => {
            if (!(window as any).rcrai) {
              console.log('rcrai 不存在~');
              return;
            }
            window.$logReport(`${this.userData?.agentType } rarci start ${reqData.callUuid}`);
            console.log('rcrai start params: ', reqData?.callUuid);
            (window as any).rcrai('start', reqData?.callUuid);
          });
        }
  }


  private addCaseLegalCommon(message, caseNumber){
      let caseLegalRecordHistory: any = {};
      if (message.userData?.isHistory || message.data?.userData?.isHistory) {
        // 历史数据外呼
        caseLegalRecordHistory = {
          telService: this.userData.agentType,
          caseNumber,
          connId: this.connId,
          callId: this.addRecordInfo.callId,
          inboundCallId: this.addRecordInfo.noAnswerCallId,
          contId: this.addRecordInfo.id,
          contName: this.addRecordInfo.name,
          socialRelation: this.addRecordInfo.socialRelation,
          phoneType: this.addRecordInfo.phoneCategory,
          contPhone: this.addRecordInfo.contPhone,
          dnis: this.addRecordInfo.virtualCode,
          isSelf: message?.userData?.isSelf ||  message?.data?.userData?.isSelf || null,
          callType: 3
        };
        // 失联辅助联系人添加特殊参数
        if (this.addRecordInfo.contactRelation === '失联辅助') {
          caseLegalRecordHistory.bizScenes = 'SLFZ';
          caseLegalRecordHistory.contPhone = this.addRecordInfo.contValue;
        }
        this.addCaseLegalRecordHistory(caseLegalRecordHistory);
      } else {
        caseLegalRecordHistory = {
          telService: this.userData.agentType,
          caseNumber,
          connId: this.connId,
          callId: this.addRecordInfo.callId,
          inboundCallId: this.addRecordInfo.noAnswerCallId,
          contId: this.addRecordInfo.id,
          contName: this.addRecordInfo.contName,
          socialRelation: this.addRecordInfo.socialRelation,
          phoneType: this.addRecordInfo.phoneType,
          contPhone: this.addRecordInfo.contPhone,
          dnis: this.addRecordInfo.virtualCode,
          callType: 3,
          circuit: this.circuit
        };
        // 失联辅助联系人添加特殊参数
        if (this.addRecordInfo.contactRelation === '失联辅助') {
          caseLegalRecordHistory.bizScenes = 'SLFZ';
          caseLegalRecordHistory.contPhone = this.addRecordInfo.contValue;
        }
        this.addCaseLegalRecord(caseLegalRecordHistory)
      }

  }

  // 数禾自研接听回调
  private heccVoiceCallStateChanged(message: any) {
     window.$logReport(`heccVoiceCallStateChanged 自研接听回调 ==> message is ${JSON.stringify(message)};callOuterFlag is ${this.callOuterFlag}`);
     const { eventType, data={}, CS_TRANSFER_TYPE} = message;
     const { callUuid:connId, ani ,userData={}, callType} = data;
     const { caseNumber, virtualCode, bizCallId:callId, uid, aresSystemHistoryCase } = userData;
    if (eventType === 'EVENT_DIALING') { // 发起外呼，保存calluuid connid callType
        // inbound进线判断记录callId
        this.setNoAnswerCallId(this.callOuterFlag ? this.addRecordInfo.noAnswerCallId : undefined);
        // 外呼调用计数接口
        if (caseNumber && virtualCode && !this.callOuterFlag && callId) {
          window.$logReport(`heccVoiceCallStateChanged 外呼调用计数接口调用 ==> message is ${JSON.stringify(message)}`);
          this.collectionWorkbenchService.counting({
            caseNumber,
            eventType: 'EVENT_DIALING',
            phone: virtualCode,
            bizSerial: callId,
            uid: aresSystemHistoryCase? uid : undefined,
          }).subscribe((res) => {
            window.$logReport(`heccVoiceCallStateChanged 外呼调用计数接口返回 ==> message is ${JSON.stringify(message)}; 接口返回 is ${JSON.stringify(res)}`);
          });
        }
        this.getAgentStatusTime("2");
        this.setIsHangup(false);
        this.setConnId(connId);
        this.setIsCalled(true);
        this.setCallEventType('');

        window.$logReport(`heccVoiceCallStateChanged EVENT_DIALING 发起外呼 ==> addRecordInfo==${JSON.stringify(
              this.addRecordInfo
            )}、callId=${this.addRecordInfo.callId}、contId=${
              this.addRecordInfo.contId
            }`);
        // 添加流水
        if (this.addRecordInfo.callId) {
           this.addCaseLegalCommon(message, caseNumber)
        }
        this.setAgentIsCalling(true);
        this.setIsAllowCall(false);
        // 设置callType是 0：外呼 1：呼入
        this.setCallType(0);
    }else if(eventType === 'EVENT_RINGING'){ // 呼入
        this.setCallEventType('');
        this.getAgentStatusTime("2");
        this.setIsHangup(false);
        this.setConnId(connId);
        this.setIncomingCall(false);
        this.setHasSummary(false);
        this.setIsAllowCall(false);
        this.setIsTwoStepTransfer({
          isSecond: false,
          isThird: false,
        })
        console.log('event-Ringing message: ', message, app.softphone.aiToManualNumber);
         if (callType === 'CONSULT' && CS_TRANSFER_TYPE === "EVENT_CONSULT") { // 双步转接咨询转：客服->贷后
          console.info('易迅 双步转接：客服->贷后')
          // 保留客服话务数据 /addCaseLegalRecord
          this.getCaseStatus(message, 20);
          this.setCallType(20);
          this.setIsTwoStepTransfer({
            isSecond: true,
            isThird: false,
          })
        }else if(callType === 'SSG'){
          console.log('debug SSG_GTRUNK', userData);
          this.setCallType(2);
          this.setOutboundData(userData);
          this.setIsCalled(true);
          // 设置一键多呼标记
          this.isOneKeyCallFlag = true;
        }else if(callType === 'AI'){ // AI转人工
          this.aiToManualRinging(message);
          this.setCallType(11);
        } else {
          // 调用接口判断呼入的客户号是否为入催或出催状态，如果是入催或出催状态则跳转到工作台，无客户号弹框
          console.log('呼入，其他情况');
          this.getCaseStatus(message);
          this.setCallType(1);
        }
    } else if (eventType === 'EVENT_INCALL') { // 电话监听（接通）移
        if(this.isTwoStepTransfer.isSecond && !this.isTwoStepTransfer.isThird){ // 咨询的message记录起来
            this.consultMessage = message;
        }
         if(!this.isTwoStepTransfer.isSecond){ //客户咨询的时候不需要
            if (['AI','TRANSFER','SSG','INBOUND'].includes(callType)) {  // 实时坐席辅助开启对话
              setTimeout(() => {
                this.createSession(message);
              },  1000);
            } else {
              this.createSession(message);
            }
         }

        if (this.callOuterFlag === 1) { // 进线列表进来的时候
          this.setIsExchange(true);
          this.collectionWorkbenchService.dealRecallWithoutCaseNumber({
            noAnswerCallId: this.addRecordInfo.noAnswerCallId,
          }).subscribe(() => {
            this.setRecordInfo();
          });
          this.setIsEstablished(true);
          this.isEstablished = false;
          this.setTypeOfCall(true);
        } else {
          this.setTypeOfCall(false);
        }
        // 调用计数接口
        if (ani === this.userData.agentExt && caseNumber  && virtualCode && !this.callOuterFlag && callId) {
          this.collectionWorkbenchService.counting({
            caseNumber,
            eventType: 'EVENT_ESTABLISHED',
            phone: virtualCode,
            bizSerial: callId,
            uid: aresSystemHistoryCase ? uid : undefined,
          }).subscribe();
        }
        this.getAgentStatusTime("3");
        this.isEstablished = true;
        this.isConnectEvent(message);
        if(callType === 'AI'){
          this.aiToManualEstablished(message);
        }
    } else if (eventType === 'EVENT_RELEASED') { // 通话结束（拒接或挂断）
        this.setResetTelSummary(CommonService.uuid4())
        if (this.userData.callAssistType === CALL_ASSIST_TYPE.SYNC_ASSIST) {
          window.$logReport(`${this.userData?.agentType } rcrai stop ${message?.data?.callUuid}`);
          (window as any).rcrai('stop');
        }
        if (callType === 'TRANSFER' && CS_TRANSFER_TYPE === 'EVENT_CONSULT_TRANSFER' && this.isTwoStepTransfer.isThird) {
          console.log('双步转接 第三段通话结束 挂断弹出总结', this.showTenant)
          const params = {
            caseNumber,
            uid,
            connId,
            fakeMobile:message?.data?.ani,
          }
          this.collectionWorkbenchService.getCaseStatus(params).subscribe(res => {
            console.log('双步转接 第三段通话结束 挂断弹出总结 前置判断 caseNumber', res, this.showTenant)
            if (res.caseNumber && !this.showTenant) {
              this.setHasSummary(true); // 标记已做总结，用于控制是否显示呼入弹框
              this.setIsEstablished(true);
              this.isEstablished = false;
            } else if (res.caseNumber && this.showTenant) {
              console.log('双步转接 有caseNumbe，但不在工作台')
            } else {
              this.setIncomingCall(true);
              this.$emit("showIncomingCall", true); // 触发简易弹窗弹出
              this.setCallEventType('CONSULT_TRANSFER'); // 双步转接：客服->贷后场景，设置事件类型为 EVENT_CONSULT_TRANSFER，后面简易弹窗电话码collectionType参数为”呼入处理“
            }
            this.setIsTwoStepTransfer({
              isSecond: false,
              isThird: false,
            })
          })
          this.setIsAllowCall(true);
          return;
        }

        if (this.isTwoStepTransfer.isSecond && !this.isTwoStepTransfer.isThird) {
          this.getAgentStatusTime("1");
          this.setIsAllowCall(true);
          return;
        }

        if (this.isExchange === true ) {
          this.setIncomingCall(true);
          this.$emit("showIncomingCall", true);
          this.setIsExchange(false);
        }

        if(['SSG','AI','INBOUND'].includes(callType) && !this.isEstablished){ // 自研的一键多呼以及ai转人工时，未有接通事件有挂断事件的时候，状态置为空闲中
             this.getAgentStatusTime("1");
        }

        if (this.isEstablished && this.isCalled && !this.isTwoStepTransfer.isSecond) {
          console.log('hecc 挂断弹出总结')
          this.setHasSummary(true); // 标记已做总结，用于控制是否显示呼入弹框
          this.setIsEstablished(true);
          this.isEstablished = false;
        }


        /**
         * 进线挂断时消息发送
         * caseNumber: 取随路数据message.userDta.caseNumber 或 随路数据 message.userData.caseid.caseNumber
         */
        if (this.callType === 1) {
          this.callInboundSendMsg({ businessCode: userData.inboundBusinessCode, caseNumber: caseNumber || this.incomingInfo.caseNumber });
        }

        if (callType === "OUTBOUND") {
            this.getAgentStatusTime("1");
            this.setIsAllowCall(true);
        }

        if (this.hasSummary && !this.callOuterFlag) {
          this.setIncomingCall(false);
        }
        this.callOutNo = '';
        this.setIsHangup(true);
        this.setAgentIsCalling(false);
        this.setCallOuterFlag(false);
        this.setIsAllowCall(true);
        this.setIsExchange(false);
    }else if (eventType === 'EVENT_CONSULT_TRANSFER' && callType === 'TRANSFER' && CS_TRANSFER_TYPE === 'EVENT_CONSULT_TRANSFER') { // 双步转接：客户 -> 贷后
        this.setResetTelSummary(CommonService.uuid4())
        this.setIsTwoStepTransfer({
          isSecond: true,
          isThird: true,
        });
        this.setConnId(connId);
        this.getCaseStatus(message, 6);
        this.setCallType(6);
        this.isConnectEvent(message);
    } else if(eventType === 'EVENT_ERROR'){
        const errorMessage = message?.data?.errorMessage;
        if(errorMessage === 'HANGUP_ALREADY'){ //已经挂断
            this.getAgentStatusTime("1");
            this.setIsAllowCall(true);
            this.callOutNo = '';
            this.setIsHangup(true);
             this.isEstablished = false;
            this.setAgentIsCalling(false);
            this.setCallOuterFlag(false);
        }else{
           const errCode = errorMessage ? errorMessage.split(' ')?.[1]:''
            if(errCode === 'USER_NOT_REGISTERED'){
              this.$message.error('软电话未注册，请检查软电话状态')
            }else if(errCode ==='USER_BUSY'){
              this.$message.error('软电话在通话中，请确保软电话空闲')
            }else if(['RECOVERY_ON_TIMER_EXPIRE','NO_ANSWER','CALL_REJECTED']){
              // RECOVERY_ON_TIMER_EXPIRE  信令超时
              // NO_ANSWER 软电话无应答
              // CALL_REJECTED 软电话操作拒绝
              this.$message.error('软电话异常，请检查软电话状态')
            }else{
              this.$message.error('软电话异常，请检查软电话状态')
            }
        }
        this.callMessageError(Message)
    }
  }

  //   onVoiceCallStateChanged 呼入
  private onVoiceCallStateChanged(message: any) {
    if(this.isHeccAgent){ // 自研
      this.heccVoiceCallStateChanged(message);
    }else{
      console.log('isCalled status: ', this.isCalled);
      window.$logReport(`HTTP gensyswss onVoiceCallStateChanged亿迅接听回调 ==> message is ${JSON.stringify(message)};callOuterFlag is ${this.callOuterFlag}`);
      const eventType = message.eventType;
      const caseNumber = message.userData.caseNumber;
      let eventTypeName = "";
      if (eventType === 'EVENT_DIALING') { // 发起外呼，保存calluuid connid callType
        eventTypeName = "外呼"
        this.setCallEventType('');
        if(message?.userData?.callId?.startsWith('test')){ // 云手机封卡测试
          this.getAgentStatusTime("2");
          this.setIsCalled(true);
          this.setIsHangup(false);
          this.setAgentIsCalling(true);
          this.setIsAllowCall(false);
          this.setCallType(0);
          return ;
        }
        // inbound进线判断记录callId
        this.setNoAnswerCallId(this.callOuterFlag ? this.addRecordInfo.noAnswerCallId : undefined);
        // 外呼调用计数接口
        if (message.userData?.caseNumber && message.userData?.virtualCode && !this.callOuterFlag && message.userData?.callId) {
          window.$logReport(`HTTP ${this.userData?.agentType } onVoiceCallStateChanged 外呼调用计数接口调用 ==> message is ${JSON.stringify(message)}`);
          this.collectionWorkbenchService.counting({
            caseNumber,
            eventType: 'EVENT_DIALING',
            phone: message.userData.virtualCode,
            bizSerial: message.userData.callId,
            uid: message.userData.uid
          }).subscribe((res) => {
            window.$logReport(`HTTP ${this.userData?.agentType } onVoiceCallStateChanged 外呼调用计数接口返回 ==> message is ${JSON.stringify(message)}; 接口返回 is ${JSON.stringify(res)}`);
          });
        }
        this.getAgentStatusTime("2");
        this.setIsHangup(false);
        this.setConnId(message.connId);
        this.setIsCalled(true);

        window.$logReport(`EVENT_DIALING ${this.userData?.agentType } 发起外呼 ==> addRecordInfo==${JSON.stringify(
              this.addRecordInfo
            )}、callId=${this.addRecordInfo.callId}、contId=${
              this.addRecordInfo.contId
            }`);
        // 添加流水
        if (this.addRecordInfo.callId) {
          this.addCaseLegalCommon(message,caseNumber)
        }
        this.setAgentIsCalling(true);
        this.setIsAllowCall(false);
        // 设置callType是0 外呼 还是 1 呼入
        this.setCallType(0);
      } else if (eventType === 'EVENT_RINGING') { // 呼入，可高亮提示，保存calluuid connid callType
        eventTypeName = "呼入";
        this.setCallEventType('');
        this.getAgentStatusTime("2");
        this.setIsHangup(false);
        this.setConnId(message.connId);
        this.setIncomingCall(false);
        this.setHasSummary(false);
        this.setIsTwoStepTransfer({
          isSecond: false,
          isThird: false,
        })
        console.log('event-Ringing message: ', message, app.softphone.aiToManualNumber);
        // 预测外呼 70018 城市70029
        if (app.softphone.forecastNumber?.includes(message.ani)) {
          // 进行预测外呼操作
          // 跳转到工作台并自动接听 message.dnis 手机号-虚拟号
          this.handleForcast(message);
          this.setAgentIsCalling(true);
          this.setCallType(3);
        } else if (message.ani === 'SSG_GTRUNK') { // 一键多呼
          let esSsgOutbounddata = {};
          // 自动接听
          this.callAnswer(message.connId);
          try {
            esSsgOutbounddata = JSON.parse(message.userData.es_ssg_outbounddata);
          } catch (err) {
            console.log(err);
          }
          console.log('debug SSG_GTRUNK', esSsgOutbounddata);
          this.setCallType(2);
          this.setOutboundData(esSsgOutbounddata);
          this.isEstablished = true;
          this.setIsCalled(true);
          // 设置一键多呼标记
          this.isOneKeyCallFlag = true;
        } else if (app.softphone.aiToManualNumber === message.dnis) {
          // AI转人工 70003
          this.aiToManualRinging(message);
          this.setCallType(11);
        } else if (message?.callType === 'Consult') { // 双步转接：客服->贷后
          console.info('易迅呼入 双步转接：客服->贷后 callType：Consult')
          // 保留客服话务数据 /addCaseLegalRecord
          this.getCaseStatus(message, 20);
          this.setCallType(20);
          this.setIsTwoStepTransfer({
            isSecond: true,
            isThird: false,
          })
        } else {
          // 调用接口判断呼入的客户号是否为入催或出催状态，如果是入催或出催状态则跳转到工作台，无客户号弹框
          console.log('呼入，其他情况');
          this.getCaseStatus(message);
          this.setCallType(1);
        }
      } else if (eventType === 'EVENT_ESTABLISHED') { // 电话监听（接通），允许电话保持、呼叫转移
        eventTypeName = "电话监听[接通]";
        console.log('received EVENT_ESTABLISHED......', app.softphone);
        if(message?.userData?.callId?.startsWith('test')){ // 云手机封卡测试
          this.isEstablished = true;
          this.getAgentStatusTime("3");
            return ;
        }
        if (this.userData.agentType !== AGENT_TYPE.DUYAN && !this.isTwoStepTransfer.isSecond) {
          // 实时坐席辅助开启对话
          if (app.softphone.forecastNumber?.includes(message.ani) || message?.callType === 'Inbound') {
            setTimeout(() => {
              this.createSession(message);
            },  1000);
          } else {
            this.createSession(message);
          }
        }
        if (this.callOuterFlag === 1) {
          this.setIsExchange(true);
          this.collectionWorkbenchService.dealRecallWithoutCaseNumber({
            noAnswerCallId: this.addRecordInfo.noAnswerCallId,
          }).subscribe(() => {
            this.setRecordInfo();
          });
          this.setIsEstablished(true);
          this.isEstablished = false;
          this.setTypeOfCall(true);
        } else {
          this.setTypeOfCall(false);
        }
        // 调用计数接口
        if ((message.ani === this.userData.agentExt || this.userData.agentType === AGENT_TYPE.DUYAN)
            && message.userData?.caseNumber
            && message.userData?.virtualCode
            && !this.callOuterFlag && message.userData.callId) {
          this.collectionWorkbenchService.counting({
            caseNumber: message.userData.caseNumber,
            eventType: 'EVENT_ESTABLISHED',
            phone: message.userData.virtualCode,
            bizSerial: message.userData.callId,
            uid: message.userData.uid
          }).subscribe();
        }
        this.getAgentStatusTime("3");
        this.isEstablished = true;
        this.isConnectEvent(message);
        if (app.softphone.aiToManualNumber === message.dnis) {
          this.aiToManualEstablished(message);
        }

      } else if (eventType === 'EVENT_RETRIEVED') { // 取回
        eventTypeName = "取回";
      } else if (eventType === 'EVENT_HELD') { // 保持
        eventTypeName = "保持";
      } else if (eventType === 'EVENT_ATTACHEDDATACHANGED') { // 随路数据改变
        eventTypeName = "随路数据改变";
      } else if (eventType === 'EVENT_RELEASED' || eventType === 'EVENT_ABANDONED') { // 通话结束（拒接或挂断），不允许电话保持、呼叫转移
        eventTypeName = "通话结束[拒接或挂断]";
        console.log(`received ${eventType}......`);
        this.setResetTelSummary(CommonService.uuid4())
        if(message?.userData?.callId?.startsWith('test')){ // 云手机封卡测试
          this.isEstablished = false;
          this.setIsLogin(true);
          this.setIsReady(true);
          this.setIsAllowCall(true);
          this.setAgentIsCalling(false);
          if ((["AgentNotReady"].includes(this.agentWorkMode) || message.callType === "Outbound")) {
              this.getAgentStatusTime("1");
          }
          return ;
        }
        if (this.userData.callAssistType === CALL_ASSIST_TYPE.SYNC_ASSIST && this.userData.agentType !== AGENT_TYPE.DUYAN) {
          console.log('rcrai stop ~');
          window.$logReport(`${this.userData?.agentType } rcrai stop ${message?.callUuid}`);
          (window as any).rcrai('stop');
        }
        console.log('双步转接 第三段通话结束 挂断弹出总结 before', eventType, this.isTwoStepTransfer, message, eventType === 'EVENT_RELEASED' && message.userData.consult_sessionid && this.isTwoStepTransfer);
        if (eventType === 'EVENT_RELEASED' && message.userData.consult_sessionid && this.isTwoStepTransfer.isThird) {
          console.log('双步转接 第三段通话结束 挂断弹出总结', this.showTenant)
          const params = {
            caseNumber: message.userData.caseNumber,
            uid: message.userData.uid,
            fakeMobile: message.userData.fakeMobile,// xunihao
            fromRouteNo: message.userData.fromRouteNo,
            connId: message.connId,
            inboundBusinessCode: message.userData.inboundBusinessCode,
          }
          this.collectionWorkbenchService.getCaseStatus(params).subscribe(res => {
            console.log('双步转接 第三段通话结束 挂断弹出总结 前置判断 caseNumber', res, this.showTenant)
            if (res.caseNumber && !this.showTenant) {
              this.setHasSummary(true); // 标记已做总结，用于控制是否显示呼入弹框
              this.setIsEstablished(true);
              this.isEstablished = false;
            } else if (res.caseNumber && this.showTenant) {
              console.log('双步转接 有caseNumbe，但不在工作台')
            } else {
              this.setIncomingCall(true);
              this.$emit("showIncomingCall", true); // 触发简易弹窗弹出
              this.setCallEventType('CONSULT_TRANSFER'); // 双步转接：客服->贷后场景，设置事件类型为 EVENT_CONSULT_TRANSFER，后面简易弹窗电话码collectionType参数为”呼入处理“
            }
            this.setIsTwoStepTransfer({
              isSecond: false,
              isThird: false,
            })
          })
          return;
        }

        if (eventType === 'EVENT_RELEASED' && this.isTwoStepTransfer.isSecond && !this.isTwoStepTransfer.isThird) {
          this.getAgentStatusTime("1");
          return;
        }

        if (this.isOneKeyCallFlag) {
          // 一键多呼刷新任务列表
          this.setIsOneKeyCall(true);
          this.isOneKeyCallFlag = false;
        }

        if (this.isExchange === true ) {
          this.setIncomingCall(true);
          this.$emit("showIncomingCall", true);
          this.setIsExchange(false);
        }

        if (this.isEstablished && this.isCalled && !this.isTwoStepTransfer.isSecond) {
          console.log('挂断弹出总结')
          this.setHasSummary(true); // 标记已做总结，用于控制是否显示呼入弹框
          this.setIsEstablished(true);
          this.isEstablished = false;
        }
        /**
         * 进线挂断时消息发送
         * caseNumber: 取随路数据message.userDta.caseNumber 或 随路数据 message.userData.caseid.caseNumber
         */
        if (this.callType === 1) {
          this.callInboundSendMsg({ businessCode: message.userData.inboundBusinessCode, caseNumber: message.userData.caseNumber || this.incomingInfo.caseNumber });
        }
        if ((["AgentNotReady"].includes(this.agentWorkMode) || message.callType === "Outbound") && !app.softphone.forecastNumber?.includes(message.ani)) {
          if (message.ani !== 'SSG_GTRUNK') {
            this.getAgentStatusTime("1");
            this.setIsAllowCall(true);
          }
        }
        if (this.hasSummary && !this.callOuterFlag) {
          this.setIncomingCall(false);
        }
        this.callOutNo = '';
        this.setIsHangup(true);
        this.setAgentIsCalling(false);
        this.setCallOuterFlag(false);
        this.setIsExchange(false);
      } else if (eventType === 'EVENT_PARTY_CHANGED' && message?.callType === 'Inbound') { // 双步转接：客户 -> 贷后
        this.setResetTelSummary(CommonService.uuid4())
        this.setIsTwoStepTransfer({
          isSecond: true,
          isThird: true,
        });
        this.getCaseStatus(message, 6);
        this.setCallType(6);
        this.isConnectEvent(message);
      }
    }
  }

  /**
   * 呼入：AI转人工 EVENT_RINGING
   */
  private aiToManualRinging(message: any) {
    // 调ai流水：saveAiCallRecord
    if(this.isHeccAgent){
        const data = message?.data || {}
        const userData = data?.userData || {};
        this.saveAiCallRecord({
          aiCallSerial: userData['X-JT-taskUid'],
          aiServiceType: userData['X-JT-caseGroup'],
          telService: this?.userData?.agentType,
          callinTime: DateFormat(Date.now(), "YYYY-MM-DD HH:mm:ss"),
          ani: data?.ani,
          routeNo: '30032',
          connId: data?.callUuid,
          caseNumber: userData['X-JT-caseNumber'],
        }).then(() => {
          console.log('saveAiCallRecord success at incoming');
        });
  }else{
      const userData = message?.userData || {};
      if (this.aiRouteNo?.indexOf(message?.dnis) > -1) {
        this.saveAiCallRecord({
          aiCallSerial: userData['X-JT-taskUid'],
          aiServiceType: userData['X-JT-caseGroup'],
          telService: this?.userData?.agentType,
          callinTime: DateFormat(Date.now(), "YYYY-MM-DD HH:mm:ss"),
          ani: message?.ani,
          routeNo: message?.dnis,
          connId: message?.connId,
          caseNumber: userData['X-JT-caseNumber'],
        }).then(() => {
          console.log('saveAiCallRecord success at incoming');
        });
      }
    }
  }

  /**
   * 呼入：AI转人工 EVENT_ESTABLISHED
   * AI转人工接通时，跳转工作台详情 & 弹出聊天对话框 & 调 addCaseLegalRecord 流水
   *
   */
  private aiToManualEstablished(message: any) {
    let incomingInfo:any ={};
    let userData:any = {};
    if(this.isHeccAgent){
      const data = message?.data || {};
      userData= data?.userData || {};
      incomingInfo = {
          agentId: message?.agentId,
          callType: 'Inbound',
          callUuid: data?.callUuid,
          connId: data?.callUuid,
          ani: data?.ani,
          contId: userData['X-JT-contactId'],
          caseNumber: userData['X-JT-caseNumber'],
          inboundBusinessCode: userData?.businessCode,
      }
    }else{
      userData = message?.userData || {};
      incomingInfo = {
            agentId: message?.agentId,
            callType: message?.callType,
            callUuid: message?.callUuid,
            connId: message?.connId,
            ani: message?.ani,
            contId: userData['X-JT-contactId'],
            caseNumber: userData['X-JT-caseNumber'],
            inboundBusinessCode: userData?.inboundBusinessCode,
      }
    }
    this.addCaseLegalRecord({
        caseNumber: incomingInfo?.caseNumber,
        connId: incomingInfo?.connId,
        contId: incomingInfo?.contId,
        jtTaskUid: userData['X-JT-taskUid'],
        contPhone: incomingInfo?.ani,
        callType: 11,
        telService: this?.userData?.agentType,
        callId: this.isHeccAgent ? userData?.businessCallIdFs: undefined,
      }).then(() => {
        if(!this.isHeccAgent){
          this.callAnswer(incomingInfo.connId);
        }
      });
    this.setIncomingInfo({ ...incomingInfo });
    this.setIsCalled(true);
    this.setCallEventType('INBOUND');

    const caseNumberEncrypt = this.$common.Encrypt(incomingInfo?.caseNumber);
    const toPath = `/collection-workbench/${caseNumberEncrypt}`;
    const query: any = {
      from: WORK_TYPE.TEL_PERSON,
      callType: CALL_TYPE.OUT,
      workbenchType: "in",
      businessCode: incomingInfo?.inboundBusinessCode,
      permission: PEMISSION_TYPE.TEL_PERSONAL
    };
    if (this.$route.path !== toPath) {
      this.$router.push({
        path: toPath,
        query,
      }).then(() => {
        this.queryAiAsrTextResult(userData);
      });
    } else {
      this.queryAiAsrTextResult(userData);
    }
  }

  private queryAiAsrTextResult(userData: any) {
    this.collectionWorkbenchService.queryAiAsrTextResult({ aiCallSerial: userData['X-JT-taskUid'] }).subscribe(res => {
      this.setAiCallVisible(false);
      this.setAiChatMessageVisible(true);
      this.setAiChatMessageMiniVisible(false);
      if(res?.code!=='000') {
        console.log('获取对话框信息失败');
        return;
      }
      this.aiChatCaseInfo = res?.data?.caseInfo;
      this.aiChatAsrInfos = res?.data?.asrInfos;
    });
  }

  /**
   * 预测外呼
   */
  private handleForcast(message: any) {
    // 自动接听
    this.callAnswer(message.connId);
    const caseNumber = message.userData.caseNumber;
    window.$logReport(`HTTP gensyswss handleForcast预测外呼自动接听 ==> sessionId is ${this.sessionId}; caseNumber is ${JSON.stringify(caseNumber)}`);
    if (caseNumber) {
      window.$logReport(`HTTP gensyswss handleForcast存在caseNumber_预测外呼添加流水、跳转工作台 ==> sessionId is ${this.sessionId}; caseNumber is ${JSON.stringify(message)}`);
      // 添加流水
      console.log('start addCaseLegalRecord at handleForcast');
      this.addCaseLegalRecord({
        caseNumber,
        connId: message.connId,
        contId: message.userData.contId,
        contPhone: message.dnis,
        callType: 9,
        campaignName: message.userData.campaign_name
      }).then(() => {
        console.log('addCaseLegalRecord success at handleForcast');
      });
      const incomingInfo = {
        agentId: message.agentId,
        callType: message.callType,
        callUuid: message.callUuid,
        connId: message.connId,
        contId: message.userData.contId,
        ani: message.dnis,
        caseNumber,
        inboundBusinessCode: message.userData.inboundBusinessCode,
      }
      this.setIncomingInfo(incomingInfo);
      this.setIsCalled(true);
      this.setCallEventType('HANDLEFORCASE');
      this.$router.push({
        path: `/collection-workbench/${this.$common.Encrypt(caseNumber)}`,
        query: {
          from: WORK_TYPE.FORECAST,
          callType: CALL_TYPE.FORECAST,
          permission: PEMISSION_TYPE.INBOUND_LIST,
        }
      });
    }
  }

  /**
   * 呼入
   */
  private getCaseStatus(message: any, callType?: number) {
    console.log('getCaseStatus-呼入')
    console.log('getCaseStatus message.userData:', message?.userData, app.softphone.forecastNumber, message.ani, app.softphone.forecastNumber?.includes(message.ani));
    if(this.isHeccAgent){
        const { data, agentId ,CS_TRANSFER_TYPE } = message ||{};
        const { callUuid:connId, ani, userData={}, callType: mCallType } = data || {};
        const createSessionFlag = this.isTwoStepTransfer?.isSecond && this.isTwoStepTransfer?.isThird && callType === 6;
        this.setIsCalled(false);
        const csCallInUserData = {...userData,...data};
        const inComing: any = () => { // 原正常呼入逻辑
          this.setAgentIsCalling(true);
          const incomingInfo = {
            agentId,
            callType,
            callUuid: connId,
            connId,
            ani,
            callId:connId,
          }
          this.incomingInfo = { ...data,...userData, ...incomingInfo }
          if (userData?.caseNumber) {// 正常呼入
            console.log('正常呼入')
            this.incomingOperate({
              caseNumber: userData.caseNumber,
            }, this.incomingInfo,this.userData.isMediationTenant, this.isHeccAgent, this.userData);
          } else {
            console.log('start addCaseLegalRecord at incoming', new Date)
            this.addCaseLegalRecord({
              caseNumber: this.incomingInfo.caseNumber,
              connId,
              telService: this?.userData?.agentType,
              contPhone: ani,
              callType: 2,
              callId: userData?.businessCallIdFs,
            }).then(() => {
              console.log('addCaseLegalRecord success at incoming', new Date);
            });
            this.setCallEventType('INBOUND');
            this.setIncomingInfo(this.incomingInfo);
            this.setIncomingCall(true);
            this.$emit("showIncomingCall", true);
          }
        }
        if ((mCallType=== 'TRANSFER'  && CS_TRANSFER_TYPE === 'EVENT_TRANSFER' ) || // 强转
            (mCallType === 'CONSULT' && CS_TRANSFER_TYPE === 'EVENT_CONSULT') || //咨询转
           (mCallType=== 'TRANSFER'  && CS_TRANSFER_TYPE === 'EVENT_CONSULT_TRANSFER' ) // 客户转接
         ) { // 客服转接
          const incomingInfo = {
            agentId,
            callType,
            callUuid:connId,
            connId,
            ani,
            contPhone:ani
          }
          this.incomingInfo = { ...csCallInUserData, ...incomingInfo }
          console.info(this.incomingInfo,'this.incomingInfo')
          this.setIncomingInfo(this.incomingInfo);
          this.callOutNo = '';
          this.newMessage = csCallInUserData;
          this.setAgentIsCalling(true);
          this.csCallInOperate({
            caseNumber: csCallInUserData.caseNumber,
            connId,
            fakeMobile:ani,
          }, this.incomingInfo, callType, message, createSessionFlag, false, this.userData, this.isHeccAgent,this.isTwoStepTransfer,this.consultMessage);
        } else {
          console.log('isHeccAgent 正常呼入')
          inComing();
        }
    }else{
        const createSessionFlag = this.isTwoStepTransfer?.isSecond && this.isTwoStepTransfer?.isThird && callType === 6;
        const createSessionAuth = app.softphone.forecastNumber?.includes(message.ani);
        this.setIsCalled(false);
        const csCallInUserData = message.userData;
        const inComing: any = () => { // 原正常呼入逻辑
          this.setAgentIsCalling(true);
          let userData: any = {};
          if (message.userData?.caseid) {
            userData = JSON.parse(message.userData?.caseid);
          }
          const incomingInfo = {
            agentId: message.agentId,
            callType: message.callType,
            callUuid: message.callUuid,
            connId: message.connId,
            ani: message.ani,
            inboundBusinessCode: message.userData.inboundBusinessCode,
          }
          this.incomingInfo = { ...userData, ...incomingInfo }
          if (userData.caseNumber) {// 正常呼入
            console.log('正常呼入')
            this.incomingOperate({
              caseNumber: userData.caseNumber
            }, this.incomingInfo,this.userData.isMediationTenant,this.isHeccAgent, userData);
          } else {
            console.log('start addCaseLegalRecord at incoming', new Date)
            this.addCaseLegalRecord({
              caseNumber: this.incomingInfo.caseNumber,
              connId: this.incomingInfo.connId,
              contId: this.incomingInfo.id,
              contPhone: this.incomingInfo.ani,
              callType: 2
            }).then(() => {
              console.log('addCaseLegalRecord success at incoming', new Date);
              this.callAnswer(this.incomingInfo.connId);
            });
            this.setCallEventType('INBOUND');
            this.setIncomingInfo(this.incomingInfo);
            this.setIncomingCall(true);
            this.$emit("showIncomingCall", true);
          }
        }
        if (csCallInUserData.fromRouteNo) { // 客服转接
          const incomingInfo = {
            agentId: message.agentId,
            callType: message.callType,
            callUuid: message.callUuid,
            connId: message.connId,
            ani: message.ani,
            inboundBusinessCode: message.userData.inboundBusinessCode,
          }
          this.incomingInfo = { ...csCallInUserData, ...incomingInfo }
          this.setIncomingInfo(this.incomingInfo);
          this.collectionWorkbenchService.getAllRouteNo({}).subscribe(res => {
            // 获取客服转接路由
            const ccRouteNo = res?.ccRouteNo ?? '';
            const routeNoArr = (ccRouteNo + '').split(',');
            const fromRouteNo = csCallInUserData.fromRouteNo.split(",");
            const isService = fromRouteNo.some((item) => routeNoArr.includes(item));
            if (isService) {
              const csRouteNo = res?.csRouteNo ?? '';
              const callOutNo = (csRouteNo + '').length > 3 ? csRouteNo : '';
              this.callOutNo = callOutNo;
              this.newMessage = csCallInUserData;
              this.setAgentIsCalling(true);
              this.csCallInOperate({
                caseNumber: csCallInUserData.caseNumber,
                uid: csCallInUserData.uid,
                fakeMobile: csCallInUserData.fakeMobile,// xunihao
                fromRouteNo: csCallInUserData.fromRouteNo,
                connId: message.connId,
                inboundBusinessCode: message.userData.inboundBusinessCode,
              }, this.incomingInfo, callType, message, createSessionFlag, createSessionAuth,this.userData,this.isHeccAgent,this.isTwoStepTransfer,this.consultMessage);
            } else {
              inComing();
            }
          });
        } else {
          console.log('show inComing......')
          inComing();
        }
    }
  }
  // 客服转接操作
  private csCallInOperate = (params, incomingInfo, callType, message, createSessionFlag, createSessionAuth, userData,isHeccAgent,isTwoStepTransfer,consultMessage) => {
    this.collectionWorkbenchService.getCaseStatus(params).subscribe(res => {
      console.log('客服转接getCaseStatus----', res);
      // 添加流水
      const param: any = {
        caseNumber: params.caseNumber,
        connId: params.connId,
        callType: callType || 6,
        telService: userData?.agentType,
      };
      if (res.contId) {
        param.contPhone = incomingInfo.ani;
        param.contId = res.contId;
      }
      if(isHeccAgent){ // 自研的转接，需要传callId且用随路的businessCallIdFs;
        param.callId = message?.data?.userData?.businessCallIdFs;
      }
      console.log('start addCaseLegalRecord at csCallInOperate')
      this.addCaseLegalRecord(param).then(() => {
        console.log('addCaseLegalRecord success at csCallInOperate', createSessionFlag, this, userData)
        // 实时坐席辅助开启对话
        let newMessage =  message;
        if(isHeccAgent && isTwoStepTransfer.isThird ){
           newMessage = consultMessage; // 自研的双步转，转贷后时，创建实时辅助需要用咨询转的callId
        }
        if (createSessionFlag) {
          if (createSessionAuth) {
            setTimeout(() => {
              this.createSession(newMessage);
            },  1000);
          } else {
            this.createSession(newMessage);
          }
        }
        if(!isHeccAgent){
           this.callAnswer(params.connId);
        }
      });
      console.log(incomingInfo, 'incomingInfo-----');
      console.log('客服转接-----', callType, res.caseNumber, createSessionFlag);
      this.setIncomingInfo({ name: res.name, ...incomingInfo, contId: res.contId, uid: params.uid });
      if (res.caseNumber && (res.collectionStatus === '入催' && res.name || res.collectionStatus === '出催')) {
        this.setIsCalled(true);
        this.setCallEventType('CALLIN');
        this.$router.push({
          path: `/${userData?.isMediationTenant ? 'mediation-workbench' : 'collection-workbench'}/${this.$common.Encrypt(res.caseNumber)}`,
          query: {
            from: WORK_TYPE.TEL_PERSON,
            callType: CALL_TYPE.OUT,
            workbenchType: "in",
            businessCode: incomingInfo.inboundBusinessCode,
            permission: PEMISSION_TYPE.INBOUND_LIST,
          }
        });
      } else if (callType === 20 && !res.caseNumber || createSessionFlag) {
        console.log('双步转接 - 无客户号：不弹简易弹屏');
      } else {
        this.setCallEventType('CALLIN');
        console.log('debug 弹出了总结弹窗')
        this.setIncomingCall(true);
        this.$emit("showIncomingCall", true);
      }
    })
  }
  // 呼入操作
  private incomingOperate = (params, incomingInfo, isMediationTenant,isHeccAgent, userData) => {
    this.collectionWorkbenchService.getCaseStatus(params).subscribe(res => {
      // 添加流水
      console.log('start addCaseLegalRecord at incomingOperate')
      this.addCaseLegalRecord({
        caseNumber: incomingInfo.caseNumber,
        connId: incomingInfo.connId,
        contId: incomingInfo.contId,
        contName: res.contName,
        contPhone: incomingInfo.ani,
        telService: userData?.agentType,
        callType: 2,
        callId: isHeccAgent ?  incomingInfo?.businessCallIdFs: undefined,
      }).then(() => {
        console.log('addCaseLegalRecord success at incomingOperate')
        if(!isHeccAgent){
            this.callAnswer(incomingInfo.connId);
        }
      });
      this.newMessage = {
        caseNumber: params.caseNumber,
        uid: res.uid
      };
      this.setIncomingInfo({ name: res.name, ...incomingInfo });
      console.log(res, '--collectionWorkbenchService.getCaseStatus--')
      if (res.caseNumber && (res.collectionStatus === '入催' || res.collectionStatus === '出催')) {
        this.setIsCalled(true);
        this.setCallEventType('INBOUND');
        this.$router.push({
          path: `/${isMediationTenant ? 'mediation-workbench' : 'collection-workbench'}/${this.$common.Encrypt(res.caseNumber)}`,
          query: {
            from: WORK_TYPE.TEL_PERSON,
            callType: CALL_TYPE.OUT,
            workbenchType: "in",
            businessCode: incomingInfo?.inboundBusinessCode || incomingInfo?.businessCode,
            permission: PEMISSION_TYPE.INBOUND_LIST,
          }
        });
      } else {
        console.log('showIncomingCall at incomingOperate')
        this.setCallEventType('INBOUND');
        this.setIncomingCall(true);
        this.$emit("showIncomingCall", true);
      }
    })
  }

  /**
   * 呼入接听
   */
  private callAnswer(connId) {
    console.log(`start callAnswer connId is ${connId} ${new Date}`);
    window.$logReport(`${this.userData?.agentType } start callAnswer connId is ${connId}`);
    this.softphoneService.callAnswer({
      connId
    }, this.sessionId).subscribe(res => {
      console.log(`end callAnswer connId is ${connId} ${new Date}`);
    })
  }

  private callMessageError(message: any) {
    window.$logReport(`HTTP ${this.userData?.agentType } callMessageError亿迅错误回调 ==> sessionId is ${this.sessionId};message is ${JSON.stringify(message)}`);
    this.setAgentIsCalling(false);
    this.setIsAllowCall(false);
    this.setHangupBtnIndex(0);
  }

  private getAgentStatusTime(status) {
    if (this.durationTimer) {
      this.duration = "";
      clearInterval(this.durationTimer);
    }
    this.showStatus = getNewAgentStatus(status);
    this.durationTimerFn(status);
  }

  private callInboundSendMsg(params) {
    this.workUserInfoService.inboundSendMsg(params);
  }

  private durationTimerFn(status) {
    if (status === "0" || !status) {
      this.duration = "-- : --";
      return
    }
    let time: string = '';
    let num = 0;
    this.durationTimer = setInterval(() => {
      let hours: any = '';
      let minute: any = '';
      let second: any = '';
      num++;

      hours = Math.floor(num / 3600);
      minute = Math.floor((num - hours * 3600) / 60);
      second = Math.floor(num - hours * 3600 - minute * 60);

      hours < 10 ? hours = `0${hours}` : hours = hours;
      minute < 10 ? minute = `0${minute}` : minute = minute;
      second < 10 ? second = `0${second}` : second = second;

      parseInt(hours) >= 1 ? time = `${hours}:${minute}:${second}` : time = `${minute}:${second}`;
      this.duration = time;
    }, 1000)
  }

  private clearInterval() {
    if (this.durationTimer) {
      window.clearInterval(this.durationTimer);
      this.durationTimer = null;
    }
  }

  private addCaseLegalRecord(params) {
    window.$logReport(`HTTP ${this.userData?.agentType } onVoiceCallStateChanged 添加流水 ==> sessionId is ${this.sessionId} params is ${JSON.stringify(params)}`);
    return new Promise((resolved, rejected) => {
      this.collectionWorkbenchService.addCaseLegalRecord(params).subscribe(res => {
        console.log('addCaseLegalRecord done.....', new Date);
        resolved(res);
      }, (err) => {
        window.$logReport(`HTTP ${this.userData?.agentType } onVoiceCallStateChanged 添加流水接口响应异常 ==>  params is ${JSON.stringify(params)}`);
        rejected(err);
      })
    })
  }

  private addCaseLegalRecordHistory(params) {
    this.collectionWorkbenchService.addCaseLegalRecordHistory(params).subscribe(res => { })
  }

  private saveAiCallRecord(params) {
    window.$logReport(`HTTP ${this.userData?.agentType } ai转人工 onVoiceCallStateChanged 添加流水 ==> sessionId is ${this.sessionId} params is ${JSON.stringify(params)}`);
    return new Promise((resolved, rejected) => {
      this.collectionWorkbenchService.saveAiCallRecord(params).subscribe(res => {
        console.log('addCaseLegalRecord done.....', new Date);
        resolved(res);
      }, (err) => {
        rejected(err);
      })
    })
  }

  /**
   * 验证session是否失效
   */
  private refreshAresSession() {
      return new Promise<void>((resolve, reject) => {
          this.collectionWorkbenchService.refreshAresSession().subscribe(res => {
            if (res.status === 403) {
              reject(res);
            } else {
              resolve()
            }
          }, (err) => {
            reject(err);
          })
    })
  }

  private changeAgentState(state: string) {
    this.refreshAresSession()
    .then(() => {
      if (state === 'login') {
        this.login();
      } else if (state === 'logout') {
        this.logout();
      }
    })
    .catch((err) => console.error(err))
  }

  private changeReadyState(state: string) {
    this.refreshAresSession()
    .then(() => {
      if (state === 'ready') {
        this.ready();
      } else if (state === 'notReady') {
        this.notReady();
      }
    })
    .catch((err) => console.error(err))
  }

  private login() {
     if(this.isHeccAgent){
        this.heccSoftphoneService.operateAgentStatus({operateStatus:'ONLINE',sessionId:this.sessionId}).subscribe(res => {
          if(typeof res === 'number'){
            return;
          }
          this.ready();
        })
     }else{
       this.softphoneService.agentOnline({}, this.sessionId).subscribe(res => {
          if (res.result === 0) {
            this.changeReadyState('ready');
          }
        })
     }
  }


  private logout() {
     if(this.isHeccAgent){
        this.heccSoftphoneService.operateAgentStatus({operateStatus:'OFFLINE',sessionId:this.sessionId}).subscribe(res => {
        })
     }else{
        this.softphoneService.agentOffline({}, this.sessionId).subscribe(res => { })
     }
  }

  private ready() {
     if(this.isHeccAgent){
        this.heccSoftphoneService.operateAgentStatus({operateStatus:'READY',sessionId:this.sessionId}).subscribe(res => {
           if(typeof res === 'number'){
                return;
            }
            window.$logReport(`HTTP hecc就绪LOG_workUserInfo > ready(点击签入按钮回调中的就绪事件) ==> sessionId is ${this.sessionId};agentReadyRes is ${JSON.stringify(res)}`);
        })
     }else{
          this.softphoneService.agentReady({}, this.sessionId).subscribe(res => {
            window.$logReport(`HTTP gensyswss 就绪LOG_workUserInfo > ready(点击签入按钮回调中的就绪事件) ==> sessionId is ${this.sessionId};agentReadyRes is ${JSON.stringify(res)}`);
          })
     }
  }

  private notReady() {
     if(this.isHeccAgent){
        this.heccSoftphoneService.operateAgentStatus({operateStatus:'NOTREADY',sessionId:this.sessionId}).subscribe(res => {})
     }else{
        this.softphoneService.agentNotReady({}, this.sessionId).subscribe(res => { })
     }
  }

  private heccHoldCall(){
    if (this.holdOrRetrieveState === 'hold') {
        this.heccSoftphoneService.holdCall({
          sessionId:this.sessionId,
          connId: this.connId,
          type:"OPEN"
        }).subscribe(res => {
          if (typeof res === "number") {
            return
          }
          this.holdOrRetrieveState = 'retrieve';
        })
      } else if (this.holdOrRetrieveState === 'retrieve') {
          this.heccSoftphoneService.holdCall({
            sessionId:this.sessionId,
            connId: this.connId,
            type:"CLOSE"
          }).subscribe(res => {
              if (typeof res === "number") {
                return
              }
              this.holdOrRetrieveState = 'hold';
          })
      }
  }

  private holdOrRetrieve() {
    this.refreshAresSession()
    .then(() => {
      if(this.isHeccAgent){
         this.heccHoldCall();
      }else{
         if (this.holdOrRetrieveState === 'hold') {
              this.softphoneService.callHold({
                connId: this.connId
              }, this.sessionId).subscribe(res => {
                if (res.result === 0) {
                  this.holdOrRetrieveState = 'retrieve';
                }
              })
        } else if (this.holdOrRetrieveState === 'retrieve') {
              this.softphoneService.callRetrieve({
                connId: this.connId
              }, this.sessionId).subscribe(res => {
                if (res.result === 0) {
                  this.holdOrRetrieveState = 'hold';
                }
              })
        }
      }
    })
    .catch((err) => console.error(err))
  }

  private callForwarding() {
    this.refreshAresSession()
    .then(() => {
      const getValue: any = () => {
        setTimeout(() => {
          const messageInfo: any = document.getElementsByClassName('el-message-box__errormsg')[0];
          if (messageInfo) {
            messageInfo.innerHTML = '客服转接请输入：' + this.callOutNo;
            messageInfo.style.visibility = '';
          }
        }, 500);
        return this.callOutNo;
      }
      this.$prompt('请输入坐席号：', '', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        inputValue: getValue()
      }).then(({ value }: any) => {
        // 呼叫转移接口
        this.softphoneService.singletransfer({
          connId: this.connId,
          otherEmployeeId: value,
          userData: this.newMessage
        }, this.sessionId).subscribe(res => {
          if (res.result === 0) {
            this.$message.success('操作成功');
          }
        })
      }).catch(() => {
        return false
      })
    })
    .catch((err) => console.error(err))
  }

  private choseTenant(command) {
    this.multiCallService.selectTenantByUid({ tenantCode: command?.tenantCode }).subscribe(res => {
      if(typeof res==='number') return;
      this.updateUserData({
        ...this.userData,
        selectTenant: command
      })
    })
  }
}
</script>

<style lang="less" scoped>
.work-user.component {
  * {
    padding: 0 10px;
    color: #333;
  }
  img {
    cursor: pointer;
    margin: 0 -10px;
  }
}

.work-user {
  display: flex;
  align-items: center;

  #ctiIframe {
    position: relative;
    width: 286px;
    padding: 0;

    #ctiIframeContent {
      position: absolute;
      top: -22px;
      z-index: 10;
      padding: 0;
    }
  }
  .tenant {
    background: rgb(42, 105, 201);
    display: inline-block;
    height: 24px;
    line-height: 24px;
    text-align: center;
    border-radius: 3px;
    color: #fff ;
    font-weight: bolder;
    cursor: pointer;
  }
  .tenant-disabled {
    background: grey;
    display: inline-block;
    height: 24px;
    line-height: 24px;
    text-align: center;
    border-radius: 3px;
    color: #fff ;
    font-weight: bolder;
    cursor: not-allowed;
  }
}
@keyframes breathe {
  0%, 100% {
    transform: scale(1);
    }
  50% {
    transform: scale(1.1);
    }
}


.user-photo-wrapper{
  position:relative;
  .alarm-lamp-wrapper {
    position: absolute;
    left: 14px;
    top: -8px;
    svg {
      animation: breathe 1s infinite;
    }
  }
}
.toolbar-warpper {
  display: flex;
  align-items: center;
  user-select: none;
  .toolbar-item-single {
    border: none !important;
  }
  .toolbar-item-right {
    border: none !important;
    position: relative;
    flex-direction: column;
    align-items: start !important;
    margin: 0px 20px !important;
    height: 42px !important;
    div {
      margin: 2px 0;
    }
    &::before {
      content: '';
      width: 0.5px;
      height: 90px;
      background: #666;
      position: absolute;
      left: -20px;
      top: 2px;
    }
  }
  .toolbar-item {
    margin: 10px 20px;
    display: flex;
    align-items: center;
    background: #fff;
    height: 28px;
    border: 1px solid #666;
    border-radius: 30px;
    .btns {
      text-align: center;
      cursor: pointer;
      height: 30px;
      line-height: 30px;
      z-index: 1;
      &.active {
        color: #2a69c9;
      }
    }
    .btns-icon {
      width: 50px;
      height: 20px;
      border-radius: 30px;
      padding: 5px 10px;
    }
    .btns-icon-single {
      width: 30px;
      height: 30px;
      padding: 0;
    }
    .label {
      margin: 5px 0;
    }
  }
  .option-left,
  .option-right {
    &::after {
      content: '';
      width: 70px;
      height: 30px;
      background: #2a69c9;
      transition: all 0.3s;
      border-radius: 30px;
      position: absolute;
      margin-left: 0;
    }
  }
  .option-left {
    &::after {
      margin-left: 0;
    }
  }
  .option-right {
    &::after {
      margin-left: 70px;
    }
  }
}
.derate-user-info-popover {
    &::before {
      content: '';
      width: calc(100% - 40px);
      height: 1px;
      background: #e4e7ed;
      position: absolute;
      left: 20px;
      box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
    }
    margin-top: 60px;
    max-width: 700px;
}

</style>

<style lang="less">
.el-popover.el-popper {
  min-height: 80px;
}

body .el-popover.el-popper.alarm-lamp-popover{
 min-height: 16px !important;
}
</style>

