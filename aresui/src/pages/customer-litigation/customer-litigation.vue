<template>
  <!-- 客诉管理 -->
  <section class="page undistributed-case wit">
    <data-form
      :model="importModel"
      @onSearch="refreshData"
      :page="pageService"
      :rules="undistributedRule"
      @handleResetForm="follFeedback"
    >
      <template slot="inputs">
        <el-form-item label="客户号" prop="personalNo">
          <el-input v-model="importModel.personalNo" :maxlength="13"></el-input>
        </el-form-item>
        <el-form-item label="客户姓名" prop="eliminateType">
          <el-input v-model="importModel.eliminateType" :maxlength="13"></el-input>
        </el-form-item>
        <el-form-item label="投诉人类型" prop="eliminateChannel">
          <el-select
            v-model="importModel.eliminateChannel"
            placeholder="请选择"
            clearable
          >
            <el-option
              v-for="{ index, name, code } in $dict.getDictData(
                'EliminateStrategyType'
              )"
              :key="index"
              :label="name"
              :value="code"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="联系电话" prop="idCard">
          <el-input v-model="importModel.idCard" :maxlength="13"></el-input>
        </el-form-item>
        <el-form-item label="投诉来源" prop="eliminateChannel">
          <el-select
            v-model="importModel.eliminateChannel"
            placeholder="请选择"
            clearable
          >
            <el-option
              v-for="{ index, name, code } in $dict.getDictData(
                'EliminateStrategyType'
              )"
              :key="index"
              :label="name"
              :value="code"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="投诉类型" prop="eliminateChannel">
          <el-select
            v-model="importModel.eliminateChannel"
            placeholder="请选择"
            clearable
          >
            <el-option
              v-for="{ index, name, code } in $dict.getDictData(
                'EliminateStrategyType'
              )"
              :key="index"
              :label="name"
              :value="code"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="创建时间" prop="payDate">
          <el-date-picker
            v-model="importModel.payDate"
            type="daterange"
            value-format="yyyy-MM-dd"
            placeholder="选择日期"
          >
          </el-date-picker>
        </el-form-item>
        <el-form-item label="投诉人姓名" prop="idCard">
          <el-input v-model="importModel.idCard" :maxlength="13"></el-input>
        </el-form-item>
        <el-form-item label="处理状态" prop="eliminateChannel">
          <el-select
            v-model="importModel.eliminateChannel"
            placeholder="请选择"
            clearable
          >
            <el-option
              v-for="{ index, name, code } in $dict.getDictData(
                'EliminateStrategyType'
              )"
              :key="index"
              :label="name"
              :value="code"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="最近处理人代号" prop="idCard">
          <el-input v-model="importModel.idCard" :maxlength="13"></el-input>
        </el-form-item>
        <el-form-item label="最近处理时间" prop="payDate">
          <el-date-picker
            v-model="importModel.payDate"
            type="daterange"
            value-format="yyyy-MM-dd"
            placeholder="选择日期"
          >
          </el-date-picker>
        </el-form-item>
        <el-form-item label="登记流水号" prop="idCard">
          <el-input v-model="importModel.idCard" :maxlength="13"></el-input>
        </el-form-item>
        <el-form-item label="投诉模块" prop="eliminateChannel">
          <el-select
            v-model="importModel.eliminateChannel"
            placeholder="请选择"
            clearable
          >
            <el-option
              v-for="{ index, name, code } in $dict.getDictData(
                'EliminateStrategyType'
              )"
              :key="index"
              :label="name"
              :value="code"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="投诉人员代号" prop="idCard">
          <el-input v-model="importModel.idCard" :maxlength="13"></el-input>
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
      <template slot="buttons">
        <el-button @click="getDetail('add')">登记客诉</el-button>
      </template>
      <template slot="columns">
        <el-table-column
          prop="caseNumber"
          label="登记流水号"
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
          prop="eliminateType"
          label="客户姓名"
          :min-width="$helper.getColumnWidth(3)"
        >
        </el-table-column>
        <el-table-column
          prop="idCard"
          label="投诉人类型"
          :min-width="$helper.getColumnWidth(6)"
        >
        </el-table-column>
        <el-table-column
          prop="mobileNo"
          label="投诉人姓名"
          :min-width="$helper.getColumnWidth(4)"
        >
        </el-table-column>
        <el-table-column
          prop="productNo"
          label="联系电话"
          :min-width="$helper.getColumnWidth(5)"
        >
        </el-table-column>
        <el-table-column
          prop="overduePeriod"
          label="投诉来源"
          :min-width="$helper.getColumnWidth(4)"
        >
        </el-table-column>
        <el-table-column
          prop="overdueDays"
          label="投诉类型"
          :min-width="$helper.getColumnWidth(4)"
        >
        </el-table-column>
        <el-table-column
          prop="caseMoney"
          label="投诉模块"
          :min-width="$helper.getColumnWidth(4)"
        >
        </el-table-column>
        <el-table-column
          prop="overdueAmount"
          label="投诉人员代号"
          :min-width="$helper.getColumnWidth(4)"
        >
        </el-table-column>
        <el-table-column
          prop="reasonCode"
          label="创建时间"
          :min-width="$helper.getColumnWidth(3)"
        >
        </el-table-column>
        <el-table-column
          prop="queueCode"
          label="创建人代号"
          :min-width="$helper.getColumnWidth(6)"
        >
        </el-table-column>
        <el-table-column
          prop="eliminateChannel"
          label="处理状态"
          :min-width="$helper.getColumnWidth(4)"
        >
        </el-table-column>
        <el-table-column
          prop="strategyNo"
          label="最近处理人代号"
          :min-width="$helper.getColumnWidth(3)"
        >
        </el-table-column>
        <el-table-column
          prop="payDate"
          label="最近处理时间"
          :formatter="row => $filter.dateFormat(row.payDate)"
          :min-width="$helper.getColumnWidth(3)"
        >
        </el-table-column>
      </template>
    </data-box>

    <!--新增队列弹出框-->
    <el-dialog
      :title="dialog.title1"
      :center="true"
      :visible.sync="dialog.add"
      width="800px"
      @open="$nextTick(() => $refs['add-customer'].reset())"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
    >
      <add-customer-litigation
        @close="dialog.add = false"
        @refreshList="refreshData"
        ref="add-customer"
      ></add-customer-litigation>
    </el-dialog>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies, Layout, Auth } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { namespace, State } from "vuex-class";
// import { CaseInfoService } from "../../services/domain-service/case-info.service";
import { SynthesizeQueryService } from "../../services/domain-service/synthesize-query.service";
import { CASE_CHANNEL, MENU_CHANNEL } from "~/config/enum.config";
import AddCustomerLitigation from "~/components/customer-litigation/add-customer-litigation.vue";

@Auth(2412)
@Layout("workspace")
@Component({
  components: {
    AddCustomerLitigation
  }
})
export default class CustomerLitigation extends Vue {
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
    add: false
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
  /**
   * 获取待分配案件
   */
  public refreshData() {
    this.SynthesizeQueryService.queryEliminateCaseList(this.importModel,this.pageService).subscribe(res => {
      this.importDataSet = res;
      this.selectionList = [];
    })
  }

  private mounted() {
    this.refreshData();
  }

  private getDetail(){
      this.dialog.add = true
      this.dialog.title1 = "登记投诉"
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
