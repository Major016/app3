<template>
  <!--回款报表-->
  <section class="page repayment-report">
    <data-form :model="searchModel" @onSearch="refreshData" @handleResetForm="handleResetForm">
      <template slot="inputs">
        <el-form-item label="订单号" prop="caseNumber">
          <el-input v-model="searchModel.caseNumber"></el-input>
        </el-form-item>
        <el-form-item label="批次号" prop="batchNumber">
          <el-input v-model="searchModel.batchNumber"></el-input>
        </el-form-item>
        <el-form-item label="委托方" prop="principalId">
          <el-select v-model="searchModel.principalId" placeholder="请选择" clearable>
            <el-option v-for="{index,name,id} in principalList.content" :key="index" :label="name" :value="id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="机构" prop="deptId">
          <select-department v-model="searchModel.deptId" @on-select-change="(id, code) => departemntChange(id, code)"></select-department>
        </el-form-item>
        <el-form-item label="催收员" prop="collectorId">
          <el-select placeholder="请选择" v-model="searchModel.collectorId" clearable>
            <el-option v-for="{id,realName} in userSet" :key="id" :label="realName" :value="id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="催收总金额" prop="overdueAmount">
          <number-range v-model="searchModel.overdueAmount"></number-range>
        </el-form-item>
        <el-form-item label="逾期阶段" prop="overduePeriod">
          <el-select clearable placeholder="请选择" v-model="searchModel.overduePeriod">
            <el-option :key="index" :label="name" :value="code.replace('N', '')" v-for="{index,name,code} in $dict.getDictData('OverduePeriodStatus')"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="收款方式" prop="paymentType">
          <el-select clearable placeholder="请选择" v-model="searchModel.paymentType">
            <el-option :key="index" :label="name" :value="code" v-for="{index,name,code} in $dict.getDictData('PaymentType')"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="回款日期" prop="entryTime">
          <el-date-picker type="daterange" :editable="false" v-model="searchModel.entryTime" placeholder="选择日期时间" clearable></el-date-picker>
        </el-form-item>
        <el-form-item label="回款金额" prop="repayAmount">
          <number-range v-model="searchModel.repayAmount"></number-range>
        </el-form-item>
        <el-form-item label="确认时间" prop="manualConfirmDate">
          <el-date-picker type="datetimerange" :editable="false" v-model="searchModel.manualConfirmDate" placeholder="选择日期时间" clearable></el-date-picker>
        </el-form-item>
      </template>
    </data-form>
    <data-box :data="dataSet" @onPageChange="refreshData" :page="pageService">
      <template slot="buttons">
        <el-button @click="exportCaseInfo" v-auth="2106">导出</el-button>
      </template>
      <template slot="columns">
        <el-table-column prop="caseInfo.caseNumber" label="订单编号" :min-width="$helper.getColumnWidth(6)">
          <template slot-scope="scope">
            <el-button type="text" @click="openExecutionPage(scope.row)">{{scope.row.caseNumber}}</el-button>
          </template>
        </el-table-column>
        <el-table-column prop="batchNumber" label="批次号" :min-width="$helper.getColumnWidth(6)">
        </el-table-column>
        <el-table-column prop="principalName" label="委托方" :min-width="$helper.getColumnWidth(4)">
        </el-table-column>
        <el-table-column label="机构" prop="deptName" :min-width="$helper.getColumnWidth(4)">
        </el-table-column>
        <el-table-column prop="collectorRealName" label="催收员" :min-width="$helper.getColumnWidth(4)">
        </el-table-column>
        <el-table-column prop="overdueAmount" label="催收总金额" :min-width="$helper.getColumnWidth(4)" :formatter="(row) =>  $filter.toThousands(row.overdueAmount)">
        </el-table-column>
        <el-table-column prop="overdueStage" label="逾期阶段" :min-width="$helper.getColumnWidth(4)">
        </el-table-column>
        <el-table-column prop="paymentType" label="收款方式" :min-width="$helper.getColumnWidth(4)" :formatter="(row) => $filter.dictConvert(row.paymentType,'PaymentType')">
        </el-table-column>
        <el-table-column prop="entryTime" label="回款日期" :min-width="$helper.getColumnWidth(4)" :formatter="(row) =>  $filter.dateFormat(row.entryTime)">
        </el-table-column>
        <el-table-column prop="repayAmount" label="回款金额" :min-width="$helper.getColumnWidth(4)" :formatter="(row) =>  $filter.toThousands(row.repayAmount)">
        </el-table-column>
        <el-table-column prop="repaymentAcctname" label="回款账户" :min-width="$helper.getColumnWidth(4)">
        </el-table-column>
        <el-table-column prop="repaymentAcctno" label="回款账号" :min-width="$helper.getColumnWidth(4)">
        </el-table-column>
        <el-table-column prop="receiveAcctname" label="收款账户" :min-width="$helper.getColumnWidth(4)">
        </el-table-column>
        <el-table-column prop="receiveAcctno" label="收款账号" :min-width="$helper.getColumnWidth(4)">
        </el-table-column>
        <el-table-column prop="manualConfirmDate" label="确认时间" :min-width="$helper.getColumnWidth(4)" :formatter="(row) =>  $filter.dateTimeFormat(row.manualConfirmDate)">
        </el-table-column>
      </template>
    </data-box>
  </section>
