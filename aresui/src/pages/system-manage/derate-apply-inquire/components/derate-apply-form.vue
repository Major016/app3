<template>
  <data-form
    ref="derateForm"
    :model="formValues"
    @onSearch="handleClickSearch"
    @handleResetForm="handleResetForm"
    autoSearch
  >
    <template slot="inputs">
      <el-form-item label="uid:" prop="uid">
        <el-input v-model="formValues.uid" clearable />
      </el-form-item>
      <el-form-item label="调整范围:" prop="adjustmentRange">
        <el-select
          clearable
          style="width: 200px"
          size="small"
          v-model="formValues.adjustmentRange"
          placeholder="请选择内容"
        >
          <el-option
            v-for="item in adjustmentRangeOptions"
            :key="item.code"
            :label="item.name"
            :value="item.code"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="调整分类:" prop="adjustmentCategory">
        <el-select
          clearable
          style="width: 200px"
          size="small"
          v-model="formValues.adjustmentCategory"
          placeholder="请选择内容"
        >
          <el-option
            v-for="item in adjustmentCategoryOptions"
            :key="item.code"
            :label="item.name"
            :value="item.code"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="BPM单号:" prop="bpmNo">
        <el-input v-model="formValues.bpmNo" clearable />
      </el-form-item>
      <el-form-item label="调整金额:" prop="price">
        <el-input-number
          class="ipt-number"
          v-model="formValues.adjustmentAmountMin"
          :controls="false"
        />
        <span style="margin: 0 5px">-</span>
        <el-input-number
          class="ipt-number"
          v-model="formValues.adjustmentAmountMax"
          :controls="false"
        />
      </el-form-item>
      <el-form-item label="状态:" prop="status">
        <el-select
          clearable
          style="width: 200px"
          size="small"
          v-model="formValues.status"
          placeholder="请选择内容"
        >
          <el-option
            v-for="item in statusOptions"
            :key="item.code"
            :label="item.name"
            :value="item.code"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="发起时间:" prop="date">
        <el-date-picker
          v-model="formValues.date"
          type="datetimerange"
          range-separator="-"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
        >
        </el-date-picker>
      </el-form-item>
      <el-form-item label="发起人姓名:" prop="operatorName">
        <el-input v-model="formValues.operatorName" clearable />
      </el-form-item>
    </template>
  </data-form>
</template>
        
        
<script lang="ts">
import { Vue, Component, Prop } from "vue-property-decorator";

export interface FormValues {
  uid?: string;
  adjustmentRange?: string;
  adjustmentCategory?: string;
  bpmNo?: string;
  adjustmentAmountMin?: string;
  adjustmentAmountMax?: string;
  status?: any;
  date?: Date[];
  createdAtStart?: string;
  createdAtEnd?: string;
  operatorName?: string;
}

@Component
export default class DerateApplyForm extends Vue {
  @Prop({
    type: String,
    default: "",
  })
  private activeName;

  @Prop({
    default: () => [],
  })
  private adjustmentRangeOptions;

  @Prop({
    default: () => [],
  })
  private statusOptions;

  @Prop({
    default: () => [],
  })
  private adjustmentCategoryOptions;

  private formValues: FormValues = {
    uid: "",
    adjustmentRange: "",
    adjustmentCategory: "",
    bpmNo: "",
    adjustmentAmountMin: undefined,
    adjustmentAmountMax: undefined,
    status: undefined,
    date: [
      this.$common.defaultDate("start", 90),
      this.$common.defaultDate("end"),
    ],
    operatorName: "",
  };

  private handleClickSearch() {
    this.$emit("handleClickSearch", this.formValues);
  }

  private handleResetForm() {
    this.formValues = {
      uid: "",
      adjustmentRange: "",
      adjustmentCategory: "",
      bpmNo: "",
      adjustmentAmountMin: undefined,
      adjustmentAmountMax: undefined,
      status: undefined,
      date: [
        this.$common.defaultDate("start", 90),
        this.$common.defaultDate("end"),
      ],
      operatorName: "",
    };
  }
}
</script>
        
<style lang="less" scoped>
.ipt-number {
  width: 82px;
}
.ipt-number /deep/ .el-input {
  width: 82px !important;
  margin: 0 !important;
}
</style>