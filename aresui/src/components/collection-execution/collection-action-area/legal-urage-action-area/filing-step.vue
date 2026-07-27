<template>
  <section class="component filing-step">
    <el-form :model="formData" :rules="rules" ref="filing-step-form" label-width="100px">
      <el-row>
        <el-col :span="12">
          <el-form-item label="处理方式：" prop="legalHandleType">
            <el-select v-model="formData.legalHandleType">
              <el-option v-for="{index,name,code} in $dict.getDictData('LegalHandleType')" :key="index" :label="name" :value="code">
              </el-option>
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="原告信息：" prop="plaintiffInformation">
            <el-select v-model="formData.plaintiffInformation">
              <el-option v-for="{index,name,code} in $dict.getDictData('PlaintiffInformation')" :key="index" :label="name" :value="code">
              </el-option>
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="12">
          <el-form-item label="被告人姓名：" prop="personalName">
            <el-input v-model="formData.personalName"></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="身份证号：" prop="idCard">
            <el-input v-model="formData.idCard"></el-input>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="12">
          <el-form-item label="法院/仲裁委：" prop="courtName">
            <el-input v-model="formData.courtName"></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="案号：" prop="indexNumber">
            <el-input v-model="formData.indexNumber"></el-input>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="12">
          <el-form-item label="是否保全：" prop="isSafe">
            <el-select v-model="formData.isSafe">
              <el-option v-for="{index,name,code} in $dict.getDictData('CommonFlag')" :key="index" :label="name" :value="code">
              </el-option>
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="保全金额：" prop="safeAmount">
            <el-input v-model="formData.safeAmount" type="number"></el-input>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="12">
          <el-form-item label="诉讼/保全费：" prop="lawsuitFee">
            <el-input v-model="formData.lawsuitFee" type="number"></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="公告费：" prop="noticeFee">
            <el-input v-model="formData.noticeFee" type="number"></el-input>
          </el-form-item>
        </el-col>
      </el-row>
      <el-form-item label="案件归属人" prop="belongName">
        <el-input v-model="formData.belongName" disabled></el-input>
      </el-form-item>
      <el-row>
        <el-col :span="12">
          <el-form-item label="法务档案编号：" prop="legalArchivesNo">
            <el-input v-model="formData.legalArchivesNo"></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="法务档案存放地：" prop="legalArchivesPlace">
            <el-input v-model="formData.legalArchivesPlace"></el-input>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="12">
          <el-form-item label="法务案卷编号：" prop="legalCaseNo">
            <el-input v-model="formData.legalCaseNo"></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="法务案卷存放地：" prop="legalCasePlace">
            <el-input v-model="formData.legalCasePlace"></el-input>
          </el-form-item>
        </el-col>
      </el-row>
      <el-form-item label="立案备注：" prop="registerRemark">
        <el-input type="textarea" v-model="formData.registerRemark" maxlength="500" show-word-limit></el-input>
      </el-form-item>
    </el-form>
    <div class="text-center">
      <el-button v-if="isShow" @click="submit" :loading="submitLoading">保存</el-button>
      <el-button @click="nextStepEmit">下一步</el-button>
      <!-- <el-button @click="finishCaseEmit">结案</el-button> -->
    </div>
  </section>
</template>
<script lang="ts">
import Vue from 'vue'
import Component from 'vue-class-component'
import { Prop, Emit, Watch, Provide } from "vue-property-decorator";
import { Dependencies } from '~/core/decorator';
import { CaseOperatorPageService } from '~/services/domain-service/case-operator-page.service.ts';
import { State, Action, Getter, namespace } from "vuex-class";
import { MENU_CHANNEL } from "~/config/enum.config";
const CollectionExecutionModule = namespace('collection-execution');
@Component({
  components: {}
})

export default class FilingStep extends Vue {
  @Dependencies(CaseOperatorPageService)
  private caseOperatorPageService: CaseOperatorPageService;
  @CollectionExecutionModule.State private caseId;
  @CollectionExecutionModule.State private menuChannel;
  @CollectionExecutionModule.State private otherData;
  @Prop({ type: String, required: false })
  private id;
  @Prop()
  private topInfo
  @Prop({ type: String }) private operatorId
  @State
  private userData: any;

  private formData: any = {
    legalStatus: "REGISTER",
    id: "",
    legalHandleType: "",
    plaintiffInformation: "",
    personalName: "",
    idCard: "",
    courtName: "",
    indexNumber: "",
    isSafe: "",
    safeAmount: "",
    lawsuitFee: "",
    noticeFee: "",
    belongName: "",
    legalArchivesNo: "",
    legalArchivesPlace: "",
    legalCaseNo: "",
    legalCasePlace: "",
    registerRemark: "",
  }
  //数据校验
  private rules: any = {
    legalHandleType: [{ required: true, message: "请选择处理方式" }],
    plaintiffInformation: [{ required: true, message: "请选择原告信息" }],
    personalName: [{ required: true, message: "请输入被告人姓名" }],
    idCard: [{ required: true, message: "请输入身份证号" }],
    courtName: [{ required: true, message: "请输入法院/仲裁委" }],
    indexNumber: [{ required: true, message: "请输入案号" }],
    isSafe: [{ required: true, message: "请选择是否保全" }],
  };
  private submitLoading: boolean = false

