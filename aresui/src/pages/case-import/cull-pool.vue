<template>
  <!-- 剔除案件池 -->
  <section class="page undistributed-case wit">
    <data-form
      :model="importModel"
      @onSearch="refreshData"
      :page="pageService"
      :rules="undistributedRule"
      @handleResetForm="follFeedback"
    >
      <template slot="inputs">
        <el-form-item label="账户号" prop="caseNumber">
          <el-input v-model="importModel.caseNumber" :maxlength="13"></el-input>
        </el-form-item>
        <el-form-item label="客户号" prop="personalNo">
          <el-input v-model="importModel.personalNo" :maxlength="13"></el-input>
        </el-form-item>
        <el-form-item label="客户姓名" prop="personalName">
          <el-input v-model="importModel.personalName" :maxlength="13"></el-input>
        </el-form-item>
        <el-form-item label="证件号" prop="idCard">
          <el-input v-model="importModel.idCard" :maxlength="13"></el-input>
        </el-form-item>
        <el-form-item label="账户总金额" prop="caseMoney">
          <el-input v-model="importModel.caseMoney" :maxlength="13"></el-input>
        </el-form-item>
        <el-form-item label="账户逾期总金额" prop="overdueAmount">
          <number-range v-model="importModel.overdueAmount" :maxlength="13"></number-range>
        </el-form-item>
        <el-form-item label="逾期期数" prop="overduePeriod">
          <number-range v-model="importModel.overduePeriod" :maxlength="13"></number-range>
        </el-form-item>
        <el-form-item label="逾期天数" prop="overdueDays">
          <number-range v-model="importModel.overdueDays" :maxlength="13"></number-range>
        </el-form-item>
        <el-form-item label="还款日" prop="payDate">
          <el-date-picker
            v-model="importModel.payDate"
            type="daterange"
            value-format="yyyy-MM-dd"
            placeholder="选择日期"
          >
          </el-date-picker>
        </el-form-item>
        <el-form-item label="账单日" prop="billDate">
          <el-date-picker
            v-model="importModel.billDate"
            type="daterange"
            value-format="yyyy-MM-dd"
            placeholder="选择日期"
          >
          </el-date-picker>
        </el-form-item>
        <el-form-item label="手机号" prop="mobileNo">
          <el-input v-model="importModel.mobileNo" :maxlength="13"></el-input>
        </el-form-item>
        <el-form-item label="产品编号" prop="productNo">
          <el-input v-model="importModel.productNo" :maxlength="13"></el-input>
        </el-form-item>
        <!-- 剔除渠道 eliminateChannel -->
        <el-form-item label="剔除渠道" prop="eliminateChannel">
          <el-select
            v-model="importModel.eliminateChannel"
            placeholder="请选择"
            clearable
          >
            <el-option
              v-for="{ index, name, code } in $dict.getDictData(
                'ChannelType'
              )"
              :key="index"
              :label="name"
              :value="code"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="策略代码" prop="carNo">
          <el-input v-model="importModel.carNo"></el-input>
        </el-form-item>
        <el-form-item label="生效时间" prop="effectiveDate">
          <el-date-picker
            v-model="importModel.effectiveDate"
            type="daterange"
            value-format="yyyy-MM-dd"
            placeholder="选择日期"
          >
          </el-date-picker>
        </el-form-item>
        <el-form-item label="失效时间" prop="expirationDate">
          <el-date-picker
            v-model="importModel.expirationDate"
            type="daterange"
            value-format="yyyy-MM-dd"
            placeholder="选择日期"
          >
          </el-date-picker>
        </el-form-item>
        <el-form-item label="AT" prop="AT">
          <number-range v-model="importModel.AT"></number-range>
        </el-form-item>
        <el-form-item label="CT" prop="CT">
          <number-range v-model="importModel.CT"></number-range>
        </el-form-item>
        <el-form-item label="队列代码" prop="queueCode">
          <el-input v-model="importModel.queueCode"></el-input>
        </el-form-item>
        <el-form-item label="入催原因码" prop="reasonCode">
          <el-select
            v-model="importModel.reasonCode"
            placeholder="请选择"
            clearable
          >
            <el-option
              v-for="{ index, name, code } in $dict.getDictData(
                'ReasonCode'
              )"
              :key="index"
              :label="name"
              :value="code"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="剔除类型" prop="eliminateType">
          <el-select
            v-model="importModel.eliminateType"
            placeholder="请选择"
            clearable
          >
            <el-option
              v-for="{ index, name, code } in $dict.getDictData(
                'EliminateType'
              )"
              :key="index"
              :label="name"
              :value="code"
            ></el-option>
          </el-select>
        </el-form-item>
      </template>
    </data-form>
    <!-- <data-box
      :data="importDataSet"
      :selectionList.sync="selectionList"
      @onPageChange="refreshData"
      :page="pageService"
    > -->
    <data-box
      :data="importDataSet"
      @onPageChange="refreshData"
      :page="pageService"
    >
      <template slot="columns">
        <el-table-column
          prop="caseNumber"
          label="账户号"
          :min-width="$helper.getColumnWidth(6)"
        >
          <template slot-scope="scope">
            <a type="text" @click="openExecutionPage(scope.row)">{{
              scope.row.caseNumber
            }}</a>
          </template>
        </el-table-column>
        <el-table-column
          prop="personalNo"
          label="客户号"
          :min-width="$helper.getColumnWidth(6)"
        >
        </el-table-column>
        <el-table-column
          prop="personalName"
          label="客户姓名"
          :min-width="$helper.getColumnWidth(3)"
        >
        </el-table-column>
        <el-table-column
          prop="idCard"
          label="证件号"
          :min-width="$helper.getColumnWidth(6)"
        >
        </el-table-column>
        <el-table-column
          prop="mobileNo"
          label="手机号"
          :min-width="$helper.getColumnWidth(4)"
        >
        </el-table-column>
        <el-table-column
          prop="productNo"
          label="产品编号"
          :min-width="$helper.getColumnWidth(5)"
        >
        </el-table-column>
        <el-table-column
          prop="overduePeriod"
          label="逾期期数"
          :min-width="$helper.getColumnWidth(4)"
        >
        </el-table-column>
        <el-table-column
          prop="overdueDays"
          label="逾期天数"
          :min-width="$helper.getColumnWidth(4)"
        >
        </el-table-column>
        <el-table-column
          prop="caseMoney"
          label="账户总金额"
          :min-width="$helper.getColumnWidth(4)"
        >
        </el-table-column>
        <el-table-column
          prop="overdueAmount"
          label="账户逾期总金额"
          :min-width="$helper.getColumnWidth(4)"
        >
        </el-table-column>
        <el-table-column
          prop="reasonCode"
          label="入催原因码"
          :formatter="
            row => $filter.dictConvert(row.reasonCode, 'ReasonCode')
          "
          :min-width="$helper.getColumnWidth(3)"
        >
        </el-table-column>
        <el-table-column
          prop="queueCode"
          label="队列代码"
          :min-width="$helper.getColumnWidth(6)"
        >
        </el-table-column>
        <el-table-column
          prop="eliminateChannel"
          label="剔除渠道"
          :formatter="
            row => $filter.dictConvert(row.eliminateChannel, 'ChannelType')
          "
          :min-width="$helper.getColumnWidth(4)"
        >
        </el-table-column>
        <el-table-column
          prop="eliminateType"
          label="剔除类型"
          :formatter="
            row => $filter.dictConvert(row.eliminateType, 'EliminateType')
          "
          :min-width="$helper.getColumnWidth(4)"
        >
        </el-table-column>
        <el-table-column
          prop="strategyNo"
          label="策略代码"
          :min-width="$helper.getColumnWidth(3)"
        >
        </el-table-column>
        <el-table-column
          prop="payDate"
          label="还款日"
          :formatter="row => $filter.dateFormat(row.payDate)"
          :min-width="$helper.getColumnWidth(3)"
        >
        </el-table-column>
        <el-table-column
          prop="billDate"
          label="账单日"
          :formatter="row => $filter.dateFormat(row.billDate)"
          :min-width="$helper.getColumnWidth(4)"
        >
        </el-table-column>
        <el-table-column
          prop="effectiveDate"
          label="生效时间"
          :formatter="row => $filter.dateFormat(row.effectiveDate)"
          :min-width="$helper.getColumnWidth(4)"
        >
        </el-table-column>
        <el-table-column
          prop="expirationDate"
          label="失效时间"
          :formatter="row => $filter.dateFormat(row.expirationDate)"
          :min-width="$helper.getColumnWidth(4)"
        >
        </el-table-column>
      </template>
    </data-box>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies, Layout, Auth } from "~/core/decorator";
