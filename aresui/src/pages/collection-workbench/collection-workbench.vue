<!-- 催收工作台 -->
<!-- collection-workbench 催收工作台页面的入口主要分为以下几类：
1.案件池入口（最主要）：个人案件池、团队案件池、全部案件池、结案案件池
2.外包管理入口：外包个人/团队案件池、外包分配池、外包客户列表
3.查询入口：综合查询、来电查询
4.实时交互入口：来电处理、消息通知、AI呼叫
5.其他入口：系统管理、催收列表等

关键特征：
所有跳转都需要传递 caseNumber（加密后）
通过 from、type、permission 参数区分不同来源和权限
部分入口会根据租户类型（isMediationTenant）判断跳转到调解工作台还是催收工作台
-->
<template>
  <section v-if="isSpeicalCase" class="special-case-message">
    <div class="special-case-content">
      本案件不支持进入工作台！
    </div>
  </section>
  <section v-else :key="curKey" class="collection-workbench" data-area-id="179" :data-area-attach-value="getCurrentCaseNumber">
    <count-down v-if="$route.query.callType === '10'" @collectNext="collectNext"></count-down>
    <!-- 通话：{{ dialTime }} -->
    <div class="operat-space">
      <el-dropdown v-if="isNotReadonlyAndNotOuter" v-auth="auth.account" trigger="click" @command="handleCommand">
        <el-tooltip content="账务" placement="bottom" effect="light">
          <div class="icon-button">
            <svg-icon iconName="btn-tubiaozhizuomoban" color="#ffffff" />
          </div>
        </el-tooltip>
        <el-dropdown-menu slot="dropdown" data-area-id="179" :data-area-attach-value="getCurrentCaseNumber">
          <el-dropdown-item command="exhibition-period-apply" v-auth="auth.exhibitionPeriodApply">协商还款申请</el-dropdown-item>
          <el-dropdown-item command="derate-apply-new" v-auth="auth.accountDerateNew" data-btn-id="187">减免申请（新）</el-dropdown-item>
          <el-dropdown-item command="deduct-money" v-auth="auth.d" data-btn-id="200">扣款</el-dropdown-item>
          <el-dropdown-item command="overdue-deduct-money" v-auth="auth.overdueDeductMoney" data-btn-id="201">人工扣款</el-dropdown-item>
          <el-dropdown-item command="offline-repayment-appointment" v-auth="auth.offlineRepayment" data-btn-id="201">线下还款预约</el-dropdown-item>
        </el-dropdown-menu>
      </el-dropdown>
      <el-tooltip content="任务标记" placement="bottom" effect="light">
        <div class="icon-button" v-if="isNotReadonlyAndNotOuter && $route.query.callType !== '10'" @click="dialog.taskFlag = true" v-auth="auth.a" data-btn-id="210">
          <svg-icon iconName="btn-biaoji" color="#ffffff" />
        </div>
      </el-tooltip>
      <el-tooltip content="标签调整" placement="bottom" effect="light">
        <div class="icon-button" v-if="isNotReadonlyAndNotOuter" @click="caseAdjustment(passData)" v-auth="auth.b" data-btn-id="215">
          <svg-icon iconName="btn-anjianguanli" color="#ffffff" />
        </div>
      </el-tooltip>
      <el-tooltip content="客户停催" placement="bottom" effect="light">
        <div class="icon-button" v-if="isNotReadonlyAndNotOuter" @click="visibleCustomerStop" v-auth="auth.c" data-btn-id="220">
          <svg-icon iconName="btn-phonePause" color="#ffffff" />
        </div>
      </el-tooltip>
      <el-tooltip content="添加注记" placement="bottom" effect="light">
        <div class="icon-button" v-if="!readonly" @click="dialog.remarkFlag = true" v-auth="auth.e" data-btn-id="225">
          <svg-icon iconName="btn_nor" color="#ffffff" />
        </div>
      </el-tooltip>
       <el-tooltip content="同屏辅助" placement="bottom" effect="light">
        <div class="icon-button" v-if="!readonly" @click="handleScreenSharing" v-auth="auth.sameSharing"   data-btn-id="580" >
          <svg-icon iconName="screen-sharing" color="#ffffff"/>
        </div>
      </el-tooltip>
      <el-tooltip content="上一个案件" placement="bottom" effect="light">
        <div v-if="$route.query.ismorecall !== 'y' && !workRouter && !inboundWorkRouter && $route.query.callType !== '9' && $route.query.callType !== '10'"
          style="margin-left:8px" data-btn-id="230">
          <div :class="{ 'icon-button': true, 'disabled': isDisabledPrevBtn }"
            v-if="!readonly && $route.query.callType !== '9'" @click="!isDisabledPrevBtn && prevCase()" v-auth="auth.f">
            <svg-icon iconName="btn-prev" color="#ffffff" />
          </div>
        </div>
      </el-tooltip>
      <el-tooltip content="点赞" placement="bottom" effect="light">
        <div v-if="$route.query.callType === '10' && likeStatus === 0" style="margin-left:8px" v-auth="20200131">
          <div class="icon-button" @click="handleLike(1)">
            <svg-icon iconName="recommend-like" color="#ffffff" />
          </div>
        </div>
      </el-tooltip>
      <el-tooltip content="取消点赞" placement="bottom" effect="light">
        <div v-if="$route.query.callType === '10' && likeStatus === 1" style="margin-left:8px" v-auth="20200132">
          <div class="icon-button" @click="handleLike(0)">
            <svg-icon iconName="recommend-unlike" color="#ffffff" />
          </div>
        </div>
      </el-tooltip>
      <el-tooltip content="收藏" placement="bottom" effect="light">
        <div v-if="$route.query.callType === '10'" style="margin-left:8px" v-auth="20200133">
          <div class="recommend-button" @click="dialog.collect = true">
            <svg-icon iconName="collect" color="#ffffff" />
          </div>
        </div>
      </el-tooltip>
      <el-tooltip content="下一个案件" placement="bottom" effect="light">
        <div v-if="$route.query.ismorecall !== 'y' && !workRouter && !inboundWorkRouter" style="margin-left:8px" data-btn-id="231">
          <div v-if="$route.query.callType === '9'" :class="{ 'icon-button': true, 'disabled': agentIsCalling }"
            @click="login">
            <svg-icon iconName="btn-next" color="#ffffff" />
          </div>
          <div v-else-if="!readonly && $route.query.callType !== '10'" :class="{ 'icon-button': true, 'disabled': isDisabledPrevBtn }"
            @click="!isDisabledPrevBtn && nextCase()" v-auth="auth.g">
            <svg-icon iconName="btn-next" color="#ffffff" />
          </div>
          <div v-else-if="$route.query.callType === '10'" class="recommend-button" @click="collectNext()" v-auth="auth.g">
            <svg-icon iconName="btn-next" color="#ffffff" />
          </div>
        </div>
      </el-tooltip>
      <el-tooltip content="返回" placement="bottom" effect="light">
        <div v-if="workCallData.showBackIcon" style="margin-left:8px">
          <div :class="{ 'icon-button': $route.query.callType !== '10', 'recommend-button': $route.query.callType === '10' }" @click="back" data-btn-id="232">
            <svg-icon iconName="btn-return" color="#ffffff" />
          </div>
        </div>
      </el-tooltip>
    </div>
    <!-- 操作区域 -->
    <div ref="case-tab">
      <el-tabs v-model="activeName" class="case-info-module case-info-module-top" data-area-id="233" @tab-click="handleCaseTabsClick">
        <template v-for="item of tabs">
          <el-tab-pane
            v-if="judgeWorkbenchTab(item)"
            :key="item.name"
            :label="item.label"
            :name="item.name"
            :data-btn-id="item.name"
          />
        </template>
      </el-tabs>
    </div>
    <keep-alive include="UserInfoTab,AssociatedOrderTab" exclude="add-characteristics" :max="10">
      <component
        :auth="auth"
        :caseEventType="this.caseEventType"
        :is="activeName"
        @passData="passOutData"
        :passData='passData'
        :readInfo="readInfo"
        :uid="passData.uid || readInfo.uid"
        :ref="activeName"
        :style="{ minHeight: '375px' }">
      </component>
    </keep-alive>
    <!-- 历史注记 -->
    <div v-if="activeName === 'case-info-tab'" class="note-section">
      <div v-if="!list" class="note">
        <el-tooltip
          v-if="remarkList[0] && remarkList[0].contents.length > 80"
          effect="light"
          :content="remarkList[0] && remarkList[0].contents"
          placement="top"
        >
          <div class="one-remark">注记：{{ remarkList[0] && remarkList[0].contents }}</div>
        </el-tooltip>
        <div v-else class="one-remark">注记：{{ remarkList[0] && remarkList[0].contents }}</div>
        <div>
          <i v-if="remarkList.length > 1" class="icon el-icon-arrow-down" @click="remarkList.length && (list = true)"></i>
        </div>
      </div>
      <div v-else class="note-list">
        <div v-for="remark in remarkList" :key="remark.contents">
          <el-tooltip v-if="remark && remark.contents.length > 80" effect="light" :content="remark.contents" placement="top">
            <div class="more-remark">注记：{{ remark.contents }}</div>
          </el-tooltip>
          <div v-else class="more-remark">注记：{{ remark.contents }}</div>
        </div>
        <div v-if="listMore" class="more" @click="moreRemark">更多</div>
        <i class="icon el-icon-arrow-up" @click="foldList"></i>
      </div>
    </div>
      <!-- 联系人信息 -->
    <template v-if="$route.query.type === 'OUTER' || $route.query.type === 'tel'">
      <contact-info
        :caseNumber="passData.caseNumber"
        v-auth="{ 'OUTER': 16002001, 'tel': 15002001 }[$route.query.type] || -999999"
        @addSuccessSummary="refreshTelCodeList"
        @addRecordInfo="obj => addRecordInfo = obj"
        @handleClickAudioText="handleClickAudioText"
        @phoneWorkOptions="phoneWorkOptions"
        @visibleCustomerStop="visibleCustomerStop"
        ref="contactInfo"
        :passData='passData'
        :data-area-attach-value="passData.caseNumber"
        data-area-id="366">
      </contact-info>
    </template>
    <contact-info
      v-else
      @addSuccessSummary="refreshTelCodeList"
      :readInfo="readInfo"
      :caseNumber="passData.caseNumber"
      @addRecordInfo="(obj) => (addRecordInfo = obj)"
      @handleClickAudioText="handleClickAudioText"
      @phoneWorkOptions="phoneWorkOptions"
      @visibleCustomerStop="visibleCustomerStop"
      ref="contactInfo"
      :passData="passData"
    >
    </contact-info>

    <!-- 流水区域 -->
    <div id="casePhone">
      <div ref="case-phone-tab">
        <el-tabs v-model="activeNameFlow" class="case-info-module" data-area-id="327" @tab-click="handleFlowTabsClick">
          <el-tab-pane v-for="item of tabsFlowing" :key="item.name" :label="item.label" :name="item.name"></el-tab-pane>
        </el-tabs>
      </div>
      <component
        v-if="tabsFlowing.length"
        :passData="passData"
        :uid="passData.uid || readInfo.uid"
        :caseNumber="passData.caseNumber || readInfo.caseNumber"
        :contactNumber="contactNumber"
        :is="activeNameFlow"
        :ref="activeNameFlow"
        @handleClickAudioText="handleClickAudioText"
        @addSummary="addSummary"
        ></component>
    </div>
    <!-- 任务标记 -->
    <el-dialog title="任务标记" :visible.sync="dialog.taskFlag" :close-on-click-modal="false" :close-on-press-escape="false"
      @close="closeDialog('task')" :before-close="onBeforeCloseTask" append-to-body data-area-id="211" :data-area-attach-value="getCurrentCaseNumber">
      <task-sign :urlid="auth.a" ref="task" v-if="dialog.taskFlag" @success="addTaskSuccess"
        @close="dialog.taskFlag = false" :passData="passData" :isControl="isControl" :isAssist="isAssist"></task-sign>
    </el-dialog>

    <!-- 文本记录 -->
    <el-dialog title="文本记录" :visible.sync="dialog.audioTextModalVisible" :close-on-click-modal="false"
      :close-on-press-escape="false" append-to-body  width="800px">
      <audio-text-modal :audioTextList="audioTextList"/>
    </el-dialog>

    <!-- 添加注记 -->
    <el-dialog title="新增注记" :visible.sync="dialog.remarkFlag" :close-on-click-modal="false"
      :close-on-press-escape="false" :before-close="onRemarkBeforeClose" @close="closeDialog('addRemark')" append-to-body data-area-id="226" :data-area-attach-value="getCurrentCaseNumber">
      <add-remark :urlid="auth.e" ref="addRemark" @addSuccess="addRemarkSuccess"></add-remark>
    </el-dialog>
    <!-- 客户停催 -->
    <el-dialog title="客户停催申请" destroy-on-close :visible.sync="dialog.stop" :close-on-click-modal="false" :close-on-press-escape="false"
      @close="dialog.stop = false" @open="$nextTick(() => $refs['stop-manage'].rest(passData, 'STOP_CASE'))" :before-close="onStopBeforeClose" width="600px" data-area-id="221" :data-area-attach-value="getCurrentCaseNumber">
      <sms-phone-customer-stop-manage operType="customerStop" :urlid="auth.c" ref="stop-manage"
        :stopAuth="stopAuth[this.$route.query.from] ? stopAuth[this.$route.query.from] : 99001001" :uid="caseInfoUid"
        @close="dialog.stop = false" :traceValues="stopTraceValues"></sms-phone-customer-stop-manage>
    </el-dialog>
    <!-- 标签调整 -->
    <el-dialog title="标签调整" :visible.sync="dialog.caseAdjustment" :close-on-click-modal="false"
      :close-on-press-escape="false" @close="dialog.caseAdjustment = false" :before-close="onCaseAdjustBeforeClose" width="600px" append-to-body data-area-id="216" :data-area-attach-value="getCurrentCaseNumber">
      <section class="component case-single-ratio-adjustment">
        <el-form :model="model" :rules="rules" label-width="100px" ref="model">
          <el-row>
            <el-col :span="8">
              <el-form-item label="客户号">{{ model.caseNumber }}</el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="客户姓名">{{ model.customerName }}</el-form-item>
            </el-col>
          </el-row>
          <el-form-item label="调整类型" prop="typeId">
            <el-select clearable placeholder="请选择" v-model="model.typeId">
              <el-option :key="id" :label="name" :value="id" v-for="{ id, name } in tagList"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="调整原因" prop="note">
            <el-input type="textarea" v-model.trim="model.note" :rows="5" :maxlength="300" show-word-limit></el-input>
          </el-form-item>
        </el-form>

        <div class="confirm-button">
          <el-button @click="emitClose" data-btn-id="218">取消</el-button>
          <el-button @click="onClickCommit" data-btn-id="217">提交审批</el-button>
        </div>
      </section>
    </el-dialog>
    <el-dialog title="确认要收藏该案件？" :visible.sync="dialog.collect" width="30%" :close-on-click-modal="false" :show-close="false">
      <span>案件一旦收藏将进入个人名下，不可取消。直到案件收藏时限到期或策略调整后，系统自动收回</span>
      <span slot="footer" class="collect-button">
        <el-button class="collect-confirm" type="primary" @click="collect()">确 定</el-button>
        <el-button class="collect-confirm" type="primary" @click="collect(true)">确 定&下一个</el-button>
        <el-button class="collect-cancel" @click="dialog.collect = false">取 消</el-button>
      </span>
    </el-dialog>

    <!-- 蚂蚁贷超 - 人工扣款 -->
    <mydc-overdue-money-modal
      :mydcOverdueMoneData="mydcOverdueMoneData"
      ref="mydcOverdueMoneyModal"
    />


    <!-- 预期扣款 -->
    <overdue-deduct-money-modal
      @manualSingleFrontData="manualSingleFrontData"
      :caseInfoUid="caseInfoUid"
      :deductMoneyModalData="deductMoneyModalData"
      ref="overdueDeductMoneyModal"
    />

    <!-- 生命周期 施压 -->
    <lifecycle-pressure-modal
      ref="lifecyclePressureModal"
      :uid="caseInfoUid"
      :caseNumber="getCurrentCaseNumber"
    />

    <!-- 减免申请 -->
    <derate-apply-modal
      ref="derateApplyModal"
      :uid="caseInfoUid"
      :auth="auth"
    />

    <!-- 线下还款预约 -->
    <OfflineRepaymentModal
       ref="offlineRepaymentModal"
      :caseNumber="getCurrentCaseNumber"
      :offlineCustomerInfo="offlineCustomerInfo"
    />

    <!-- 协商还款申请 -->
    <exhibition-period-modal ref="exhibitionPerioModal" :uid="caseInfoUid" />

    <!-- AI剧本 -->
    <ai-play-modal ref="aiPlayModal" :uid="caseInfoUid" :caseNumber="getCurrentCaseNumber"/>

    <el-backtop target="#app" :bottom="100" data-btn-id="180">
      <img src="../../../src/icon/top1.png" width="40px" height="50px" title="一键回到顶部" alt="一键回到顶部">
    </el-backtop>

    <!-- 生命周期 浮动按钮 -->
    <lifecycle-button v-show="!enterWorkbench">
      <div
        class="drag-resize-box"
        @click="onActivated"
        v-auth="authLifecyclePressure"
        data-btn-id="181"
        data-area-id="179"
        :data-area-attach-value="getCurrentCaseNumber"
      >
        生
      </div>
    </lifecycle-button>
    <!-- AI对话框 浮动按钮 -->
    <lifecycle-button v-show="aiChatMessageMiniVisible">
      <div
        class="ai-chat-box"
        @click="onAiChatMessageShow"
      >
        AI
      </div>
    </lifecycle-button>
    <!-- AI剧本 浮动按钮 -->
    <lifecycle-button  v-auth="auth.aiPlay" v-show="aiPlayBtnVisible">
      <div class="play-wrapper">
        <div
          class="ai-play-box"
          @click="onAiPlayShow"
        >
          剧
          <div class="new-tag" v-if="aiPlayStatus === 'Y'">NEW</div>
        </div>
      </div>
    </lifecycle-button>
  </section>
