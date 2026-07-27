<template>
  <section class="workorder-complaint-form">
    <el-form
      :model="formData"
      ref="update-company"
      label-width="105px"
      label-position="left"
      align="left"
    >
      <el-row class="workorder-complaint-form-row">
        <el-col :span="12">
          <el-form-item label="工单编号：" prop="bpmNo">
            <el-input v-model="formData.bpmNo" :disabled="true"></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="工单类型：" prop="orderTypeDesc">
            <el-input
              v-model="formData.orderTypeDesc"
              :disabled="true"
            ></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="客户号：" prop="caseNumber">
            <el-input v-model="formData.caseNumber" :disabled="true"></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="uid：" prop="uid">
            <el-input
              v-model="formData.uid"
              maxlength="50"
              :disabled="!editUidType"
            ></el-input>
            <template v-if="status && position === 'workOrder'">
              <el-button
                size="small"
                v-if="editUidType"
                @click="saveUid"
                :data-btn-id="traceValues.save"
                >保存</el-button
              >
              <el-button
                size="small"
                v-auth="25147001027"
                v-else
                @click="editUidType = true"
                :data-btn-id="traceValues.edit"
                >编辑</el-button
              >
              <el-button
                size="small"
                v-auth="25147001028"
                @click="onShowOrderDetail"
                :data-btn-id="traceValues.look"
                >查看</el-button
              >
            </template>
            <template v-else-if="!status && position === 'approvalWorkOrder'">
              <el-button
                v-auth="25147001028"
                size="small"
                @click="onShowOrderDetail"
                :data-btn-id="traceValues.look"
                >查看</el-button
              >
            </template>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="客户姓名：" prop="userName">
            <el-input v-model="formData.userName" :disabled="true"></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="注册手机号：" prop="mobile">
            <el-input v-model="formData.mobile" :disabled="true"></el-input>
            <template v-if="status">
              <!-- 拨号1 -->
              <el-button
                class="elbuttons"
                size="mini"
                :style="{
                  background: '#fff',
                  'border-color': '#fff',
                  'margin-right': '6px',
                }"
                v-show="dialBtnShow() || showCall === 'contactMobile'"
                :disabled="dialBtnDisabled('mobile')"
                @click="openCallHandle(formData.mobile, 1, 1, 'mobile')"
                :data-btn-id="traceValues.phoneDial1"
              >
                <img
                  class="dial1"
                  :src="
                    !dialBtnDisabled('mobile')
                      ? require('../../../icon/dial1.png')
                      : require('../../../icon/dial1easyui.png')
                  "
                  title="拨号1"
                  alt="拨号1"
                />
              </el-button>
              <!-- 挂断 -->
              <el-button
                class="elbuttons"
                size="mini"
                :style="{ background: '#fff', 'border-color': '#fff' }"
                @click="hangup()"
                :disabled="disabledHangup"
                v-show="
                  !isDuyanAgent &&
                  customCall &&
                  agentIsCalling &&
                  showCall === 'mobile'
                "
                :data-btn-id="traceValues.phoneHangUp"
              >
                <img
                  class="hangUp"
                  src="../../../icon/hangUp.png"
                  title="挂断"
                  alt="挂断"
                />
              </el-button>
            </template>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="处理人" prop="handler">
            <el-input v-model="formData.handler" :disabled="true"></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="工单创建时间" prop="createdAt">
            <el-date-picker
              :disabled="true"
              format="yyyy-MM-dd HH:mm:ss"
              v-model="formData.createdAt"
              placeholder="选择日期时间"
              clearable
            ></el-date-picker>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="工单状态：" prop="orderStatusDesc">
            <el-input
              v-model="formData.orderStatusDesc"
              :disabled="true"
            ></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="审批结果：" prop="auditStatusDesc">
            <el-input
              v-model="formData.auditStatusDesc"
              :disabled="true"
            ></el-input>
          </el-form-item>
        </el-col>
      </el-row>
      <IntroTitle>工单内容</IntroTitle>

      <el-row class="workorder-complaint-form-row">
        <el-col :span="24" class="form-item-detail">
          <el-form-item label="投诉分类：" prop="complaintCategory">
            <el-tooltip
              :content="formData.complaintCategory"
              placement="top-start"
            >
              <span class="item-value complaint-category-value"
                >{{ formData.complaintCategory }}
              </span>
            </el-tooltip>
          </el-form-item>
        </el-col>

        <el-col :span="12">
          <el-form-item label="可联号码：" prop="contactMobile">
            <el-input v-if="isView" v-model="formData.contactMobile" disabled />
            <el-input v-if="!isView" v-model="contactMobile" disabled />
            <span v-if="status">
               <i
              class="el-icon-view"
              :style="{ margin: '0 6px 0 6px' }"
              v-if="isView"
              v-auth="251560010158"
              @click="handleClickPreView"
            ></i>
            <a
              @click="handleClickClose"
              :style="{ margin: '0 6px 0 6px' }"
              v-auth="251560010158"
              v-if="!isView"
            >
              <svg-icon iconName="eye-slash" />
            </a>
            </span>
            <template v-if="status">
              <!-- 拨号1 -->
              <el-button
                class="elbuttons"
                size="mini"
                :style="{
                  background: '#fff',
                  'border-color': '#fff',
                  'margin-right': '6px',
                }"
                v-show="dialBtnShow() || showCall === 'mobile'"
                :disabled="dialBtnDisabled('contactMobile')"
                @click="
                  openCallHandle(formData.contactMobile, 2, 1, 'contactMobile')
                "
                :data-btn-id="traceValues.contactDial1"
              >
                <img
                  class="dial1"
                  :src="
                    !dialBtnDisabled('contactMobile')
                      ? require('../../../icon/dial1.png')
                      : require('../../../icon/dial1easyui.png')
                  "
                  title="拨号1"
                  alt="拨号1"
                />
              </el-button>
              <!-- 挂断 -->
              <el-button
                class="elbuttons"
                size="mini"
                :style="{ background: '#fff', 'border-color': '#fff' }"
                @click="hangup()"
                :disabled="disabledHangup"
                v-show="
                  !isDuyanAgent &&
                  customCall &&
                  agentIsCalling &&
                  showCall === 'contactMobile'
                "
                :data-btn-id="traceValues.contactHangUp"
              >
                <img
                  class="hangUp"
                  src="../../../icon/hangUp.png"
                  title="挂断"
                  alt="挂断"
                />
              </el-button>
            </template>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="投诉发生时间：" prop="complaintTime">
            <el-date-picker
              :disabled="true"
              format="yyyy-MM-dd HH:mm:ss"
              v-model="formData.complaintTime"
              placeholder="选择日期时间"
              clearable
            ></el-date-picker>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row class="workorder-complaint-form-row">
        <el-col :span="12">
          <el-form-item label="渠道分类：" prop="channelCategory">
            <el-input
              v-model="formData.channelCategory"
              :disabled="true"
            ></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12" class="form-item-detail">
          <el-form-item label="资方来源分类：" prop="assetCategory">
            <el-tooltip :content="formData.assetCategory" placement="top-start">
              <span class="item-value asset-category-value"
                >{{ formData.assetCategory }}
              </span>
            </el-tooltip>
          </el-form-item>
        </el-col>
        <el-col :span="20">
          <el-form-item label="问题描述：" prop="problemDescription">
            <el-input
              v-model="formData.problemDescription"
              type="textarea"
              :disabled="true"
            ></el-input>
          </el-form-item>
        </el-col>
      </el-row>
      <ImageText :rowInfo="row" :status="status" :position="position"></ImageText>
    </el-form>
    <el-dialog title="拨打电话" append-to-body :visible.sync="openCall">
      <div class="button-group">
        <el-button
          type="danger"
          size="small"
          @click="hangup(-1)"
          :disabled="disabledHangup"
          v-show="!isDuyanAgent && customCall && agentIsCalling"
          >挂断</el-button
        >
        <el-button
          type="success"
          v-show="!agentIsCalling"
          :disabled="!isAllowCall || dialing || customCall"
          @click="dial(1, -1)"
          >拨号</el-button
        >
        <el-button
          type="success"
          v-show="!agentIsCalling"
          :disabled="!isAllowCall || dialing || customCall"
          @click="dial(2, -1)"
          >拨号2</el-button
        >
        <el-button @click="dialog.summaryFlag = true">总结</el-button>
      </div>
    </el-dialog>
    <!-- 工作台弹窗 -->
    <el-dialog
      v-dialogDrag
      title="工作台详情"
      :visible.sync="dialog.collect"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      append-to-body
      width="1200px"
    >
      <collectionWorkbench
        v-if="dialog.collect"
        :readInfo="readInfo"
        :isWorkOrder="true"
      />
    </el-dialog>
    <!-- 联系人列表 -->
    <el-dialog
      v-dialogDrag
      title="选择"
      :visible.sync="dialog.contactList"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      append-to-body
      width="1200px"
    >
      <contactList
        v-if="dialog.contactList"
        @selectUsers="selectUsers"
        @emitCancelSelectUser="dialog.contactList = false"
        :stopMobileArr="formData.stopMobileArr"
        :row="formData"
        :bpmNo="formData.bpmNo"
      />
    </el-dialog>
    <!-- 总结 -->
    <el-dialog
      v-dialogDrag
      title="电话总结"
      :visible.sync="dialog.summaryFlag"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      append-to-body
      @close="closeDialog('add-summary')"
      width="800px"
    >
      <add-summary
        v-if="dialog.summaryFlag"
        @close="dialog.summaryFlag = false"
        @addSuccess="summarySuccess"
        ref="add-summary"
        :curCaseNumber="readInfo.caseNumber"
        :custNo="formData.custNo"
        :contPhone="dialog.contValue"
        :recordInfo="dialog.addRecordInfo"
      ></add-summary>
    </el-dialog>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Prop, Watch } from "vue-property-decorator";
