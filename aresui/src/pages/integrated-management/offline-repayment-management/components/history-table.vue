<template>
  <div class="extension-query-table">
    <el-table :data="tableList" border rowKey="index" size="small">
      <el-table-column
        prop="reserveNo"
        show-overflow-tooltip
        label="预约单号"
        width="150"
      />
      <el-table-column prop="customerName" show-overflow-tooltip label="姓名" />
      <el-table-column prop="phoneNum" show-overflow-tooltip label="手机号" />
      <el-table-column
        prop="uid"
        show-overflow-tooltip
        label="uid"
        width="150"
      />
      <el-table-column prop="statusDesc" show-overflow-tooltip label="状态" />
      <el-table-column
        prop="reserveDate"
        show-overflow-tooltip
        width="140"
        label="预约时间"
      />
      <el-table-column
        prop="orderNo"
        show-overflow-tooltip
        label="订单号/账单号"
        width="150"
      />
      <el-table-column
        prop="incomeTime"
        show-overflow-tooltip
        label="入账时间"
        width="140"
      />
      <el-table-column
        prop="failMsg"
        show-overflow-tooltip
        label="失败原因"
        width="150"
      />
      <el-table-column
        prop="parRepaymentFlagDesc"
        show-overflow-tooltip
        label="部分还款"
      />
      <el-table-column
        prop="amount"
        show-overflow-tooltip
        label="应还金额(元)"
        width="110"
      />
      <el-table-column
        prop="repayAmount"
        show-overflow-tooltip
        label="还款金额(元)"
        width="110"
      />
      <el-table-column prop="extraOperator" label="操作人" width="130" />
      <el-table-column label="操作" width="120" fixed="right">
        <template slot-scope="scope">
          <el-button type="text" @click="onDetail(scope.row)">
            查看明细
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination
      :current-page="pageService.page"
      layout="total, sizes, prev, pager, next, jumper"
      :page-size="pageService.size"
      :page-sizes="pageSizeOpts"
      :total="pageService.total"
      @current-change="pageIndexChange"
      @size-change="pageSizeChange"
      size="small"
      style="margin: 10px 0; text-align: right"
    ></el-pagination>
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

  private pageSizeOpts: any[] = [10, 20, 30, 50];

  private pageIndexChange(val) {
    this.$emit("handleTablePageChange", {
      page: val,
      size: this.pageService.size,
    });
  }

  private pageSizeChange(val) {
    this.$emit("handleTablePageChange", { page: 1, size: val });
  }

  private onDetail(row) {
    this.$emit("onDetail", row);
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
