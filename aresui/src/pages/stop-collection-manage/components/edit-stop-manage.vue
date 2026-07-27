<template>
  <!-- 电话/短信/客户停催 -->
  <section class="component modify-role">
    <el-form :model="stopModel" :rules="rules" ref="form" label-width="90px" class="tableInput">
      <el-row>
        <el-col :span="12">
          <el-form-item label="客户姓名" prop="customerName">{{stopModel.customerName}}
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="客户号" prop="caseNumber">{{stopModel.caseNumber}}
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item :label="titleByTenant+'原因'" prop="applyReason">
            <el-select v-model="stopModel.applyReason">
              <el-option v-for="{ id, paramName, paramCode } in socialRelationList" :key="id" :label="paramName" :value="paramCode"></el-option>
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item :label="titleByTenant+'天数'" prop="stopCollectionDays">
            <el-input :disabled="stopModel.forever" v-model.trim="stopModel.stopCollectionDays" @input="stopCollectionDaysChange"></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12" v-auth="this.stopAuth">
          <el-form-item :label="'是否永久'+titleByTenant" prop="forever">
            <el-checkbox v-model="stopModel.forever"></el-checkbox>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-form-item label="备注" label-width="85px" prop="remark">
          <el-col class="widthOne">
            <el-input type="textarea" v-model="stopModel.remark" :rows="3" :maxlength="100" show-word-limit></el-input>
          </el-col>
        </el-form-item>
      </el-row>
    </el-form>
    <div class="operate-buttons">
      <el-button @click="emitClose">取消</el-button>
      <el-button @click="commit">提交</el-button>
    </div>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies, Auth } from "~/core/decorator";
import { Emit, Prop, Watch } from "vue-property-decorator";
import { CaseOperatorPageService } from "~/services/domain-service/case-operator-page.service";
import { ConstantConfigService } from "~/services/management-service/constantconfig.service";
import { Message } from 'element-ui';
import { State } from "vuex-class";

@Component({
  components: {}
})
export default class EditStopManage extends Vue {
  @Dependencies(CaseOperatorPageService)
  private caseOperatorPageService: CaseOperatorPageService;
  @Dependencies(ConstantConfigService)
  private constantConfigService: ConstantConfigService;
  private socialRelationList: any = []
  @Prop() private stopAuth;
  @Prop() private titleByTenant = "停催";
  @Prop({ type: Number, required: true }) private urlid;
  @Prop({ type: String, required: false }) private kind;
  @State private userData

  private stopModel: any = {
      idList: [],
      caseNumber: '',
      customerName: '',
      applyReason: '',
      stopCollectionDays: undefined,
      applyCategory: '',
      remark: '',
      forever: false
  }
  private rules: any = {
    stopCollectionDays: [
      { required: true, message: `请输入${this.titleByTenant}天数`, trigger: "blur" },
      { pattern: this.$validator.regex.isNumber, message: '请输入正整数' },
    ],
    applyReason: [
      { required: true, message: `请选择${this.titleByTenant}原因`, trigger: "change" }
    ],
    remark: [{ required: true, message: "请填写备注", trigger: "blur" }]
  };

  @Emit("refreshData")
  public refreshData() { }
  @Emit("close")
  private emitClose() {}
  @Watch('stopModel.applyReason')
  private auto(val) {
    const res = this.socialRelationList.find(v => v.paramCode === val);
    if (res) {
      this.stopModel.stopCollectionDays = res.paramValue
    }
  }
  private commit() {
    const Form: any = this.$refs["form"];
    Form.validate(valid => {
      if (!valid) return;

      switch (this.kind) {
        case 'CASE':
        case 'PHONE':
        case 'SMS':
          {
            delete this.stopModel.caseNumber;
            delete this.stopModel.customerName;
            this.caseOperatorPageService.updateStopDays(this.stopModel).subscribe((data) => {
              this.refreshData()
              this.emitClose()
              if(data.description) {
                this.$message.success(data.description)
              }
            })
          }
          break;

        default: {
            console.log('default')
          }
          break;
      }

    })
  }
  @Emit('close')
  private close() { }
  @Emit('refreshList')
  private refreshList() { }

  // 租户切换
  @Watch('userData.selectTenant.tenantName') private updateTenantName() {
    this.initRequest();
  }

  private created() {
    this.titleByTenant = this.userData.isMediationTenant ? "停调" : "停催"
  }

  private mounted() {
    this.initRequest()
  }
  private initRequest() {
    const parentParamCode = this.userData.isMediationTenant ? 'stopMediationReason' : 'stopUrgingReason';
    this.constantConfigService.queryConstant({ parentParamCode, paramStatus: 1 }).subscribe(res => {
      this.socialRelationList = Array.isArray(res.content) ? res.content : [];
    })
  }
  private open(row, type?) {
    const form = this.$refs['form'] as any
    form.resetFields()
    const customerName = row.map((item) => item.customerName).join('；')
    const caseNumber = row.map((item) => item.caseNumber).join('；')
    const idList = row.map((item) => item.id)
    this.stopModel = {
      idList,
      caseNumber,
      customerName,
      applyReason: '',
      stopCollectionDays: undefined,
      applyCategory: this.kind,
      remark: '',
      forever: false
    }
  }
  private stopCollectionDaysChange() {
    if (this.stopModel.stopCollectionDays > 365) {
      this.stopModel.stopCollectionDays = 365
    } if (this.stopModel.stopCollectionDays < 1) {
      this.stopModel.stopCollectionDays = ''
      this.$message.warning(`${this.titleByTenant}天数不得小于1天`)
    }
  }
}
</script>

<style>
</style>
