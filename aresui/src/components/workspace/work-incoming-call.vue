<!-- 呼入弹屏弹框 -->
<template>
  <section class="component work-incoming-call">
    <a><i class="el-icon-phone icon-style" @click="hideDialog(true)"></i></a>
    <!-- 呼入电话总结弹框 -->
    <el-dialog v-dialogDrag append-to-body :title="this.typeOfCall ? '呼出电话总结' : '呼入电话总结'" :visible="visibleDialog" :show-close="false" width="800px">
      <span class="hide-btn" @click="hideDialog(false)">隐藏</span>
      <el-tag class="tip">请尽量在3分钟内完成录入</el-tag>
      <div style="text-align: left; margin-top: 20px; min-height: 140px;">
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
      <el-form :model="form" :rules="rules" ref="callForm" label-width="100px" class="call-form">
        <!-- 第一行：客户号和姓名 -->
        <div class="form-row">
          <div class="form-col">
            <el-form-item label="客户号：" prop="caseNumber">
              <el-input v-model="form.caseNumber" :disabled="disabled"></el-input>
            </el-form-item>
          </div>
          <div class="form-col">
            <el-form-item label="姓名：" prop="contName">
              <span v-if="hasName">{{form.contName}}</span>
              <el-input v-else v-model="form.contName" :disabled="disabled"></el-input>
            </el-form-item>
          </div>

        <!-- 第二行：电话号码和记录内容 -->
          <div class="form-col">
            <el-form-item label="电话号码：" prop="telephone">
              <span>{{ form.telephone }}</span>
              <el-button
                @click="visibleTelDialog = true"
                v-show="!disabled"
                type="text"
                class="add-phone-btn">
                +添加号码
              </el-button>
            </el-form-item>
          </div>


        <!-- 第三行：进线原因和进线来源（仅呼入时显示） -->
          <div class="form-col" v-if="!typeOfCall">
            <!-- 呼入时显示进线原因 -->
            <el-form-item label="进线原因：" prop="inboundReasonId">
              <el-select v-model="form.inboundReasonId" clearable placeholder="进线原因">
                <el-option
                  v-for="item in inboundReasonList"
                  :key="item.paramCode"
                  :label="item.paramName"
                  :value="item.paramCode">
                </el-option>
              </el-select>
            </el-form-item>
          </div>

          <div class="form-col">
            <!-- 记录内容：始终显示 -->
            <el-form-item label="记录内容：" prop="reminderContent">
              <el-select
                v-model="form.reminderContent"
                clearable
                placeholder="记录内容"
                @change="reminChange">
                <el-option
                  v-for="item in urgeList"
                  :key="item.id"
                  :label="item.reminderContent"
                  :value="item.reminderContent">
                  <el-tooltip :content="item.reminderContent" placement="top">
                    <div class="reminderContent-li">
                      {{ item.reminderContent }}
                    </div>
                  </el-tooltip>
                </el-option>
                <el-option
                  v-if="curTagIdx !== ''"
                  label="其他"
                  value="other">
                </el-option>
              </el-select>
            </el-form-item>
         </div>

          <div class="form-col" v-if="!typeOfCall">
            <!-- 呼入时显示进线来源 -->
            <el-form-item label="进线来源：" prop="paramCode">
              <span>{{ inComingSoucreName }}</span>
            </el-form-item>
          </div>
          </div>

        <!-- 通话概要 -->
        <el-form-item label="通话概要" prop="followContent">
          <el-input v-model="form.followContent" :disabled="disabled" :rows="5" :maxlength="500" show-word-limit placeholder="请输入" type="textarea"></el-input>
        </el-form-item>

        <!-- 客户特征 -->
        <el-form-item label="客户特征" v-if="isCanContactPerson === 'YES'">
          <div @click="selfTagModal" class="selfTagModal" v-html="getSelfTag"></div>
        </el-form-item>
      </el-form>
      <div class="confirm-button" v-show="!disabled">
        <el-button class="bgf" @click="hideDialog(false)">取消</el-button>
        <el-button @click="save">保存</el-button>
      </div>
    </el-dialog>
    <!-- 客户特征 -->
    <el-dialog title="客户特征" :visible.sync="selfTagModalFlag" :close-on-click-modal="false" :close-on-press-escape="false" append-to-body  width="800px">
      <div v-for="(item, index) in parentParamCodeInfo.parentParamCodeArr" :key="item.code">
        <div class="tagTitle">{{item.title}}</div>
        <div>
          <span :class="{ paramName: true, selected: itemCodeIndex === currentIndex[item.code] }" v-for="(itemCode, itemCodeIndex) in item.content" :key="itemCode.id" @click="selectParamName(index, itemCodeIndex, item.code, itemCode.paramName)">{{itemCode.paramName}}</span>
        </div>
      </div>
      <div class="confirm-button">
        <el-button class="bgf" @click="closeSelfTagModal">取消</el-button>
        <el-button @click="saveSelfTagModal">保存</el-button>
      </div>
    </el-dialog>
    <!-- 添加电话 -->
    <el-dialog title="添加电话" :visible="visibleTelDialog" append-to-body :show-close="false" width="800px">
      <el-form :model="telModel" :rules="telRules" ref="addForm" label-width="100px" class="call-form">
        <el-row :gutter="10">
          <el-col :span="12">
            <el-form-item label="电话号码：" prop="contValue">
              <el-input v-show="isLoadCurTel" v-model="form.telephone" readonly></el-input>
              <el-input v-show="!isLoadCurTel" v-model="telModel.contValue"></el-input>
              <el-button @click="loadCurrentTel" type="text" class="fixed-btn">加载当前电话</el-button>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="姓名：" prop="contName">
              <el-input v-model="telModel.contName"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="10">
          <el-col :span="12">
            <el-form-item label="号码关系：" prop="contactRelation">
              <el-select v-model="telModel.contactRelation">
                <el-option v-for="item in contactRelationList" :key="item.id" :label="item.paramName" :value="item.paramName"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="社会关系：" prop="socialRelation">
              <el-select v-model="telModel.socialRelation">
                <el-option v-for="item in socialRelationList" :key="item.id" :label="item.paramName" :value="item.paramName"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="10">
          <el-col :span="12">
            <el-form-item label="电话类型：" prop="phoneType">
              <el-select v-model="telModel.phoneType">
                <el-option label="手机" value="MOBILE"></el-option>
                <el-option label="固话" value="HOME_PHONE"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="客户号：" prop="caseNumber">
              <el-input v-model="telModel.caseNumber" :disabled="hasCaseNumber"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <div class="confirm-button">
        <el-button class="bgf" @click="closeAddTel">取消</el-button>
        <el-button @click="addTelFn">保存</el-button>
      </div>
    </el-dialog>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies } from "~/core/decorator";