</template>

<script lang="ts">
import Vue from 'vue';
import Component from 'vue-class-component';
import NumberRange from "~/components/common/number-range.vue";
import { Auth, Layout, Dependencies } from '~/core/decorator';
import DataForm from "~/components/common/data-form.vue"
import { ReportManageService } from "~/services/domain-service/report-manage.service";
import { UserService } from "~/services/management-service/user.service";
import SelectDepartment from "~/components/business-component/select-department.vue";
import { MENU_CHANNEL } from '../../config/enum.config';
import { State } from "vuex-class";
import { CaseRepaymentService } from "~/services/domain-service/case-repayment.service";
import { PageService } from '~/utils/page.service'


@Auth(2101)
@Layout('workspace')
@Component({
  components: {
    SelectDepartment,
    NumberRange
  }
})
export default class RepaymentReport extends Vue {
  @Dependencies(ReportManageService) private reportManageService: ReportManageService;
  @Dependencies(UserService) private userService: UserService;
  @Dependencies(CaseRepaymentService)
  private caseRepaymentService: CaseRepaymentService;
  @Dependencies(PageService)
  private pageService: PageService;
  @State private principalList: any;

  private searchModel: any = {
    deptId: "",
    paymentType: '',
    principalId: '',
    collectorId: '',
    userId: "",
    deptCode: "",
    entryTime: [],
    manualConfirmDate: [],
    overdueAmount: { min: '', max: '' },
    repayAmount: { min: '', max: '' }
  }
  private dataSet: any[] = [];
  private userSet: any[] = []

  private refreshData() {
    this.caseRepaymentService.getCaseRepaymentDetailReport(this.paramsHandler(), this.pageService)
      .subscribe(data => {
        this.dataSet = data
      })
  }

  private paramsHandler() {
    const params = { ...this.searchModel }
    params.manualConfirmDateMin = this.searchModel.manualConfirmDate && this.searchModel.manualConfirmDate.length ? this.$filter.dateTimeFormat(this.searchModel.manualConfirmDate[0]) : ''
    params.manualConfirmDateMax = this.searchModel.manualConfirmDate && this.searchModel.manualConfirmDate.length ? this.$filter.dateTimeFormat(this.searchModel.manualConfirmDate[1]) : ''
    params.entryTimeMin = this.$filter.dateRanageFormat(this.searchModel.entryTime).start
    params.entryTimeMax = this.$filter.dateRanageFormat(this.searchModel.entryTime).end
    params.overdueAmountMin = this.searchModel.overdueAmount.min
    params.overdueAmountMax = this.searchModel.overdueAmount.max
    params.repayAmountMin = this.searchModel.repayAmount.min
    params.repayAmountMax = this.searchModel.repayAmount.max

    delete params.manualConfirmDate
    delete params.entryTime
    delete params.overdueAmount
    delete params.repayAmount
    return params
  }


  private departemntChange(id, code) {
    this.searchModel.deptCode = code
    this.searchModel.userId = ''
    if (!code) {
      this.userSet = []
    } else {
      this.getAllUserByDeptCode(code)
    }
  }

  private getAllUserByDeptCode(deptCode: string) {
    this.userService.getAllUsersList({ deptCode }).subscribe(
      data => this.userSet = data
    )
  }

  private handleResetForm() {
    this.searchModel.deptCode = ''
    this.searchModel.overdueAmount = { min: '', max: '' }
    this.searchModel.overdueAmount = { min: '', max: "" }
  }

  private mounted() {
    this.refreshData()
  }

  private openExecutionPage(row) {
    this.$router.openCaseDetail(row.id, {
      menuChannel: MENU_CHANNEL.Repayment_report,
      hiddenAction: true,
      hiddenCaseList: true
    })
  }

  private exportCaseInfo() {
    if (!this.dataSet.length) return this.$message.warning('暂无数据无需导出！')
    this.caseRepaymentService.caseRepaymentDetaiReportExport(this.paramsHandler())
      .subscribe(data => {
        this.$common.downloadFile(data.url)
      })
  }

}
</script>

<style lang="less">
.page.repayment-report {
  .data-box {
    .el-table__row {
      &.total {
        font-weight: bold;
        font-size: 16px;
      }
    }
  }
}
</style>