import AddSummary from "~/pages/collection-workbench/dialog/add-summary.vue";
import { namespace, State } from "vuex-class";
import { SoftphoneService } from "~/services/common-service/softphone.service";
import { PageService } from "~/utils/page.service";
import { Dependencies } from "~/core/decorator";
import { CollectionWorkbenchService } from "~/services/collection-workbench/collection-workbench.service";
import { CaseWorkorderPageService } from "~/services/domain-service/case-workorder-page.service";
import { ConstantConfigService } from "~/services/management-service/constantconfig.service";
import { CaseFollowSpaceController } from "~/services/collection-workbench/case-follow-space.service";
import { WORKORDER_STATUS } from "~/config/dictionaries/dictionaries.config";
import collectionWorkbench from "~/pages/collection-workbench/collection-workbench.vue";
import Audios from "~/components/component-audio/audios.vue";
import contactList from "./contactList.vue";
import { AGENT_TYPE } from "~/config/enum.config";
import IntroTitle from "~/components/workorder-component/components/introTitle.vue";
import ImageText from "~/components/workorder-component/components/ImageText.vue";
import { HeccSoftphoneService } from '~/services/common-service/hecc-softphone.service';
import { CommonService } from "~/utils/common.service";

const SoftphoneModule = namespace("softphone");
const SoftphoneMutations = namespace("softphone");
const WorkCall = namespace("workCall");