import { Prop, Watch } from "vue-property-decorator";
import { State, namespace } from "vuex-class";
import { RoleService } from "~/services/management-service/role.service";
import { TelCodeManageService } from "~/services/management-service/tel-code-manage.service";
import { ConstantConfigService } from "~/services/management-service/constantconfig.service";
import { CaseInfoSpaceService } from "~/services/collection-workbench/case-info-space.service";
import { CaseFollowSpaceController } from "~/services/collection-workbench/case-follow-space.service";

const SoftphoneMutations = namespace('softphone');
const SoftphoneModule = namespace('softphone');
const CollectionWorkbenchStore = namespace('collection-workbench');
const validNumbers = (rule, value, callback) => {
  if (/\d{7}/g.test(value)) {
    // 备注不能含有连续7位及以上的阿拉伯数字
    callback(new Error("不能含有连续7位及以上的阿拉伯数字"));
  } else {
    callback();
  }
}

@Component({
  components: {}
})
export default class WorkIncomingCall extends Vue {
  @Dependencies(RoleService) private roleService: RoleService;
  @Dependencies(TelCodeManageService) private telCodeManageService: TelCodeManageService;
  @Dependencies(ConstantConfigService) private constantConfigService: ConstantConfigService;
  @Dependencies(CaseInfoSpaceService) private caseInfoSpaceService: CaseInfoSpaceService;
  @Dependencies(CaseFollowSpaceController) private caseFollowSpaceController: CaseFollowSpaceController;