</template>
<script lang="ts">
import Vue from 'vue';
import {  Loading } from "element-ui";
import Component from 'vue-class-component';
import { Watch, Prop, Ref } from 'vue-property-decorator';
import LifecycleButton from './components/lifecycle-button.vue'
import WorkHeader from '~/components/workspace/work-header.vue';
import AddRemark from '~/pages/collection-workbench/dialog/add-remark.vue';
import TaskSign from '~/pages/collection-workbench/dialog/task-sign.vue';
import AudioTextModal from "./dialog/audio-text-modal.vue";
import ContactInfo from './contact-info.vue';
import  OverdueDeductMoneyModal, { DeductMoneyData }from './dialog/overdue-deduct-money-modal.vue';
import  MydcOverdueMoneyModal from './dialog/mydc-overdue-money-modal.vue';
import  LifecyclePressureModal from './dialog/lifecycle-pressure-modal/index.vue';
import  DerateApplyModal from './dialog/derate-apply-modal/index.vue';
import ExhibitionPeriodModal from './dialog/exhibition-period-modal/index.vue';
import OfflineRepaymentModal from './dialog/offline-repayment-modal/index.vue';
import AiPlayModal from './dialog/ai-play-modal/index.vue';
import { DerateApplyModalService } from "~/services/collection-workbench/derate-apply-modal.service";
import VueDragResize from "vue-drag-resize";
import { Dependencies, Layout } from "~/core/decorator";
import { SoftphoneService } from '~/services/common-service/softphone.service';
import { CollectionWorkbenchService } from "~/services/collection-workbench/collection-workbench.service";
import { CaseInfoSpaceService } from "~/services/collection-workbench/case-info-space.service";
import { CaseFollowSpaceController } from "~/services/collection-workbench/case-follow-space.service";
import { TelCodeManageService } from "~/services/management-service/tel-code-manage.service";
import { State, namespace } from "vuex-class";
import { Softphone } from '~/utils/softphone.service';
import { ConstantConfigService } from "~/services/management-service/constantconfig.service";
import { CommonService } from "~/utils/common.service";
import SmsPhoneCustomerStopManage from "./sms-phone-customer-stop-manage.vue";
import { CustomerGroupManageService } from "~/services//domain-service/customer-group-manage.service";
import { DeductMoneyInquireService } from "~/services/management-service/deduct-money-inquire-service";
import { OfflineRepaymentService } from "~/services/collection-workbench/offline-repayment.service";
import { IntegratedManagement } from "~/services/integrated-management/extension-query";
import { HeccSoftphoneService } from '~/services/common-service/hecc-softphone.service';
import { RecommendService } from "~/services/domain-service/recommend.service";
import CountDown from "./count-down.vue";
import {  AGENT_TYPE } from "~/config/enum.config";
import { addListener, removeListener, launch, stop } from '~/utils/devtoolsDetector';
import { authControl } from "~/utils/authControl";

