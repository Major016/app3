<template>
  <!-- 停催联系人 -->
  <section class="component modify-role">
    <el-form
      :model="stopContactModel"
      :rules="rules"
      ref="form"
      label-width="90px"
      class="tableInput"
    >
      <el-row>
        <el-col :span="12">
          <el-form-item label="客户姓名" prop="customerName"
            >{{ customerName }}
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="客户号" prop="caseNumber"
            >{{ caseNumber }}
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="停催选项" prop="applyCategories">
            <el-checkbox-group
              v-model="stopContactModel.applyCategories"
              v-if="applyCategoryOptions.length > 0"
            >
              <el-checkbox
                v-for="{ label, value } of applyCategoryOptions"
                :label="value"
                :key="value"
                :value="value"
                >{{ label }}</el-checkbox
              >
            </el-checkbox-group>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="停催原因" prop="applyReason">
            <el-select v-model="stopContactModel.applyReason">
              <el-option
                v-for="{ id, paramName, paramCode } in socialRelationList"
                :key="id"
                :label="paramName"
                :value="paramCode"
              ></el-option>
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="停催天数" prop="stopCollectionDays">
            <el-input
              :disabled="stopContactModel.forever"
              v-model.trim="stopContactModel.stopCollectionDays"
              @input="stopCollectionDaysChange"
            ></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12" v-auth="this.stopAuth">
          <el-form-item label="是否永久停催" prop="forever">
            <el-checkbox v-model="stopContactModel.forever"></el-checkbox>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-form-item label="备注" label-width="85px" prop="remark">
          <el-col class="widthOne">
            <el-input
              type="textarea"
              v-model="stopContactModel.remark"
              :rows="3"
              :maxlength="100"
              show-word-limit
            ></el-input>
          </el-col>
        </el-form-item>
      </el-row>
    </el-form>
    <div class="operate-buttons">
      <el-button @click="close" data-btn-id="591">取消</el-button>
      <el-button @click="commit" data-btn-id="592">提交</el-button>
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
import { Message } from "element-ui";

@Component({
  components: {},
})
export default class SmsPhoneCustomerStopManage extends Vue {
  @Dependencies(CaseOperatorPageService)
  private caseOperatorPageService: CaseOperatorPageService;
  @Dependencies(ConstantConfigService)
  private constantConfigService: ConstantConfigService;
  private socialRelationList: any = [];
  @Prop() private stopAuth;
  @Prop() private caseNumber;
  @Prop() private customerName;
  @Prop() private stopSmsAuth;
  @Prop() private stopPhoneAauth;

  private applyCategoryOptions: any = [];
  private stopContactModel: any = {
    applyReason: "",
    stopCollectionDays: "",
    applyCategories: [],
    remark: "",
    forever: false,
  };

  private rules: any = {
    applyCategories: [
      { required: true, message: "请选择停催选项", trigger: "change" },
    ],
    stopCollectionDays: [
      { required: true, message: "请输入停催天数", trigger: "blur" },
      { pattern: this.$validator.regex.isNumber, message: "请输入正整数" },
    ],
    applyReason: [
      { required: true, message: "请选择停催原因", trigger: "change" },
    ],
    remark: [{ required: true, message: "请填写备注", trigger: "blur" }],
  };

  @Watch("stopContactModel.applyReason")
  private auto(val) {
    const res = this.socialRelationList.find((v) => v.paramCode === val);
    if (res) {
      this.stopContactModel.stopCollectionDays = res.paramValue;
    }
  }

  private getQueryPlainTextUrl(path) {
    if (path === "0" || path === "9") {
      // 电催个人案件池
      return "tel/personal/";
    } else if (path === "1") {
      // 电催团队案件池
      return "tel/team/";
    } else if (path === "2") {
      // 委外个人案件池
      return "outer/personal/";
    } else if (path === "3") {
      // 委外团队案件池
      return "outer/team/";
    } else if (path === "4") {
      // 综合查询
      return "synthesize/";
    }
  }

  private commit() {
    const Form: any = this.$refs["form"];
    Form.validate((valid) => {
      if (!valid) return;
      const append = this.getQueryPlainTextUrl(this.$route.query.from);
      this.caseOperatorPageService
        .stopContact(
          { ...this.stopContactModel, caseNumber: this.caseNumber },
          `${append}stop/third`
        )
        .subscribe((data) => {
          if (data.code === 200) {
            Message.success("操作成功");
            this.refreshList();
            this.close();
          }
        });
    });
  }

  @Emit("close")
  private close() {}
  @Emit("refreshList")
  private refreshList() {}

  private mounted() {
    if (
      this.$store.state.controlResource.some(
        (sub) => sub.id === this.stopSmsAuth
      )
    ) {
      this.applyCategoryOptions.push({
        label: "短信",
        value: "STOP_SMS",
      });
    }
    if (
      this.$store.state.controlResource.some(
        (sub) => sub.id === this.stopPhoneAauth
      )
    ) {
      this.applyCategoryOptions.push({
        label: "电话",
        value: "STOP_PHONE",
      });
    }

    this.constantConfigService
      .queryConstant({ parentParamCode: "stopUrgingReason", paramStatus: 1 })
      .subscribe((res) => {
        this.socialRelationList = Array.isArray(res.content) ? res.content : [];
      });
  }
  private stopCollectionDaysChange() {
    if (this.stopContactModel.stopCollectionDays > 365) {
      this.stopContactModel.stopCollectionDays = 365;
    }
    if (this.stopContactModel.stopCollectionDays < 1) {
      this.stopContactModel.stopCollectionDays = "";
      this.$message.warning("停催天数不得小于1天");
    }
  }
}
</script>

<style>
</style>