  @SoftphoneMutations.State private incomingInfo;
  @SoftphoneMutations.State private incomingCallStauts;
  @SoftphoneMutations.State private isHangup;
  @SoftphoneMutations.State private typeOfCall;
  @SoftphoneMutations.State private telCodeList;
  @SoftphoneModule.State private aiAutoSummarySwitch;
  @SoftphoneModule.State private connId;
  @SoftphoneModule.Mutation private setIsTwoStepTransfer;
  @SoftphoneModule.State private noAnswerCallId;
  @SoftphoneMutations.Mutation private setIncomingCall;
  @SoftphoneMutations.Mutation private setTelCodeList;
  @SoftphoneMutations.Mutation private setHasSummary;
  @SoftphoneModule.Mutation private setNoAnswerCallId;
  @CollectionWorkbenchStore.State private callEventType;

  @State private userData

  @Prop() private visibleDialog;
  private inboundReasonList: any = [];
  private socialRelation: any = undefined;
  private urgeList: any = [];
  private callTypeTitle: any;
  private curTagIdx = '';
  private prevTagIdx = '';
  private telCode = "";
  private inComingSoucreName = "";
  private form: any = {
    caseNumber: "",
    contName: "",
    telephone: "",
    inboundReasonId: "",
    followContent: "",
    reminderContent: "",
  };
  private rules = {
    contName: [
      { required: true, message: "请输入姓名", trigger: "blur" }
    ],
    reminderContent: [
      { required: true, message: "请选择记录内容", trigger: "change" }
    ],
    followContent: [
      { required: true, message: "请输入通话概要", trigger: "blur" },
      { validator: validNumbers }
    ]
  }
  private hasName = true;
  private hasCaseNumber = false;
  private visibleTelDialog = false;
  private telModel: any = {
    contValue: "",
    contName: "",
    caseNumber: "",
    contactRelation: "",
    socialRelation: "",
    phoneType: "",
    callType: 1
  };
  private telRules = {
    contValue: [
      { required: true, message: "请输入电话号码", trigger: "blur" }
    ],
    contName: [
      { required: true, message: "请输入姓名", trigger: "blur" }
    ],
    caseNumber: [
      { required: true, message: "请输入客户号", trigger: "blur" }
    ],
    contactRelation: [
      { required: true, message: "请选择号码关系", trigger: "change" }
    ],
    socialRelation: [
      { required: true, message: "请选择社会关系", trigger: "change" }
    ],
    phoneType: [
      { required: true, message: "请选择类型", trigger: "change" }
    ]
  };
  private contactRelationList = [];
  private socialRelationList = [];
  private currentTelephoneReal = "13124256370";
  private isLoadCurTel = false;
  private disabled = false;
  private parentParamCodeInfo: any = {
    requested: false,
    parentParamCodeArr: [
      {
        code: 'Occupation',
        title: '职业',
        content: []
      },
      {
        code: 'UsageofLoan',
        title: '借款用途',
        content: []
      },
      {
        code: 'ReasonsforRefusing',
        title: '拒绝还款原因',
        content: []
      },
      {
        code: 'SourceofFunds',
        title: '资金来源',
        content: []
      },
      {
        code: "complaintReason",
        title: "投诉原因",
        content: []
      },
      {
        code: "customerAppeal",
        title: "客户诉求",
        content: []
      },
      {
        code: "bpcFeature",
        title: "黑产特征",
        content: []
      }
    ]
  };
  private Occupation = undefined;
  private UsageofLoan = undefined;
  private ReasonsforRefusing = undefined;
  private SourceofFunds = undefined;
  private complaintReason = undefined;
  private customerAppeal = undefined;
  private bpcFeature = undefined;
  private getSelfTag = '请收集职业、借款用途等信息';
  private selfTagModalFlag = false;
  private isCanContactPerson = '';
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

