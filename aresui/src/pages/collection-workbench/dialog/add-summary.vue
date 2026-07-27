<!-- 电话总结 -->
<template>
  <section class="component">
    <div class="tag-wrapper">
      <template v-for="(item, index) in telCodeList">
        <el-divider content-position="left">{{ item.title }}</el-divider>
        <span
          v-for="v in item.data"
          :key="v.id"
          :content="v.value"
          class="tag-item"
        >
          <el-tag
            @click="selectCode(v.id)"
            :type="curTagIdx === v.id ? 'warning' : ''"
            class="tel-code"
          >
            {{ v.value }}
          </el-tag>
        </span>
      </template>
    </div>
    <el-row class="search-ipt" :gutter="20">
      <el-col :span="6">
        <el-input
          v-model="summary.followAmount"
          placeholder="承诺金额"
          type="number"
        ></el-input>
      </el-col>
      <el-col :span="6">
        <el-date-picker
          v-model="summary.checkAt"
          :disabled="isDisabledCheckAt"
          :picker-options="$common.datePickDisabledDate(1)"
          type="datetime"
          placeholder="复核时间"
          style="width: 100%"
        ></el-date-picker>
      </el-col>
      <el-col :span="12">
        <el-date-picker
          v-model="summary.checkTime"
          type="datetime"
          placeholder="下次跟进时间"
          value-format="yyyy-MM-dd HH:mm:ss"
          style="width: 100%"
        ></el-date-picker>
      </el-col>
      <el-col :span="6" style="margin-top: 20px">
        <el-select
          v-model="summary.reminderContent"
          placeholder="记录内容"
          class="highColor"
          @change="reminChange"
        >
          <el-option
            v-for="item in urgeList"
            :key="item.id"
            :label="item.reminderContent"
            :value="item.reminderContent"
          >
            <el-tooltip :content="item.reminderContent" placement="top">
              <div class="reminderContent-li">
                {{ item.reminderContent }}
              </div>
            </el-tooltip>
          </el-option>
          <el-option
            v-if="curTagIdx !== ''"
            label="其他"
            value="other"
          ></el-option>
        </el-select>
      </el-col>
      <el-col
        :span="6"
        v-if="summary.reminderContent === 'other' && isDistribute"
        style="margin-top: 20px"
      >
        <el-checkbox v-model="summary.checked">登记为个人备注</el-checkbox>
      </el-col>
      <el-col
        :span="6"
        style="margin-top: 20px"
        v-if="
          (this.callEventType === 'CALLIN' ||
            this.callEventType === 'INBOUND') &&
          this.recordInfo &&
          this.recordInfo._summary_type !== 'manualSummary'
        "
      >
        <el-select
          v-model="summary.inboundReasonId"
          clearable
          placeholder="进线原因"
        >
          <el-option
            v-for="item in inboundReasonList"
            :key="item.paramCode"
            :label="item.paramName"
            :value="item.paramCode"
          ></el-option>
        </el-select>
      </el-col>
      <el-col :span="24" style="margin-top: 20px">
        <el-input
          :disabled="followContentFlag"
          v-model="summary.followContent"
          :rows="5"
          :maxlength="500"
          show-word-limit
          type="textarea"
        ></el-input>
      </el-col>
      <el-col
        :span="24"
        style="margin-top: 20px"
        v-if="summary.isCanContactPerson === 'YES'"
      >
        <div
          @click="selfTagModal"
          class="selfTagModal"
          v-html="getSelfTag"
        ></div>
      </el-col>
    </el-row>
    <div class="confirm-button">
      <el-button class="bgf" @click="close" data-btn-id="403">取消</el-button>
      <el-button @click="save" data-btn-id="402">保存</el-button>
    </div>
    <el-dialog
      title="客户特征"
      :visible.sync="selfTagModalFlag"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      append-to-body
      width="800px"
    >
      <div
        v-for="(item, index) in parentParamCodeInfo.parentParamCodeArr"
        :key="item.code"
      >
        <div class="tagTitle">{{ item.title }}</div>
        <div>
          <span
            :class="{
              paramName: true,
              selected: itemCodeIndex === currentIndex[item.code],
            }"
            v-for="(itemCode, itemCodeIndex) in item.content"
            :key="itemCode.id"
            @click="
              selectParamName(
                index,
                itemCodeIndex,
                item.code,
                itemCode.paramName
              )
            "
            >{{ itemCode.paramName }}</span
          >
        </div>
      </div>
      <div class="confirm-button">
        <el-button class="bgf" @click="closeSelfTagModal">取消</el-button>
        <el-button @click="saveSelfTagModal">保存</el-button>
      </div>
    </el-dialog>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies } from "~/core/decorator";