const Sort = namespace('sort');
const SoftphoneMutations = namespace('softphone');
const CollectionWorkbenchStore = namespace('collection-workbench');
const caseBack = namespace("case-back");
const workCall = namespace("workCall")
const workspaceModule = namespace("workspace");

let fromPath = ''
@Layout("workspace")
@Component({
  components: {
    DerateApplyModal,
    LifecycleButton,
    LifecyclePressureModal,
    VueDragResize,
    AudioTextModal,
    WorkHeader,
    ContactInfo,
    AddRemark,
    TaskSign,
    SmsPhoneCustomerStopManage,
    CountDown,
    OverdueDeductMoneyModal,
    ExhibitionPeriodModal,
    OfflineRepaymentModal,
    MydcOverdueMoneyModal,
    AiPlayModal
  },
  beforeRouteEnter(to, from, next) {
    fromPath = from.fullPath
    next((vm: CollectionWorkbench) => {
      if (from.fullPath === '/' && vm.enterRoute !== '/') return;
      if (from.name === 'mediation-workbench') {
        vm.setWorkRouter(true);
      }
      vm.setEnterRoute(from.fullPath);
    });
  },
})
export default class CollectionWorkbench extends Vue {
  @Prop({
    type: Object, default() {
      return { caseNumber: null, uid: null }
    }
  })
  private readInfo;
  @Prop({ type: Boolean, default: false }) private isWorkOrder;

  @Ref("overdueDeductMoneyModal") private overdueDeductMoneyModal!: any;
  @Ref("lifecyclePressureModal") private lifecyclePressureModal!: any;
  @Ref("derateApplyModal") private derateApplyModal!: any;
  @Ref("exhibitionPerioModal") private exhibitionPerioModal!: any;
  @Ref("offlineRepaymentModal") private offlineRepaymentModal!: any;
  @Ref("mydcOverdueMoneyModal") private mydcOverdueMoneyModal!: any;
  @Ref("aiPlayModal") private aiPlayModal!: any;

  @State private controlResource;
  @State private recommendStartTime: string;

  @Dependencies(IntegratedManagement) private integratedManagement: IntegratedManagement;
  @Dependencies(DerateApplyModalService) private derateApplyModalService: DerateApplyModalService;
  @Dependencies(ConstantConfigService) private constantConfigService: ConstantConfigService;
  @Dependencies(CustomerGroupManageService) private customerGroupManageService: CustomerGroupManageService;
  @Dependencies(DeductMoneyInquireService)
  private deductMoneyInquireService: DeductMoneyInquireService;
  @Dependencies(RecommendService) private recommendService: RecommendService;
  @Dependencies(HeccSoftphoneService) private heccSoftphoneService: HeccSoftphoneService;
  @Dependencies(OfflineRepaymentService)
  private offlineRepaymentService: OfflineRepaymentService;
  @State(state => state.workCall)
  private workCallData;


  private contactNumber = [];
  private activeName: string = 'case-info-tab';
  private activeNameFlow: string = 'tele-flowing-tab';
  private tabs: any[] = [];
  private tabsFlowing: any[] = [];
  private stopAuth: any = {
    0: 20200120,
    1: 20300420,
    2: 2515600121,
    3: 2515500320,
    4: 1210100120,
    5: 1210400120,
    9: 20200120
  }
  private audioTextList: any[] = [];
  private auths: any = {} // 委外工作台权限控制
  private dialog = {
    audioTextModalVisible: false,
    stop: false,
    taskFlag: false,
    remarkFlag: false,
    caseAdjustment: false,
    collect: false,
  };
  private casePhones: any = true;
  private curKey = 1;
  private scorlltabs: any[] = [];
  private addRecordInfo: any = {};
  private passData: any = {};
  private telCodeTimer: any = null;
  private isDisabledPrevBtn = false;
  private count = 0;
  private auth: Record<string, any> = getAuthBtn(this.$route.query.from);
  private tagList: any = [];
  private clearTime: any = null;
  private keyCodeTime: boolean = false;
  private browserType: any = CommonService.getBrowserType();
  private model: any = {
    typeId: "",
    caseNumber: "",
    customerName: "",
    note: ""
  };
  private rules: any = {
    typeId: { required: true, message: "请选择调整去向" },
    note: { required: true, message: "请输入调整理由" }
  };
  private fromFullPath: string;
  private list: boolean = false;
  private remarkList: any[] = []
  private page: any = {
    pageNum: 0,
    size: 5
  }
  private listMore: boolean = true;
  private likeStatus: number = 1; // 0: 未点赞 1: 已点赞
  private dialTime: number = 0; // 通话时长记录
  private phoneDuration: any = null;
  private dialingFlag: boolean = false; // 是否拨打电话
  private establishedFlag: boolean = false; // 是否接通电话
  private dialMin: number = 0; // 通话时长最小值
  private establishing: boolean = false; // 通话中
  private deductMoneyModalData: DeductMoneyData = {
    caseNumber: "",
    customerName: "",
    orderDeductAmountMin: 0,
    orderDeductAmountMax: 0,
    billDeductAmountMin: 0,
    billDeductAmountMax: 0,
  };
  private offlineCustomerInfo:any = {};
  private stopTraceValues: any = {};
  private mydcOverdueMoneData:any ={}
  private manualSingleFrontDataSubscribe: any = null;
  private screenSharingPage:any = null;
  private screenData: any = null;
  // 同屏协助的定时器
  private pollingInterval: any = null;
  private pollingCount: number = 0;
  private maxPollingAttempts: number = 20;
  private pollingIntervalDuration: number = 2000;

  // 定时器
  private interval:any =null;
  private interCount:number = 0;
  private interMaxPollingAttempts: number = 120;
  private interPollingIntervalDuration: number = 1000;

  //  全局loading
  private fullScreenLoading: any = null;

  // AI剧本状态
  private aiPlayStatus: string = '';

  @State private userData: any;
  @Sort.State private multiSort;
  @SoftphoneMutations.State private sessionId: string;

  @SoftphoneMutations.State private message: any;
  @SoftphoneMutations.State private readonly;
  @SoftphoneMutations.State private autoSummaryInfo;
  @SoftphoneMutations.State private isHangup;
  @SoftphoneMutations.State private agentIsCalling;
  @CollectionWorkbenchStore.State private nextCaseInfo;
  @CollectionWorkbenchStore.State private outboundData;
  @SoftphoneMutations.State private workRouter;
  @SoftphoneMutations.State private inboundWorkRouter;
  @SoftphoneMutations.State private aiChatMessageMiniVisible;
  @SoftphoneMutations.State private aiPlayBtnVisible;
  @SoftphoneMutations.State private isEstablished;
  @SoftphoneMutations.State private screenCallId;
  @CollectionWorkbenchStore.State private caseEventType;
  @CollectionWorkbenchStore.State private enterRoute;
  @CollectionWorkbenchStore.State private specialSceneType;
  @CollectionWorkbenchStore.State private caseInfo;
  @CollectionWorkbenchStore.State private isSpeicalCase;

  @SoftphoneMutations.Mutation private setConnId;
  @SoftphoneMutations.Mutation private setAgentIsCalling;
  @SoftphoneMutations.Mutation private setIsEstablished;
  @SoftphoneMutations.Mutation private setTimer;
  @SoftphoneMutations.Mutation private setIsAllowCall;
  @SoftphoneMutations.Mutation private setIsReadonly;
  @SoftphoneMutations.Mutation private setIsLogin;
  @SoftphoneMutations.Mutation private setIsReady;
  @SoftphoneMutations.Mutation private setRecordInfo;
  @CollectionWorkbenchStore.Mutation private setBaseCaseInfo;
  @SoftphoneMutations.Mutation private setWorkRouter;
  @SoftphoneMutations.Mutation private setInboundWorkRouter;
  @SoftphoneMutations.Mutation private setAiChatMessageVisible;
  @SoftphoneMutations.Mutation private setAiChatMessageMiniVisible;
  @SoftphoneMutations.Mutation private setAiCallVisible;
  @SoftphoneMutations.Mutation private setAiPlayBtnVisible;
  @CollectionWorkbenchStore.Mutation private setCaseEventType;
  @CollectionWorkbenchStore.Mutation private setCallEventType;
  @CollectionWorkbenchStore.Mutation private setEnterRoute;
  @CollectionWorkbenchStore.Mutation private setSpecialSceneType;
  @CollectionWorkbenchStore.Mutation private setIsSpeicalCase;
  @Sort.State private recommendField;
  @Sort.State private filterTab;
  @caseBack.Action private closeCase;
  @workspaceModule.Mutation private  updateWorkbenchPayment;