  @Watch("incomingCallStauts", { immediate: true }) private changeStatus(val) {
    this.curTagIdx = '';
    this.telCode = "";
    this.form = {
      caseNumber: "",
      contName: "",
      telephone: "",
      inboundReasonId: "",
      followContent: "",
      reminderContent: "",
    };
    const form: any = this.$refs["callForm"];
    if (form) {
      form.resetFields();
    }

    this.hasName = true;
    this.visibleTelDialog = false;
    this.telModel = {
      contValue: "",
      contName: "",
      caseNumber: "",
      contactRelation: "",
      socialRelation: "",
      phoneType: "",
      callType: 1
    };
    const form2: any = this.$refs["addForm"];
    if (form2) {
      form2.resetFields();
    }
  }

  private created() {
    this.telModel.caseNumber = this.incomingInfo.caseNumber;
    this.form.caseNumber = this.incomingInfo.caseNumber;
    this.form.contName = this.incomingInfo.name;
    this.form.telephone = this.incomingInfo.ani;
    this.hasName = !!this.form.contName;
    this.hasCaseNumber = !!this.form.caseNumber;
    this.getTelCodeList();
    this.getConstant();
    this.getIncomingSource();
  }

  /**
   * 获取常量
   */
  private getConstant() {
    this.constantConfigService.queryConstant({ parentParamCode: "socialRelation", paramStatus: 1 }).subscribe(res => {
      this.socialRelationList = Array.isArray(res.content) ? res.content : [];
    })
    this.constantConfigService.queryConstant({ parentParamCode: "contactRelation", paramStatus: 1 }).subscribe(res => {
      this.contactRelationList = Array.isArray(res.content) ? res.content : [];
    })
    // 获取进线原因
    this.constantConfigService.queryConstant({ parentParamCode: "inboundReason", paramStatus: 1 }).subscribe(res => {
      this.inboundReasonList = Array.isArray(res.content) ? res.content : [];
    })
  }

  /**
   * 获取电话码
   */
  private getTelCodeList() {
    const param: any = {
      enabledStatus: "ENABLED"
    };
    // 根据优先级确定催收类型 - https://wiki.caijj.net/pages/viewpage.action?pageId=393781762
    //如果是在调解租户下，电话码为调解电话码
    if (this.userData?.isMediationTenant) {
      param.collectionType = '调解';
    } else if (['CALLIN', 'INBOUND', 'CONSULT_TRANSFER'].includes(this.callEventType)) {
      param.collectionType = '呼入处理';
    } else if (this.aiAutoSummarySwitch) {
      param.collectionType = 'AI';
    } else {
      param.collectionType = '电催';
    }

    this.telCodeManageService.getPhoneCodeList(param).subscribe((res) => {
      if (res.code === 200) {
        let telCodeList: any[] = [];
        const content = Array.isArray(res?.data?.phoneCodeListDTO) ? res.data.phoneCodeListDTO : [];
        telCodeList = content.map((item) => {
          const data = item.data.reduce((pre, cur) => {
            const arr = pre;
            arr.push({
              id: cur.id,
              value: cur.phoneCodeParaphrase,
              code: cur.telephoneCode,
              moneyTimeRequire: cur.moneyTimeRequire,
              isCanContactPerson: cur.isCanContactPerson,
            });
            return arr;
          }, []);

          return {
            ...item,
            data,
          };
        });
        this.setTelCodeList(telCodeList);
      }
    });
  }