import { TelCodeManageService } from "~/services/management-service/tel-code-manage.service";
import { CaseFollowSpaceController } from "~/services/collection-workbench/case-follow-space.service";
import { ConstantConfigService } from "~/services/management-service/constantconfig.service";
import { namespace, State } from "vuex-class";
import { Prop } from "vue-property-decorator";
import { SoftphoneService } from "~/services/common-service/softphone.service";
import { TelCaseManageService } from "~/services/domain-service/tel-case-manage.service";
import { AGENT_TYPE } from "~/config/enum.config";

const CollectionWorkbenchStore = namespace("collection-workbench");
const SoftphoneModule = namespace("softphone");

@Component({
  components: {},
})
export default class AddSummary extends Vue {
  @Dependencies(TelCaseManageService)
  private telCaseManageService: TelCaseManageService;
  @Dependencies(TelCodeManageService)
  private telCodeManageService: TelCodeManageService;
  @Dependencies(CaseFollowSpaceController)
  private caseFollowSpaceController: CaseFollowSpaceController;
  @Dependencies(ConstantConfigService)
  private constantConfigService: ConstantConfigService;
  @Dependencies(SoftphoneService)
  private softphoneService: SoftphoneService;
  @CollectionWorkbenchStore.State private caseInfo;
  @SoftphoneModule.State private callType;
  @SoftphoneModule.State private connId;
  @SoftphoneModule.State private aiAutoSummarySwitch;
  @SoftphoneModule.Mutation private setIsTwoStepTransfer;
  @SoftphoneModule.Mutation private setNoAnswerCallId;
  @CollectionWorkbenchStore.State private callEventType;

  @State((state) => state.softphone)
  private softphone;
  @State private userData;

  @Prop({ default: "" }) private curCaseNumber;
  @Prop() private recordInfo;
  @Prop() private contPhone;
  @Prop() private isSelf;
  private followContentFlag: boolean = true;
  @Prop() private custNo;
  private isDistribute = false;
  private summary: any = {
    checked: false,
    followAmount: "",
    checkAt: "",
    checkTime: "",
    reminderContent: "",
    inboundReasonId: "",
    callType: undefined,
    followContent: "",
    isCanContactPerson: undefined,
  };
  private parentParamCodeInfo: any = {
    requested: false,
    parentParamCodeArr: [
      {
        code: "Occupation",
        title: "职业",
        content: [],
      },
      {
        code: "UsageofLoan",
        title: "借款用途",
        content: [],
      },
      {
        code: "ReasonsforRefusing",
        title: "拒绝还款原因",
        content: [],
      },
      {
        code: "SourceofFunds",
        title: "资金来源",
        content: [],
      },
      {
        code: "complaintReason",
        title: "投诉原因",
        content: [],
      },
      {
        code: "customerAppeal",
        title: "客户诉求",
        content: [],
      },
      {
        code: "bpcFeature",
        title: "黑产特征",
        content: [],
      },
    ],
  };
  private Occupation = undefined;
  private UsageofLoan = undefined;
  private ReasonsforRefusing = undefined;
  private SourceofFunds = undefined;
  private complaintReason = undefined;
  private customerAppeal = undefined;
  private bpcFeature = undefined;
  private getSelfTag = "请收集职业、借款用途等信息";
  private rules = {};
  private telCodeList: any = [];
  private inboundReasonList: any = [];
  private telCode = "";
  private selfTagModalFlag = false;
  private curTagIdx = "";
  private prevTagIdx = "";
  private telFlag: any = "";
  // private callTypeList: any = [];
  private urgeList: any = [];
  private constantN: any = null;
  private telValue = "";
  private telSystemTime = new Date().toLocaleString();
  private telPtpStatus = "";
  private isDisabledCheckAt = false;

