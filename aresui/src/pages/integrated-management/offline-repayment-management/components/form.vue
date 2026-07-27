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
        <el-form-item label="客户姓名:" prop="customerName">
          <el-input
            placeholder="请输入姓名"
            v-model="formValues.customerName"
            clearable
          />
        </el-form-item>
        <el-form-item label="uid:" prop="uid">
          <el-input
            placeholder="请输入uid"
            v-model="formValues.uid"
            clearable
          />
        </el-form-item>
        <el-form-item label="预约时间:" prop="date">
          <el-date-picker
            v-model="formValues.date"
            type="daterange"
            range-separator="-"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            :picker-options="pickerOptions"
          />
        </el-form-item>

        <el-form-item label="状态:" prop="status">
          <el-select v-model="formValues.status" placeholder="请选择" clearable filterable>
            <el-option
              v-for="{ index, name, code } in $dict.getDictData(
                'OfflineRepayStatus'
              )"
              :key="index"
              :label="name"
              :value="code"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="订单号:" prop="orderNo">
          <el-input
            placeholder="请输入订单号"
            v-model="formValues.orderNo"
            clearable
          />
        </el-form-item>
        <el-form-item label="预约单号:" prop="reserveNo">
          <el-input
            placeholder="请输入预约单号"
            v-model="formValues.reserveNo"
            clearable
          />
        </el-form-item>
      </template>
    </data-form>
  </div>
</template>
  <script lang="ts">
import { Vue, Component, Prop } from "vue-property-decorator";

@Component
export default class Form extends Vue {
  private formValues = {
    customerName: "",
    uid: "",
    date: [new Date(), new Date()],
    status: "",
    orderNo: "",
    reserveNo: "",
  };

  // 日期选择器选项
  private pickerOptions = {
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

  private handleClickSearch() {
    this.$emit("handleClickSearch", this.formValues);
  }

  private handleResetForm() {
    this.formValues = {
      customerName: "",
      uid: "",
      date: [new Date(), new Date()],
      orderNo: "",
      reserveNo: "",
      status: "",
    };
    this.$emit("handleResetForm");
  }
}
</script>

<style lang="less" scoped>
</style>
