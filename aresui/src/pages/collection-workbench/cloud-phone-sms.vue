<template>
  <!--个人案件池 云短信-->
  <section class="component modify-role">
    <el-form
      :model="smsModel"
      :rules="rules"
      ref="form"
      label-width="90px"
      class="tableInput"
    >
      <el-form-item label="模板" prop="id" key="id">
        <el-select v-model="smsModel.id" filterable>
          <el-option
            v-for="item in smsTemData"
            :key="item.id"
            :label="rewriteLabelTemplateName(item)"
            :value="item.id"
          >
            <el-tooltip
              :content="rewriteLabelTemplateName(item)"
              placement="right"
            >
              <div>
                {{ rewriteLabelTemplateName(item) }}
              </div>
            </el-tooltip>
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item
        label="模板变量:"
        v-if="msgData.type === 'CUSTOME'"
        key="templateTagVar"
      >
        <el-col style="width: 100%">
          <el-tag
            style="margin: 2px; cursor: pointer"
            type="info"
            v-for="(item, index) in templateTagVar"
            :key="index"
            @click="insert(item.value)"
            >{{ item.label }}</el-tag
          >
          <br />
          <span style="color: #929292">
            * 选择变量，将变量字段插到模板内容中</span
          >
        </el-col>
      </el-form-item>
      <el-form-item
        label="模板内容"
        prop="templateContent"
        :rules="{
          required: msgData.type === 'CUSTOME',
          message: '请输入模板内容',
        }"
        key="templateContent"
      >
        <el-input
          ref="messContent"
          maxlength="1000"
          @focus="handleFocus"
          type="textarea"
          v-model="smsModel.templateContent"
          :rows="8"
          :disabled="msgData.type !== 'CUSTOME'"
        ></el-input>
        <p style="color: #929292">
          {{
            (smsModel.templateContent && smsModel.templateContent.length) || 0
          }}
          个字符， 预计将按
          {{
            (smsModel.templateContent &&
              Math.ceil(smsModel.templateContent.length / 70)) ||
            0
          }}
          条计费。<br />
          说明:非行业短信话术后需要加“退订回T”。<br />
          注:一条短信的容量为70个字符；大于70个字符，即为二条短信；大于140个字符<br />
          即为三条短信；以此类推。
        </p>
      </el-form-item>
      <el-form-item
        v-if="msgData.type !== 'CUSTOME'"
        label="可调整金额"
        prop="amountStr"
        key="amountStr"
      >
        <el-input-number
          v-model.trim="smsModel.amountStr"
          :precision="2"
          :max="9999999999"
        ></el-input-number>
      </el-form-item>
      <el-form-item label="提示：" v-if="strategySwitch !== 'OPEN'" key="tips">
        {{
          `【${msgData.name || "客户"}】可发送短信条数为：${
            msgData.allowanceByCaseNumber || 0
          } 条。`
        }}<br />
        {{
          `【${msgData.templateName || "模版"}】可发送短信条数为：${
            msgData.num || 0
          } 条。`
        }}<br />
        {{
          `【${msgData.name || "客户"}】的【${
            smsObj.contValue || "联系号码"
          }】可发送短信条数为：${
            msgData.allowanceByCaseNumberAndPhone || 0
          } 条。`
        }}
      </el-form-item>
    </el-form>
    <div class="operate-buttons">
      <el-button @click="close" data-btn-id="413">取消</el-button>
      <el-button @click="commit" :disabled="disabledSend" data-btn-id="412"
        >发送</el-button
      >
    </div>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies } from "~/core/decorator";
import { Emit, Prop, Watch, Ref } from "vue-property-decorator";
import { SysTemplateService } from "~/services/domain-service/sms-template.service";
import { SoftphoneService } from "~/services/common-service/softphone.service";
import { Message } from "element-ui";

@Component({
  components: {},
})
export default class SendSms extends Vue {
  @Dependencies(SysTemplateService)
  private sysTemplateService: SysTemplateService;
  @Dependencies(SoftphoneService)
  private softphoneService: SoftphoneService;

  @Prop({ type: Object })
  private smsObj: any;
  @Prop() private caseData;

  @Ref("messContent") private messContent;

  private smsTemData: any = [];
  private strategySwitch: string = "";
  private smsModel: any = {
    id: "",
    templateContent: "",
    caseNumber: "",
    amountStr: "",
    smsTemplateId: "",
    templateName: "",
  };

  private msgData: any = {
    templateName: "",
    num: "",
    name: "",
    tel: "",
    type: "",
    allowanceByCaseNumberAndPhone: "",
    allowanceByCaseNumber: "",
  };
  private rules: any = {
    id: { required: true, message: "请选择模板", trigger: "change" },
    amountStr: { required: true, message: "请输入可调整金额", trigger: "blur" },
  };

  private templateVar: any[] = [
    { label: "客户姓名", value: "$" + "{name}" },
    { label: "逾期天数", value: "$" + "{dpd}" },
    { label: "逾期日期", value: "$" + "{delqDate}" },
    { label: "客户逾期总金额", value: "$" + "{debt_sum_fee}" },
    { label: "可调整金额", value: "$" + "{amountStr}" },
    { label: "客户欠款金额", value: "$" + "{total_loan_amount_fee}" },
    { label: "进线电话", value: "$" + "{servNum}" },
    { label: "工作手机号码", value: "$" + "{workPhoneNum}" },
    { label: "当期应还金额", value: "$" + "{currentScheduleTotalAmount}" },
    { label: "-7天内到期金额", value: "$" + "{amountDueWithInSevDays}" },
  ];

  private templateTagVar: any[] = [];
  private get getCaseNumber() {
    return this.$route.params.id || this.caseData.caseNumber;
  }