@Component({
  components: {
    AddSummary,
    collectionWorkbench,
    contactList,
    Audios,
    IntroTitle,
    ImageText,
  },
})
export default class WorkorderForm extends Vue {
  @Dependencies(CaseFollowSpaceController)
  private caseFollowSpaceController: CaseFollowSpaceController;

  /**
   * 被选中的工单信息
   */
  @Prop({ type: Object, required: true })
  private row;

  @Prop({ type: String, default: "" }) private status;
  @Prop({ type: String, default: "" }) private position;
  @Prop({ type: Object, default: () => ({}) })
  private traceValues: any;

  private hasCall = false; // 用于判断当前工单处理是否有拨打电话
  private showCall = "";
  private contactMobile = "";
  private isView = true;
  private formData: any = null; // 用于储存row的值
  private callIndex: number = 1; // 打电话的位置下表
  private WORKORDER_STATUS: any = WORKORDER_STATUS;
  private editUidType = false; // uid编辑开关，默认关闭

  private readInfo = {
    caseNumber: null,
    uid: null,
  };

  private dialog: any = {
    summaryFlag: false,
    contValue: null,
    addRecordInfo: undefined,
    collect: false,
    contactList: false, // 联系人列表弹窗开关
  };
  private callInfo: any = {
    callId: "",
    contId: "",
    virtualCode: "",
  };
  //  拨号相关
  private openCall: boolean = false; // 取消拨打弹窗 REQ-24451
  private line = 0;
  private customCall = false;
  private disabledHangup: boolean = false;
  private dialing = false;
  private callId: string = "";
  @State private userData;
  @WorkCall.State private isEnd;
  @SoftphoneModule.State private agentIsCalling;
  @SoftphoneModule.State private sessionId;
  @SoftphoneModule.State private connId;
  @SoftphoneModule.State private isAllowCall;
  @SoftphoneModule.State private isEstablished;
  @SoftphoneModule.State private aiAutoSummarySwitch;
  @SoftphoneMutations.State private isCallReady;
  @SoftphoneMutations.Mutation private setCallOuterFlag;
  @SoftphoneMutations.Mutation private setAgentIsCalling;
  @SoftphoneModule.Mutation private setHangupBtnIndex;
  @SoftphoneModule.Mutation private setIsAllowCall;
  @SoftphoneModule.Mutation private setRecordInfo;
  @SoftphoneModule.Mutation private setScreenCallId;
  @SoftphoneModule.Mutation private setIsEstablished;
  @Dependencies(SoftphoneService) private softphoneService: SoftphoneService;
  @Dependencies(CollectionWorkbenchService)
  private collectionWorkbenchService: CollectionWorkbenchService;
  @Dependencies(CaseWorkorderPageService)
  private caseWorkorderPageService: CaseWorkorderPageService;
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(ConstantConfigService)
  private constantConfigService: ConstantConfigService;
  @Dependencies(HeccSoftphoneService)
  private heccSoftphoneService: HeccSoftphoneService;

