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
        <el-table-column label="交易结果" :min-width="$helper.getColumnWidth(8)" prop="repayStatus" align="center" show-overflow-tooltip></el-table-column>
        <el-table-column label="还款方式" prop="repayType" align="center"></el-table-column>
      </template>
    </data-box>
    <el-table :data="listTwo" border stripe :height="300" @onPageChange="refreshTwo" size="mini" class="out-table" :row-style="{height:'28px'}" :cell-style="{padding:'0px'}">
      <el-table-column label="产品名称" prop="productType" align="center"></el-table-column>
      <el-table-column label="交易日志编号" prop="transLogId" :min-width="$helper.getColumnWidth(6)" align="center"></el-table-column>
      <el-table-column label="金额" prop="principle" align="center"></el-table-column>
      <el-table-column label="银行名称" prop="bankName" align="center"></el-table-column>
      <el-table-column label="卡号" prop="cardNo" align="center"></el-table-column>
      <el-table-column label="交易结果" prop="result" align="center"></el-table-column>
      <el-table-column label="扣款渠道" prop="channel" align="center"></el-table-column>
      <el-table-column label="还款方式" prop="deductType" align="center"></el-table-column>
    </el-table>
    <el-pagination v-if="total" :current-page="pageIndex" layout="total, sizes, prev, pager, next, jumper" :page-size="pageSize" :page-sizes="pageSizeOpts" :total="total" @current-change="pageIndexChange" @size-change="pageSizeChange" size="small" style="margin: 10px 0; text-align: right;"></el-pagination>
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

const MediationWorkbenchStore = namespace('mediation-workbench');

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

  @MediationWorkbenchStore.State private caseInfo;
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

  /**
   * 刷新
   */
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
  /**
   * 刷新子列表
   * @param obj 对象
   */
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
  /**
   * 展开变化
   * @param obj 对象
   */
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

  /**
   * 刷新两列表
   * @param data 数据
   */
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

  /**
   * 页码改变
   * @param val 值
   */
  private pageIndexChange(val) {
    this.pageIndex = val;
    this.refresh();
  }
  /**
   * 页码改变
   * @param val 值
   */
  private pageSizeChange(val) {
    this.pageSize = val;
    this.refresh();
  }
  // private refreshThree(data) {
  //   this.telCaseManageService.creditCardInfoQuery(data, this.pageService).subscribe(res => {
  //     this.listThree = res
  //   })
  // }
  /**
   * 初始化
   */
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
  /**
   * 获取搜索日期
   * @param data 数据
   */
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
