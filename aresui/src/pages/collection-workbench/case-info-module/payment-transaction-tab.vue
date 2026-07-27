<!-- 还款交易 -->
<template>
  <div class="tab-wrapper maxhei" ref="flowing-tab">
    <time-search :searchTime="refresh" @searchDate="getSearchDate" :refundShow='true'></time-search>
    <data-box :data="list" :height="300" @onPageChange="refresh" :page="pageService" :rowKey="'repayApplyNo'" :hiddenIndex="true" @expandChange="expandChange" :lazy="true" @load="refreshChild" :expandRowKeyslist='expandRowKeyslist' ref="table-box">
      <template slot="columns">
        <el-table-column type="expand">
          <template slot-scope="prop">
            <data-box :data="prop.row.listChild" :page="pageService" @onPageChange="refreshChild" :hiddenIndex="true" :rowKey="'serialNo'">
              <template slot="columns">
                <el-table-column prop="serialNo" label="流水号" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip>
                </el-table-column>
                <el-table-column prop="deductAmount" label="待扣款金额" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
                </el-table-column>
                <el-table-column prop="realDeductAmount" label="交易金额" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
                </el-table-column>
                <!-- <el-table-column prop="orderNo" label="订单号" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip>
                </el-table-column> -->
                <el-table-column prop="assetBank" label="资金方" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
                </el-table-column>
                <el-table-column prop="cardNo" label="还款卡号" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
                </el-table-column>
                <el-table-column prop="payType" label="支付方式" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
                </el-table-column>
                <el-table-column prop="bankName" label="还款银行" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
                </el-table-column>
                <el-table-column prop="deductionChannel" label="扣款通道" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
                </el-table-column>
                <el-table-column prop="payChannel" label="扣款方" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
                </el-table-column>
                <el-table-column prop="deductionResult" label="扣款结果" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
                </el-table-column>
                <el-table-column prop="failureReason" label="失败原因" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
                </el-table-column>
                <el-table-column prop="paymentSerialNo" label="第三方支付流水号" :min-width="$helper.getColumnWidth(3.5)" show-overflow-tooltip>
                </el-table-column>
                <el-table-column prop="rawMsg" label="原始失败原因" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
                </el-table-column>
              </template>
            </data-box>
          </template>
        </el-table-column>
        <el-table-column label="交易日志编号" :min-width="$helper.getColumnWidth(4)" prop="repayApplyNo" align="center" show-overflow-tooltip></el-table-column>
        <el-table-column label="金额" prop="repayAmount" align="center"></el-table-column>
        <el-table-column label="成功金额" prop="repaySuccessAmount" align="center"></el-table-column>
        <!-- <el-table-column label="用户还款时间" prop="repaidTime" align="center" :formatter="row => $filter.dateTimeFormat(row.repaidTime)"></el-table-column>
        <el-table-column label="还款完成时间" prop="repayCompletionTime" align="center" :formatter="row => $filter.dateTimeFormat(row.repayCompletionTime)"></el-table-column> -->
        <el-table-column label="交易结果" :min-width="$helper.getColumnWidth(8)" prop="repayStatus" align="center" show-overflow-tooltip></el-table-column>
        <el-table-column label="还款方式" prop="repayType" align="center"></el-table-column>
        <!-- <el-table-column label="失败原因" prop="statusDesc" align="center"></el-table-column>
        <el-table-column label="还款申请时间" prop="createAt" align="center" :formatter="row => $filter.dateTimeFormat(row.createAt)"></el-table-column> -->
      </template>
    </data-box>
    <el-table :data="listTwo" border stripe :height="300" @onPageChange="refreshTwo" size="mini" class="out-table" :row-style="{height:'28px'}" :cell-style="{padding:'0px'}">
      <!-- <template slot="columns"> -->
      <el-table-column label="产品名称" prop="productType" align="center"></el-table-column>
      <el-table-column label="交易日志编号" prop="transLogId" :min-width="$helper.getColumnWidth(6)" align="center"></el-table-column>
      <el-table-column label="金额" prop="principle" align="center"></el-table-column>
      <el-table-column label="银行名称" prop="bankName" align="center"></el-table-column>
      <el-table-column label="卡号" prop="cardNo" align="center"></el-table-column>
      <!-- <el-table-column label="用户还款时间" prop="createdAt" align="center" :formatter="row => $filter.dateFormat(row.createdAt)"></el-table-column>
        <el-table-column label="还款确认时间" prop="updatedAt" align="center" :formatter="row => $filter.dateFormat(row.updatedAt)"></el-table-column>
        <el-table-column label="第三方交易信息" prop="thirdPartyResult" align="center"></el-table-column> -->
      <el-table-column label="交易结果" prop="result" align="center"></el-table-column>
      <el-table-column label="扣款渠道" prop="channel" align="center"></el-table-column>
      <el-table-column label="还款方式" prop="deductType" align="center"></el-table-column>
      <!-- </template> -->
    </el-table>
    <el-pagination v-if="total" :current-page="pageIndex" layout="total, sizes, prev, pager, next, jumper" :page-size="pageSize" :page-sizes="pageSizeOpts" :total="total" @current-change="pageIndexChange" @size-change="pageSizeChange" size="small" style="margin: 10px 0; text-align: right;"></el-pagination>
    <!-- <div>信用卡还款记录</div>
    <data-box :data="listThree" :height="230" @onPageChange="refreshThree" :page="pageService" rowKey="id" :hiddenIndex="true">
      <template slot="columns">
        <el-table-column label="交易序列号" prop="transLogId" align="center"></el-table-column>
        <el-table-column label="交易类型" prop="transType" align="center"></el-table-column>
        <el-table-column label="发起时间" prop="merchAt" align="center"></el-table-column>
        <el-table-column label="交易结果" prop="status" align="center" :formatter="
            row => $filter.dictConvert(row.status, 'RepayStatus')"></el-table-column>
        <el-table-column label="交易结果详情" prop="message" align="center"></el-table-column>
        <el-table-column label="还款金额" prop="amount" align="center"></el-table-column>
        <el-table-column label="信用卡卡号" prop="creditCardNo" align="center"></el-table-column>
        <el-table-column label="信用卡银行名称" prop="creditCardBankName" align="center"></el-table-column>
        <el-table-column label="储蓄卡卡号" prop="debitCardNo" align="center"></el-table-column>
        <el-table-column label="储蓄卡银行名称" prop="debitCardBankName" align="center"></el-table-column>
      </template>
    </data-box> -->
  </div>
