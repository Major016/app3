<template>
  <!-- 电话/短信/客户停调 -->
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
          <el-form-item label="停调原因" prop="applyReason">
            <el-select v-model="stopModel.applyReason">
              <el-option v-for="{ id, paramName, paramCode } in socialRelationList" :key="id" :label="paramName" :value="paramCode"></el-option>
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="停调天数" prop="stopCollectionDays">
            <el-input :disabled="stopModel.forever" v-model.trim="stopModel.stopCollectionDays" @input="stopCollectionDaysChange"></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12" v-auth="this.stopAuth">
          <el-form-item label="是否永久停调" prop="forever">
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
      <el-button @click="close" :data-btn-id="traceValues.cancel">取消</el-button>
      <el-button @click="commit" :data-btn-id="traceValues.submit">提交</el-button>
    </div>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies } from "~/core/decorator";
import { Emit, Prop, Watch } from "vue-property-decorator";
import { CaseOperatorPageService } from "~/services/domain-service/case-operator-page.service";
import { ConstantConfigService } from "~/services/management-service/constantconfig.service";
import { Message } from 'element-ui';

@Component({
  components: {}
})
export default class SmsPhoneCustomerStopManage extends Vue {
  @Dependencies(CaseOperatorPageService)
  private caseOperatorPageService: CaseOperatorPageService;
  @Dependencies(ConstantConfigService)
  private constantConfigService: ConstantConfigService;
  private socialRelationList: any = []
  @Prop() private stopAuth;
  @Prop({ type: Number, required: true }) private urlid;
  @Prop({ type: Object, default: () => ({}) })
  private traceValues: any;

  private stopModel: any = {
    caseNumber: "",
    customerName: '',
    applyReason: '',
    stopCollectionDays: '',
    applyCategory: '',
    remark: '',
    contactId: '',
    forever: false
  }
  private rules: any = {
    stopCollectionDays: [
      { required: true, message: "请输入停调天数", trigger: "blur" },
      { pattern: this.$validator.regex.isNumber, message: '请输入正整数' },
      // { validator: this.validatePass }
    ],
    applyReason: [
      { required: true, message: "请选择停调原因", trigger: "change" }
    ],
    remark: [{ required: true, message: "请填写备注", trigger: "blur" }]
  };
  @Watch('stopModel.applyReason')
  private auto(val) {
    const res = this.socialRelationList.find(v => v.paramCode === val);
    if (res) {
      this.stopModel.stopCollectionDays = res.paramValue
    }
  }
  private rest(row, type?, list?) {
    console.log('rest::::::', row)
    const form = this.$refs['form'] as any
    form.resetFields()
    const contId = list ? list.map(v => v.id) : null
    this.stopModel = {
      contactId: contId === null ? '' : contId.join(','),
      caseNumber: row.caseNumber,
      customerName: row.customerName,
      applyReason: '',
      stopCollectionDays: '',
      applyCategory: type || '编辑',
      remark: '',
      forever: false
    }
    if (type === 'STOP_CASE') delete this.stopModel.contactId
  }
  private commit() {
    const Form: any = this.$refs["form"];
    Form.validate(valid => {
      if (!valid) return;
      delete this.stopModel.customerName
      this.caseOperatorPageService.casePauseActive({ ...this.stopModel, urlid: this.urlid})
        .subscribe((data) => {
          if (data.result === '200') {
            Message.success(data.description)
            this.refreshList()
            this.close()
          } else {
            if (data.description) {
              Message.error(data.description);
            }
          }
        })
    })
  }
  private validatePass(rule: any, value: any, callback: any) {
    if (typeof (Number(value)) === 'number' && String(Number(value)) !== 'NaN') {
      (value < 6 || value > 60) ? callback(new Error('仅允许输入6~60的整数')) : callback()
    } else { callback(new Error('必须是数字！')) }
  }
  @Emit('close')
  private close() { }
  @Emit('refreshList')
  private refreshList() { }
  private mounted() {
    this.constantConfigService.queryConstant({ parentParamCode: "stopMediationReason", paramStatus: 1 }).subscribe(res => {
      this.socialRelationList = Array.isArray(res.content) ? res.content : [];
    })
  }
  private stopCollectionDaysChange() {
    if (this.stopModel.stopCollectionDays > 365) {
      this.stopModel.stopCollectionDays = 365
    } if (this.stopModel.stopCollectionDays < 1) {
      this.stopModel.stopCollectionDays = ''
      this.$message.warning('停调天数不得小于1天')
    }
  }

}
</script>

<style>
</style>