  @Dependencies(SoftphoneService)
  private softphoneService: SoftphoneService;
  @Dependencies(Softphone)
  private softphoneWs: Softphone;
  @Dependencies(CollectionWorkbenchService)
  private collectionWorkbenchService: CollectionWorkbenchService;
  @Dependencies(CaseInfoSpaceService)
  private caseInfoSpaceService: CaseInfoSpaceService;
  @Dependencies(CaseFollowSpaceController)
  private caseFollowSpaceController: CaseFollowSpaceController;
  @Dependencies(TelCodeManageService) private telCodeManageService: TelCodeManageService;

  @Watch('$route') private routeChange(to: any, from: any) {
    this.queryCheckBlackCase();
    if (to.params.id !== from.params.id) {
      this.curKey = new Date().getTime();
      this.setIsReadonly(false);
      // 案件切换时，统一清空呼入状态，避免影响下一个案件的小结电话码入参判断，但呼入进线场景(workbenchType=in)除外。
      if (to.query.workbenchType !== 'in') {
        this.setCallEventType('');
      }
    }
    if (this.$route.query.auth) {
      this.activeName = 'case-info-tab';
      this.activeNameFlow = 'tele-flowing-tab';
      this.auth = getAuthBtn(this.$route.query.from);
    }
    if (this.$route.query.from) {
      this.auth = getAuthBtn(this.$route.query.from);
    }
    if (this.$route.query.callType === '10') {
      this.getLikeStatus();
      this.getdialTimeMin();
      this.dialTime = 0;
      this.dialingFlag = false;
      this.establishedFlag = false;
      this.establishing = false;
      this.closeCase(); // 去除案件返回按钮
      // 关闭所有弹窗
      this.dialog = {
        audioTextModalVisible: false,
        stop: false,
        taskFlag: false,
        remarkFlag: false,
        caseAdjustment: false,
        collect: false,
      };
      this.$msgbox.close();
    }
    // 切换案件池时，关闭AI对话框
    this.setAiChatMessageVisible(false);
    this.setAiChatMessageMiniVisible(false);
    this.setAiPlayBtnVisible(false);

    // 判断是否显示AI弹窗，目前只有点AI弹窗iframe“监听”按钮进入才显示
    if (this.$route.query.aiDialog !== 'visible') {
      this.setAiCallVisible(false);
    }
  }

  @Watch("isHangup") private changeIsHangup(val) {
    if (val) {
      (this.$refs['contactInfo'] as any).refresh();
    }
  }

  @Watch("workRouter") private changeWorkRouter(val) {
    if (val) {
      this.activeName = 'case-info-tab';
    }
  }

  @Watch("caseInfoUid") private caseInfoUidChange(val) {
    if (val) {
      const controlResource = this.controlResource || [];
      if(this.auth?.aiPlay && controlResource?.findIndex(x => x?.id === this.auth?.aiPlay) > -1){
          this.queryAiPlayStatus();
      }
    }
  }


  private get tenantCode() {
    return this.userData?.selectTenant?.tenantCode;
  }

  get isNotReadonlyAndNotOuter() {
    return !this.readonly
  }

  get caseInfoUid() {
    return this.passData.uid || this.readInfo.uid;
  }

  get isControl() {
    return this.passData?.currentCollectorId === this.userData?.userId?.toString();
  }

  get isAssist() {
    return this.passData?.assistCollectorId === this.userData?.userId?.toString();
  }

  get authLifecyclePressure() {
    const type = this.$common.getUrlParam("type");
    return type === "OUTER" ? 16001010 : 15001010;
  }

  get enterWorkbench() {
    //委外待分配池、委外客户列表、工单 进入工作台
    const arr = ['OUT-ASSIGNED', 'OUTER-CLIENT'];
    return arr.includes(this.specialSceneType) || this.isWorkOrder
  }

  private get authControlMethod() {
    return (
      (this.controlResource || []).findIndex(
        (x) => x.id === authControl(this.$route.query.from).checkBox
      ) > -1
    );
  }

  private get isHeccAgent() { // 判断是否是自研呼叫中心
    return this.userData.agentType === AGENT_TYPE.HECC
  }


  /**
   * 查询案件黑名单状态
   */
  private queryCheckBlackCase(){
    this.caseInfoSpaceService.queryCheckBlackCase({ caseNumber: this.$route.params.id || this.readInfo.caseNumber})
    .subscribe(data => {
      if (data && typeof data === 'object') {
        const blackCaseFlag = data?.data?.blackCaseFlag;

        // 重置状态
        this.setIsSpeicalCase(false);
        this.setIsReadonly(false);


        // 黑名单案件标识：Y-是(不支持进入工作台)，N-否（都可访问），TY-停催可访问(只读)，TN-停催(不支持进入工作台)，NT-未停催（都可访问）
        switch (blackCaseFlag) {
          case 'Y':
          case 'TN':
            // 特殊敏感案件，不支持进入工作台
            this.setIsSpeicalCase(true);
            break;
          case 'TY':
            this.setIsReadonly(true);
            break;
          case 'N':
          case 'NT':
          default:
            // 正常访问或未停催，保持默认状态
            break;
        }
      }
    })
  }

  private queryAiPlayStatus(){
     this.caseInfoSpaceService.queryAiPlayStatus({ uid: this.caseInfoUid})
    .subscribe(data => {
      // NULL或空表示无推荐剧本，Y表示有新剧本数据，N表示老数据
      if (data && typeof data === 'object') {
        const status = data?.status;
        this.aiPlayStatus = status || ''; // 存储 status
        if(['N','Y'].includes(data?.status)){
          this.setAiPlayBtnVisible(true)
        }else{
          this.setAiPlayBtnVisible(false)
        }
      }else{
        this.aiPlayStatus = ''; // 清空 status
        this.setAiPlayBtnVisible(false)
      }
    })
  }


  private judgeWorkbenchTab(item) {
    // 风险调额信息tab
    const tab = ["risk-info-tab"];
    if (this.enterWorkbench) {
      const auth =
        !this.auths[item.name] ||
        this.controlResource.findIndex((i) => i.id === this.auths[item.name]) >
          -1;
      const isShowTab = !tab.includes(item.name);
      return auth && isShowTab;
    } else {
      return (
        !this.auths[item.name] ||
        this.controlResource.findIndex((i) => i.id === this.auths[item.name]) >
          -1
      );
    }
  }

  /**
   * 获取当前案件号
   */
   private get getCurrentCaseNumber() {
    return this.$route.params.id || this.passData.caseNumber || this.readInfo.caseNumber;
  }

  /**
   * 获取短信流水tab->工作手机->表单电话号码options
   */
  private phoneWorkOptions(options) {
    this.contactNumber = options;
  }

  private onActivated() {
    this.lifecyclePressureModal.LifecyclePressureModalVisible = true;
  }

  private onAiChatMessageShow() {
    this.setAiChatMessageVisible(true);
    this.setAiChatMessageMiniVisible(false);
  }

  private onAiPlayShow(){
     window.$$TraceSdk?.trace?.({
        label: "AI剧本按钮",
        xAreaId: 179,
        xBtnId: 624,
        xAreaAttachValue: this.getCurrentCaseNumber,
      });
    if(this.aiPlayModal && this.aiPlayModal.aiPlayModalVisible === false){
       this.aiPlayModal.aiPlayModalVisible = true;
    }
  }

   private startPolling() {
    this.pollingInterval = setInterval(() => {
      if (this.pollingCount >= this.maxPollingAttempts) {
        clearInterval(this.pollingInterval);
        this.pollingInterval = null;
        return;
      }
      console.info('同屏辅助发送postmessage',JSON.stringify(this.screenData))
      this.screenSharingPage.postMessage({
        type: 'CREATE_SHARING',
        data: {
          ...this.screenData,
        }
      }, '*');

      this.pollingCount++;
    }, this.pollingIntervalDuration);
  }

  private handleCreateSharingReceive() {
    if (this.pollingInterval) {
      clearInterval(this.pollingInterval);
      this.pollingInterval = null;
    }
  }

  private handleScreenSharing(){
    // 判断是否已经发起同屏辅助，发起过就不让再发起
    const sameScreenRead = CommonService.getShareSharingStorge();
    if (sameScreenRead && sameScreenRead.toString() === 'true') {
       this.$message.error("您已经发起过同屏辅助，请勿重复发起");
       return;
    }
    const { eventType ,userData:newUserData, data }= this.message;
    const userData = newUserData || data?.userData;
    const caseNumber = this.getCurrentCaseNumber ;
    let bool = true;
    if(['EVENT_ATTACHEDDATACHANGED','EVENT_ESTABLISHED','EVENT_INCALL'].includes(eventType)){
       if(userData && ( userData?.s_casenumber === caseNumber || userData?.caseNumber === caseNumber)){
          bool = false;
        }
    }
    if(bool){
        this.$message.error("只有通话中，且通话中是当前案子的客户才能同屏辅助");
        return;
    }
    const callId = this.addRecordInfo.callId || this.screenCallId;
    this.collectionWorkbenchService.createScreenData({ callId, caseNumber}).subscribe(res => {
      if ([400, 422, 500].includes(res)) {
        return;
      }
      this.screenData = res;
      const newOrigin = CommonService.getOriginScreenSharing();
      CommonService.setShareSharingStorge("true")
      const page = window.open(`${newOrigin}copilotplayerui/#/player`, 'copilotPlayerWindow');
      this.screenSharingPage = page;
      this.startPolling();
    });
  }

  private getAuth(id) {
      return  (this.controlResource || []).findIndex((x) => x.id === id ) > -1
  }

  private clearInter() {
    clearInterval(this.interval);
    this.interval = null;
    this.interCount = 0;
    this.fullScreenLoading?.close()
  }