</template>

<script lang="ts">
import Vue from 'vue';
import Component from 'vue-class-component';
import TimeSearch from '~/components/common/time-search.vue';
import { Dependencies } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { TelCaseManageService } from "~/services/domain-service/tel-case-manage.service";
import { CaseOperatorPageService } from "~/services/domain-service/case-operator-page.service";
import { State, namespace } from "vuex-class";
import { Prop } from "vue-property-decorator";

const CollectionWorkbenchStore = namespace('collection-workbench');

@Component({
  components: { TimeSearch }
})
export default class PaymentTransactionTab extends Vue {
  @Dependencies(TelCaseManageService)
  private telCaseManageService: TelCaseManageService;
  @Dependencies(PageService)
  private pageService: PageService;
  @State(state => state.softphone)
  private softphone;

  @CollectionWorkbenchStore.State private caseInfo;
  @State private userData: any;
  private list: any[] = []
  private listChild: any[] = []
  private listTwo: any[] = []
  // private listThree: any[] = []
  private model: any = {}
  private expandRowKeyslist: any = []
  private pageIndex: any = 1;
  private pageSize: any = 10;
  private pageSizeOpts: any[] = [10, 20, 30, 50];
  private total: any = 0;
  private loading = false

  private refresh() {
    const params = {
      uid: this.caseInfo.uid,
      // uid: 'b263a85e-e622-496f-91c3-62103657f8de',
      ...this.model
    }
    params.endTime = this.$filter.dateRanageFormat(this.model.date).end
    params.startTime = this.$filter.dateRanageFormat(this.model.date).start
    delete params.date
    this.telCaseManageService.applyInfoQuery(params, this.pageService).subscribe(val => {
      if (val && Object.prototype.toString.call(val) === "[object Array]") {
        val.forEach(item => {
          item.listChild = [];
        })
      }
      this.list = val;
    })
    this.refreshTwo(params)
    // this.refreshThree(params)
  }
  private refreshChild(obj) {
    this.listChild = []
    if (obj.row) {
      const repayApplyNo = obj.row.repayApplyNo;
      this.telCaseManageService.deductBillQuery({ repayApplyNo }, this.pageService).subscribe(res => {
        const idx = this.list.findIndex(item => item.repayApplyNo === repayApplyNo);
        this.list[idx].listChild = res;
      });
    }
  }
  private expandChange(obj) {
    const tableComponent: any = this.$refs['table-box'];
    const { row, expandedRows, table } = obj
    this.expandRowKeyslist = []
    if (expandedRows.length > 0) {
      if (row) {
        this.expandRowKeyslist.push(row.repayApplyNo)
        tableComponent.load(obj)
      }
    }
  }

  private refreshTwo(data) {
    const params = {
      page: this.pageIndex - 1,
      size: this.pageSize,
      ...data
    }
    this.telCaseManageService.repaymentInfoQuery(params).subscribe(res => {
      this.listTwo = res.content;
      this.total = res.totalElements
      this.loading = false
    })
  }

  private pageIndexChange(val) {
    this.pageIndex = val;
    this.refresh();
  }
  private pageSizeChange(val) {
    this.pageSize = val;
    this.refresh();
  }
  // private refreshThree(data) {
  //   this.telCaseManageService.creditCardInfoQuery(data, this.pageService).subscribe(res => {
  //     this.listThree = res
  //   })
  // }
  private mounted() {
    (this.$refs['flowing-tab'] as any).oncopy=() => {
      if (this.userData.isOpenPaste) {
        return true;
      } else {
        this.$message.info('禁止复制！');
        return false;
      }
    };
    this.refresh();
    // this.refreshTwo();
    // this.refreshThree();
  }
  private getSearchDate(data) {
    this.model = { ...data }
    // this.model.time = [...data]
  }
}
</script>

<style lang='less' scoped>
.maxhei {
  max-height: 500px;
  overflow-y: auto;
}
/deep/.el-table--mini .el-table__cell {
  padding: 0px !important;
}
</style>