  @Watch("agentIsCalling") private changeCalling(val) {
    if (!val) {
      this.line = 0;
      this.dialing = false;
      this.customCall = false;
      this.setHangupBtnIndex(0);
    } else {
      this.disabledHangup = true;
      setTimeout(() => {
        this.disabledHangup = false;
      }, 3000);
    }
  }
  @Watch("row", { immediate: true })
  private init(val) {
    if (val) {
      this.readInfo = {
        caseNumber: val.caseNumber || val.custNo,
        uid: val.uid,
      };
      this.formData = { ...val };
      this.formData.stopMobileArr = [
        val.stopMobile,
        val.stopMobile2,
        val.stopMobile3,
        val.stopMobile4,
        val.stopMobile5,
      ].filter(Boolean);
    }
  }

  // 监听工单审批、工单管理-工作台详情弹窗（控制是否展示返回按钮）
  @Watch("dialog.collect") private changeDialogCollect(val) {
    if (!val) {
      this.$store.commit("workCall/showBackIcon", true, { root: true });
    } else {
      this.$store.commit("workCall/showBackIcon", false, { root: true });
    }
  }

  @Watch("isEstablished") private changeEstablished(val) {
    if (val) {
      this.dialog.summaryFlag = true;
      this.setIsEstablished(false);
    }
  }

  private get isDuyanAgent() {
    return this.userData.agentType === AGENT_TYPE.DUYAN;
  }

   private get isHeccAgent() { // 判断是否是自研呼叫中心
    return this.userData.agentType === AGENT_TYPE.HECC
   }

  private get auth() {
    return getAuthBtn(this.position);
  }

  private dialBtnShow() {
    const isAgentCalling = this.agentIsCalling;
    return !isAgentCalling;
  }