    private handleDerateApply(requestSerial){
        this.derateApplyModalService
          .getAmountResult({
             requestSerial
          })
          .subscribe((res) => {
          if (typeof res === "number") {
             this.clearInter();
          }else if (res?.code !== 10000015){
                  if (res?.data?.message) {
                        this.$notify.error({
                          title: "",
                          message: `${res?.data?.message}`,
                          customClass: "derate-apply-new-notify",
                        });
                  }
                  if(this.derateApplyModal){
                    this.derateApplyModal.modalVisible = true;
                    this.derateApplyModal.modalInfo = { ...res.data };
                  }
                  this.clearInter()
            }
          });
    }

  private derateApply() {
    let defaultAdjustType = "";
     if(this.getAuth(this.auth?.generalDeduction)){
           defaultAdjustType = "普通减免";
     }else if(this.getAuth(this.auth?.particularDeduction)){
           defaultAdjustType = "特殊减免";
     }else if(this.getAuth(this.auth?.badDebtRelief)){
           defaultAdjustType = "账损减免";
     }
     this.fullScreenLoading = Loading.service({
        fullscreen: true,
        lock: true,
        text: ""
      });
     this.derateApplyModalService
      .getAmount({
        uid: this.caseInfoUid,
        adjustType: defaultAdjustType,
        adjustExceed: "O",
      })
      .subscribe((res) => {
          if (res?.code === 200) {
            this.interval = setInterval(() => {
              if (this.interCount >= this.interMaxPollingAttempts) {
                this.$notify.error("系统请求超时，请稍后再试");
                this.clearInter();
                return;
              }
              this.handleDerateApply(res?.data?.requestSerial);
              this.interCount++;
            }, this.interPollingIntervalDuration);
         } else {
               this.fullScreenLoading?.close()
         }
      });
  }

  private manualFrontResultData(requestSerial,showVisible){
      this.deductMoneyInquireService
      .manualFrontResultData({ requestSerial })
      .subscribe((res) => {
        if (typeof res === "number") {
          // 接口抛错，异常了
          this.clearInter();
        } else if (res?.code !== 10000015) {
          this.deductMoneyModalData = res.data;
          if(showVisible){
             this.overdueDeductMoneyModal.deductMoneyVisible = true;
          }
          this.clearInter();
        }
      });
  }

  private handleCommand(command) {
    switch (command) {
      default:
      case 'derate-apply-new': // 减免申请新
          this.derateApply()
          break;
      case 'deduct-money':
        this.deductions(this.passData);
        break;
      case 'overdue-deduct-money':
        if(this.tenantCode === 'shuhe'){
            const vm = new Vue();
            const menuResource = vm.$store.state.menuResource || [];
            if(menuResource.findIndex((x) => x.id === 1043) <= -1){
              this.$message.error('操作失败，无【扣款面板】权限！');
              return;
            }
            this.updateWorkbenchPayment({caseNumber: this.getCurrentCaseNumber});
        }else if(this.tenantCode === 'mydc'){ // 蚂蚁贷超
            this.mydcOverdueMoneData= {
                  ...this.caseInfo
            }
            if(this.mydcOverdueMoneyModal){
              this.mydcOverdueMoneyModal.deductMoneyVisible = true;
            }
        }else{
            this.fullScreenLoading = Loading.service({
              fullscreen: true,
              lock: true,
              text: ""
            });
            this.deductMoneyInquireService
              .manualFrontData({ uid: this.caseInfoUid })
              .subscribe((res) => {
                if(res?.code === 200){
                  this.interval = setInterval(() => {
                    if (this.interCount >= this.interMaxPollingAttempts) {
                      this.$notify.error("系统请求超时，请稍后再试");
                      this.clearInter();
                      return;
                    }
                    this.manualFrontResultData(res?.data?.requestSerial,true);
                    this.interCount++;
                  }, this.interPollingIntervalDuration);
                }else{
                    this.fullScreenLoading?.close()
                }
              });
        }

        break;
      case "exhibition-period-apply":
        this.integratedManagement
          .negotiateRepaymentRepayment({
            caseNumber: this.getCurrentCaseNumber,
          })
          .subscribe((res) => {
            if (res !== 422 && res !== 500) {
              this.exhibitionPerioModal.infoModal = { ...res };
              if (this.authControlMethod) {
                const arr = res.orders.filter(
                  (v) => v.supportNotary === true && v.inNotary === false
                );
                if (arr.length === 0) {
                  return this.$message.warning(
                    "该用户不存在符合【协商还款】的订单"
                  );
                }
                this.exhibitionPerioModal.modalVisible = true;
              } else {
                this.exhibitionPerioModal.modalVisible = true;
              }
            }
          });
        break;
        case 'offline-repayment-appointment':
          this.offlineRepaymentService
          .getCustomerInfo({
            caseNumber: this.getCurrentCaseNumber,
          })
          .then((res) => {
            if(!res || typeof res !== 'object') return;
            this.offlineCustomerInfo = res?.data || {};
            this.offlineRepaymentModal.modalVisible = true;
          });
          break;
    }
  }

  private manualSingleFrontData(value) {
     this.fullScreenLoading = Loading.service({
              fullscreen: true,
              lock: true,
              text: ""
            });
    this.deductMoneyInquireService
      .manualFrontData({ uid: this.caseInfoUid, deductType: value })
      .subscribe((res) => {
         if(res?.code === 200){
            this.interval = setInterval(() => {
              if (this.interCount >= this.interMaxPollingAttempts) {
                this.$notify.error("系统请求超时，请稍后再试");
                this.clearInter();
                return;
              }
              this.manualFrontResultData(res?.data?.requestSerial, false);
              this.interCount++;
            }, this.interPollingIntervalDuration);
          }else{
              this.fullScreenLoading?.close()
          }
      });
  }


  private getOuterCase() {
    if (this.caseEventType === 'OUTER-TEAM') {
      this.auths = {
        'payment-transaction-tab': 16001008,
        'app-data-tab': 16001004,
        'lawyer-letter-tab': 16001005,
        'customer-tab': 16001009,
        'credit-tab': 'unShow'
      }
    }
    if (this.caseEventType === 'OUTER-PERSON') {
      this.auths = {
        'payment-transaction-tab': 16001008,
        'app-data-tab': 16001004,
        'lawyer-letter-tab': 16001005,
        'customer-tab': 16001009,
        'credit-tab': 'unShow'
      }
    }
  }


 private closeSharingPage() {
     const sameScreenRead = CommonService.getShareSharingStorge();
     if (sameScreenRead && sameScreenRead.toString() === 'true') {
       // 清空定时器
      this.handleCreateSharingReceive();
       // 关闭页面
        if(this.screenSharingPage){
          this.screenSharingPage?.close();
        }else{
          const newWindow = window.open('', 'copilotPlayerWindow');
          if (newWindow) {
              newWindow.close();
          }
        }
        CommonService.setShareSharingStorge('false')
     }
  }


  private mounted() {
    this.initSome();
    if (this.$route.query.callType === '10'){
       this.initRecommend();
    }

     window.addEventListener('beforeunload', (message) => {
      this.closeSharingPage()
    });

     window.addEventListener('message', (message) => {
      // CREATE_SHARING_RECEVIE 表示接收到消息
      if (message.data?.type === 'CREATE_SHARING_RECEVIE') {
          this.handleCreateSharingReceive()
      }else if (message.data.type === 'CLOSE_WINDOW') {
         this.closeSharingPage()
      }
    });
  }

  private created() {
    this.queryCheckBlackCase();
    this.getOuterCase();
    delete require.cache[require.resolve('./case-info-module')];
    delete require.cache[require.resolve('./flowing-module')];
    const { tabs } = require('./case-info-module');
    const { tabsFlowing } = require("./flowing-module");
    this.tabs = tabs;
    this.tabsFlowing = tabsFlowing;

    const [firstTab = { name: this.activeName }] = tabs;
    const [firstFlowingTab = { name: this.activeNameFlow }] = tabsFlowing;
    this.activeName = firstTab.name;
    this.activeNameFlow = firstFlowingTab.name;

    // 清空addRecordInfo,防止切换案件直接总结记录了其他案件通话记录的callId
    this.setRecordInfo();

    // 案件切换时，统一清空呼入状态，避免影响下一个案件的小结电话码入参判断，但呼入进线场景(workbenchType=in)除外。
    if (this.$route.query.workbenchType !== 'in') {
      this.setCallEventType('');
    }
  }

  private onDevtoolsChange(isOpen) {
    this.performTrace(isOpen);
    this.control(isOpen);
  }

  private control (open) {
    if (this.browserType !== 'chrome' && open) {
      this.$router.push('/');
      this.$message.error('禁止违法浏览器调用控制台！');
    }
  }

  private performTrace (can) {
    if (can) {
      window.$$TraceSdk.trace({
        eventName: '开发者工具监控',
        eventType: '$devtools_detect',
        content: 'aresui工作台开发者工具打开',
        browserType: this.browserType,
      })
    }
  }
  private initDevtoolsDetect() {
    addListener(this.onDevtoolsChange);
    launch();
  }

  private initSome() {
    if (process.env.NODE_ENV !== "development") {
      this.initDevtoolsDetect();
    }

    if (!this.userData.isOpenPaste) {
      let keyCodeTime: any = this.keyCodeTime;
      const $message: any = this.$message;
      let clearTime: any = this.clearTime;
      this.$nextTick(() => {
        const caseTab = (this.$refs['case-tab'] as any);
        const casePhoneTab = (this.$refs['case-phone-tab'] as any);
        if (caseTab) {
          caseTab.oncopy = () => {
            this.$message.info('禁止复制！');
            return false;
          }
        }
        if (casePhoneTab) {
          casePhoneTab.oncopy = () => {
            this.$message.info('禁止复制！');
            return false;
          }
        }
      });
      document.onkeydown = function (event) {
        if (event.keyCode === 91) {
          clearTimeout(clearTime);
          keyCodeTime = true;
          document.onkeyup = function (e) {
            clearTime = setTimeout(() => {
              keyCodeTime = false;
            }, 10);
          }
          return false;
        }
        if (event.keyCode === 65 && keyCodeTime) {
          $message.info('禁止工作台全局复制！');
          return false;
        }
        if (event.ctrlKey && event.keyCode === 65) {   //禁用ctrl + a 功能
          $message.info('禁止工作台全局复制！');
          return false;
        }
      }
    }
  }

