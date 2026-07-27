<template>
  <div class="strengthen-notary-form">
    <data-form
      ref="ruleForm"
      :model="formValues"
      @onSearch="handleClickSearch"
      autoSearch
      :traceValues="traceValues"
    >
      <template slot="inputs">
        <el-form-item label="订单编号:" prop="orderNo">
          <el-input
            v-model="formValues.orderNo"
            clearable
            placeholder="请输入"
          />
        </el-form-item>
        <el-form-item label="业务编号:" prop="busId">
          <el-input v-model="formValues.busId" clearable placeholder="请输入" />
        </el-form-item>
        <el-form-item label="公正发起时间:" prop="date">
          <el-date-picker
            v-model="formValues.date"
            type="daterange"
            range-separator="-"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
          >
          </el-date-picker>
        </el-form-item>
        <el-form-item label="执行发起时间:" prop="date1">
          <el-date-picker
            v-model="formValues.date1"
            type="daterange"
            range-separator="-"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
          >
          </el-date-picker>
        </el-form-item>
      </template>
    </data-form>
  </div>
</template>

<script lang="ts">
import { Vue, Component, Prop } from "vue-property-decorator";

export interface FormItems {
  orderNo?: string;
  busId?: string;
  applyStartAt?: string;
  applyEndAt?: string;
  executeStartAt?: string;
  executeEndAt?: string;
  date?: [];
  date1?: [];
}

@Component
export default class StrengthenNotaryForm extends Vue {
  @Prop({ type: Object, default: () => ({}) })
  private traceValues: any;

  private formValues: FormItems = {
    orderNo: "",
    busId: "",
    date: [],
    date1: [],
  };

  private handleClickSearch() {
    this.$emit("handleClickSearch", this.formValues);
  }

}
</script>

<style lang="less" scoped>
</style>