  private prevIndex = {
    Occupation: -1,
    UsageofLoan: -1,
    ReasonsforRefusing: -1,
    SourceofFunds: -1,
    complaintReason: -1,
    customerAppeal: -1,
    bpcFeature: -1,
  };

  private currentIndex = {
    Occupation: -1,
    UsageofLoan: -1,
    ReasonsforRefusing: -1,
    SourceofFunds: -1,
    complaintReason: -1,
    customerAppeal: -1,
    bpcFeature: -1,
  };

  private get isHeccAgent() {
    // 判断是否是自研呼叫中心
    return this.userData.agentType === AGENT_TYPE.HECC;
  }

  private reminChange(e) {
    if (e !== "other") {
      this.summary.checked = false;
    }

    this.summary.followContent = "";
    if (
      this.summary.reminderContent &&
      this.summary.reminderContent !== "other"
    ) {
      this.summary.followContent = e;
    }
    this.followContentFlag = false;
  }

  /**
   * 根据不同场景获取 collectionType
   * @returns collectionType 字符串
   * 需求：https://wiki.caijj.net/pages/viewpage.action?pageId=393781762
   */
  private getCollectionType(): string {
    // 1. 调解租户优先级最高，调解租户的案子，任何情况都是调解的
    if (this.userData?.isMediationTenant) {
      return "调解";
    }

    const summaryType = this.recordInfo?._summary_type;

    // 2. 根据 summaryType 分发处理
    switch (summaryType) {
      case "manualSummary":
        // “联系人区域”点总结按钮：根据呼入状态判断
        return this.isInboundCallType() ? "呼入处理" : "电催";
      case "upd_summary":
        // “电话流水区域”点总结按钮：优先判断 AI 开关
        if (this.aiAutoSummarySwitch) {
          return "AI";
        }
        return this.isInboundByCallTypeDesc() ? "呼入处理" : "电催";
      default:
        // 其他情况（包括 callin_summary）
        if (this.isInboundCallType() && !this.aiAutoSummarySwitch) {
          return "呼入处理";
        }
        return this.aiAutoSummarySwitch ? "AI" : "电催";
    }
  }

  /** 判断是否为呼入通话（基于 callEventType 或 summaryType） */
  private isInboundCallType(): boolean {
    const summaryType = this.recordInfo?._summary_type;
    return (
      ["CALLIN", "INBOUND"].includes(this.callEventType) ||
      summaryType === "callin_summary"
    );
  }

  /** 判断是否为呼入类型（基于 callTypeDesc 描述） */
  private isInboundByCallTypeDesc(): boolean {
    const callTypeDesc = this.recordInfo?.callTypeDesc;
    return [ "呼入", "电话转接", "定制化手机呼入"].includes(callTypeDesc);
  }

  private created() {
    const param: any = {
      enabledStatus: "ENABLED",
      caseNumber: this.curCaseNumber,
    };


    // 根据不同场景确定 collectionType
    param.collectionType = this.getCollectionType();

    this.telCodeManageService.getPhoneCodeList(param).subscribe((res) => {
      if (res.code === 200) {
        this.isDistribute =
          res?.data?.distribute !== undefined ? res?.data?.distribute : false;
        const content = Array.isArray(res.data.phoneCodeListDTO)
          ? res.data.phoneCodeListDTO
          : [];
        const telCodes = content.map((item) => {
          const data = item.data.reduce((pre, cur) => {
            const arr = pre;
            arr.push({
              id: cur.id,
              value: cur.phoneCodeParaphrase,
              purpose: cur.purpose,
              code: cur.telephoneCode,
              moneyTimeRequire: cur.moneyTimeRequire,
              isCanContactPerson: cur.isCanContactPerson,
              isCanContactSelf: cur.isCanContactSelf,
              systemTime: cur.systemTime,
              ptpStatus: cur.ptpStatus,
            });
            return arr;
          }, []);

          return {
            ...item,
            data,
          };
        });
        this.telCodeList = telCodes;
      }
    });

    // 获取承诺还款留存天数
    if (this.$route.params.id || this.custNo) {
      this.constantConfigService
        .getRetainedDays({ caseNumber: this.$route.params.id || this.custNo })
        .subscribe((res) => {
          this.constantN = +res;
        });
    }
    // 获取进线原因
    this.constantConfigService
      .queryConstant({ parentParamCode: "inboundReason", paramStatus: 1 })
      .subscribe((res) => {
        this.inboundReasonList = Array.isArray(res.content) ? res.content : [];
      });
  }

