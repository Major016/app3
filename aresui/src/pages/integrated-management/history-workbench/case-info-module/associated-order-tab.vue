<!-- 关联订单 -->
<template>
  <div class="tab-wrapper" ref="tab-associaed">
    <el-table ref="tableData" :data="orderList" height="300" size="small" class="out-table">
      <el-table-column label="订单编号" align="center" width="140px" :show-overflow-tooltip="true">
        <template slot-scope="scope">
          <span :class="getActiveClass(scope.row)">{{scope.row.loanInfoCode}}</span>
        </template>
      </el-table-column>
      <el-table-column label="账户号" align="center" width="140px" :show-overflow-tooltip="true">
        <template slot-scope="scope">
          <span :class="getActiveClass(scope.row)">{{scope.row.accountNo}}</span>
        </template>
      </el-table-column>
      <el-table-column label="订单状态" align="center" width="140px" :show-overflow-tooltip="true">
        <template slot-scope="scope">
          <span :class="getActiveClass(scope.row)">{{scope.row.status}}</span>
        </template>
      </el-table-column>
      <el-table-column label="订单类型" align="center">
        <template slot-scope="scope">
          <span :class="getActiveClass(scope.row)">{{scope.row.productName}}</span>
        </template>
      </el-table-column>
      <el-table-column label="订单创建日期" align="center" width="150px" :show-overflow-tooltip="true">
        <template slot-scope="scope">
          <span :class="getActiveClass(scope.row)">{{scope.row.createdAt}}</span>
        </template>
      </el-table-column>
      <!-- <el-table-column label="订单金额" align="center" :show-overflow-tooltip="true">
        <template slot-scope="scope">
          <span :class="getActiveClass(scope.row)">{{$filter.handleAmount(scope.row.orderAmount)}}</span>
        </template>
      </el-table-column> -->
      <el-table-column label="逾期起始日期" align="center" width="150px" :show-overflow-tooltip="true">
        <template slot-scope="scope">
          <span :class="getActiveClass(scope.row)">{{scope.row.exceedDate}}</span>
        </template>
      </el-table-column>
      <el-table-column label="逾期天数" align="center" :show-overflow-tooltip="true">
        <template slot-scope="scope">
          <span :class="getActiveClass(scope.row)">{{scope.row.overduePeriod}}</span>
        </template>
      </el-table-column>
      <el-table-column label="订单金额" align="center" :show-overflow-tooltip="true" >
        <template slot-scope="scope">
          <span :class="getActiveClass(scope.row)">{{scope.row.exceedSum}}</span>
        </template>
      </el-table-column>
      <el-table-column label="逾期本金" align="center" :show-overflow-tooltip="true" >
        <template slot-scope="scope">
          <span :class="getActiveClass(scope.row)">{{scope.row.overduePrincipal}}</span>
        </template>
      </el-table-column>
      <el-table-column label="手续费" align="center" :show-overflow-tooltip="true" >
        <template slot-scope="scope">
          <span :class="getActiveClass(scope.row)">{{scope.row.exceedFee}}</span>
        </template>
      </el-table-column>
      <el-table-column label="违约金" align="center" prop="lateFee" :show-overflow-tooltip="true">
        <template slot-scope="scope">
          <span :class="getActiveClass(scope.row)">{{scope.row.exceedLatteFee}}</span>
        </template>
      </el-table-column>
      <el-table-column label="逾期利息" align="center" :show-overflow-tooltip="true" >
        <template slot-scope="scope">
          <span :class="getActiveClass(scope.row)">{{scope.row.overdueInst}}</span>
        </template>
      </el-table-column>
      <el-table-column label="服务费" align="center" :show-overflow-tooltip="true" >
        <template slot-scope="scope">
          <span :class="getActiveClass(scope.row)">{{scope.row.cshNowFee}}</span>
        </template>
      </el-table-column>
      <!-- <el-table-column label="贷款余额" align="center" prop="leftAmount" :show-overflow-tooltip="true">
        <template slot-scope="scope">
          <span :class="getActiveClass(scope.row)">{{scope.row.leftAmount}}</span>
        </template>
      </el-table-column> -->
      <el-table-column label="最近一次缴款日" align="center" width="150px" :show-overflow-tooltip="true">
        <template slot-scope="scope">
          <span :class="getActiveClass(scope.row)">{{scope.row.lastRepayDate}}</span>
        </template>
      </el-table-column>
      <el-table-column label="资金渠道" align="center" :show-overflow-tooltip="true" >
        <template slot-scope="scope">
          <span :class="getActiveClass(scope.row)">{{scope.row.fundSource}}</span>
        </template>
      </el-table-column>
      <el-table-column label="放款卡银行" align="center" width="120px" :show-overflow-tooltip="true">
        <template slot-scope="scope">
          <span :class="getActiveClass(scope.row)">{{scope.row.loanCardBank}}</span>
        </template>
      </el-table-column>
      <el-table-column label="放款卡号" align="center" width="150px" show-overflow-tooltip="">
        <template slot-scope="scope">
          <span :class="getActiveClass(scope.row)">{{scope.row.loanCardNo}}</span>
        </template>
      </el-table-column>
      <el-table-column label="进件ID" align="center" width="120px" :show-overflow-tooltip="true">
        <template slot-scope="scope">
          <span :class="getActiveClass(scope.row)">{{scope.row.applyId}}</span>
        </template>
      </el-table-column>
      <el-table-column label="对公账户" align="center" width="120px" :show-overflow-tooltip="true">
        <template slot-scope="scope">
          <span :class="getActiveClass(scope.row)">{{scope.row.corporateAccountInfo}}</span>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination :current-page="page" layout="total, sizes, prev, pager, next, jumper" :page-size="size" :page-sizes="pageSizeOpts" :total="total" @current-change="pageIndexChange" @size-change="pageSizeChange" size="small" style="margin: 10px 0; text-align: right;"></el-pagination>
    
  </div>
