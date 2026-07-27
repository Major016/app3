<template>
  <!-- 协催管理-反欺诈调查案件-页面 -->
  <section class="page assist-visit-wait-distribution">
    <data-form :model="searchModel" @handleResetForm="handleResetForm" @onSearch="refreshData">
      <template slot="inputs">
        <el-form-item label="订单编号" prop="caseNumber">
          <el-input v-model="searchModel.caseNumber"></el-input>
        </el-form-item>
        <el-form-item label="客户姓名" prop="personalName">
          <el-input v-model="searchModel.personalName"></el-input>
        </el-form-item>
        <el-form-item label="手机号" prop="mobileNo">
          <el-input v-model="searchModel.mobileNo"></el-input>
        </el-form-item>
        <el-form-item label="身份证号" prop="idCard">
          <el-input v-model="searchModel.idCard"></el-input>
        </el-form-item>
        <el-form-item label="外访地区" prop="areaId">
          <el-input v-model="searchModel.areaId"></el-input>
          <!-- <el-cascader v-model="searchModel.areaId" :options="$city.getCityData()" change-on-select
          clearable></el-cascader>-->
        </el-form-item>
        <el-form-item label="欠款金额" prop="overdueAmount">
          <number-range :isInteger="true" v-model="searchModel.overdueAmount"></number-range>
        </el-form-item>
        <el-form-item label="逾期期数" prop="overduePeriod">
          <el-select clearable placeholder="请选择" v-model="searchModel.overduePeriod">
            <el-option :key="index" :label="name" :value="code.replace(/M|\+/, '')" v-for="{index,name,code} in $dict.getDictData('OverduePeriodStatus')"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="逾期天数" prop="overdueDays">
          <number-range :isInteger="true" v-model="searchModel.overdueDays"></number-range>
        </el-form-item>
        <el-form-item label="产品类型" prop="productCategory">
          <el-input v-model="searchModel.productCategory"></el-input>
        </el-form-item>
        <el-form-item label="产品名称" prop="productName">
          <el-input v-model="searchModel.productName"></el-input>
        </el-form-item>
        <!-- <el-form-item label="顾客类型" prop="customerCategory">
          <el-select v-model="searchModel.customerCategory" placeholder="请选择" clearable>
            <el-option v-for="{index,name,code} in $dict.getDictData('CustomerCategory')" :key="index" :label="name"
                       :value="code"></el-option>
          </el-select>
        </el-form-item>-->
        <el-form-item label="调查结果" prop="surveyResults">
          <el-select clearable placeholder="请选择" v-model="searchModel.surveyResults">
            <el-option :key="index" :label="name" :value="code" v-for="{index,name,code} in $dict.getDictData('SurveyResults')"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="创建时间" prop="creatTime">
          <el-date-picker :editable="false" clearable placeholder="选择日期时间" type="daterange" v-model="searchModel.createTime"></el-date-picker>
        </el-form-item>
        <el-form-item label="案件标签" prop="labelName">
          <get-label-name :formModel="searchModel" v-model="searchModel.labelName"></get-label-name>
        </el-form-item>
      </template>
    </data-form>
    <data-box :data="dataSet" :page="pageService" :selectionList.sync="selectionList" @onPageChange="refreshData">
      <template slot="buttons">
        <el-button @click="manualDivision" v-auth="1515">重新分案</el-button>
      </template>
      <template slot="columns">
        <el-table-column :min-width="$helper.getOperateWidth(3)" label="操作">
          <template slot-scope="scope">
            <el-button @click="settingResult(scope.row)" type="text" v-if="scope.row.surveyResults !== 'Fraud'">设置调查结果</el-button>
            <el-button @click="caseRow = scope.row,dialog.records = true" type="text">查看调查历史</el-button>
          </template>
        </el-table-column>
        <el-table-column :min-width="$helper.getColumnWidth(6)" label="订单编号" show-overflow-tooltip>
          <template slot-scope="scope">
            <el-button @click="openExecutionPage(scope.row)" type="text">{{scope.row.caseNumber}}</el-button>
          </template>
        </el-table-column>
        <el-table-column :min-width="$helper.getColumnWidth(3)" label="客户姓名" prop="personalName" show-overflow-tooltip></el-table-column>
        <el-table-column :min-width="$helper.getColumnWidth(4)" label="手机号" prop="mobileNo" show-overflow-tooltip></el-table-column>
        <el-table-column :min-width="$helper.getColumnWidth(6)" label="身份证号" prop="idCard" show-overflow-tooltip></el-table-column>
        <!-- <el-table-column prop="addressDetail" label="外访详细地址" :min-width="$helper.getColumnWidth(6)" show-overflow-tooltip>
        </el-table-column>-->
        <el-table-column :min-width="$helper.getColumnWidth(4)" label="欠款金额(元)" prop="overdueAmount" show-overflow-tooltip></el-table-column>
        <el-table-column :formatter="row => $common.isNotValue(row.overduePeriod) ? '':`M${row.overduePeriod}`" :min-width="$helper.getColumnWidth(3)" label="逾期期数" prop="overduePeriod"></el-table-column>
        <el-table-column :min-width="$helper.getColumnWidth(3)" label="逾期天数" prop="overdueDays" show-overflow-tooltip></el-table-column>
        <el-table-column :min-width="$helper.getColumnWidth(3)" label="产品类型" prop="productCategory" show-overflow-tooltip></el-table-column>
        <el-table-column :min-width="$helper.getColumnWidth(3)" label="产品名称" prop="productName" show-overflow-tooltip></el-table-column>
        <!-- <el-table-column prop="customerCategory" label="顾客类型"
                         :formatter="(row) => $filter.dictConvert(row.customerCategory,'CustomerCategory')"
                         :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
        </el-table-column>-->
        <el-table-column :min-width="$helper.getColumnWidth(5)" label="反欺诈调查员" prop="assistCollectorName" show-overflow-tooltip></el-table-column>
        <el-table-column :min-width="$helper.getColumnWidth(5)" label="电催/外访催收员" prop="currentCollectorName" show-overflow-tooltip></el-table-column>
        <el-table-column :formatter="(row) => $filter.dateTimeFormat(row.createTime)" :min-width="$helper.getColumnWidth(4)" label="案件创建时间" prop="createTime" show-overflow-tooltip></el-table-column>
        <el-table-column :formatter="row => $filter.dictConvert(row.surveyResults, 'SurveyResults')" :min-width="$helper.getColumnWidth(4)" label="调查结果" prop="surveyResults" show-overflow-tooltip></el-table-column>
        <el-table-column :min-width="$helper.getColumnWidth(10)" label="案件标签" prop="labelName"></el-table-column>
      </template>
    </data-box>

    <el-dialog :close-on-click-modal="false" :close-on-press-escape="false" :show-close="false" :visible.sync="dialog.ManualDivision" title="重新分案" width="800px" @open="$nextTick(()=>$refs['user-case-allot'].refreshDept())">
      <case-allot :fromChannel="caseChannel" @close="dialog.ManualDivision=false" @refreshList="refreshData" again ref="user-case-allot"></case-allot>
    </el-dialog>
    <el-dialog :close-on-click-modal="false" :close-on-press-escape="false" :visible.sync="dialog.settingResult" title="设置调查结果" width="800px">
      <anti-fraud-result :caseRow="caseRow" @close="caseRow = {},dialog.settingResult=false" @refreshList="refreshData"></anti-fraud-result>
    </el-dialog>
    <el-dialog :close-on-click-modal="false" :close-on-press-escape="false" :show-close="false" :visible.sync="dialog.records" title="调查历史" width="800px">
      <survey-records :assistId="caseRow.id" @close="caseRow = {},dialog.records=false"></survey-records>
    </el-dialog>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies, Layout, Auth } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { SortService } from "~/utils/sort.service";

