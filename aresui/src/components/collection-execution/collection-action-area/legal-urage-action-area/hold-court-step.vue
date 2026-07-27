<template>
  <section class="component hold-court-step">
    <el-form :model="formData" :rules="rules" ref="hold-court-step-form" label-width="100px">
      <el-form-item label="开庭时间：" prop="comeUpTime">
        <el-date-picker v-model="formData.comeUpTime" type="datetime" placeholder="选择日期时间" :picker-options="$common.datePickDisabledDate(1)">
        </el-date-picker>
      </el-form-item>
      <el-form-item label="开庭地点：" prop="comeUpPlace">
        <el-input v-model="formData.comeUpPlace"></el-input>
      </el-form-item>
      <el-row>
        <el-col :span="12">
          <el-form-item label="开庭人：" prop="comeUpName">
            <el-input v-model="formData.comeUpName"></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="审判法官/仲裁员：" prop="judgeName">
            <el-input v-model="formData.judgeName"></el-input>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="12">
          <el-form-item label="法官/仲裁员电话：" prop="judgePhone">
            <el-input v-model="formData.judgePhone" maxlength="11"></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="庭审结果：" prop="courtTrialResults">
            <el-select v-model="formData.courtTrialResults">
              <el-option v-for="{index,name,code} in $dict.getDictData('CourtTrialResults')" :key="index" :label="name" :value="code">
              </el-option>
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="12">
          <el-form-item label="法律文书收到日：" prop="legalInstrumentDate">
            <el-date-picker v-model="formData.legalInstrumentDate" type="date" placeholder="选择日期" :picker-options="$common.datePickDisabledDate(1)">
            </el-date-picker>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="执行时效日期：" prop="effectiveDate">
            <el-date-picker v-model="formData.effectiveDate" type="date" placeholder="选择日期" :picker-options="$common.datePickDisabledDate(1)">
            </el-date-picker>
          </el-form-item>
        </el-col>
      </el-row>
      <el-form-item label="开庭备注：" prop="comeUpRemark">
        <el-input type="textarea" v-model="formData.comeUpRemark" maxlength="500" show-word-limit></el-input>
      </el-form-item>
    </el-form>
    <div class="text-center">
      <el-button @click="previousStepEmit">上一步</el-button>
      <el-button v-if="isShow" @click="submit" :loading="submitLoading">保存</el-button>
      <el-button @click="nextStepEmit">下一步</el-button>
      <!-- <el-button @click="finishCaseEmit">结案</el-button> -->
    </div>

  </section>
</template>
<script lang="ts">
import Vue from 'vue'
import Component from 'vue-class-component'
import { Prop, Emit, Watch } from "vue-property-decorator";
import { Dependencies } from '~/core/decorator';
import { CaseOperatorPageService } from '~/services/domain-service/case-operator-page.service.ts';
import { State, Action, Getter, namespace } from "vuex-class";
import { MENU_CHANNEL } from "~/config/enum.config";
const CollectionExecutionModule = namespace('collection-execution');

@Component({
  components: {}
})

export default class HoldCourtStep extends Vue {
  @Dependencies(CaseOperatorPageService)
  private caseOperatorPageService: CaseOperatorPageService;
  @CollectionExecutionModule.State private caseId;
  @CollectionExecutionModule.State private menuChannel;
  @CollectionExecutionModule.State private otherData;
  @Prop({ type: String, required: false })
  private id: string;

  @Prop({ type: String })
  private operatorId;

  @State
  private userData: any;

  private formData: any = {
    legalStatus: "COME_UP",
    id: "",
    comeUpTime: "",
    comeUpPlace: "",
    comeUpName: "",
    judgeName: "",
    judgePhone: "",
    courtTrialResults: "",
    legalInstrumentDate: "",
    effectiveDate: "",
    comeUpRemark: "",
  }
  private rules: any = {
    comeUpTime: [{ required: true, message: "请输入开庭时间" }],
    comeUpPlace: [{ required: true, message: "请输入开庭地点" }],
    comeUpName: [{ required: true, message: "请输入开庭人" }],
    judgePhone: { validator: this.$validator.phoneNumber, trigger: 'blur' }
  }
  private submitLoading: boolean = false

  @Emit('nextStep')
  private nextStepEmit() { }

  @Emit('previousStep')
  private previousStepEmit() { }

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
  private get isShow() {
    const arr = [MENU_CHANNEL.Legal_personal, MENU_CHANNEL.Legal_team, MENU_CHANNEL.Assist_legal]
    if (arr.find(v => this.menuChannel === v)) {
      // 添加催记显示保存按钮 或编辑催记 与该登录用户一致显示
      if (!this.operatorId || this.operatorId === this.userData.id) return true
      else return false
    }
    return false
  }

  private showLegalInfoById(id) {
    if (id) {
      this.caseOperatorPageService
        .queryCaseLegalRecordById(this.id)
        .subscribe(
          (data) => {
            if (data) {
              this.formData.id = data.id;
              this.formData.comeUpTime = data.comeUpTime;
              this.formData.comeUpPlace = data.comeUpPlace;
              if (data.isComeUp === "YES") {
                this.formData.comeUpName = data.comeUpName;
              }
              this.formData.judgeName = data.judgeName;
              this.formData.judgePhone = data.judgePhone;
              this.formData.courtTrialResults = data.courtTrialResults;
              this.formData.legalInstrumentDate = data.legalInstrumentDate;
              this.formData.effectiveDate = data.effectiveDate;
              this.formData.comeUpRemark = data.comeUpRemark;
            }
          },
          (err) => {

          },
        );
    }
  }
  private mounted() {
    if (this.id) {
      this.showLegalInfoById(this.id)
    } else {
      this.formData.comeUpName = this.userData.realName;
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
            this.formData.comeUpTime = data.comeUpTime;
            this.formData.comeUpPlace = data.comeUpPlace;
            if (data.isComeUp === "YES") {
              this.formData.comeUpName = data.comeUpName;
            }
            this.formData.judgeName = data.judgeName;
            this.formData.judgePhone = data.judgePhone;
            this.formData.courtTrialResults = data.courtTrialResults;
            this.formData.legalInstrumentDate = data.legalInstrumentDate;
            this.formData.effectiveDate = data.effectiveDate;
            this.formData.comeUpRemark = data.comeUpRemark;
          }
        },
        (err) => {

        },
      );
  }
  private submit() {
    const form: any = this.$refs["hold-court-step-form"];
    form.validate(valid => {
      if (!valid) return false;
      if (this.menuChannel === MENU_CHANNEL.Assist_legal) {
        this.formData.assistId = this.otherData.assistId;
      }
      this.formData.caseId = this.caseId;
      if (this.formData.comeUpTime) this.formData.comeUpTime = this.$filter.dateTimeFormat(this.formData.comeUpTime)

      if (this.formData.effectiveDate) this.formData.effectiveDate = this.$filter.dateFormat(this.formData.effectiveDate)

      if (this.formData.legalInstrumentDate) this.formData.legalInstrumentDate = this.$filter.dateFormat(this.formData.legalInstrumentDate)

      this.caseOperatorPageService
        .addCaseLegalRecord(this.formData)
        .subscribe(
          (data) => {
            form.resetFields();
            this.formData.id = "";
            this.emitSuccess();
            this.$message.success('法催催记开庭已添加成功，如需修改请在法务详情中进行修改');
          },
          (err) => {
            this.submitLoading = false;
          },
        );
    });
  }
}

</script>