</template>

<script lang="ts">
import Vue from 'vue';
import Component from 'vue-class-component';
import { Dependencies } from "~/core/decorator"
import { PageService } from "~/utils/page.service";
import { CaseInfoSpaceService } from "~/services/collection-workbench/case-info-space.service";
import { State, namespace } from "vuex-class";
import { Prop } from "vue-property-decorator";
import { HistoryWorkbenchService } from '~/services/collection-workbench/history-workbench.service'

const CollectionWorkbenchStore = namespace('collection-workbench');

@Component({
  components: {}
})
export default class HistoryAssociatedOrderTab extends Vue {
  @State(state => state.softphone)
  private softphone;
  private orderList = [];
  private page: any = 1;
  private size: any = 10;
  private total: any = 0;
  private pageSizeOpts: any[] = [10, 20, 30, 50];

  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(CaseInfoSpaceService) private caseInfoSpaceService: CaseInfoSpaceService;
  @Dependencies(HistoryWorkbenchService) private historyWorkbenchService: HistoryWorkbenchService


  private updated() {
    this.$nextTick(()=>{
      (this.$refs.tableData as any).doLayout();
    })
  }

  private created() {
    this.refresh();
  }

  private getActiveClass(row){
    return row.isHighLight ? 'highlight':'';
  }

  private refresh() {
    const params = {
      uid: this.$route.query.uid,
      pageNum: this.page - 1,
      pageSize: this.size
    }
    this.historyWorkbenchService
      .queryCustLoanDetail(params)
      .subscribe(data => {
          this.orderList = Object.prototype.toString.call(data?.infoList) === "[object Array]" ? data.infoList : {};
          this.total = data.recordTotalCount
          console.log( this.orderList, ' this.caseInfo')
      });
  }

  private pageIndexChange(val) {
    this.page = val;
    this.refresh();
  }

  private pageSizeChange(val) {
    this.size = val;
    this.refresh();
  }

}
</script>

<style lang='less' scoped>
.el-table {   overflow: visible !important; }
/deep/.el-table--scrollable-x .el-table__body-wrapper {
  overflow-y: auto;
}
</style>