  private queryAsrTextResult(row) {
    this.caseFollowSpaceController
      .queryAsrTextResult({
        callId: row.callId,
        callType: row.callType,
      })
      .subscribe((res: []) => {
        if (Array.isArray(res)) {
          this.audioTextList = res;
          this.dialog.audioTextModalVisible = true;
        }
      });
  }

  private handleClickAudioText(row) {
    if (row.callId) {
      this.queryAsrTextResult(row);
    } else if (row.bizSerial && !row.collectionContent) {
      this.queryAsrTextResult({ callId: row.callSerial, callType: "zcAi" });
    } else {
      if (row.sourceName === "鲲鲤") {
        const arr = row.collectionContent
          ?.slice(0, row.collectionContent.length - 1)
          .split("】【");
        const newarr = arr?.reduce((pre, cur) => {
          const tmpArr = pre;
          const content = cur.split("：")[1];
          const role = cur.includes("机器人：")
            ? "R"
            : cur.includes("客户：")
            ? "C"
            : "";
          const statementId = (Math.random() + new Date().getTime())
            .toString(32)
            .slice(0, 8);

          pre.push({
            content,
            role,
            statementId,
          });
          return tmpArr;
        }, []);
        if (Array.isArray(newarr)) {
          this.audioTextList = newarr;
          this.dialog.audioTextModalVisible = true;
        }
      } else {
        let arr;
        try {
          arr = JSON.parse(row.collectionContent);
        } catch (e) {
          console.log(e);
        }
        const newarr = arr?.reduce((pre, cur) => {
          const tmpArr = pre;
          const content = cur.content;
          const role = "R";
          const statementId = (Math.random() + new Date().getTime())
            .toString(32)
            .slice(0, 8);
          pre.push({
            content,
            role,
            statementId,
          });
          return tmpArr;
        }, []);
        if (Array.isArray(newarr)) {
          this.audioTextList = newarr;
          this.dialog.audioTextModalVisible = true;
        }
      }
    }
  }

  private addSummary(row){
     (this.$refs['contactInfo'] as any).addSummaryFn(row.contValue, row);
  }

  private getEffectTypes() {
    return new Promise<void>((resolve, reject) => {
      this.customerGroupManageService.getEffectTypes().subscribe(data => {
        this.tagList = Array.isArray(data) ? data : [];
        resolve()
      }, err => reject(err));
    })
  }

  private visibleCustomerStop() {
    if (this.passData.stopCollectionStatus === 'YES') {
      return this.$message.warning('该客户已停催');
    }
    this.dialog.stop = true
    this.stopTraceValues = {
      cancel: 223,
      submit: 222,
    }
  }

  private back() {
    if (this.$route.query.callType === '10') {
      this.backRecommend();
    } else if (this.workRouter) {
      const url = this.userData.departmentType === 'OUTER' ? '/outsource-collection-manage/out-person-case-manage' : '/telephone-collection-manage/tel-person-case-manage';
      this.setWorkRouter(false);
      this.setInboundWorkRouter(false);
      this.$router.push(url);
    } else if (this.enterRoute && this.enterRoute !== '/') {
      this.$router.push(this.enterRoute);
    } else { // 兜底，理论上不会触发这一步
      this.$router.back();
    }
    this.setEnterRoute('');
  }

  /**
   * @description: 扣款
   */
  private deductions(passData) {
    const uid = passData.uid;
    const caseNumber = window.btoa(passData.caseNumber)
    window.open(`${window.location.origin}/accountingui/#/trialDeductQuery?layout=0&appName=ares&caseNumber=${caseNumber}&uid=${uid}`)
  }

  private destory() {
    if (this.telCodeTimer) {
      clearInterval(this.telCodeTimer)
    }
    if(this.interval){
       clearInterval(this.interval);
    }
  }

  private passOutData(data) {
    this.passData = data
    this.foldList()
  }

  private beforeDestroy() {
    this.setWorkRouter(false);
    this.setInboundWorkRouter(false);
    this.setIsReadonly(false);
    this.setIsEstablished(false);
    this.setCaseEventType('');
    this.setCallEventType('');
    this.setSpecialSceneType('');
    this.setAiChatMessageVisible(false);
    this.setAiChatMessageMiniVisible(false);
    this.setAiPlayBtnVisible(false);
    this.setIsSpeicalCase(false);
    this.aiPlayStatus = ''; // 清空 AI 剧本状态
    document.onkeydown = null;
    this.clearPhoneTimer();
    this.handleCreateSharingReceive();

    if (this.manualSingleFrontDataSubscribe) {
      this.manualSingleFrontDataSubscribe.unsubscribe();
    }
    if (process.env.NODE_ENV !== "development") {
      removeListener(this.onDevtoolsChange);
      stop();
    }
    if(this.interval){
       clearInterval(this.interval);
    }
  }


  private autoSummary() {
    const params = {
      callId: this.addRecordInfo.callId,
      caseNumber: this.$route.params.id,
      contId: this.autoSummaryInfo.contId,
      contPhone: this.autoSummaryInfo.contPhone
    }
    this.caseFollowSpaceController.autoFollowup(params).subscribe(res => {
      console.log(res)
    })
  }

  private addTaskSuccess() {
    if (this.$refs['case-info-tab']) {
      (this.$refs['case-info-tab'] as any).refresh();
    }
  }

  private addRemarkSuccess() {
    if (this.$refs['case-info-tab']) {
      (this.$refs['case-info-tab'] as any).refresh();
    }

    if (this.$refs['note-tab']) {
      (this.$refs['note-tab'] as any).refresh();
    }

    this.dialog.remarkFlag = false;
  }

  private refreshTelCodeList() {
    if (this.$refs['tele-flowing-tab']) {
      (this.$refs['tele-flowing-tab'] as any).refresh();
    }
  }

  private closeDialog(dom) {
    const el = (this.$refs[dom] as any);
    if (el && el.reset) {
      el.reset();
    }
  }

  private prevCase() {
    let prevCasePage: any;
    let params: any;

    if (this.nextCaseInfo.size !== 1) {
      params = {
        ...this.nextCaseInfo,
        index: this.nextCaseInfo.index - 2
      }
      if (this.nextCaseInfo.index - 2 < 0 && this.nextCaseInfo.page === 0) {
        this.isDisabledPrevBtn = false;
        this.$message.info('没有上一条案件');
        return;
      }
    } else {
      prevCasePage = this.nextCaseInfo.page - 1;
      params = {
        ...this.nextCaseInfo,
        page: prevCasePage,
        index: 0
      }
    }

    if (prevCasePage < 0) {
      this.isDisabledPrevBtn = false;
      this.$message.info('没有上一条案件');
      return;
    }
    this.setBaseCaseInfo(params);
    this.nextCase();
  }

  private nextCase() {
    if (this.isDisabledPrevBtn) return;
    this.isDisabledPrevBtn = true;
    let sortName = this.multiSort[fromPath];
    // 推荐排序
    if (this.$route.query.from === "0" && this.recommendField.length) {
      sortName = this.recommendField
    }
    const queryNextCaseInfo = {
      mormal: this.caseInfoSpaceService.queryNextCaseInfo,
      outer: this.caseInfoSpaceService.queryNextCaseInfoOuter,
      synthesize: this.caseInfoSpaceService.queryNextCaseInfoSynthesize,
    }
    const handleResponseAfter = (res, callback) => {
      this.isDisabledPrevBtn = false;
      if (res.result === '200') {
        this.setBaseCaseInfo({
          ...this.nextCaseInfo,
          index: res.index,
          page: res.page,
          size: res.size,
          currentCaseNumber: res.caseNumber
        })
        callback()
      } else {
        if (res.result === '201' || res.result === '202') {
          return this.$message.info(res.description)
        }
      }
    }
    let param = {};
    Object.keys(this.nextCaseInfo).map((item) => {
      if (this.nextCaseInfo[item] === 0 || this.nextCaseInfo[item] && this.nextCaseInfo[item].length !== 0 && this.nextCaseInfo[item] !== '') {
        param[item] = this.nextCaseInfo[item];
      }
    });
    // 筛选 tab
    if (this.filterTab[fromPath]) {
      param = { ...param, ...this.filterTab[fromPath] }
    }
    if (this.$route.query.from === '4') {
      queryNextCaseInfo.synthesize(param)
        .subscribe(res => {
          this.activeName = 'case-info-tab';
          this.activeNameFlow = 'tele-flowing-tab'
          handleResponseAfter(res, () => {
            this.$router.replace(`/collection-workbench/${this.$common.Encrypt(res.caseNumber)}?uid=${res.uid}&from=${this.$route.query.from}&permission=${this.$route.query.permission}`)
          });
        })
    } else if (this.$route.query.type === "OUTER") {
      param['entrustEndDateMin'] = param['entrustEndDate']?.length ? param['entrustEndDate'][0] : undefined;
      param['entrustEndDateMax'] = param['entrustEndDate']?.length ? param['entrustEndDate'][1] : undefined;
      delete param['entrustEndDate'];
      param['entrustStartDateMin'] = param['entrustStartDate']?.length ? param['entrustStartDate'][0] : undefined;
      param['entrustStartDateMax'] = param['entrustStartDate']?.length ? param['entrustStartDate'][1] : undefined;
      delete param['entrustStartDate'];
      param['latelyFollowupTimeMin'] = param['latelyFollowupTime']?.length ? param['latelyFollowupTime'][0] : undefined;
      param['latelyFollowupTimeMax'] = param['latelyFollowupTime']?.length ? param['latelyFollowupTime'][1] : undefined;
      delete param['latelyFollowupTime'];

      queryNextCaseInfo.outer(param, sortName)
        .subscribe(res => {
          handleResponseAfter(res, () => {
            this.activeName = 'case-info-tab';
            this.activeNameFlow = 'tele-flowing-tab'
            this.$router.replace(`/collection-workbench/${this.$common.Encrypt(res.caseNumber)}?uid=${res.uid}&type=OUTER&from=${this.$route.query.from}&permission=${this.$route.query.permission}`)
          });
        })
    } else {
      queryNextCaseInfo.mormal(param, sortName)
        .subscribe(res => {
          handleResponseAfter(res, () => {
            this.activeName = 'case-info-tab';
            this.activeNameFlow = 'tele-flowing-tab'
            this.$router.replace(`/collection-workbench/${this.$common.Encrypt(res.caseNumber)}?uid=${res.uid}&from=${this.$route.query.from}&permission=${this.$route.query.permission}`)
          });
        })
    }
  }