import UserCaseAllot from "~/components/distribution-common/user-case-allot.vue";
import NumberRange from "~/components/common/number-range.vue";
import { CaseAssistAntiFraudSurveyCaseService } from "~/services/domain-service/case-assist-anti-fraud-survey-case.service.ts";
import AntiFraudResult from "~/components/assist-manage/anti-fraud-result.vue";
import SurveyRecords from "~/components/assist-manage/survey-records.vue";
import { CASE_CHANNEL, MENU_CHANNEL } from "~/config/enum.config";
import { Getter, namespace } from "vuex-class";
import GetLabelName from "~/components/labeling-strategy/get-label-name.vue";

const AllotModule = namespace("case-allot");

@Auth(1506)
@Layout("workspace")
@Component({
  components: {
    GetLabelName,
    UserCaseAllot,
    NumberRange,
    AntiFraudResult,
    SurveyRecords
  }
})
export default class AssistCisitWaitDistribution extends Vue {
  @Dependencies(PageService)
  private pageService: PageService;
  @Dependencies(SortService)
  private sortService: SortService;
  @Dependencies(CaseAssistAntiFraudSurveyCaseService)
  private caseAssistAntiFraudSurveyCaseService: CaseAssistAntiFraudSurveyCaseService;

  @AllotModule.Mutation private updateCaseIds;
  @AllotModule.Mutation private updateExtData;

  // @Getter
  // private cheatDepartmentData;
  private collectionType = "CHEAT_SURVEY";
  private caseChannel = CASE_CHANNEL.fraud;
  private searchModel: any = {
    areaId: "",
    addressDetail: "",
    overdueDays: {
      max: "",
      min: ""
    },
    overdueAmount: {
      max: "",
      min: ""
    },
    customerCategory: "",
    turnSource: "",
    overduePeriod: "",
    productCategory: "",
    createTime: [],
    productName: "",
    surveyResults: "",
    labelName: []
  };
  private dataSet: any[] = [];
  private selectionList: any[] = [];
  private dialog: any = {
    ManualDivision: false,
    settingResult: false,
    records: false
  };
  private caseRow: any = {};

  private created() {
    this.refreshData();
  }

  private refreshData() {
    this.caseAssistAntiFraudSurveyCaseService
      .queryAntiFraudCaseList(
        this.searchModel,
        this.pageService,
        this.sortService
      )
      .subscribe(data => {
        this.dataSet = data;
        this.selectionList = [];
      });
  }

  /**
   * 手动分案
   */
  private manualDivision() {
    if (this.selectionList.length === 0) {
      this.$message.info("请选择要分配的案件");
      return;
    }
    this.updateCaseIds(this.selectionList.map(v => v.caseId));
    const caseAssistIds = this.selectionList.map(v => v.id);
    this.updateExtData({ caseAssistIds });
    this.dialog.ManualDivision = true;
  }

  /**
   * 需要手动重置的表单项
   */
  private handleResetForm() {
    this.searchModel.createTime = { start: "", end: "" };
    this.searchModel.overdueAmount = { max: "", min: "" };
    this.searchModel.overdueDays = { max: "", min: "" };
  }

  /***
   * 设置调查结果
   */
  private settingResult(row) {
    this.dialog.settingResult = true;
    this.caseRow = row;
  }

  /**
   * 进入查看执行页
   */
  private openExecutionPage(row) {
    this.$router.openCaseDetail(row.caseId, {
      menuChannel: MENU_CHANNEL.Fraudulent,
      hiddenCaseList: true,
      hiddenAction: true
    });
  }
}
</script>

<style lang="less">
</style>