  private initSelfTag() {
    this.Occupation = undefined;
    this.UsageofLoan = undefined;
    this.ReasonsforRefusing = undefined;
    this.SourceofFunds = undefined;
    this.complaintReason = undefined;
    this.customerAppeal = undefined;
    this.bpcFeature = undefined;
    this.getSelfTag = "请收集职业、借款用途等信息";
    this.prevIndex = {
      Occupation: -1,
      UsageofLoan: -1,
      ReasonsforRefusing: -1,
      SourceofFunds: -1,
      complaintReason: -1,
      customerAppeal: -1,
      bpcFeature: -1,
    };
    this.currentIndex = {
      Occupation: -1,
      UsageofLoan: -1,
      ReasonsforRefusing: -1,
      SourceofFunds: -1,
      complaintReason: -1,
      customerAppeal: -1,
      bpcFeature: -1,
    };
  }

  private selectCode(itemId) {
    this.followContentFlag = true;
    if (this.prevTagIdx === "" && this.curTagIdx === "") {
      this.curTagIdx = itemId;
      this.prevTagIdx = itemId;
    } else if (itemId !== this.curTagIdx) {
      const temp = this.curTagIdx;
      this.curTagIdx = itemId;
      this.prevTagIdx = temp;
      this.initSelfTag();
    } else {
      this.curTagIdx = itemId;
      this.prevTagIdx = itemId;
    }

    // 合并数组
    let telCodes: any[] = [];
    for (const item of this.telCodeList) {
      telCodes = [...telCodes, ...item.data];
    }

    const fVal = telCodes.find((v) => v.id === itemId);
    this.telCode = fVal.code;
    this.telFlag = fVal.moneyTimeRequire;
    this.telValue = fVal.value;
    this.telSystemTime = fVal.systemTime;
    this.telPtpStatus = fVal.ptpStatus;
    this.summary = {
      checked: false,
      followAmount: "",
      checkAt: "",
      inboundReasonId: "",
      checkTime: "",
      reminderContent: "",
      followContent: fVal.purpose,
      isCanContactPerson: fVal.isCanContactPerson,
    };
    this.isDisabledCheckAt = false;
    if (
      fVal.isCanContactPerson === "YES" &&
      !this.parentParamCodeInfo.requested
    ) {
      this.parentParamCodeInfo.parentParamCodeArr.forEach((codeItem, index) => {
        this.constantConfigService
          .queryConstant({ parentParamCode: codeItem.code, paramStatus: 1 })
          .subscribe((res) => {
            this.parentParamCodeInfo.parentParamCodeArr[index].content =
              res.content;
          });
      });
    }
    // 获取电话码phoneCode/queryReminder
    this.telCodeManageService
      .queryReminder({
        phoneCodeId: fVal.code,
      })
      .subscribe((res) => {
        this.urgeList = Array.isArray(res) ? res : [];
      });
    if (
      (this.$route.query.callType === "9" ||
        this.$route.query.callType === "10") &&
      this.telPtpStatus === "YES"
    ) {
      if (this.constantN || this.constantN === 0) {
        const now = new Date(this.telSystemTime);
        now.setDate(now.getDate() + this.constantN - 1);
        this.summary.followAmount = this.caseInfo.totalOverdueAmount
          ? this.caseInfo.totalOverdueAmount.toFixed(2)
          : "";
        this.summary.checkAt = now;
        this.isDisabledCheckAt = true;
      } else {
        this.$message.warning("没配置常量N，请联系管理员");
      }
    } else if (this.telFlag === "YES") {
      this.summary.followAmount = this.caseInfo.totalOverdueAmount
        ? this.caseInfo.totalOverdueAmount.toFixed(2)
        : "";
      this.summary.checkAt = this.$common.formatDate(
        "yyyy-mm-dd HH:MM:SS",
        new Date(this.telSystemTime)
      );
    }
  }

  private reqAddOrUpdateExtend() {
    this.telCaseManageService
      .addOrUpdateExtend({
        caseNumber: this.$route?.params?.id || this?.custNo,
        caseRemark: this.summary?.followContent,
      })
      .subscribe();
  }

