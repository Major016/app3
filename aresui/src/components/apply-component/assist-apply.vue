<template>
  <section class="component assist-apply">
    <el-form
      :model="dataForm"
      :rules="rules"
      label-width="122px"
      ref="dataFrom"
    >
      <el-form-item
        label="协催类型"
        prop="assistType"
        v-if="dataForm.assistType !== 'SELF_VISIT' && !isAddress"
      >
        <el-select placeholder="请选择" v-model="dataForm.assistType">
          <el-option
            :key="index"
            :label="name"
            :value="code"
            v-for="{ index, name, code } in assistType"
          ></el-option>
        </el-select>
      </el-form-item>
      <!-- <el-form-item label="地址类型" prop="addressType" v-if="assistTypeShow">
        <el-select placeholder="请选择" v-model="dataForm.addressType">
          <el-option :key="index" :label="name" :value="code" v-for="{index,name,code} in $dict.getDictData('AddressType')"></el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="省份/城市/区" prop="areaIds" v-if="assistTypeShow">
        <el-cascader :options="$city.getCityData()" change-on-select clearable v-model="dataForm.areaIds"></el-cascader>
      </el-form-item>
      <el-form-item label="外访地址" prop="addressDetail" v-if="assistTypeShow">
        <el-input v-model="dataForm.addressDetail"></el-input>
      </el-form-item>
      <el-form-item label="协催到期时间" prop="visitEndDate" v-if="dataForm.assistType === 'ASSIT_VISIT' || isAddress">
        <el-date-picker :picker-options="$common.datePickDisabledDate(1)" placeholder="请选择日期" type="date" v-model="dataForm.visitEndDate" value-format="yyyy-MM-dd"></el-date-picker>
      </el-form-item> -->
      <el-form-item label="申请原因" prop="applyDescription">
        <el-input
          :maxlength="300"
          :rows="3"
          type="textarea"
          v-model.trim="dataForm.applyDescription"
          show-word-limit
        ></el-input>
      </el-form-item>
    </el-form>

    <div class="operate-buttons">
      <el-button @click="emitClose">取消</el-button>
      <el-button :loading="submitLoading" @click="commit">确定</el-button>
    </div>

    <!-- 检查 -->
    <el-dialog
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      :show-close="false"
      :visible.sync="dialog"
      append-to-body
      title="检查结果"
      width="800px"
    >
      <check-apply
        :applyType="applyType"
        :messageData="checkMessages"
        @close="cancelContinue()"
        @success="
          dialog = false;
          confirmSubmit();
        "
      ></check-apply>
    </el-dialog>
  </section>
</template>

<script lang="ts">
import { Component, Vue, Emit, Prop, Watch } from "vue-property-decorator";
import CheckApply from "~/components/visit-case/check-apply.vue";
import { Dependencies } from "~/core/decorator";
import { FlowTaskService } from "~/services/domain-service/flow-task.service";
import { Form } from "element-ui";
import { CaseApplyRecordService } from "~/services/domain-service/case-apply-record.service";

@Component({
  components: {
    CheckApply
  }
})
export default class AssistApply extends Vue {
  @Dependencies(FlowTaskService)
  private flowTaskService: FlowTaskService;
  @Dependencies(CaseApplyRecordService)
  private caseApplyRecordService: CaseApplyRecordService;

  @Prop({ type: String }) private applyType;
  @Prop({ type: Array, required: true }) private caseIds;
  @Prop({ type: Object }) private otherData;
  @Prop({ type: Array }) private disabledType: string[];
  @Prop() private isAddress;

  private dataForm: any = {
    confirm: 0,
    caseIds: [],
    applyCategory: "",
    assistType: "",
    addressType: "HOUSE_ADDR",
    areaIds: [],
    areaId: "",
    addressDetail: "",
    visitEndDate: "",
    applyDescription: "",
    personalAddressId: ""
  };
  private checkMessages: any = {};
  private rules: any = {
    assistType: { required: true, message: "请选择协催类型" },
    addressType: { required: true, message: "请选择地址类型" },
    areaIds: { required: true, type: "array", message: "请选择省份/城市/区" },
    addressDetail: { required: true, message: "请输入外访地址" },
    visitEndDate: { required: true, message: "请选择协催到期时间" },
    applyDescription: { required: true, message: "请输入申请原因" }
  };
  private submitLoading: boolean = false;
  private dialog: boolean = false;

