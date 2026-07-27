<template>
  <section class="component implemnet-step">
    <el-form :model="formData" :rules="rules" ref="implemnet-step-form" label-width="100px">
      <el-row>
        <el-col :span="12">
          <el-form-item label="被执行人：" prop="beExecutor">
            <el-input v-model="formData.beExecutor"></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="执行立案时间：" prop="executeDate">
            <el-date-picker v-model="formData.executeDate" type="datetime" placeholder="选择日期时间" :picker-options="$common.datePickDisabledDate(1)">
            </el-date-picker>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="12">
          <el-form-item label="执行立案法院：" prop="executeCourtName">
            <el-select v-model="formData.executeCourtName" filterable allow-create default-first-option placeholder="请选择法院">
              <el-option v-for="item in options5" :key="item" :label="item" :value="item">
              </el-option>
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="执行案号：" prop="executeNumber">
            <el-input v-model="formData.executeNumber"></el-input>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="12">
          <el-form-item label="执行标的：" prop="executeObject">
            <el-input v-model="formData.executeObject" type="number"></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="执行法官电话：" prop="executeJudgePhone">
            <el-input v-model="formData.executeJudgePhone"></el-input>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="12">
          <el-form-item label="评估公司：" prop="assessCompanyName">
            <el-input v-model="formData.assessCompanyName"></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="评估公司电话：" prop="assessCompanyPhone">
            <el-input v-model="formData.assessCompanyPhone"></el-input>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="12">
          <el-form-item label="执行费用：" prop="executeAmount">
            <el-input v-model="formData.executeAmount" type="number"></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="评估费用：" prop="assessAmount">
            <el-input v-model="formData.assessAmount" type="number"></el-input>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="12">
          <el-form-item label="拍卖费用：" prop="auctionAmount">
            <el-input v-model="formData.auctionAmount" type="number"></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="车辆成交价：" prop="carTransactionAmount">
            <el-input v-model="formData.carTransactionAmount" type="number"></el-input>
          </el-form-item>
        </el-col>
      </el-row>
      <el-form-item label="执行备注：" prop="executeRemark">
        <el-input type="textarea" v-model="formData.executeRemark" maxlength="500" show-word-limit></el-input>
      </el-form-item>
    </el-form>
    <div class="text-center">
      <el-button @click="previousStepEmit">上一步</el-button>
      <el-button v-if="isShow" @click="submit" :loading="submitLoading">保存</el-button>
      <el-button @click="nextStepEmit">下一步</el-button>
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

export default class ImplementStep extends Vue {
  @Dependencies(CaseOperatorPageService)
  private caseOperatorPageService: CaseOperatorPageService;
  @CollectionExecutionModule.State private caseId;
  @CollectionExecutionModule.State private menuChannel;
  @CollectionExecutionModule.State private otherData;
  @Prop({ type: String, required: false })
  private id;
  @Prop() private topInfo
  @Prop({ type: String })
  private operatorId;
  @State
  private userData: any;

  private formData: any = {
    legalStatus: "EXECUTE",
    id: "",
    beExecutor: "",
    executeDate: "",
    executeCourtName: "",
    executeNumber: "",
    executeObject: "",
    executeJudgePhone: "",
    assessCompanyName: "",
    assessCompanyPhone: "",
    executeAmount: "",
    assessAmount: "",
    auctionAmount: "",
    carTransactionAmount: "",
    executeRemark: ""
  }
  private rules: any = {
    beExecutor: [{ required: true, message: "请输入被执行人" }],
    executeDate: [{ required: true, message: "请选择执行立案时间" }],
    executeCourtName: [{ required: true, message: "请输入执行立案法院" }],
    executeNumber: [{ required: true, message: "请输入执行案号" }],
    executeObject: [{ required: true, message: "请输入执行标的" }]
  }
  private options5 = []
  private submitLoading: boolean = false

  @Emit('nextStep')
  private nextStepEmit() { }

  @Emit('previousStep')
  private previousStepEmit() { }