  /**
   * 获取进线来源
   */
  private getIncomingSource() {
    const businessCode = this.incomingInfo?.inboundBusinessCode || this.incomingInfo?.businessCode;
    if(businessCode) {
      this.roleService.getConstantconfigQuery({
        paramCode: businessCode,
        parentParamCode: "ibRouteCode",
      })
      .subscribe((res) => {
        if (Array.isArray(res.content) && res.content.length > 0) {
          const {paramName} = res.content[0];
          this.inComingSoucreName = paramName ;
        }
      });
    }
  }

  private initSelfTag() {
    this.Occupation = undefined;
    this.UsageofLoan = undefined;
    this.ReasonsforRefusing = undefined;
    this.SourceofFunds = undefined;
    this.complaintReason = undefined;
    this.customerAppeal = undefined;
    this.bpcFeature = undefined;
    this.getSelfTag = '请收集职业、借款用途等信息';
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
    if (this.prevTagIdx === '' && this.curTagIdx === '') {
      this.curTagIdx = itemId;
      this.prevTagIdx = itemId;
    } else if (itemId !== this.curTagIdx) {
      const temp = this.curTagIdx
      this.curTagIdx = itemId;
      this.prevTagIdx = temp;
      this.initSelfTag()
    } else {
      this.curTagIdx = itemId;
      this.prevTagIdx = itemId;
    }

    let telCodes: any[] = [];
    // 合并数组
    for (const item of this.telCodeList) {
      telCodes = [...telCodes, ...item.data];
    }
    const fVal = telCodes.find((v) => v.id === itemId);

    this.telCode = fVal.code;
    this.form.reminderContent  = ''
    this.form.followContent = '';
    this.isCanContactPerson = fVal.isCanContactPerson;
    if (fVal.isCanContactPerson === 'YES' && !this.parentParamCodeInfo.requested) {
      this.parentParamCodeInfo.parentParamCodeArr.forEach( (codeItem, index) => {
        this.constantConfigService
        .queryConstant({ parentParamCode: codeItem.code, paramStatus: 1 })
        .subscribe(res => {
          this.parentParamCodeInfo.parentParamCodeArr[index].content = res.content
        });
      });
    }
    // 获取电话码phoneCode/queryReminder
    this.telCodeManageService.queryReminder({
      phoneCodeId: fVal.code
    }).subscribe(res => {
      this.urgeList = Array.isArray(res) ? res : []
    })
  }

  private reminChange(e) {
    this.form.followContent = '';
    if (this.form.reminderContent && this.form.reminderContent !== 'other') {
      this.form.followContent = e;
    }

  }

