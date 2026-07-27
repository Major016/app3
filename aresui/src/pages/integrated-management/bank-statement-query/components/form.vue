<template>
  <div class="extension-query-form">
    <data-form
      ref="derateForm"
      :model="formValues"
      @onSearch="handleClickSearch"
      @handleResetForm="handleResetForm"
      autoSearch
    >
      <template slot="inputs">
        <el-form-item label="转账日期:" label-width="130px" prop="transDate">
          <el-date-picker
            v-model="formValues.transDate"
            type="daterange"
            range-separator="-"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
          />
        </el-form-item>
        <el-form-item label="挂账日期:" prop="chargeUpDate">
          <el-date-picker
            v-model="formValues.chargeUpDate"
            type="daterange"
            range-separator="-"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            :picker-options="pickerOptions"
          />
        </el-form-item>
        <el-form-item label="销账日期:" prop="chargeOffDate">
          <el-date-picker
            v-model="formValues.chargeOffDate"
            type="daterange"
            range-separator="-"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
          />
        </el-form-item>
        <el-form-item label="流水号:" prop="bankSerial">
          <el-input
            placeholder="请输入"
            v-model="formValues.bankSerial"
            clearable
          />
        </el-form-item>
        <el-form-item label="付方姓名:" label-width="130px" prop="paymentName">
          <el-input
            placeholder="请输入"
            v-model="formValues.paymentName"
            clearable
          />
        </el-form-item>
        <el-form-item label="付方账号:" prop="paymentAccount">
          <el-input
            placeholder="请输入"
            v-model="formValues.paymentAccount"
            clearable
          />
        </el-form-item>
        <el-form-item label="摘要:" prop="abstr">
          <el-input placeholder="请输入" v-model="formValues.abstr" clearable />
        </el-form-item>
        <el-form-item label="客户uid:" prop="uid">
          <el-input placeholder="请输入" v-model="formValues.uid" clearable />
        </el-form-item>
        <el-form-item label="流水备注:" label-width="130px" prop="matchRemark">
          <el-input
            placeholder="请输入"
            v-model="formValues.matchRemark"
            clearable
          />
        </el-form-item>
        <el-form-item label="转账金额:">
          <el-input-number
            v-model="formValues.transAmountMin"
            :controls="false"
            class="ipt-number"
          ></el-input-number>
          <span style="margin: 0 5px">-</span>
          <el-input-number
            v-model="formValues.transAmountMax"
            :controls="false"
            class="ipt-number"
          ></el-input-number>
        </el-form-item>
      </template>
    </data-form>
  </div>
</template>
  <script lang="ts">
import { Vue, Component, Prop } from "vue-property-decorator";

@Component
export default class Form extends Vue {
  @Prop({
    default: () => [],
  })
  private statusOptions;

  private formValues: any = {
    transDate: [],
    chargeUpDate: [],
    chargeOffDate: [],
    bankSerial: "",
    paymentName: "",
    paymentAccount: "",
    abstr: "",
    uid: "",
    matchRemark: "",
    transAmountMin: undefined,
    transAmountMax: undefined,
  };

  // 挂账日期限制选项 - 最近三个月
  // 日期选择器选项
  private pickerOptions:any = {
    disabledDate: (time: Date) => {
      // 禁用未来日期
      const today = new Date();
      today.setHours(0, 0, 0, 0);

      // 禁用3个月前的日期
      const threeMonthsAgo = new Date();
      threeMonthsAgo.setMonth(threeMonthsAgo.getMonth() - 3);
      threeMonthsAgo.setHours(0, 0, 0, 0);

      return (
        time.getTime() > today.getTime() ||
        time.getTime() < threeMonthsAgo.getTime()
      );
    },
  };

  // 计算默认日期范围（最近三个月）
  private getDefaultChargeUpDate() {
    const endDate = new Date();
    const startDate = new Date();
    startDate.setMonth(startDate.getMonth() - 3);

    return [startDate, endDate];
  }



  private mounted() {
    // 设置挂账日期默认为最近三个月
    this.formValues.chargeUpDate = this.getDefaultChargeUpDate();
  }

  private handleClickSearch() {
    // 验证至少填写一个日期字段
    const dateFields = [
      this.formValues.transDate,
      this.formValues.chargeUpDate,
      this.formValues.chargeOffDate,
    ];

    const hasAtLeastOneDate = dateFields.some(
      (field) => Array.isArray(field) && field.length > 0
    );

    // 验证至少填写一个关键字段
    const requiredFields = [
      this.formValues.bankSerial,
      this.formValues.paymentName,
      this.formValues.paymentAccount,
      this.formValues.abstr,
      this.formValues.uid,
    ];

    const hasAtLeastOneField = requiredFields.some(
      (field) => field !== undefined && field !== null && field !== ""
    );
    if (!hasAtLeastOneDate && !hasAtLeastOneField) {
      this.$message.warning(
        "转账日期、挂账日期、销账日期至少必填其一; 流水号、付方姓名、付方账号、摘要、客户uid至少必填其一"
      );
      return;
    }

    if (!hasAtLeastOneDate) {
      this.$message.warning("转账日期、挂账日期、销账日期至少必填其一");
      return;
    }

    if (!hasAtLeastOneField) {
      this.$message.warning(
        "流水号、付方姓名、付方账号、摘要、客户uid至少必填其一"
      );
      return;
    }

    this.$emit("handleClickSearch", this.formValues);
  }


  private handleResetForm() {
    this.formValues = {
      transDate: [],
      chargeUpDate: this.getDefaultChargeUpDate(),
      chargeOffDate: [],
      bankSerial: "",
      paymentName: "",
      paymentAccount: "",
      abstr: "",
      uid: "",
      matchRemark: "",
      transAmountMin: undefined,
      transAmountMax: undefined,
    };
    this.$emit("handleResetForm");
  }
}
</script>

<style lang="less" scoped>
.el-icon-notebook-2 {
  cursor: pointer;
  font-size: 18px;
  padding: 5px 1px 0 0;
  color: gray;
}
.ipt-number {
  width: 82px;
}
.ipt-number /deep/ .el-input {
  width: 82px !important;
  margin: 0 !important;
}
</style>