  private dialBtnDisabled(type) {
    if (!this.formData[type]) return true;
    if (!this.isAllowCall || this.dialing || !this.isEnd) return true;
    if (this.isDuyanAgent) return !this.isCallReady;
    return false;
  }

  private handleClickPreView() {
    this.caseFollowSpaceController
      .decodeContactMobile({ bpmNo: this.formData.bpmNo })
      .subscribe((res) => {
        if (res !== 500 && res !== 422) {
          this.contactMobile = res;
        }
      });
    this.isView = !this.isView;
    window.$$TraceSdk?.trace?.({
      label: "小眼睛打开",
      xAreaId: this.traceValues.areaId,
      xBtnId: this.traceValues.eyeOpen,
      xAreaAttachValue: this.traceValues.bpmNo,
    });
  }

  private handleClickClose() {
    this.isView = !this.isView;
    window.$$TraceSdk?.trace?.({
      label: "小眼睛关闭",
      xAreaId: this.traceValues.areaId,
      xBtnId: this.traceValues.eyeClose,
      xAreaAttachValue: this.traceValues.bpmNo,
    });
  }

  private addStopMobile() {
    this.dialog.contactList = true;
  }

  private onShowOrderDetail() {
    if (!this.formData.uid) {
      this.$message.warning("缺失uid信息，无法查看工作台详情内容");
      return;
    }
    if (
      ["COMPLAINT_APPEASEMENT", "COLLECTION_TRANSFER"].includes(
        this.formData.orderType
      )
    ) {
      if (!this.formData.custNo) {
        this.$message.warning("uid信息不存在，无法查看详情");
        return;
      }
    } else {
      if (!this.formData.caseNumber) {
        this.$message.warning("uid信息不存在，无法查看详情");
        return;
      }
    }

    this.dialog.collect = true;
  }

  private refreshFormData() {
    const params: any = {};
    params.bpmNo = this.formData.bpmNo;
    this.caseWorkorderPageService.getOrderDetail(params).subscribe((data) => {
      if (data !== 500 && data !== 422) {
        const newData = { ...data, ...data.complaintDeal };
        this.formData = newData;
        this.readInfo = {
          caseNumber: newData.caseNumber || newData.custNo,
          uid: newData.uid,
        };
      }
    });
  }

  private saveUid() {
    const params = {
      bpmNo: this.formData.bpmNo,
      uid: this.formData.uid,
    };
    this.caseWorkorderPageService.editWorkOrder(params).subscribe((data) => {
      this.refreshFormData();
      this.editUidType = false;
    });
  }

  private closeDialog(name) {
    const dom: any = this.$refs[name];
    if (dom && typeof dom.reset === "function") {
      dom.reset();
    }
  }

  private selectUsers(arr) {
    this.dialog.contactList = false;
    if (arr && arr.length > 0) {
      arr.forEach((item) => {
        this.formData.stopMobileArr.push(
          `${item.contValue}${item.contactRelation}`
        );
      });
    }
  }

  private openCallHandle(mobile, callIndex, index, type) {
    if (["COLLECTION_TRANSFER"].includes(this.formData.orderType)) {
      this.$emit("getContactPhone", mobile);
    }
    this.showCall = type;
    this.callIndex = callIndex;
    this.dialog.contValue = mobile;
    this.dial(index, -1);
  }

  private summarySuccess() {}

  private hangup() {
       if(this.isHeccAgent){
        this.heccSoftphoneService.hangupCall(
            {
              connId: this.connId,
              sessionId: this.sessionId,
            },
          ).subscribe(res => {
             if (typeof res === "number") {
               this.setIsAllowCall(true);
               return
             }
             this.setIsAllowCall(true);
             this.line = 0;
             this.setHangupBtnIndex(0);
          })
       }else{
          this.softphoneService
            .callHangup(
              {
                connId: this.connId,
              },
              this.sessionId
            )
            .subscribe((res) => {
              if (res.result === 0) {
                this.setIsAllowCall(true);
                this.line = 0;
                this.setHangupBtnIndex(0);
              } else {
                this.setIsAllowCall(true);
              }
            });
       }
  }

