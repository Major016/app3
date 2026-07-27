<template>
  <div class="extension-query-table">
    <el-table :data="tableList" rowKey="index" border size="small">
      <el-table-column
        prop="reserveNo"
        show-overflow-tooltip
        label="预约单号"
        width="150"
      />
      <el-table-column
        prop="customerName"
        show-overflow-tooltip
        label="客户姓名"
      />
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
        width="160"
        label="预约时间"
      />
      <el-table-column
        prop="orderNo"
        label="订单号/账单号"
        show-overflow-tooltip
        width="120"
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
        width="120"
      />
      <el-table-column
        prop="repayAmount"
        show-overflow-tooltip
        label="还款金额(元)"
        width="120"
      />
      <el-table-column
        prop="extraOperator"
        show-overflow-tooltip
        label="操作人"
      />
      <el-table-column prop="remark" show-overflow-tooltip label="备注" />
      <el-table-column label="操作" width="160" fixed="right">
        <template slot-scope="scope">
          <el-button type="text" @click="onDetail(scope.row)">
            查看明细
          </el-button>
          &nbsp;&nbsp;
          <el-button type="text" @click="onInvalid(scope.row)">
            置为失效
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    <div class="notice">
      提示：线下还款预约信息有效期截止当日
      <span class="high-light">23:00:00</span>
    </div>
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

  private onInvalid(row) {
    this.$confirm(`您确定要置为失效吗？`, "提示", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    }).then(() => {
      this.$emit("onInvalid", row);
    });
  }
}
</script>

<style lang="less">
.extension-query-table {
  .notice {
    padding: 10px 10px 0 10px;
    font-size: 12px;
    .high-light {
      color: red;
    }
  }
  .el-button--text {
    margin-left: 0 !important;
  }
  .el-table--small .el-table__cell {
    padding: 0 !important;
  }
}
</style>