  @Emit('emitSuccess')
  private emitSuccess() {
    //查询执行立案法院名称去重
    this.caseOperatorPageService
      .queryExecuteCourtName()
      .subscribe(
        (data) => {
          if (data) {
            this.options5 = data
          }
        },
        (err) => {

        },
      );
    if (this.id) {
      this.showLegalInfoById(this.id);
    } else {
      // this.showLegalInfo();
    }
  }
  @Watch('topInfo')
  private showPersonalName(val) {
    this.formData.beExecutor = val.personalName;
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
  private mounted() {
    //查询执行立案法院名称去重
    this.caseOperatorPageService
      .queryExecuteCourtName()
      .subscribe(
        (data) => {
          if (data) {
            this.options5 = data
          }
        },
        (err) => {

        },
      );
    if (this.id) {
      this.showLegalInfoById(this.id)
    } else {
      this.formData.beExecutor = this.topInfo.personalName;
      // this.showLegalInfo();
    }
  }
  private showLegalInfoById(val) {
    this.caseOperatorPageService
      .queryCaseLegalRecordById(val)
      .subscribe(
        (data) => {
          if (data) {
            this.formData.id = data.id;
            if (data.isExecute === "YES") {
              this.formData.beExecutor = data.beExecutor;
            }
            this.formData.executeDate = data.executeDate;
            this.formData.executeCourtName = data.executeCourtName;
            this.formData.executeNumber = data.executeNumber;
            this.formData.executeObject = data.executeObject;
            this.formData.executeJudgePhone = data.executeJudgePhone;
            this.formData.assessCompanyName = data.assessCompanyName;
            this.formData.assessCompanyPhone = data.assessCompanyPhone;
            this.formData.executeAmount = data.executeAmount;
            this.formData.assessAmount = data.assessAmount;
            this.formData.auctionAmount = data.auctionAmount;
            this.formData.carTransactionAmount = data.carTransactionAmount;
            this.formData.executeRemark = data.executeRemark;
          }
        },
        (err) => {

        },
      );
  }
  private showLegalInfo() {
    //查询上一条催记是否结案，回显数据
    this.caseOperatorPageService
      .queryUnClossCaseLegalRecord(this.caseId)
      .subscribe(
        (data) => {
          if (data) {
            this.formData.id = data.id;
            if (data.isExecute === "YES") {
              this.formData.beExecutor = data.beExecutor;
            }
            this.formData.executeDate = data.executeDate;
            this.formData.executeCourtName = data.executeCourtName;
            this.formData.executeNumber = data.executeNumber;
            this.formData.executeObject = data.executeObject;
            this.formData.executeJudgePhone = data.executeJudgePhone;
            this.formData.assessCompanyName = data.assessCompanyName;
            this.formData.assessCompanyPhone = data.assessCompanyPhone;
            this.formData.executeAmount = data.executeAmount;
            this.formData.assessAmount = data.assessAmount;
            this.formData.auctionAmount = data.auctionAmount;
            this.formData.carTransactionAmount = data.carTransactionAmount;
            this.formData.executeRemark = data.executeRemark;
          }
        },
        (err) => {

        },
      );
  }
  private submit() {
    const form: any = this.$refs["implemnet-step-form"];
    form.validate(valid => {
      if (!valid) return false;
      if (this.menuChannel === MENU_CHANNEL.Assist_legal) {
        this.formData.assistId = this.otherData.assistId;
      }
      this.formData.caseId = this.caseId;
      if (this.formData.executeDate) this.formData.executeDate = this.$filter.dateTimeFormat(this.formData.executeDate)

      this.caseOperatorPageService
        .addCaseLegalRecord(this.formData)
        .subscribe(
          (data) => {
            form.resetFields();
            this.formData.id = "";
            this.emitSuccess();
            this.$message.success('法催催记执行已添加成功，如需修改请在法务详情中进行修改');

          },
          (err) => {
            this.submitLoading = false;
          },
        );
    });
  }
}

</script>