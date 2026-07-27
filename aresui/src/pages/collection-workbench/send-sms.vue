<template>
  <!--个人案件池 发送短信-->
  <section class="component modify-role">
    <el-form :model="smsModel" :rules="rules" ref="form" label-width="90px" class="tableInput">
      <el-form-item label="模板" prop="id">
        <el-select v-model="smsModel.id">
          <el-option v-for="item in smsTemData" :key="item.id" :label="item.templateName" :value="item.id">
            <el-tooltip :content="item.templateName" placement="right">
              <div>
                {{item.templateName}}
              </div>
            </el-tooltip>
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="内容" prop="templateContent">
        <el-input type="textarea" v-model="smsModel.templateContent" :rows="8" disabled></el-input>
      </el-form-item>
      <el-form-item label="可调整金额" prop="amountStr">
        <el-input-number v-model.trim="smsModel.amountStr" :precision="2" :max="9999999999"></el-input-number>
      </el-form-item>
      <el-form-item label="提示：" v-if="strategySwitch !== 'OPEN'">
        {{`【${msgData.name || '客户'}】可发送短信条数为：${msgData.allowanceByCaseNumber || 0} 条。`}}<br />
        {{`【${msgData.templateName || '模版'}】可发送短信条数为：${msgData.num || 0} 条。`}}<br />
        {{`【${msgData.name || '客户'}】的【${smsObj.contValue || '联系号码'}】可发送短信条数为：${msgData.allowanceByCaseNumberAndPhone || 0} 条。`}}
      </el-form-item>
    </el-form>
    <div class="operate-buttons">
      <el-button @click="close" data-btn-id="408">取消</el-button>
      <el-button @click="commit" :disabled="disabledSend" data-btn-id="407">发送</el-button>
    </div>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies } from "~/core/decorator";
import { Emit, Prop, Watch } from "vue-property-decorator";
import { SysTemplateService } from "~/services/domain-service/sms-template.service";
import { Message } from 'element-ui';
import { SoftphoneService } from '~/services/common-service/softphone.service';

@Component({
  components: {}
})
export default class SendSms extends Vue {
  @Dependencies(SysTemplateService)
  private sysTemplateService: SysTemplateService;
  @Dependencies(SoftphoneService) private softphoneService: SoftphoneService;


  @Prop({ type: Object })
  private smsObj: any;
  @Prop() private caseData
  private smsTemData: any = []
  private strategySwitch: string = ''
  private smsModel: any = {
    id: '',
    templateContent: '',
    caseNumber: '',
    amountStr: '',
    smsTemplateId: '',
    templateName: ''
  };

  private msgData :any = {
    templateName:'',
    num:'',
    name:'',
    allowanceByCaseNumberAndPhone:'',
    allowanceByCaseNumber:''
  }
  private rules: any = {
    id: { required: true, message: "请选择模板", trigger: "change" },
    amountStr: { required: true, message: "请输入可调整金额", trigger: "blur" },
  };

  private get disabledSend() {
    // 只有策略不开启时才效验是否可发送
    return this.strategySwitch !== 'OPEN' && (this.msgData.num === 0 || this.msgData.allowanceByCaseNumber === 0 || this.msgData.allowanceByCaseNumberAndPhone === 0)
  }

  @Emit("refreshList")
  public refreshList() { }
  @Emit("close")
  public close() { this.reset() }

  @Watch('smsModel.id')
  private getSmsTemplateContent() {
    if (this.smsModel.id) {
      this.$set(this.smsModel, 'caseNumber', this.caseData.caseNumber)
      this.$set(this.smsModel, 'templateContent', this.smsTemData.find((v) => v.id === this.smsModel.id).templateContent)
      delete this.smsModel.amountStr
      delete this.smsModel.smsTemplateId
      this.sysTemplateService.getAllSmsTemplateById({...this.smsModel,contId:this.smsObj.id})
        .subscribe((data) => {
          this.msgData.templateName = data.templateName
          this.msgData.num = data.num
          this.msgData.name = data.name
          this.msgData.allowanceByCaseNumberAndPhone = data.allowanceByCaseNumberAndPhone
          this.msgData.allowanceByCaseNumber = data.allowanceByCaseNumber
          this.$set(this.smsModel, 'templateName', data.templateName)
          this.$set(this.smsModel, 'templateContent', data.content)
          this.$set(this.smsModel, 'smsTemplateId', data.id)
          this.$set(this.smsModel, 'amountStr', this.$filter.moneyDelete(data.amountStr))
        })
    }
  }
  private reset() {
    const from: any = this.$refs["form"];
    if (from && from.resetFields) {
      from.resetFields();
    }
    this.smsModel = {
      id: '',
      caseNumber: '',
      smsTemplateId: ''
    };
    this.msgData = {
      templateName:'',
      num:'',
      name:'',
      allowanceByCaseNumberAndPhone:'',
      allowanceByCaseNumber:''
    }
  }

  /**
   * 提交验证并并与数据库交互
   */
  private commit() {
    const Form: any = this.$refs["form"];

    window.$logReport(`【工作台-联系人行-操作-短信按钮-短信-弹窗提交】(modalData:${JSON.stringify(this.smsObj)})`, {  })

    Form.validate(valid => {
      if (!valid) return;
      if(this.smsModel.caseNumber !== this.$route.params.id) {
      window.$logReport(`发送短信caseNumber异常:smsModelcaseNumber=${this.smsModel.caseNumber}$route.params.id=${this.$route.params.id}caseDatacaseNumber=${this.caseData.caseNumber}`, {  })
      }
      delete this.smsModel.id
      this.smsModel.amountStr = this.smsModel.amountStr.toFixed(2)
      const params = {
        contId: this.smsObj.id,
        ...this.smsModel
      }
      delete params.templateContent
      this.sysTemplateService.sendSms(params)
        .subscribe((data) => {
          if (data.code === 200) {
            Message.success('发送成功')
          }
          this.close()
        }, (err) => {
          Message.error('发送失败')
          this.close()
        })
      this.reset()
    });
  }
  private refreshData() {
    this.smsTemData = [];
    this.sysTemplateService.getAllSmsTemplate({
      contId:this.smsObj.id,
      type: this.caseData.overdueDays,
      mobileType: this.smsObj.contactRelation
    }).subscribe((res) => {
      if (res.code !== 200) {
        Message.warning('暂无符合要求的短信模板');
        return;
      }
      const { data, strategySwitch } = res?.data || {};
      this.strategySwitch = strategySwitch;
      this.smsTemData = Array.isArray(data) ? data : [];
    })
  }

}
</script>

<style lang="less" scoped>
/deep/.el-textarea.is-disabled .el-textarea__inner {
  color: #a2a2a2 !important;
  font-size: 14px !important;
}
/deep/.el-input-number__decrease,
/deep/.el-input-number__increase {
  display: none !important;
}
/deep/.el-input-number .el-input__inner {
  padding: 0 10px !important;
  text-align: left !important;
}
</style>
