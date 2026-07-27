<template>
  <section class="component manual-deduction-apply">
    <el-form
      :model="dataForm"
      :rules="rules"
      label-width="100px"
      ref="dataFrom"
    >
      <el-form-item label="划扣方式" prop="repaymentType">
        <el-radio-group v-model="repaymentType">
          <el-radio label="PERIOD">期数划扣</el-radio>
          <el-radio label="MONEY">金额划扣</el-radio>
          <el-radio label="ADVANCE">提前结清</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item
        label="划扣期数"
        prop="repaymentPeriods"
        v-if="repaymentType === 'PERIOD'"
      >
        <el-input type="number" v-model.trim="dataForm.repaymentPeriods">
          <template slot="append">期</template>
        </el-input>
      </el-form-item>
      <el-form-item
        label="划扣金额"
        prop="repayAmount"
        v-if="repaymentType === 'MONEY'"
      >
        <el-input type="number" v-model.trim="dataForm.repayAmount">
          <template slot="append">元</template>
        </el-input>
      </el-form-item>
      <el-form-item label="申请原因" prop="applyDescription">
        <el-input
          :maxlength="500"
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
import { Vue, Component, Emit, Prop } from "vue-property-decorator";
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
export default class ManualDeductionApply extends Vue {
  @Dependencies(FlowTaskService)
  private flowTaskService: FlowTaskService;
  @Dependencies(CaseApplyRecordService)
  private caseApplyRecordService: CaseApplyRecordService;

  @Prop({ type: String }) private applyType;
  @Prop({ type: Array, required: true }) private caseIds;

  private dataForm: any = {
    repaymentType: "",
    repaymentPeriods: "",
    repayAmount: "",
    applyDescription: "",
    confirm: 0,
    caseIds: [],
    applyCategory: ""
  };
  private checkMessages: any = {};
  private rules: any = {
    repaymentType: { required: true, message: "请选择划扣方式" },
    repaymentPeriods: { required: true, message: "请输入划扣期数" },
    repayAmount: { required: true, message: "请输入划扣金额" },
    applyDescription: { required: true, message: "请输入申请原因" }
  };
  private submitLoading: boolean = false;
  private dialog: boolean = false;

  private get repaymentType() {
    return this.dataForm.repaymentType;
  }

  /**
   * 划扣时如果选择提前结清，需要清除划扣期数
   */
  private set repaymentType(val) {
    if (val !== "MONEY") {
      this.dataForm.repaymentPeriods = "";
    }
    this.dataForm.repaymentType = val;
  }

  @Emit("close") private emitClose() {
    this.resetDate();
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
    // 协催到期时间TODO:
    // this.dataForm.visitEndDate = FilterService.dateEndFormat(
    //   this.dataForm.visitEndDate
    // );

    this.submitLoading = true;
    this.dataForm.caseIds = this.caseIds;
    this.dataForm.applyCategory = this.applyType;
    this.caseApplyRecordService
      .applyRepay(this.dataForm)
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
      repaymentType: "",
      repaymentPeriods: "",
      repayAmount: "",
      applyDescription: "",
      confirm: 0,
      caseIds: [],
      applyCategory: ""
    };

    const form: any = this.$refs["dataFrom"] as Form;
    form.resetFields();

    this.checkMessages = {};
  }
}
</script>

<style lang="less"></style>