  private handleCallTime(params, row, telephone, inboundFlag) {
    return new Promise((resovle) => {
      const requested: any = inboundFlag
        ? "getVirtualCodeForNoAnswer"
        : "saveCallRecordNumber";
      this.caseWorkorderPageService[requested](params).subscribe(
        (res) => {
          if (res === 422 || res === 403 || res === 500) {
            this.dialing = false;
            resovle(false);
          } else {
            inboundFlag
              ? this.setCallOuterFlag(2)
              : this.setCallOuterFlag(false);
            const obj = {
              ...res,
              ...row,
              contPhone: telephone ? telephone : this.dialog.contValue,
              noAnswerCallId: undefined,
              id: res.contId,
            };
            this.setRecordInfo(obj);
            this.setScreenCallId(obj.callId || "");
            this.dialog.addRecordInfo = res;
            this.callInfo = res;
            this.hasCall = true;
            if (res.msg !== undefined) {
              this.$message.warning(res.msg);
            }
            resovle(res);
          }
        },
        (err) => console.log(err)
      );
    });
  }

    private heccSingleCall(handleCallTimeResult, userData){
        const newHandleCallTimeResult = CommonService.heccHandleCallTimeResultData(handleCallTimeResult);
        const {contId, businessCode, virtualCode, circuitPrefix, caseNumber, callId:bizCallId, callingNumber} = newHandleCallTimeResult;
        const singleCallParams = {
            contId, businessCode, userData, virtualCode, circuitPrefix, caseNumber, bizCallId, callingNumber, sessionId:this.sessionId
        }
         window.$logReport(`hecc事件5拨号开始 > workorderComplaintForm => virtualCode is ${virtualCode}、userData: ${JSON.stringify(userData)}、singleCallParams:${JSON.stringify(singleCallParams)}`)
        this.heccSoftphoneService.singleCall(singleCallParams).subscribe(res => {
              this.dialing = false;
              if (typeof res === "number") {
                this.line = 0;
                this.callId = this.callInfo.callId;
                this.setIsAllowCall(true);
                this.setHangupBtnIndex(0);
                return
              }
            });
      }

  // 发起外呼，先调用后端接口获取id作为随路数据传给亿讯
  private async dial(
    line: number,
    index: number,
    row?: any,
    num?: any,
    inboundFlag?: any
  ) {
    this.dialing = true;
    this.line = line;
    const telephone: any = this.dialog.contValue; // 号码
    this.dialog.contValue = this.dialog.contValue;

    const obj = {
      caseNumber: this.formData.caseNumber, // 客户号
      bpmNo: this.formData.bpmNo,
      contactRelation:
        this.callIndex === 1 ? null : this.formData.contactRelation,
      //  1是手机号  2 可联号码
      workOrderCall: this.callIndex === 1 ? 1 : 2,
      contName: this.formData.userName,
      phoneType: "MOBILE",
      paramCode: line === 1 ? "rule01" : "rule02",
      circuit: line,
      telService: this.userData.agentType,
    };
    let handleCallTimeResult;
    try {
      handleCallTimeResult = await this.handleCallTime(
        obj,
        row,
        telephone,
        inboundFlag
      ); // obj 请求参数， telephone 手机号码， inboundFlag 是否为进线列表inbound类型
    } catch (err) {
      console.log(err);
    }
    if (handleCallTimeResult) {
      this.customCall = true;
      this.setHangupBtnIndex(line);

      const userData = {
        caseNumber: handleCallTimeResult.caseNumber,
        callId: this.callInfo.callId,
        contId: this.callInfo.contId,
        virtualCode: this.callInfo.virtualCode,
        inboundBusinessCode: this.callInfo.businessCode,
      };
      if (this.userData.agentType === AGENT_TYPE.DUYAN) {
        window.$logReport(`duyan事件5拨号开始 > workorderForm => virtualCode is ${
              this.callInfo.virtualCode
            }、userData: ${JSON.stringify(userData)}、obj is ${JSON.stringify(
              obj
            )}`);
        DYSDK.call(
          this.callInfo.virtualCode,
          (res) => {
            console.log("事件5 call res:", res);
            this.dialing = false;
            this.setAgentIsCalling(true); // FIXME:事件8无uuid情况
            if (res.status === -1) {
              this.callId = this.callInfo.callId;
              this.line = 0;
              this.customCall = false;
              this.setAgentIsCalling(false);
              this.setIsAllowCall(true);
              this.setHangupBtnIndex(0);
              if (res.description) this.$message.error(res.description);
            }
          },
          JSON.stringify({ ...userData })
        );
      } else if(this.isHeccAgent){
            this.heccSingleCall(handleCallTimeResult, userData);
        }else {
        window.$logReport(`gensyswss拨号开始 > workorderForm => virtualCode is ${
              this.callInfo.virtualCode
            }、userData: ${JSON.stringify(userData)}、obj is ${JSON.stringify(
              obj
            )}`);
        const extensions =
          this.callInfo.callingNumber !== null &&
          this.callInfo.callingNumber !== "" &&
          this.callInfo.callingNumber !== undefined
            ? { CPNDigits: this.callInfo.callingNumber }
            : undefined;
        this.softphoneService
          .call(
            {
              userData,
              tel: this.callInfo.virtualCode,
              extensions,
            },
            this.sessionId
          )
          .subscribe((res) => {
            this.dialing = false;
            if (res.result !== 0) {
              this.callId = this.callInfo.callId;
              this.line = 0;
              this.setIsAllowCall(true);
              this.setHangupBtnIndex(0);
              if (res.description) this.$message.error(res.description);
            }
          });
      }
    }
  }