  @Emit("close") private emitClose() {
    this.resetDate();
  }

  @Watch("otherData", { immediate: true })
  private onOtherDataChange(val) {
    if (!val) return;
    if (val.assistType) {
      this.$nextTick(() => {
        this.dataForm.assistType = val.assistType;
        this.dataForm.personalAddressId = val.personalAddressId;
        this.dataForm.addressType = val.addressType;
        this.dataForm.addressStatus = val.addressStatus;
      });
    }
  }

  /**
   * 表单项显示
   */
  private get assistTypeShow() {
    return (
      this.dataForm.assistType === "ASSIT_VISIT" &&
      this.dataForm.assistType !== "SELF_VISIT" &&
      !this.isAddress
    );
  }

  //过滤协催类型
  private get assistType() {
    // 要过滤的字段
    const disabledAssistTypes: string[] = [
      "LAWER_IN",
      "LAWER_OUT",
      "SELF_VISIT",
      "CHEAT",
      "LAWER"
    ];
    // 增加过滤
    if (this.disabledType && this.disabledType.length) {
      disabledAssistTypes.push(...this.disabledType);
    }
    return this.$dict
      .getDictData("AssistType")
      .filter(v => !disabledAssistTypes.includes(v.code));
  }

  /**
   * 提交
   */
  private commit() {
    const dataFrom: any = this.$refs["dataFrom"];
    dataFrom.validate(valid => {
      if (!valid) return false;
      this.commitNext();
    });
  }

  /**
   * 检查案件
   */
  private commitNext() {
    this.flowTaskService
      .checkApplyCategory({ applyCategory: this.applyType })
      .subscribe(data => {
        // 0 拒绝，1 提示，2 通过
        if (data.status === 1) {
          this.$confirm(
            "该" +
              this.$dict.getDictName(this.applyType, "ApplyCategory") +
              "申请将直接生效，是否继续?",
            "提示",
            {
              confirmButtonText: "确定",
              cancelButtonText: "取消",
              type: "warning"
            }
          )
            .then(() => {
              this.submit();
            })
            .catch(this.error);
        } else if (data.status === 2) {
          this.submit();
        }
      }, this.error);
  }

  /**
   * 提交接口调用
   */
  private submit() {
    this.submitLoading = true;
    this.dataForm.caseIds = this.caseIds;
    this.dataForm.applyCategory = this.applyType;
    this.dataForm.areaId = this.dataForm.areaIds[
      this.dataForm.areaIds.length - 1
    ];
    this.dataForm.visitEndDate = this.$filter.dateFormat(
      this.dataForm.visitEndDate
    );

    this.caseApplyRecordService
      .applyCaseAssist(this.dataForm)
      .subscribe(this.success, this.error);
  }

  /**
   * 申请成功
   */
  private success(data: any) {
    if (data && data.status !== 2) {
      this.checkMessages = data;
      this.dialog = true;
    } else {
      this.submitLoading = false;
      this.$message.success("操作成功");
      this.emitClose();
    }
  }

  /**
   * 失败
   */
  private error() {
    this.submitLoading = false;
  }

  /**
   * 取消
   */
  private cancelContinue() {
    this.dialog = false;
    this.submitLoading = false;
  }

  /**
   * 继续提交
   */
  private confirmSubmit() {
    this.dataForm.confirm = 1;
    this.submit();
  }

  /**
   * 数据重置
   */
  private resetDate() {
    this.dataForm = {
      confirm: 0,
      caseIds: [],
      applyCategory: "",
      assistType: "",
      addressType: "HOUSE_ADDR",
      areaIds: [],
      addressDetail: "",
      visitEndDate: "",
      areaId: "",
      applyDescription: "",
      personalAddressId: ""
    };

    const form: any = this.$refs["dataFrom"] as Form;
    form.resetFields();

    this.checkMessages = {};
  }
}
</script>

<style lang="less"></style>
