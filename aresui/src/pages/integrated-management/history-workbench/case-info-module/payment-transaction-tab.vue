<!-- 还款交易 -->
<template>
  <div class="tab-wrapper maxhei" ref="flowing-tab">
    <el-form :inline="true" :model="model" class="demo-form-inline" ref="forms">
      <el-form-item label="还款时间：">
        <el-date-picker v-model="model.date" value-format="yyyy-MM-dd HH:mm:ss" type="daterange" range-separator="-" start-placeholder="开始日期" end-placeholder="结束日期" size="small" @change="emitDate" :default-time="['00:00:00', '23:59:59']"></el-date-picker>
      </el-form-item>
      <el-form-item label="交易结果：">
        <el-select clearable multiple collapse-tags v-model="model.repayStatusList" placeholder="请选择" size="small" @change="emitDate">
          <el-option value="SUCCESS" label="还款成功"></el-option>
          <el-option value="PART_SUCCESS" label="部分还款成功"></el-option>
          <el-option value="FAILURE" label="还款失败"></el-option>
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button size="small" style="margin-left: 15px;" @click="refresh">搜索</el-button>
        <el-button size="small" class="bgf" @click="() => {
          this.model = {
            date: [],
            repayStatusList: []
          }
        }">重置</el-button>
      </el-form-item>
    </el-form>
    <data-box :data="list" :height="300" @onPageChange="refresh" :page="pageService" :rowKey="'repayApplyNo'" :hiddenIndex="true" @expandChange="expandChange" :lazy="true" @load="refreshChild" :expandRowKeyslist='expandRowKeyslist' ref="table-box">
      <template slot="columns">
        <el-table-column type="expand">
          <template slot-scope="prop">
            <data-box :data="prop.row.listChild" :page="pageServiceChild" @onPageChange="refreshChild" :hiddenIndex="true" :rowKey="'serialNo'">
              <template slot="columns">
                <el-table-column prop="deductAmount" label="总金额" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
                </el-table-column>
                <el-table-column prop="realDeductAmount" label="成功金额" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
                </el-table-column>
                <el-table-column prop="stageOrderNoList" label="订单号" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
                </el-table-column>
                <el-table-column prop="payType" label="支付方式" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
                </el-table-column>
                <el-table-column prop="payInstrumentNo" label="还款卡号" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
                </el-table-column>
                <el-table-column prop="bankName" label="还款银行" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
                </el-table-column>
                <el-table-column prop="repayChannel" label="扣款渠道" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
                </el-table-column>
                <el-table-column prop="payChannel" label="扣款方" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
                </el-table-column>
                <el-table-column prop="deductStatus" label="扣款结果" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
                </el-table-column>
                <el-table-column prop="rawMsg" label="失败原因" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
                </el-table-column>
                <el-table-column prop="incomeSerialNo" label="流水号" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip>
                </el-table-column>
              </template>
            </data-box>
          </template>
        </el-table-column>
        <el-table-column label="总金额" prop="repayAmount" align="center"></el-table-column>
        <el-table-column label="成功金额" prop="repaySuccessAmount" align="center" show-overflow-tooltip></el-table-column>
        <el-table-column label="失败金额" prop="repayFailureAmount" align="center" show-overflow-tooltip></el-table-column>
        <el-table-column label="交易结果" prop="repayStatus" show-overflow-tooltip></el-table-column>
        <el-table-column label="还款时间" :min-width="$helper.getColumnWidth(4)" prop="createAt" align="center" show-overflow-tooltip></el-table-column>
        <el-table-column label="还款更新时间" :min-width="$helper.getColumnWidth(4)" prop="updateAt" align="center" show-overflow-tooltip></el-table-column>
        <el-table-column label="还款方式" prop="repayWay" align="center"></el-table-column>
        <el-table-column label="交易日志编号" prop="repayApplyNo" align="center"></el-table-column>
      </template>
    </data-box>
    <!-- <el-pagination 
      v-if="total" 
      :current-page="pageIndex" 
      layout="total, sizes, prev, pager, next, jumper" 
      :page-size="pageSize" 
      :page-sizes="pageSizeOpts" 
      :total="total" 
      @current-change="pageIndexChange" 
      @size-change="pageSizeChange" 
      size="small" 
      style="margin: 10px 0; text-align: right;"
    ></el-pagination> -->
  </div>
</template>

<script lang="ts">
import Vue from 'vue';
import Component from 'vue-class-component';
import { Dependencies } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { TelCaseManageService } from "~/services/domain-service/tel-case-manage.service";
import {namespace, State} from "vuex-class";
import {Emit} from "vue-property-decorator";

const CollectionWorkbenchStore = namespace('collection-workbench');
@Component({
  components: {}
})
export default class PaymentTransactionTab extends Vue {
  @Dependencies(TelCaseManageService)
  private telCaseManageService: TelCaseManageService;
  @Dependencies(PageService)
  private pageService: PageService;
  @Dependencies(PageService)
  private pageServiceChild: PageService;
  @State private userData: any;
  @CollectionWorkbenchStore.State private caseInfo;
  private list: any[] = []
  private expandRowKeyslist: any = []
  private pageIndex: any = 1;
  private pageSize: any = 10;
  private model = {
    date: [],
    repayStatusList: []
  }

  @Emit('searchDate') private emitDate() {
    return this.model
  }

  private refresh() {
    const params = {
      ...this.model,
      // uid: '76394e12-35a4-485c-bacf-d98ec374658a',
      uid: this.$route.query.uid,
      pageNum: this.pageService.pageIndex,
      pageSize: this.pageService.pageSize,
      timeEnd: this.$filter.dateRanageFormat(this.model.date).end,
      timeStart: this.$filter.dateRanageFormat(this.model.date).start
    }
    delete params.date
    this.telCaseManageService.queryRepayApply(params).subscribe(val => {
      if (val && Object.prototype.toString.call(val.repayApplyVoList) === "[object Array]") {
        val.repayApplyVoList.forEach(item => {
          item.listChild = [];
        })
      }
      this.list = val.repayApplyVoList || [];
      this.pageService.total = val.recordCount;
    });
  }
  private refreshChild(obj) {
    const repayApplyNo = obj.row.repayApplyNo;
    this.telCaseManageService.queryDeductBill({
      repayApplyNo,
      pageNum: this.pageIndex - 1,
      pageSize: this.pageSize,
    }).subscribe(res => {
      const idx = this.list.findIndex(item => item.repayApplyNo === repayApplyNo);
      this.list[idx].listChild = res.repayApplyVoList;
      this.pageServiceChild.total = res.recordCount;
    })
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