import NumberRange from "~/components/common/number-range.vue";
import { PageService } from "~/utils/page.service";
import { namespace, State } from "vuex-class";
// import { CaseInfoService } from "../../services/domain-service/case-info.service";
import { SynthesizeQueryService } from "../../services/domain-service/synthesize-query.service";
import { CASE_CHANNEL, MENU_CHANNEL } from "~/config/enum.config";

@Auth(120)
@Layout("workspace")
@Component({
  components: {
    NumberRange
  }
})
export default class CullPool extends Vue {
  @State
  public principalList: any;
  @Dependencies(PageService)
  private pageService: PageService;
  // @Dependencies(CaseInfoService)
  // private CaseInfoService: CaseInfoService;
  @Dependencies(SynthesizeQueryService)
  private SynthesizeQueryService: SynthesizeQueryService;
  private importModel: any = {
    caseNumber: "",
    personalNo: "",
    eliminateType: "",
    idCard: "",
    caseMoney: "",
    overdueAmount: { min: "", max: "" },
    overduePeriod: { min: "", max: "" },
    overdueDays: { min: "", max: "" },
    payDate: [],
    billDate: [],
    mobileNo: "",
    productNo: "",
    eliminateChannel: "",
    carNo: "",
    effectiveDate: [],
    expirationDate: [],
    AT: { min: "", max: "" },
    CT: { min: "", max: "" },
    queueCode: "",
    reasonCode: "",
    StrategyEliminateType: "",
  };
  private dialog: any = {
    manual: false
  };