  /**
   * 保存
   */
  private save() {
    if (!this.telCode) {
      this.$message("请选择电话码");
      return
    }
    const form: any = this.$refs['callForm'];
    form.validate(valid => {
      if (valid) {
        this.$confirm("是否确认提交", "提示", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(() => {
          // 确认添加总结
          const params = {
            caseNumber: this.form.caseNumber,
            contName: this.form.contName,
            targetPhone: this.form.telephone, // 虚拟号
            contPhone: this.form.telephone, // 虚拟号
            phoneCode: this.telCode,
            followContent: this.form.followContent,
            reminderContent: this.form.reminderContent,
            inboundCallId: this.noAnswerCallId,
            inboundReasonId: this.form.inboundReasonId,
            inboundReason: this.inboundReasonList.find(i => i.paramCode === this.form.inboundReasonId) ?.paramName,
            socialRelation: this.socialRelation,
            type:'HAND', // hand是挂断自动弹窗 REPAIR是手动点击更新总结
            connId: this.connId, //  易迅：connId 自研： calluuid
          };
          params['attributeList'] = []
          if (this.form.caseNumber)  {
            params['handInputCaseNumber'] = 'Y';
          }
          this.parentParamCodeInfo.parentParamCodeArr.forEach(item => {
            if(this[item.code]) {
              params['attributeList'].push({
                attributeCode: item.code,
                attributeValue: this[item.code]
              })
            }
          });
          this.caseFollowSpaceController.updFollowUp(params).subscribe(res => {
            if (typeof res === 'number') {
              return false;
            }
            this.setNoAnswerCallId();
            this.setHasSummary(true);
            this.hideDialog(false);
            if (this.isHangup) {
              this.setIncomingCall(false)
            } else {
              this.disabled = true;
            }
          }, err => console.log(err))
        }).catch(() => {
          return false
        })
      }
    })
  }

  /**
   * 隐藏
   */
  private hideDialog(flag) {
    if(!flag) {
      this.setIsTwoStepTransfer({
        isSecond: false,
        isThird: false,
      });
    }
    this.$emit("showIncomingCallFlag", flag)
  }

  /**
   * 加载当前电话
   */
  private loadCurrentTel() {
    this.isLoadCurTel = true;
    this.telModel.contValue = this.form.telephone;
  }

  /**
   * 取消添加电话弹框
   */
  private closeAddTel() {
    this.visibleTelDialog = false;
    this.isLoadCurTel = false;
    const form: any = this.$refs['addForm'];
    form.resetFields();
  }

  /**
   * 保存电话
   */
  private addTelFn() {
    const form: any = this.$refs['addForm'];
    form.validate(valid => {
      if (valid) {
        this.caseInfoSpaceService.addPersonalContact(this.telModel).subscribe(res => {
          if (res.result === '200') {
            this.socialRelation = this.telModel.socialRelation;
            // this.setNoAnswerCallId();
            this.form.caseNumber = this.telModel.caseNumber
            this.closeAddTel();
          } else {
            this.$message.info(res.description);
          }
        })
      }
    })
  }
    private selfTagModal() {
    this.selfTagModalFlag = true;
  }
  private selectParamName(index, itemCodeIndex, code, paramName) {
    this.currentIndex[code] = this.currentIndex[code] === itemCodeIndex ? -1 : itemCodeIndex
    this[code] = this[code] === paramName ? undefined : paramName
  }
  private closeSelfTagModal() {
    const prevIndex = {
      ...this.prevIndex
    }
    this.currentIndex = prevIndex
    this.parentParamCodeInfo.parentParamCodeArr.forEach(item => {
      this[item.code] = item.content[prevIndex[item.code]] ? item.content[prevIndex[item.code]].paramName : undefined
    })
    this.selfTagModalFlag = false;
  }
  private saveSelfTagModal() {
    let str = ''
    this.parentParamCodeInfo.parentParamCodeArr.forEach(item => {
      if(this[item.code]) {str += `${item.title}：${this[item.code]}<br/>`}
    })
    this.getSelfTag = str || '请收集职业、借款用途等信息'
    const currentIndex = {...this.currentIndex}
    this.prevIndex = currentIndex
    this.selfTagModalFlag = false;
  }
}
</script>

<style lang="less" scoped>
.component.work-incoming-call {
  padding-top: 8px;
  margin-right: 10px;
}
.icon-style {
  font-size: 25px;
  color: #0064bf;
}
.hide-btn {
  position: absolute;
  top: 20px;
  right: 20px;
  color: #409eff;
  cursor: pointer;
}
.tip {
  width: 100%;
  text-align: left;
}
.tel-code {
  max-width: 200px;
  margin: 0 10px;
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
.call-form {
  text-align: left;
  margin-top:20px;
}
.fixed-btn {
  position: absolute;
  left: 190px;
  top: -6px;
}
.tag-item {
  margin: 10px;
}

.reminderContent-li{
  width:220px;
  overflow:hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
  -o-text-overflow:ellipsis;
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
.tagTitle {
  margin-top: 10px;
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
.selected {
  background-color: #fdf6ec;
  border-color: #faecd8;
  color: #e6a23c;
  cursor: pointer;
}
.form-row {
  display: flex;
  flex-wrap: wrap;
  margin: 0 -10px;
}

.form-col {
  flex: 0 0 50%;
  max-width: 50%;
  padding: 0 10px;
  box-sizing: border-box;
}

.add-phone-btn {
  margin-left: 10px;
}
</style>
