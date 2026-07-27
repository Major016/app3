<template>
  <section class="component modify-message-template">
    <el-form :model="messageModel" :rules="rules" ref="form" inline label-width="120px" class="text-left" :disabled="isViewDisabled === 'VIEW'">
       <el-row>
          <el-col :span="12">
              <el-form-item label="内容类型:" prop="contentType" label-width="100px">
                <el-radio-group v-model="messageModel.contentType" @change="handleChange">
                  <el-radio v-for="{index,name,code} in [{name:'模版',code:'TEMPLATE'},{name:'自定义',code:'CUSTOME'}]" :key="index" :label="code" :value="code">{{name}}</el-radio>
                </el-radio-group>
              </el-form-item>
          </el-col>
          <el-col :span="12">
              <el-form-item label="模板状态:" prop="archive" label-width="100px">
                <el-radio-group  v-model="messageModel.archive">
                  <el-radio v-for="{index,name,code} in [{name:'启用',code:0},{name:'停用',code:1}]" :key="index" :label="code" :value="code">{{name}}</el-radio>
                </el-radio-group>
              </el-form-item>
        </el-col>
       </el-row>
      <el-row>
         <el-col :span="12">
              <el-form-item label="发送渠道:" prop="channel" label-width="100px">
                <el-radio-group  v-model="messageModel.channel">
                  <el-radio  v-if="messageModel.contentType === 'TEMPLATE'" label="ORIGINAL">通知中心</el-radio>
                  <el-radio label="AO_CHUANG">工作手机</el-radio>
                  <el-radio label="AOCHUANG_CLOUD">云手机</el-radio>
                </el-radio-group>
            </el-form-item>
        </el-col>
      <el-col :span="12">
        <el-form-item label="模板类型:" prop="templateType" label-width="100px">
          <el-select :disabled="messageModel.contentType === 'CUSTOME'" v-model="messageModel.templateType">
            <el-option v-for="{index,name,code} in [{name:'手动发送',code:'MANUAL'},{name:'自动批量发送',code:'AUTOMATIC'}]" :key="index" :label="name" :value="code"></el-option>
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
         <el-col :span="12">
            <el-form-item v-if="messageModel.channel === 'ORIGINAL'" label="模板代码:" prop="templateCode" label-width="100px" :rules="{ required: messageModel.channel === 'ORIGINAL', message: '请选择合同名称' }">
              <el-input :disabled="selectedRow ? true : false" v-model="messageModel.templateCode" clearable></el-input>
            </el-form-item>
        </el-col>
        <el-col :span="12">
            <el-form-item label="模板名称:" prop="templateName"  label-width="100px">
              <el-input v-model="messageModel.templateName" clearable maxlength="30"></el-input>
            </el-form-item>
        </el-col>
       </el-row>
      <template v-if="messageModel.templateType === 'MANUAL'">
        <el-row>
          <el-col :span="12">
            <el-form-item label="每日限发次数:" prop="confinedNumber" label-width="100px">
              <el-input v-model="messageModel.confinedNumber" maxlength="4"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="逾期天数:" prop="overdue" label-width="100px">
              <number-range v-model="messageModel.overdue" :numberRange="messageModel.overdue"></number-range>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="发送对象:" prop="sendType" label-width="100px">
          <el-select v-model="messageModel.sendType">
            <el-option v-for="{index,name,value} in sendTypeList" :key="index" :label="name" :value="value"></el-option>
          </el-select>
        </el-form-item>
      </template>
      <template v-if="messageModel.contentType === 'TEMPLATE'">
        <el-form-item label="模板变量:" label-width="100px">
          <el-col style="width: 76%;margin-left: 118px;position: relative;top: -25px">
            <el-tag class="marginLR" type="info" v-for="(item,index) in templateVar" :key="index" @click="insert(item.value)">{{item.label}}</el-tag>
            <br />
            <span style="color:#929292"> * 选择变量，将变量字段插到模板内容中</span>
          </el-col>
        </el-form-item>
        <el-form-item label="模板内容: " prop="templateContent" style="margin-top:-30px" label-width="100px">
          <el-input ref="messContent" @focus="handleFocus" class="template-content" type="textarea" v-model="messageModel.templateContent" :autosize="{ minRows: 3}" :maxlength="600" show-word-limit>
            <i class="el-icon-edit el-input__icon" slot="suffix"></i>
          </el-input>
          <p style="color:#929292">
          {{ messageModel.templateContent && messageModel.templateContent.length || 0 }} 个字符，
          预计将按 {{ messageModel.templateContent && Math.ceil(messageModel.templateContent.length / 70) || 0 }} 条计费。<br/>
          说明:非行业短信话术后需要加“退订回T”。<br/>
          注:一条短信的容量为70个字符；大于70个字符，即为二条短信；大于140个字符<br/>
          即为三条短信；以此类推。
          </p>
        </el-form-item>
      </template>
    </el-form>
    <div class="operate-buttons">
      <el-button @click="close">取消</el-button>
      <el-button v-if="isViewDisabled !== 'VIEW'" @click="commit">确定</el-button>
    </div>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies } from "~/core/decorator";