  private get isShow() {
    const arr = [MENU_CHANNEL.Legal_personal, MENU_CHANNEL.Legal_team, MENU_CHANNEL.Assist_legal, MENU_CHANNEL.Assist_legal]
    if (arr.find(v => this.menuChannel === v)) {
      // 添加催记显示保存按钮 或编辑催记 与该登录用户一致显示
      if (!this.operatorId || this.operatorId === this.userData.id) return true
      else return false
    }
    return false
  }

  @Emit('nextStep')
  private nextStepEmit() { }

  @Emit('finishCase')
  private finishCaseEmit() { }

  @Emit('emitSuccess')
  private emitSuccess() {
    if (this.id) {
      this.showLegalInfoById(this.id);
    } else {
      // this.showLegalInfo();
    }
  }

  @Watch('topInfo')
  private showPersonalName(val) {
    if (this.caseId && !this.id) {
      this.formData.personalName = val.personalName;
      this.formData.idCard = val.idCard;
    }
  }

  private showLegalInfoById(val) {
    this.caseOperatorPageService
      .queryCaseLegalRecordById(val)
      .subscribe(
        (data) => {
          if (data) {
            this.formData.id = data.id;
            this.formData.legalHandleType = data.legalHandleType;
            this.formData.plaintiffInformation = data.plaintiffInformation;
            if (data.isRegister === "YES") {
              this.formData.personalName = data.personalName;
              this.formData.idCard = data.idCard;
              this.formData.courtName = data.courtName;
            }
            this.formData.indexNumber = data.indexNumber;
            this.formData.isSafe = data.isSafe;
            this.formData.safeAmount = data.safeAmount;
            this.formData.lawsuitFee = data.lawsuitFee;
            this.formData.noticeFee = data.noticeFee;
            this.formData.belongName = data.belongName;
            this.formData.legalArchivesNo = data.legalArchivesNo;
            this.formData.legalArchivesPlace = data.legalArchivesPlace;
            this.formData.legalCaseNo = data.legalCaseNo;
            this.formData.legalCasePlace = data.legalCasePlace;
            this.formData.registerRemark = data.registerRemark;
          }
        },
        (err) => {

        },
      );
  }

  private mounted() {
    if (this.id) {
      this.showLegalInfoById(this.id)
    } else {
      this.formData.belongName = this.userData.realName;
      this.formData.personalName = this.topInfo.personalName;
      this.formData.idCard = this.topInfo.idCard;
      // this.showLegalInfo();
    }
  }

  private showLegalInfo() {
    //查询上一条催记是否结案，回显数据
    this.caseOperatorPageService
      .queryUnClossCaseLegalRecord(this.caseId)
      .subscribe(
        (data) => {
          if (data) {
            this.formData.id = data.id;
            this.formData.legalHandleType = data.legalHandleType;
            this.formData.plaintiffInformation = data.plaintiffInformation;
            if (data.isRegister === "YES") {
              this.formData.personalName = data.personalName;
              this.formData.idCard = data.idCard;
              this.formData.courtName = data.courtName;
              this.formData.belongName = data.belongName;
            }
            this.formData.indexNumber = data.indexNumber;
            this.formData.isSafe = data.isSafe;
            this.formData.safeAmount = data.safeAmount;
            this.formData.lawsuitFee = data.lawsuitFee;
            this.formData.noticeFee = data.noticeFee;
            this.formData.legalArchivesNo = data.legalArchivesNo;
            this.formData.legalArchivesPlace = data.legalArchivesPlace;
            this.formData.legalCaseNo = data.legalCaseNo;
            this.formData.legalCasePlace = data.legalCasePlace;
            this.formData.registerRemark = data.registerRemark;
          }
        },
        (err) => {

        },
      );
  }
  private submit() {
    const form: any = this.$refs["filing-step-form"];
    form.validate(valid => {
      if (!valid) return false;

      if (this.menuChannel === MENU_CHANNEL.Assist_legal) {
        this.formData.assistId = this.otherData.assistId;
      }

      this.formData.caseId = this.caseId;
      this.caseOperatorPageService
        .addCaseLegalRecord(this.formData)
        .subscribe(
          (data) => {
            form.resetFields();
            this.formData.id = "";
            this.emitSuccess();
            this.$message.success('法催催记立案已添加成功，如需修改请在法务详情中进行修改');
          },
          (err) => {
            this.submitLoading = false;
          },
        );
    });
  }
}

</script>