  private checkRule() {
    console.log(this.hasCall, this.callInfo?.callId, this.formData);
    let newData = { ...this.formData };
    if (this.hasCall && this.callInfo?.callId) {
      newData = { ...this.formData, callId: this.callInfo?.callId };
    }
    if (
      this.formData.taskType === "STOP" &&
      this.formData.isStopForever === 0
    ) {
      if (this.formData.stopDays) {
        return newData;
      } else {
        this.$message.error("请输入停催天数");
        return false;
      }
    } else {
      return newData;
    }
  }
}

export function getAuthBtn(path) {
  if (path === "workOrder") {
    //从工单管理-工单处理页面进入
    return 251560010227;
  } else if (path === "approvalWorkOrder") {
    //从审批管理-我的审批页面进入
    return 251560010251;
  } else {
    return -999999;
  }
}
</script>
<style lang="less" scoped>
.form-item-detail .item-value {
  display: inline-block;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  font-size: 12px;
  color: #606266;
}
.complaint-category-value {
  max-width: 80%;
}
.asset-category-value {
  max-width: 56%;
}

.workorder-complaint-form-row {
  padding-left: 100px;
}

.phone-icon {
  padding: 0 10px;
  display: inline-block;
  font-size: 16px;
  cursor: pointer;
}
.closeIcon {
  width: 16px;
  height: 16px;
  display: inline-block;
  background: url("~@/assets/images/common/closeEyes.png") center center
    no-repeat;
  background-size: contain;
}

.workorder-complaint-form .el-form .elbuttons.el-button {
  min-width: 25px;
  width: 25px;
  height: 20px;
  padding: 0px 5px;
  background-color: #fff;
  background: #fff;
  color: #fff;
  border-color: #fff;
}

.dial1 {
  padding: 0px;
  margin: 0px;
  width: 16px;
  height: 16px;
  vertical-align: text-bottom;
}

.hangUp {
  padding: 0px;
  margin: 0px;
  width: 20px;
  height: 20px;
}

/*deep*/
.button-group {
  display: flex;
  justify-content: space-evenly;
  margin: 20px 0;
}

/deep/.el-input__inner,
/deep/.el-textarea__inner {
  color: #7d838f !important;
}
.mr20 {
  margin-right: 20px;
}
</style>