  private valid() {
    // 预测外呼&推荐模式：总结承诺金额、复核时间都必填
    if (
      (this.callType === "9" || this.$route.query.callType === "10") &&
      this.telPtpStatus === "YES"
    ) {
      if (!this.summary.followAmount || !this.summary.checkAt) {
        this.$message.warning("请输入承诺金额和复核时间");
        return false;
      }
    }
    if (this.telFlag === "YES") {
      if (!this.summary.followAmount || !this.summary.checkAt) {
        this.$message.warning("请输入承诺金额和复核时间");
        return false;
      }
    }
    if (/\d{7}/g.test(this.summary.followContent)) {
      this.$message.warning("备注不能含有连续7位及以上的阿拉伯数字");
      return false;
    }
    return true;
  }

  private save() {
    if (!this.telCode) {
      this.$message.info("请选择电话码");
      return;
    }
    if (!this.summary.reminderContent) {
      this.$message.error("请选择记录内容");
      return;
    }
    const isValid = this.valid();
    if (isValid) {
      window.$logReport(`下催记LOG_collectionWorkbench > addSummary =>
        this.summary is ${JSON.stringify(this.summary || {})} =>
        this.recordInfo is ${JSON.stringify(this.recordInfo || {})} `)

      console.info(this.recordInfo,'this.recordInfo')
      const summarObj = {
        followAmount: this.summary?.followAmount,
        checkTime: this.summary?.checkTime,
        reminderContent: this.summary?.reminderContent,
        followContent: this.summary?.followContent,
        inboundReasonId: this.summary?.inboundReasonId,
        inboundReason: this.inboundReasonList?.find(
          (i) => i?.paramCode === this.summary?.inboundReasonId
        )?.paramName,
        checkAt: this.summary?.checkAt,
        phoneCode: this.telCode,
      };

      summarObj["attributeList"] = [];
      this.parentParamCodeInfo?.parentParamCodeArr?.forEach((item) => {
        if (item?.code && this[item?.code]) {
          summarObj["attributeList"].push({
            attributeCode: item.code,
            attributeValue: this[item.code],
          });
        }
      });
      if (this.recordInfo?._summary_type === "manualSummary") {
        if (!this.recordInfo?.id) {
          // 联系人列表的操作点击补充总结
          console.info(this.recordInfo?.id, "this.recordInfo?.id");
          const params = {
            ...summarObj,
            caseNumber: this.$route.params.id || this.custNo,
            contPhone: this.contPhone,
            callType: 99,
            type: "ADD",
          };
          this.addFollowUp(params);
        } else {
          // 联系人区域手工拨号点击补充总结
          console.info(this.recordInfo?.id, "this.recordInfo?.id2");
          const params = {
            ...summarObj,
            caseNumber: this.$route.params.id || this.custNo,
            relationShip: this.recordInfo.socialRelation,
            contName: this.recordInfo?.contName,
            targetPhone: this.recordInfo?.contactRelation === '失联辅助' ? this.recordInfo?.contValue : this.recordInfo?.contPhone,
            contPhone: this.recordInfo?.contPhone,
            contId: this.recordInfo?.id,
            callType: 99,
            type: "ADD",
          };
          console.info(params, "params");
          this.addFollowUp(params);
        }
      } else if (this.recordInfo?._summary_type === "upd_summary" || this.recordInfo?._summary_type === 'callin_summary') {
        // 电话总结列表的操作点击补充总结(callin_summary也为操作列触发，触发场景：呼叫类型为："呼入", "电话转接", "定制化手机呼入")
        const params = {
          ...summarObj,
          callId: this.recordInfo?.callId,
          type: "REPAIR",
        };
        this.updFollowUp(params);
      } else {
        // 话务挂断事件的补充总结
        const params = {
          ...summarObj,
          type: "HAND",
          connId: this.connId, //  易迅：connId 自研： calluuid
        };
        this.updFollowUp(params);
        this.setIsTwoStepTransfer({
          isSecond: false,
          isThird: false,
        });
      }
    }
    this.setIsTwoStepTransfer({
      isSecond: false,
      isThird: false,
    });
  }