  private get disabledSend() {
    // 只有策略不开启时才效验是否可发送
    return (
      this.strategySwitch !== "OPEN" &&
      (this.msgData.num === 0 ||
        this.msgData.allowanceByCaseNumber === 0 ||
        this.msgData.allowanceByCaseNumberAndPhone === 0)
    );
  }

  @Emit("refreshList")
  public refreshList() {}

  @Emit("close")
  public close() {
    this.reset();
  }

  @Watch("smsModel.id")
  private getSmsTemplateContent() {
    if (this.smsModel.id) {
      this.$set(this.smsModel, "caseNumber", this.getCaseNumber);
      this.$set(
        this.smsModel,
        "templateContent",
        this.smsTemData.find((v) => v.id === this.smsModel.id).templateContent
      );
      delete this.smsModel.amountStr;
      delete this.smsModel.smsTemplateId;
      this.sysTemplateService
        .getAllSmsTemplateById({ ...this.smsModel, contId: this.smsObj.id })
        .subscribe((data) => {
          this.msgData.templateName = data.templateName;
          this.msgData.num = data.num;
          this.msgData.name = data.name;
          this.msgData.tel = data.caseNumber;
          this.msgData.type = data.contentType;
          this.msgData.allowanceByCaseNumberAndPhone =
            data.allowanceByCaseNumberAndPhone;
          this.msgData.allowanceByCaseNumber = data.allowanceByCaseNumber;
          this.templateTagVar = [
            { label: "客户姓名", value: data.name || "" },
            { label: "逾期天数", value: data.dpd || "" },
            { label: "逾期日期", value: data.delqDate || "" },
            { label: "客户逾期总金额", value: data.debt_sum_fee || "" },
            { label: "客户欠款金额", value: data.total_loan_amount_fee || "" },
            { label: "进线电话", value: data.servNum || "" },
            { label: "工作手机号码", value: data.workPhoneNum || "" },
            {
              label: "当期应还金额",
              value: data.currentScheduleTotalAmount || "",
            },
            {
              label: "-7天内到期金额",
              value: data.amountDueWithInSevDays || "",
            },
          ];
          this.$set(this.smsModel, "templateName", data.templateName);
          this.$set(this.smsModel, "templateContent", data.content);
          this.$set(this.smsModel, "smsTemplateId", data.id);
          this.$set(
            this.smsModel,
            "amountStr",
            this.$filter.moneyDelete(data.amountStr)
          );
        });
    }
  }

  private reset() {
    const from: any = this.$refs["form"];
    if (from && from.resetFields && this.msgData.type !== "CUSTOME") {
      from.resetFields();
    }
    this.smsModel = {
      id: "",
      templateContent: "",
      caseNumber: "",
      amountStr: "",
      smsTemplateId: "",
      templateName: "",
    };
    this.msgData = {
      templateName: "",
      num: "",
      name: "",
      tel: "",
      type: "",
      allowanceByCaseNumberAndPhone: "",
      allowanceByCaseNumber: "",
    };
  }

  private insert(variable) {
    if(this.smsModel.templateContent === undefined){
      this.smsModel.templateContent = variable;
    }else{
      const descSelectionStart = this.messContent.$refs.textarea.selectionStart;
      const descSelectionEnd = this.messContent.$refs.textarea.selectionEnd;
      const content =
        this.smsModel.templateContent?.substring(0, descSelectionStart) +
        variable +
        this.smsModel.templateContent?.substring(
          descSelectionEnd,
          this.smsModel.templateContent?.length
        );
       this.smsModel.templateContent = content;
    }
  }
  /**
   * 提交验证并并与数据库交互
   */
  private commit() {
    const Form: any = this.$refs["form"];
    Form.validate((valid) => {
      if (!valid) return;

      window.$logReport(`【工作台-联系人行-操作-云短信按钮-弹窗提交】(modalData:${JSON.stringify(
          this.smsObj
        )})`, {  })
      if (this.msgData.type !== "CUSTOME")
        this.smsModel.amountStr = this.smsModel.amountStr.toFixed(2);
      const params = {
        channel: "AOCHUANG_CLOUD",
        contId: this.smsObj.id,
        ...this.smsModel,
        content: this.smsModel.templateContent,
      };
      delete params.templateContent;
      this.sysTemplateService.sendSms(params).subscribe(
        (data) => {
          if (data.code === 200) {
            Message.success("发送成功");
          }
          this.close();
        },
        (err) => {
          Message.error("发送失败");
          this.close();
        }
      );
    });
  }

  private refreshData() {
    this.sysTemplateService
      .getCloudMobileSmsTemplate({
        contId: this.smsObj.id,
        type: this.caseData.overdueDays,
      })
      .subscribe((res) => {
        if (res.code !== 200) {
          Message.warning("暂无符合要求的短信模板");
          return;
        }
        const { data, strategySwitch } = res?.data || {};
        this.strategySwitch = strategySwitch;
        this.smsTemData = Array.isArray(data) ? data : [];
      });
  }

  private rewriteLabelTemplateName(val) {
    return (val.privatization === "PRIVATE" ? " 私有 " : "") + val.templateName;
  }

  private handleFocus() {
    // const str = this.smsModel.templateContent || "";
    // if (!str.startsWith("【还呗】")) {
    //   this.smsModel.templateContent = `【还呗】`;
    // }
  }
}
</script>

<style lang="less" scoped>
/deep/ .el-textarea.is-disabled .el-textarea__inner {
  color: #a2a2a2 !important;
  font-size: 14px !important;
}

/deep/ .el-input-number__decrease,
/deep/ .el-input-number__increase {
  display: none !important;
}

/deep/ .el-input-number .el-input__inner {
  padding: 0 10px !important;
  text-align: left !important;
}
</style>