  // 表单验证规则
  private undistributedRule = {
    mobileNo: [
      {
        validator: this.$validator.phoneNumber,
        trigger: "blur"
      }
    ]
  };

  private importDataSet: any = [];
  private selectionList: any[] = [];
  private caseDetail: any = {};

  private paramsHandler() {
    const params = { ...this.importModel };
    params.overdueAmountMax = this.importModel.overdueAmount.max;
    params.overdueAmountMin = this.importModel.overdueAmount.min;
    params.overduePeriodMax = this.importModel.overduePeriod.max;
    params.overduePeriodMin = this.importModel.overduePeriod.min;
    params.overdueDaysMax = this.importModel.overdueDays.max;
    params.overdueDaysMin = this.importModel.overdueDays.min;
    params.AT = this.importModel.AT.max;
    params.at = this.importModel.AT.min;
    params.CT = this.importModel.CT.max;
    params.ct = this.importModel.CT.min;
    return params;
  }

  /**
   * 获取待分配案件
   */
  private refreshData() {
    const request: any = {
      ...this.paramsHandler()
    };
    this.SynthesizeQueryService.queryEliminateCaseList(request,this.pageService).subscribe(res => {
      this.importDataSet = res;
      this.selectionList = [];
    })
  }

  private mounted() {
    this.refreshData();
  }

  /**
   * 手动分案
   */
  private manualDistruibute() {
    // if (this.selectionList.length === 0) {
    // this.$message("请选择要分配的案件");
    this.dialog.manual = true;
    // } else {
    //     this.dialog.manual = true;
    // }
  }

  /**
   * 重置numberRange
   */
  private follFeedback() {
    this.importModel.amountRange = { min: "", max: "" };
    this.importModel.dayRange = { min: "", max: "" };
    this.importModel.rateRange = { min: "", max: "" };
  }

  /**
   * 进入查看执行页
   */
  private openExecutionPage(row) {
    this.$router.openCaseDetail(row.id, {
      menuChannel: MENU_CHANNEL.Case_await,
      hiddenAction: false,
      hiddenRemark: true
    });
  }
  /**
   * 导出案件
   */
  private exportCaseInfo() {
    const ids = this.selectionList.map(v => v.id);
    const request: any = {
      ...this.importModel,
      caseIds: ids
    };
    // this.CaseInfoService.distributeCaseInfosExport(request).subscribe(data =>
    //   this.$common.downloadFile(data.url)
    // );
  }

  /**
   * 导出催记
   */
  private exportFollowup() {
    const ids = this.selectionList.map(v => v.id);
    const request: any = {
      ...this.importModel,
      caseIds: ids
    };
    // this.CaseInfoService.distributeCaseInfosExportFollow(request).subscribe(data => this.$common.downloadFile(data.url)
    // );
  }
}
</script>

<style lang="less">
.wit .el-form-item > label {
  width: 100px !important;
}
</style>