import { SysTemplateService } from "~/services/domain-service/sms-template.service";
import { Emit, Prop, Watch, Ref } from "vue-property-decorator";
import { Form } from "element-ui";
import NumberRange from "~/components/common/number-range.vue";
import { ConstantConfigService } from "~/services/management-service/constantconfig.service";

@Component({
  components: { NumberRange }
})
export default class ModifyMessageTemplete extends Vue {
  @Dependencies(SysTemplateService)
  private sysTemplateService: SysTemplateService;
  @Dependencies(ConstantConfigService)
  private constantConfigService: ConstantConfigService;


  @Prop()
  private selectedRow: any
  private show: boolean = false
  @Prop()
  private isViewDisabled: string

  @Ref("messContent") private messContent

  private messageModel: any = {
    templateCode: "", // 模版编号
    templateName: "", // 模版名称
    templateType: "", // 模版类型
    confinedNumber: '', // 限发次数
    archive: '', // 模板状态
    templateContent: "", // 模版内容
    overdue: { max: '', min: '' },
    sendType: '3',
    contentType: "", //内容类型
    channel: "",//发送渠道
  }
  private sendTypeList: any = [
    { name: '全部', value: '3' } // 该字段常量值由前端写死
  ]
  private templateVar: any[] = [
    { label: '客户姓名', value: '$' + '{name}' },
    { label: '逾期天数', value: '$' + '{dpd}' },
    { label: '逾期日期', value: '$' + '{delqDate}' },
    { label: '客户逾期总金额', value: '$' + '{debt_sum_fee}' },
    { label: '可调整金额', value: '$' + '{amountStr}' },
    { label: '客户欠款金额', value: '$' + '{total_loan_amount_fee}' },
    { label: '进线电话', value: '$' + '{servNum}' },
    { label: '工作手机号码', value: '$' + '{workPhoneNum}' },
    {label: '当期应还金额', value: '$' + '{currentScheduleTotalAmount}'},
    {label: '-7天内到期金额', value: '$' + '{amountDueWithInSevDays}'}
  ]

  private rules: any = {
    templateCode: { required: true, message: "请输入模板编号" },
    templateName: { required: true, message: "请输入模板名称" },
    archive: { required: true, message: '请选择模板状态' },
    templateType: { required: true, message: '请选择模板类型' },
    confinedNumber: [{ required: true, message: '请输入每日限发次数' }, { pattern: this.$validator.regex.isNumber, message: "请输入正整数", trigger: "blur" }],
    overdue: [{ required: true, message: '请输入逾期天数' }, { validator: this.overdue, trigger: 'blur' }],
    templateContent: { required: true, message: '请输入模板内容' },
    contentType: { required: true, message: "请选择内容类型" },
    channel: { required: true, message: "请选择发送渠道" }
  }
  private overdue(rule, value, callback) {
    if (!value.min || !value.max) {
      callback(new Error("请输入逾期天数"));
      return;
    }
    if (parseInt(value.min) > parseInt(value.max)) {
      callback(new Error("输入逾期天数范围有误"));
      return;
    }
    callback()
  }