  // 下一个案件 —— 预测外呼
  private login() {
    if(this.isHeccAgent){
        this.heccSoftphoneService.operateAgentStatus({operateStatus:'ONLINE',sessionId:this.sessionId}).subscribe(res => {
           if(typeof res === 'number'){
                return;
            }
            this.heccSoftphoneService.operateAgentStatus({operateStatus:'READY',sessionId:this.sessionId}).subscribe(operRes => {
                if(typeof operRes === 'number'){
                  return;
                 }
                window.$logReport(`HTTP hecc就绪LOG_collectionWorkbench > login(下一个案件) ==> sessionId is ${this.sessionId};agentReadyRes is ${JSON.stringify(operRes)}`);
            })
            this.$router.replace("/loading");
        })
    }else{
        this.softphoneService.agentOnline({}, this.sessionId).subscribe(res => {
              if (res.result === 0) {
                this.softphoneService.agentReady({}, this.sessionId).subscribe(res => {
                  window.$logReport(`HTTP gensyswss 就绪LOG_collectionWorkbench > login(下一个案件) ==> sessionId is ${this.sessionId};agentReadyRes is ${JSON.stringify(res)}`)
                })
                this.$router.replace("/loading");
              }
            })
    }
  }

  private caseAdjustment(data) {
    this.getEffectTypes()
      .then(() => {
        this.model.caseNumber = data.caseNumber
        this.model.customerName = data.customerName
        this.dialog.caseAdjustment = true
      });
  }

  private onClickCommit() {
    const form: any = this.$refs.model;
    if (!form) return;
    form.validate(valid => {
      if (!valid) return;
      const params = {
        typeName: this.tagList.find(v => v.id === this.model.typeId).name,
        ...this.model,
        urlid: this.auth.b
      };
      this.customerGroupManageService
        .singleAdjustment(params)
        .subscribe(data => {
          if (data === '') {
            this.$message.success("操作成功！");
          }
          this.emitClose();
        });
    });
  }

  private emitClose() {
    const formModel: any = this.$refs['model']
    formModel.resetFields();
    this.dialog.caseAdjustment = false
  }

  /**
   * 获取更多注记
   */
  private moreRemark() {
    const { pageNum, size } = this.page
    this.getList(this.getCurrentCaseNumber, pageNum, size, 'desc')
  }

  private getList(caseNumber, page, size, sort) {
    this.caseInfoSpaceService.queryRecentCaseRemark({ caseNumber, page, size, sort })
      .subscribe(data => {
        const { content, totalElements } = data
        this.remarkList.push(...content)
        this.page.pageNum++
        this.listMore = totalElements !== this.remarkList.length
      })
  }

  private foldList() {
    this.list = false
    this.listMore = true
    this.page.pageNum = 0
    this.remarkList = []
    this.moreRemark()
  }

  /**
   * 推荐模式初始化
   */
  private initRecommend() {
    this.getLikeStatus();
    this.getdialTimeMin();
  }

  /**
   * 推荐-点赞/取消点赞
   */
  private handleLike(type) {
    const params = {
      caseNumber: this.getCurrentCaseNumber,
      type,
    };
    this.recommendService.like(params).subscribe(res => {
      if (res.code === 200) {
        this.$message({
          message: type === 1 ? '已成功点赞！' : '已取消点赞',
          type: type === 1 ? 'success' : 'info'
        });
        this.getLikeStatus();
      }
    })
  }

  /**
   * 推荐-获取点赞状态
   */
  private getLikeStatus() {
    this.recommendService.likeStatus(this.getCurrentCaseNumber)
      .subscribe(res => {
        this.likeStatus = res.data.status;
      })
  }

  /**
   * 推荐-收藏-确定
   */
  private collect(next?) {
    this.recommendService.collect({ caseNumber: this.getCurrentCaseNumber })
      .subscribe(res => {
        this.dialog.collect = false;
        if (res.code === 200) {
          if (next) {
            this.collectNext();
          } else {
            this.$message.success('收藏成功！');
          }
        } else {
          this.$message({ message: res.message });
        }
      })
  }

  /**
   * 推荐-下一个
   */
  private collectNext() {
    if (this.establishing) {
      this.$message.info('拨号或通话中，无法获取下一个案件！');
      return;
    }
    if (this.establishedFlag && this.dialTime < this.dialMin) {
      this.$message.info(`${this.dialMin}s处理时长未达标，无法获取下一个案件！`);
      return;
    }

    this.releaseRecommend();
    this.recommendService.getPollCase('true').subscribe(res => {
      if (res.code === 200) {
        this.activeName = 'case-info-tab';
        this.activeNameFlow = 'tele-flowing-tab';
        const { caseNumber } = res.data;
        this.clearPhoneTimer();
        this.$router.replace({
          path: `/collection-workbench/${this.$common.Encrypt(caseNumber)}`,
          query: {
            callType: '10',
            from: this.$route.query.from,
            permission: this.$route.query.permission,
          }
        });
      } else {
        this.$message({ message: res.message });
        this.$router.push('/telephone-collection-manage/tel-person-case-manage');
      }
    })
  }

  /**
   * 推荐-返回
   */
  private backRecommend() {
    if (this.establishing) {
      this.$message.info('拨号或通话中，无法退出！');
      return;
    }
    // 交换确认、取消按钮逻辑
    this.$msgbox({
      title: '确认要退出智能推荐模式？',
      message: '一旦退出后，未收藏或未下P案件将回归推荐池中，如需收藏、点赞或下P，请在退出前完成操作！',
      showCancelButton: true,
      confirmButtonText: '取消',
      cancelButtonText: '确定',
      confirmButtonClass: 'confirmButtonClass',
      showClose: false,
      closeOnClickModal: false,
    }).catch(() => {
      if (this.establishedFlag && this.dialTime < this.dialMin) {
        this.$message.info(`${this.dialMin}s处理时长未达标，无法退出！`);
        return;
      }
      this.releaseRecommend();
      this.saveAction('QUIT');
      this.$router.push('/telephone-collection-manage/tel-person-case-manage');
    })
  }

  /**
   * 推荐-释放案件锁定状态
   */
  private releaseRecommend() {
    this.recommendService.release({ caseNumber: this.getCurrentCaseNumber }).subscribe(() => {});
  }

  /**
   * 推荐-记录动作流水
   */
  private saveAction(action) {
    this.recommendService.saveAction({
      caseNumber: this.getCurrentCaseNumber,
      action,
      startTime: this.recommendStartTime,
      endTime: this.$common.formatDate('yyyy-mm-dd HH:MM:SS',  new Date())
    }).subscribe(() => {});
  }

  /**
   * 推荐-监听话务事件
   */
  @Watch('message', { deep: true }) private updateMessage(newMessage) {
    const { eventType, messageType } = newMessage || {};
    const isVoiceCall =  ['CallStateChangeMessage','VoiceCallStateChangeMessage'].includes(messageType);
    const isReleased = ['EVENT_RELEASED','EVENT_ABANDONED'].includes(eventType);
    if (isVoiceCall && isReleased) {
        this.closeSharingPage();
    }
    if (this.$route.query.callType !== '10') return;
    if (isVoiceCall) {
      if (eventType === 'EVENT_DIALING') {
        if (!this.dialingFlag) this.phoneTimer();
        this.establishing = true;
        this.dialingFlag = true;
      } else if (['EVENT_ESTABLISHED','EVENT_INCALL'].includes(eventType)) {
        this.establishedFlag = true;
      } else if (isReleased) {
        this.establishing = false;
      }
    }
  }

  /**
   * 推荐-获取通话达标常量
   */
  private getdialTimeMin() {
    this.constantConfigService.queryConstant({ parentParamCode: "countDown", paramStatus: 0 }).subscribe(res => {
      res.content?.forEach(el => {
        if (el.paramCode === 'phoneTimer') this.dialMin = parseInt(el.paramValue);
      });
    })
  }

  /**
   * 推荐-通话达标计时器
   */
  private phoneTimer() {
    this.dialTime = 0;
    this.phoneDuration = setInterval(() => {
      if (this.dialTime >= this.dialMin) {
        clearInterval(this.phoneDuration);
        return;
      }
      this.dialTime++;
    }, 1000);
  }

  /**
   * 推荐-清除通话达标计时器
   */
  private clearPhoneTimer() {
    if (this.phoneDuration) {
      clearInterval(this.phoneDuration);
      this.phoneDuration = null;
    }
  }

