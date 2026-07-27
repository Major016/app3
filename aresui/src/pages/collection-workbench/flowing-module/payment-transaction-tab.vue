<!-- 还款交易 -->
<!-- 兼容租户为数禾、中信两套体系 -->
<template>
  <div class="tab-wrapper maxhei" ref="flowing-tab" data-area-id="255" :data-area-attach-value="getUid">
    <el-form :inline="true" :model="model" class="demo-form-inline" ref="forms">
      <el-form-item label="还款时间：">
        <el-date-picker
          v-model="model.date"
          value-format="yyyy-MM-dd HH:mm:ss"
          type="daterange"
          range-separator="-"
          :start-placeholder="tenantCode !== 'zxxj' ? '开始日期' : 'Start date'"
          :end-placeholder="tenantCode !== 'zxxj' ? '结束日期' : 'End date'"
          size="small"
          @change="emitDate"
          :default-time="['00:00:00', '23:59:59']"
          :clearable="tenantCode !== 'zxxj'"
        ></el-date-picker>
      </el-form-item>
      <el-form-item v-if="tenantCode !== 'zxxj'" label="交易结果：">
        <el-select
          clearable
          multiple
          collapse-tags
          v-model="model.repayStatusList"
          placeholder="请选择"
          size="small"
          @change="emitDate"
        >
<!--          <el-option value="INIT" label="还款处理中"></el-option>-->
<!--          <el-option value="INIT_ABORT" label="还款提交失败"></el-option>-->
<!--          <el-option value="PRE_LOCK" label="还款待扣款"></el-option>-->
<!--          <el-option value="PROCESSING" label="还款扣款中"></el-option>-->
          <el-option value="SUCCESS" label="还款成功"></el-option>
          <el-option value="PART_SUCCESS" label="部分还款成功"></el-option>
          <el-option value="FAILURE" label="还款失败"></el-option>
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button size="small" style="margin-left: 15px;" @click="refresh" data-btn-id="256">搜索</el-button>
        <el-button size="small" class="bgf" @click="reset" data-btn-id="257">重置</el-button>
      </el-form-item>
    </el-form>
    <data-box
      v-if="tenantCode !== 'zxxj'"
      :data="list"
      :height="300"
      @onPageChange="refresh"
      :page="pageService"
      :rowKey="'repayApplyNo'"
      :hiddenIndex="true"
      @expandChange="expandChange"
      :lazy="true"
      @load="refreshChild"
      :expandRowKeyslist='expandRowKeyslist'
      ref="table-box"
    >
      <template slot="columns">
        <el-table-column type="expand">
          <template slot-scope="prop">
            <data-box :data="prop.row.listChild" :page="pageServiceChild" @onPageChange="refreshChild" :hiddenIndex="true" :rowKey="'serialNo'">
              <template slot="columns">
                <el-table-column prop="deductAmount" label="总金额" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
                </el-table-column>
                <el-table-column prop="realDeductAmount" label="成功金额" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
                </el-table-column>
<!--                <el-table-column prop="assetBank" label="账单号" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>-->
<!--                </el-table-column>-->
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
<!--                <el-table-column prop="assetBank" label="放款机构" :min-width="$helper.getColumnWidth(3.5)" show-overflow-tooltip>-->
<!--                </el-table-column>-->
<!--                <el-table-column prop="incomSerialNo" label="第三方支付流水号" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>-->
<!--                </el-table-column>-->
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
    <data-box v-else :data="list" :height="300" @onPageChange="refresh" :page="pageService" :hiddenIndex="true" :lazy="true">
      <template slot="columns">
        <el-table-column label="还款时间" prop="createAt" align="center" show-overflow-tooltip :min-width="$helper.getColumnWidth(4)"></el-table-column>
        <el-table-column label="订单号" prop="loanNo" align="center" show-overflow-tooltip></el-table-column>
        <el-table-column label="还款总金额" prop="repayAmount" align="center"></el-table-column>
        <el-table-column label="还款成功金额" prop="repaySuccessAmount" show-overflow-tooltip></el-table-column>
        <el-table-column label="还款失败金额" prop="repayFailureAmount" align="center" show-overflow-tooltip></el-table-column>
        <el-table-column label="还款状态" prop="repayStatus" align="center" show-overflow-tooltip></el-table-column>
        <el-table-column label="还款途径(方式)" prop="repayWay" align="center"></el-table-column>
        <el-table-column label="失败原因" prop="failDesc" align="center" show-overflow-tooltip></el-table-column>
        <el-table-column label="扣款通道" prop="deductChannel" align="center" show-overflow-tooltip></el-table-column>
        <el-table-column label="还款卡银行" prop="bankName" align="center" show-overflow-tooltip></el-table-column>
        <el-table-column label="还款卡卡号" prop="cardNo" align="center" show-overflow-tooltip></el-table-column>
        <el-table-column label="流水号" prop="repayApplyNo" align="center" show-overflow-tooltip></el-table-column>
      </template>
    </data-box>
  </div>
