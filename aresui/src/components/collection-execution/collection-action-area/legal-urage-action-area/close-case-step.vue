<template>
  <section class="component close-case-step">
    <el-form :model="formData" :rules="rules" ref="close-case-step-form" label-width="100px">
      <el-form-item label="结案原因：" prop="closeCaseCause">
        <el-select v-model="formData.closeCaseCause">
          <el-option v-for="{index,name,code} in $dict.getDictData('CloseCaseCause')" :key="index" :label="name" :value="code">
          </el-option>
        </el-select>
      </el-form-item>
      <el-row>
        <el-col :span="12">
          <el-form-item label="垫付资本：" prop="advanceAmount">
            <el-input type="number" v-model="formData.advanceAmount"></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="成本：" prop="costAmount">
            <el-input type="number" v-model="formData.costAmount"></el-input>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="12">
          <el-form-item label="收回金额：" prop="backAmount">
            <el-input type="number" v-model="formData.backAmount"></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="差额：" prop="differenceAmount">
            <el-input type="number" v-model="formData.differenceAmount"></el-input>
          </el-form-item>
        </el-col>
      </el-row>
      <el-form-item label="结案备注：" prop="closeCaseRemark">
        <el-input type="textarea" v-model="formData.closeCaseRemark" maxlength="500" show-word-limit></el-input>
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
import { Prop, Emit, Inject } from "vue-property-decorator";
import { Dependencies } from '~/core/decorator';
import { CaseOperatorPageService } from '~/services/domain-service/case-operator-page.service';
import { State, Action, Getter, namespace } from "vuex-class";
import { MENU_CHANNEL } from "~/config/enum.config";
const CollectionExecutionModule = namespace('collection-execution');
@Component({
  components: {}
})

export default class CloseCaseStep extends Vue {
  @Dependencies(CaseOperatorPageService)
  private caseOperatorPageService: CaseOperatorPageService;
  @CollectionExecutionModule.State private caseId;
  @CollectionExecutionModule.State private menuChannel;
  @CollectionExecutionModule.State private otherData;
  @Prop({ type: String, required: false })
  private id;
  @Prop({ type: String })
  private operatorId;
  @State private userData

  private formData: any = {
    legalStatus: "CLOSING_CASE",
    id: "",
    closeCaseCause: "",
    advanceAmount: "",
    costAmount: "",
    backAmount: "",
    differenceAmount: "",
    closeCaseRemark: "",
  }
  private rules: any = {
    closeCaseCause: [{ required: true, message: "请选择结案原因" }],
  }
  private submitLoading: boolean = false
  private get isShow() {
    const arr = [MENU_CHANNEL.Legal_personal, MENU_CHANNEL.Legal_team, MENU_CHANNEL.Assist_legal]
    if (arr.find(v => this.menuChannel === v)) {
      // 添加催记显示保存按钮 或编辑催记 与该登录用户一致显示
      if (!this.operatorId || this.operatorId === this.userData.id) return true
      else return false
    }
    return false
  }
  @Emit('nextStep')
  private nextStepEmit() { }
  @Emit('previousStep')
  private previousStepEmit() { }
  @Emit('emitSuccess')
  private emitSuccess() {
    if (this.id) {
      this.showLegalInfoById(this.id);
    } else {
      // this.showLegalInfo();
    }
  }
  private mounted() {
    if (this.id) {
      this.showLegalInfoById(this.id)
    } else {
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
            this.formData.closeCaseCause = data.closeCaseCause;
            this.formData.advanceAmount = data.advanceAmount;
            this.formData.costAmount = data.costAmount;
            this.formData.backAmount = data.backAmount;
            this.formData.differenceAmount = data.differenceAmount;
            this.formData.closeCaseRemark = data.closeCaseRemark;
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
          }
        },
        (err) => {

        },
      );
  }
  private submit() {
    const form: any = this.$refs["close-case-step-form"];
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