<template>
  <div class="modal-detail">
    <el-dialog
      title="预约还款明细"
      :visible.sync="modalVisible"
      width="62%"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      append-to-body
    >
      <section class="component">
        <el-table :data="paginatedTableData" size="small" class="out-table">
          <el-table-column prop="orderStmtNo" label="订单号/账单号">
          </el-table-column>
          <el-table-column prop="overdueDays" label="逾期天数" />
          <el-table-column prop="repayDate" label="还款日期" />
          <el-table-column prop="repayAmount" label="还款金额" />
          <el-table-column prop="amount" label="应还金额" />
        </el-table>
        <el-pagination
          :current-page="page"
          layout="total, prev, pager, next, sizes"
          :page-size="size"
          :page-sizes="pageSizeOpts"
          :total="total"
          @current-change="pageIndexChange"
          @size-change="pageSizeChange"
          size="small"
          style="margin: 10px 0; text-align: right"
        ></el-pagination>
      </section>
    </el-dialog>
  </div>
</template>
<script lang="ts">
import { Vue, Component, Watch, Prop } from "vue-property-decorator";
import { Dependencies } from "~/core/decorator";
import { OfflineRepaymentService } from "~/services/collection-workbench/offline-repayment.service";

@Component
export default class DetailModal extends Vue {
  @Dependencies(OfflineRepaymentService)
  private offlineRepaymentService: OfflineRepaymentService;

  @Prop({
    default: () => {},
  })
  private rowData;

  private modalVisible = false;
  private page: any = 1;
  private size: any = 10;
  private total: any = 0;
  private pageSizeOpts: any[] = [10, 20, 30, 50];

  private allTableData: any = []; // 存储所有数据
  private tableData = []; // 当前页数据（计算属性）

  private get paginatedTableData() {
    const start = (this.page - 1) * this.size;
    const end = start + this.size;
    return this.allTableData.slice(start, end).map((item) => ({
      ...item,
      orderStmtNo: this.formatOrderStmtNo(item.orderNo, item.stmtNo),
    }));
  }

   @Watch("modalVisible", { immediate: true }) private changeVisiable(newVal) {
    if (!newVal) {
      this.allTableData = [];
      this.tableData = [];
      this.page = 1;
      this.size = 10;
      this.total = 0;
    } else {
      this.getList();
    }
  }

  // 格式化订单号/账单号显示
  private formatOrderStmtNo(orderNo: string, stmtNo: string): string {
    const hasOrderNo = orderNo && orderNo !== "";
    const hasStmtNo = stmtNo && stmtNo !== "";

    if (hasOrderNo && hasStmtNo) {
      return `${orderNo}/${stmtNo}`;
    } else if (hasOrderNo) {
      return orderNo;
    } else if (hasStmtNo) {
      return stmtNo;
    } else {
      return "";
    }
  }


  private pageSizeChange(val) {
    this.size = val;
    this.page = 1;
    // 不需要重新请求数据，只需重新计算分页
  }

  private pageIndexChange(val) {
    this.page = val;
    // 不需要重新请求数据，只需重新计算分页
  }

  private getList() {
    // 不传分页参数，获取所有数据
    this.offlineRepaymentService
      .getOfflineInfo({ reserveNo: this.rowData.reserveNo })
      .then((res) => {
        if (res?.code !== 200) return;
        const { reservePlanInfos = [] } = res?.data || {};
        this.allTableData = reservePlanInfos;
        this.total = reservePlanInfos.length; // 总数为返回数据的长度
      });
  }
}
</script>

<style lang="less" scoped>
</style>