</template>
<script lang="ts">
import Vue from 'vue';
import Component from 'vue-class-component';
import { Dependencies } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { TelCaseManageService } from "~/services/domain-service/tel-case-manage.service";
import {namespace, State} from "vuex-class";
import {Emit, Prop} from "vue-property-decorator";

const CollectionWorkbenchStore = namespace('collection-workbench');
@Component({
  components: {}
})
export default class PaymentTransactionTab extends Vue {
  @Dependencies(TelCaseManageService) private telCaseManageService: TelCaseManageService;
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(PageService) private pageServiceChild: PageService;
  @State private userData: any;
  @CollectionWorkbenchStore.State private caseInfo;
  @Prop({ default: '' }) private uid;

  private list: any[] = []
  private expandRowKeyslist: any = []
  private pageIndex: any = 1;
  private pageSize: any = 10;
  private model: { date?: string[]; repayStatusList?: [] } = {
    date: [],
    repayStatusList: [],
  };
  private repayApplyNo = '';

  @Emit('searchDate') private emitDate() {
    return this.model
  }

  private get tenantCode() {
    return this.userData?.selectTenant?.tenantCode
  }

  private get getUid() {
    return this.caseInfo.uid || this.uid
  }

  private refresh() {
    const params = {
      ...this.model,
      // uid: '76394e12-35a4-485c-bacf-d98ec374658a',
      uid: this.caseInfo.uid || this.uid,
      pageNum: this.pageService.pageIndex,
      pageSize: this.pageService.pageSize,
      timeEnd: this.$filter.dateRanageFormat(this.model.date).end,
      timeStart: this.$filter.dateRanageFormat(this.model.date).start
    }
    delete params.date
    this.telCaseManageService.queryRepayApply(params).subscribe(val => {
      if (val && this.tenantCode !== 'zxxj' && Object.prototype.toString.call(val.repayApplyVoList) === "[object Array]") {
        val.repayApplyVoList.forEach(item => {
          item.listChild = [];
        })
      }
      this.list = val.repayApplyVoList || [];
      this.pageService.total = val.recordCount;
    });
  }
  private refreshChild(obj) {
    if(obj?.row?.repayApplyNo) {
      this.repayApplyNo = obj.row.repayApplyNo;
    }

    this.telCaseManageService.queryDeductBill({
      repayApplyNo: this.repayApplyNo,
      pageNum: this.pageServiceChild.pageIndex - 1,
      pageSize: this.pageServiceChild.pageSize,
    }).subscribe(res => {
      const idx = this.list.findIndex(item => item.repayApplyNo === this.repayApplyNo);
      if(this.list[idx]) {
        this.list[idx].listChild = res.repayApplyVoList;
      }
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
    this.defaultDate();
    this.refresh();
  }

  private reset() {
    if (this.tenantCode === 'zxxj') {
      this.defaultDate();
      return;
    }
    this.model = {
      date: [],
      repayStatusList: []
    }
  }

  /**
   * 中信设置默认时间为一年内
   */
  private defaultDate() {
    if (this.tenantCode === 'zxxj') {
      const date = new Date();
      date.setFullYear(date.getFullYear() - 1);
      const startTime = date.toLocaleDateString().replace(/\//g, '-') + ' 00:00:00';
      const endTime = new Date().toLocaleDateString().replace(/\//g, '-') + ' 23:59:59';
      this.model.date = [startTime, endTime];
    }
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
/deep/.el-table--scrollable-x .el-table__body-wrapper {
  overflow-y: auto;
}
</style>
