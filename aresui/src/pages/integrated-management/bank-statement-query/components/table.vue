<template>
  <div class="extension-query-table">
    <data-box
      rowKey="index"
      :data="tableList"
      @onPageChange="handlePageChange"
      :page="pageService"
      :hiddenIndex="true"
    >
      <template slot="columns">
        <el-table-column
          prop="transDate"
          show-overflow-tooltip
          label="转账日期"
        />
        <el-table-column prop="transTime"  show-overflow-tooltip  label="转账时间" width="100" />
        <el-table-column prop="transAmount" show-overflow-tooltip  label="转账金额" />
        <el-table-column prop="abstr" show-overflow-tooltip label="摘要" />
        <el-table-column prop="bankSerial" show-overflow-tooltip  label="流水号" width="120"/>
        <el-table-column prop="paymentName" show-overflow-tooltip  label="付方姓名" />
        <el-table-column prop="paymentAccount" show-overflow-tooltip   label="付方账号" width="120"/>
        <el-table-column prop="channel" show-overflow-tooltip  label="还款渠道"  width="120"/>
        <el-table-column prop="statusDesc" show-overflow-tooltip  label="状态" width="120"/>
        <el-table-column prop="enterAmount" show-overflow-tooltip   label="入账金额" />
        <el-table-column prop="refundAmount" show-overflow-tooltip  label="退款金额" />
        <el-table-column prop="overFlowAmount" show-overflow-tooltip  label="溢缴款" />
        <el-table-column prop="uid" show-overflow-tooltip  label="客户uid" width="130"/>
        <el-table-column prop="remark" show-overflow-tooltip  label="异常描述" />
        <el-table-column prop="matchRemark" show-overflow-tooltip  label="流水备注" />
        <el-table-column prop="chargeUpDate" show-overflow-tooltip  label="挂账日期" />
        <el-table-column prop="chargeOffDate" show-overflow-tooltip  label="销账日期" />
      </template>
    </data-box>
  </div>
</template>
  <script lang="ts">
import { Vue, Component, Prop } from "vue-property-decorator";
@Component
export default class Table extends Vue {
  @Prop({
    default: () => [],
  })
  private tableList: [];

  @Prop({
    default: () => {},
  })
  private pageService;

  private handlePageChange(pages) {
    this.$emit("handleTablePageChange", pages);
  }
}
</script>

<style lang="less">
.extension-query-table {
  .el-button--text {
    margin-left: 0 !important;
  }
}
</style>