  private refresh() {
    if (!this.selectedRow) {
      const templateForm = this.$refs["form"] as Form
      templateForm.resetFields();
      this.messageModel.templateName = '';
    } else {
      const {
        templateCode,
        templateName,
        templateType,
        confinedNumber,
        archive,
        templateContent,
        endOverdue,
        startOverdue,
        sendType,
        id,
        channel,
        contentType,
      } = this.selectedRow
      this.messageModel = {
        templateCode,
        templateName,
        templateType,
        confinedNumber,
        archive,
        templateContent,
        overdue: { max: endOverdue, min: startOverdue + '' },
        sendType: sendType ? sendType + '' : '3',
        id,
        channel,
        contentType,
      }
    }
  }

  @Emit('refreshData')
  private refreshData() {}
  @Emit('close')
  private close() {}

  private commit() {
    const templateForm = this.$refs["form"] as Form;
    templateForm.validate(validate => {
      if (!validate) return;
      this.submit()
    });
  }


  private submit() {
    const params = { ...this.messageModel, privatization:'PUBLIC'}
    if (params.contentType === 'CUSTOME') delete params.templateContent
    if (params.templateType !== 'MANUAL') {
      delete params.confinedNumber
      delete params.sendType
    } else {
      params.startOverdue = this.messageModel.overdue.min
      params.endOverdue = this.messageModel.overdue.max
    }

    delete params.overdue

    if (this.selectedRow) {
      this.sysTemplateService.updateTemplateData(params).subscribe((e) => {
        this.responseCode(e, '短信模板更新成功')
      })
    } else {
      this.sysTemplateService.addTemplateData(params).subscribe((e) => {
        this.responseCode(e, '短信模板新增成功')
      })
    }
  }
  private insert(variable) {
    const descSelectionStart = this.messContent.$refs.textarea.selectionStart;
    const descSelectionEnd = this.messContent.$refs.textarea.selectionEnd;

    const content =
      this.messageModel.templateContent.substring(0, descSelectionStart) +
      variable +
      this.messageModel.templateContent.substring(
        descSelectionEnd,
        this.messageModel.templateContent.length
      );
    this.messageModel.templateContent = content;
  }

  private responseCode(e, txt) {
    if (!e) {
      this.refreshData();
      this.$message.success(txt);
      this.close();
    }
  }

  private created() {
    this.getConstent()
  }

  /** 获取发送对象常量 */
  private getConstent() {
    this.constantConfigService.queryConstant({ parentParamCode: "phoneRelation", paramStatus: 1 }).subscribe(res => {
      const content = res.content
      this.sendTypeList.unshift({
        name: content[1].paramName,
        value: content[1].paramValue
      }, {
        name: content[0].paramName,
        value: content[0].paramValue
      })
    })
  }

  private handleFocus() {
    const str = this.messageModel.templateContent || '';
    if(!str.startsWith("【还呗】")) {
      this.messageModel.templateContent = `【还呗】`
    }
  }

  private handleChange(val) {
    const resultData = {
      templateCode: "",
      templateName: "",
      templateType: "",
      confinedNumber: '',
      archive: '',
      templateContent: "",
      overdue: { max: '', min: '' },
      sendType: '3',
      contentType: val,
      channel: [],
    }
    if(!this.selectedRow) {
      this.messageModel = resultData
    }

    if(val === 'CUSTOME') {
      this.messageModel.templateType = 'MANUAL';
    } else if(this.selectedRow) {
      this.messageModel.templateType = this.selectedRow.templateType
    } else {
      this.messageModel.templateType = ''
    }
  }
}
</script>
<style lang="less" scoped>
.component.modify-message-template {
  .marginLR {
    margin: 2px;
    cursor: pointer;
  }
  .el-tag {
    white-space: pre;
  }
  .btns {
    text-align: center;
  }
  .template-content {
    width: 490px;
  }
  .el-input-number {
    width: 82px !important;
    display: inline-block;
  }
  .ipt-number /deep/.el-input {
    width: 82px !important;
  }
}
</style>