  private addFollowUp(paramsHandle) {
    this.caseFollowSpaceController.addfollowup(paramsHandle).subscribe(
      (res) => {
        if (typeof res === "number") {
          return;
        }
        // 个人备注接口
        if (this.summary?.checked) {
          this.reqAddOrUpdateExtend();
        }
        this.setNoAnswerCallId();
        this.$emit("getAddedSummaryList");
        this.$emit("close");
        this.$emit("addSuccess");
      },
      (err) => {
        console.log(err);
      }
    );
  }

  private updFollowUp(paramsHandle) {
    this.caseFollowSpaceController.updFollowUp(paramsHandle).subscribe(
      (res) => {
        if (typeof res === "number") {
          return;
        }
        // 个人备注接口
        if (this.summary?.checked) {
          this.reqAddOrUpdateExtend();
        }
        this.setNoAnswerCallId();
        this.$emit("getAddedSummaryList");
        this.$emit("close");
        this.$emit("addSuccess");
        this.$store.commit("softphone/setOutboundData", {}, { root: true });
      },
      (err) => {
        console.log(err);
      }
    );
  }

  private close() {
    this.$store.commit("softphone/setOutboundData", {}, { root: true });
    this.reset();
    this.$emit("close");
    this.setIsTwoStepTransfer({
      isSecond: false,
      isThird: false,
    });
  }

  private reset() {
    this.summary = {
      followAmount: "",
      checkAt: "",
      checkTime: "",
      inboundReasonId: "",
      reminderContent: "",
      followContent: "",
      isCanContactPerson: undefined,
    };
    this.telCode = "";
    this.telFlag = "";
    this.curTagIdx = "";
  }
  private selfTagModal() {
    this.selfTagModalFlag = true;
  }
  private selectParamName(index, itemCodeIndex, code, paramName) {
    this.currentIndex[code] =
      this.currentIndex[code] === itemCodeIndex ? -1 : itemCodeIndex;
    this[code] = this[code] === paramName ? undefined : paramName;
  }
  private closeSelfTagModal() {
    const prevIndex = {
      ...this.prevIndex,
    };
    this.currentIndex = prevIndex;
    this.parentParamCodeInfo.parentParamCodeArr.forEach((item) => {
      this[item.code] = item.content[prevIndex[item.code]]
        ? item.content[prevIndex[item.code]].paramName
        : undefined;
    });
    this.selfTagModalFlag = false;
  }
  private saveSelfTagModal() {
    let str = "";
    this.parentParamCodeInfo.parentParamCodeArr.forEach((item) => {
      if (this[item.code]) {
        str += `${item.title}：${this[item.code]}<br/>`;
      }
    });
    this.getSelfTag = str || "请收集职业、借款用途等信息";
    const currentIndex = { ...this.currentIndex };
    this.prevIndex = currentIndex;
    this.selfTagModalFlag = false;
  }
}
</script>

<style lang='less' scoped>
.tag-wrapper {
  overflow-x: auto;
  min-height: 140px;
}
.tel-code {
  max-width: 200px;
  margin: 5px;
  cursor: pointer;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  &:first-child {
    margin-left: 0;
  }
  &:last-child {
    margin-right: 0;
  }
}
.search-ipt {
  margin-top: 20px;
}
.tag-item {
  margin: 10px;
}
.reminderContent-li {
  width: 220px;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
  -o-text-overflow: ellipsis;
}
.selfTagModal {
  width: 100%;
  height: 117px;
  overflow-x: hidden;
  overflow-y: scroll;
  border: 1px solid #dcdfe6;
  background-color: #f5f7fa;
  box-sizing: border-box;
  padding: 0 10px;
  font-size: 12px;
  color: #606266;
  cursor: pointer;
}
.paramName {
  display: inline-block;
  box-sizing: border-box;
  width: 19%;
  margin: 10px 3% 0;
  padding: 10px;
  font-size: 12px;
  text-align: center;
  background-color: #ecf5ff;
  border-color: #d9ecff;
  color: #409eff;
  cursor: pointer;
}
.tagTitle {
  margin-top: 10px;
}
.selected {
  background-color: #fdf6ec;
  border-color: #faecd8;
  color: #e6a23c;
  cursor: pointer;
}
.highColor {
  /deep/.el-input__inner {
    border-color: #409eff;
  }
  /deep/.el-input__inner::placeholder {
    color: #409eff;
  }
}
</style>