  private onBeforeCloseTask(done) {
    done();
    window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 211, xBtnId: 214, xAreaAttachValue: this.getCurrentCaseNumber });
  }
  private onCaseAdjustBeforeClose(done) {
    done();
    window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 216, xBtnId: 219, xAreaAttachValue: this.getCurrentCaseNumber });
  }
  private onStopBeforeClose(done) {
    done();
    window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 221, xBtnId: 224, xAreaAttachValue: this.getCurrentCaseNumber });
  }
  private onRemarkBeforeClose(done) {
    done();
    window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 226, xBtnId: 229, xAreaAttachValue: this.getCurrentCaseNumber });
  }
  private handleCaseTabsClick(tab) {
    const { name } = tab;
    const item = this.tabs?.find((el) => el.name === name);
    window.$$TraceSdk?.trace?.({ label: item.label, xAreaId: 233, xBtnId: item.btnId, xAreaAttachValue: this.getCurrentCaseNumber });
  }
  private handleFlowTabsClick(tab) {
    const { name } = tab;
    const item = this.tabsFlowing?.find((el) => el.name === name);
    window.$$TraceSdk?.trace?.({ label: item.label, xAreaId: 327, xBtnId: item.btnId, xAreaAttachValue: this.getCurrentCaseNumber });
  }
}

function getAuthBtn(path) {
  if (path === "0" || path === "9") {
    //从电催个人案件池页面进入
    return {
      exhibitionPeriodApply: 11000001,
      accountDerateNew: 251560010262,
      overdueDeductMoney: 25147001061,
      telecineEdit: 25156001040,
      account: 25147001054,
      generalDeduction:1118, // 普通减免
      particularDeduction:1119, // 特殊减免
      badDebtRelief:1120, // 账损减免
      a: 20200101,
      b: 20200102,
      c: 20200103,
      d: 20200104,
      e: 20200105,
      f: 20200106,
      g: 20200107,
      sameSharing:1073,
      offlineRepayment: 1167, // 线下还款预约
      aiPlay: 1172, //AI剧本
    };
  } else if (path === "1") {
    //从电催团队案件池页面进入
    return {
      exhibitionPeriodApply: 11000003,
      accountDerateNew: 251560010263,
      overdueDeductMoney: 25147001062,
      telecineEdit: 25156001041,
      account: 25147001055,
      generalDeduction:1121, // 普通减免
      particularDeduction:1122, // 特殊减免
      badDebtRelief:1123, // 账损减免
      a: 20300401,
      b: 20300402,
      c: 20300403,
      d: 20300404,
      e: 20300405,
      f: 20300406,
      g: 20300407,
      sameSharing:1074,
      offlineRepayment: 1168, // 线下还款预约
    };
  } else if (path === "2") {
    //从委外个人案件池页面进入
    return {
      exhibitionPeriodApply: 11000007,
      accountDerateNew: 251560010264,
      overdueDeductMoney: 25147001064,
      telecineEdit: 25156001044,
      account: 25147001057,
      generalDeduction:1124, // 普通减免
      particularDeduction:1125, // 特殊减免
      badDebtRelief:1126, // 账损减免
      a: 2515600101,
      c: 2515600103,
      d: 2515600104,
      e: 2515600105,
      f: 2515600106,
      g: 2515600107,
      sameSharing:1075,
      offlineRepayment: 1169, // 线下还款预约
      aiPlay: 1173, //AI剧本
    };
  } else if (path === "3") {
    //从委外团队案件池页面进入
    return {
      exhibitionPeriodApply: 11000005,
      accountDerateNew: 251560010265,
      overdueDeductMoney: 25147001063,
      telecineEdit: 25156001043,
      account: 25147001056,
      generalDeduction:1127, // 普通减免
      particularDeduction:1128, // 特殊减免
      badDebtRelief:1129, // 账损减免
      a: 2515500301,
      b: 2515500302,
      c: 2515500303,
      d: 2515500304,
      e: 2515500305,
      f: 2515500306,
      g: 2515500307,
      sameSharing:1076,
      offlineRepayment: 1170, // 线下还款预约
    };
  } else if (path === "4") {
    //从综合管理-综合查询页面进入
    return {
      exhibitionPeriodApply: 11000009,
      accountDerateNew: 251560010266,
      overdueDeductMoney: 25147001065,
      telecineEdit: 25156001045,
      account: 25147001058,
       generalDeduction:1130, // 普通减免
      particularDeduction:1131, // 特殊减免
      badDebtRelief:1132, // 账损减免
      a: 1210100101,
      b: 1210100102,
      c: 1210100103,
      d: 1210100104,
      e: 1210100105,
      f: 1210100106,
      g: 1210100107,
      sameSharing:1079,
      offlineRepayment: 1171, // 线下还款预约
    };
  } else if (path === "5") {
    //从综合管理-inbound查询页面进入
    return {
      exhibitionPeriodApply: -999999,
      accountDerateNew: -999999,
      generalDeduction:-999999, // 普通减免
      particularDeduction:-999999, // 特殊减免
      badDebtRelief:-999999, // 账损减免
      a: 1210400101,
      b: 1210400102,
      c: 1210400103,
      d: 1210400104,
      e: 1210400105,
      f: 1210400106,
      g: 1210400107,
      sameSharing:  -999999,
    };
  } else if( path=== 'INLETWIRE') {
    return {
      exhibitionPeriodApply: -999999,
      telecineEdit: 25156001047,
      account: -999999,
      accountDerateNew: -999999,
      generalDeduction:-999999, // 普通减免
      particularDeduction:-999999, // 特殊减免
      badDebtRelief:-999999, // 账损减免
      a: -999999,
      b: -999999,
      c: -999999,
      d: -999999,
      e: -999999,
      f: -999999,
      g: -999999,
      sameSharing: -999999,
    }
  } else {
    return {
      exhibitionPeriodApply: -999999,
      overdueDeductMoney: -999999,
      telecineEdit: -999999,
      account: -999999,
      accountDerate: -999999,
      accountDerateNew: -999999,
      generalDeduction:-999999, // 普通减免
      particularDeduction:-999999, // 特殊减免
      badDebtRelief:-999999, // 账损减免
      a: -999999,
      b: -999999,
      c: -999999,
      d: -999999,
      e: -999999,
      f: -999999,
      g: -999999,
      sameSharing: -999999,
    }
  }
}
</script>

<style lang='less' scoped>
* {
  color: #333;
}

.collection-workbench {
  position: relative;
}

.workbench-fixed-btn {
  position: fixed;
  z-index:999;
  right: 10px;
  width: 45px;
  height: 45px;

  border-radius: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
  color: #fff;
  cursor: pointer;
}

.drag-resize-box {
  .workbench-fixed-btn();
  top: 33%;
  background-color: #409eff;
}

.ai-chat-box {
  .workbench-fixed-btn();
  bottom: 15%;
  background-color: #e57470;
}

@keyframes breathe {
  0% {
    opacity: 0.6;
    transform: rotate(-36deg) scale(1);
  }
  50% {
    opacity: 1;
    transform: rotate(-36deg) scale(1.1);
  }
  100% {
    opacity: 0.6;
    transform: rotate(-36deg) scale(1);
  }
}

.play-wrapper {
  .workbench-fixed-btn();
  border-radius: 50%;
  top: 50%;
  background-color: #2196f3;
  .ai-play-box {
    font-size: 16px;
    position: relative;
    color: white;
  }

  .new-tag {
    position: absolute;
    top: -10px;
    right: 14px;
    color: red;
    font-size: 12px;
    font-weight: bold;
    transform: rotate(-36deg);
    animation: breathe 1.5s ease-in-out infinite;
  }
}

.tab-wrapper {
  padding: 0 20px;
  font-size: 14px;
}
.case-info-module {
  padding: 0 10px;
  margin-top: 10px;
}
.case-info-module.case-info-module-top {
  padding: 0 10px;
  margin-top: 3px;
  width: 73%;
}

.operat-space {
  position: absolute;
  top: 10px;
  right: 10px;
  display: flex;
  z-index: 1;

  .icon-button {
    height: 19px;
    padding: 7px 7px;
    background-color: #3582fb;
    color: #ffffff;
    border-color: #3582fb;
    border-radius: 3px;
    cursor: pointer;

    &:not(:first-child) {
      margin-left: 8px;
    }

    &:hover {
      background-color: #0064bf;
    }

    &.disabled {
      background-color: lightgray;
      cursor: not-allowed;
    }
  }
  .recommend-button {
    padding: 7px 7px;
    background-color: #52ba52;
    color: #ffffff;
    border-color: #52ba52;
    border-radius: 3px;
    cursor: pointer;
  }
}

.el-backtop {
  width: 40px;
  height: 50px;
  border-radius: 0;
  background: none;
  box-shadow: none;
}
// 注记
.note-section {
  margin: 5px auto;
  position: relative;
  top: 0;
  min-height: 30px;
  width: 99%;
  .note {
    background: #fdedd8;
    .one-remark {
      padding: 8px 40px 1px 20px;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
  }
  .note-list {
    position: absolute;
    top: 0;
    width: 100%;
    height: 174px;
    z-index: 999;
    overflow-y: scroll;
    background: #fdedd8;
    .more-remark {
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
      padding: 8px 40px 1px 20px;
      border-bottom: 1px solid #c1c1c1;
    }
    .more {
      color: #409EFF;
      text-decoration: underline;
      text-align: center;
      line-height: 24px;
      cursor: pointer;
      margin-top: 10px;
    }
  }
  .icon {
    position: absolute;
    top: 5px;
    right: 10px;
    font-size: 18px;
    cursor: pointer;
  }
}
// 收藏弹窗
.collect-button {
  .collect-confirm {
    color: white;
    background-color: #3582fb;
    &:hover {
      background-color: #0064BF;
    }
  }
  .collect-cancel {
    background-color: #fff !important;
    border-color: #409EFF !important;
    color: #409EFF !important;
    &:hover {
      color: white !important;
      background-color: #0064BF !important;
    }
  }
}
</style>

<style lang="less">
.derate-apply-new-notify {
  z-index: 3000 !important;
}

.confirmButtonClass {
  color: #409EFF !important;
  background-color: #fff !important;
  &:hover {
    background-color: #0064BF !important;
    color: white !important;
  }
}
</style>
