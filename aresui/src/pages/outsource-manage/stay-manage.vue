<template>
  <!--待分配案件管理-->
  <section class="page system-parameter-manage">
    <data-form :model="queryModel" @handleResetForm="follFeedback" @onSearch="refreshData" autoSearch>
      <!--输入区域-->
      <template slot="inputs">
        <el-form-item label="订单编号" prop="caseNumber">
          <el-input v-model="queryModel.caseNumber"></el-input>
        </el-form-item>
        <el-form-item label="客户姓名" prop="personalName">
          <el-input v-model="queryModel.personalName"></el-input>
        </el-form-item>
        <el-form-item label="手机号" prop="mobileNo">
          <el-input v-model="queryModel.mobileNo"></el-input>
        </el-form-item>
        <el-form-item label="身份证号" prop="idCard">
          <el-input v-model="queryModel.idCard"></el-input>
        </el-form-item>
        <!-- <el-form-item label="机构" prop="outSourceType">
          <el-select v-model="queryModel.outSourceType" placeholder="所有" clearable>
            <el-option v-for="{index,name,code} in $dict.getDictData('OutSourceType')" :key="index" :label="name"
                       :value="code"></el-option>
          </el-select>
        </el-form-item>-->
        <el-form-item label="地区" prop="area">
          <el-input v-model="queryModel.area"></el-input>
          <!-- <el-cascader v-model="queryModel.area" :options="$city.getCityData()" change-on-select
          clearable></el-cascader>-->
        </el-form-item>
        <!-- <el-form-item label="顾客类型" prop="customerCategory">
          <el-select v-model="queryModel.customerCategory" placeholder="所有" clearable>
            <el-option v-for="{index,name,code} in $dict.getDictData('CustomerCategory')" :key="index" :label="name"
                       :value="code"></el-option>
          </el-select>
        </el-form-item>-->
        <el-form-item label="案件金额" prop="caseMoney">
          <number-range :isInteger="true" v-model="queryModel.caseMoney"></number-range>
        </el-form-item>
        <el-form-item label="欠款金额" prop="outAmount">
          <number-range :isInteger="true" v-model="queryModel.outAmount"></number-range>
        </el-form-item>
        <el-form-item label="逾期期数" prop="overduePeriod">
          <el-select clearable placeholder="请选择" v-model="queryModel.overduePeriod">
            <el-option :key="index" :label="name" :value="code.replace(/M|\+/, '')" v-for="{index,name,code} in $dict.getDictData('OverduePeriodStatus')"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="逾期天数" prop="overdueDays">
          <number-range v-model="queryModel.overdueDays"></number-range>
        </el-form-item>
        <el-form-item label="产品类型" prop="productCategory">
          <el-input v-model="queryModel.productCategory"></el-input>
        </el-form-item>
        <el-form-item label="产品名称" prop="productName">
          <el-input v-model="queryModel.productName"></el-input>
        </el-form-item>
        <el-form-item label="案件流入时间" prop="followInTime">
          <el-date-picker :editable="false" clearable placeholder="选择日期时间" type="daterange" v-model="queryModel.followInTime"></el-date-picker>
        </el-form-item>
        <el-form-item label="案件标签" prop="labelName">
          <get-label-name :formModel="queryModel" v-model="queryModel.labelName"></get-label-name>
        </el-form-item>
      </template>
    </data-form>
    <data-box :data="stayDataList" :page="pageService" :selectionList.sync="selectionList" @onPageChange="refreshData">
      <template slot="buttons">
        <el-button @click="division" v-auth="1012">分案</el-button>
      </template>
      <template slot="columns">
        <!--数据列区域-->
        <el-table-column :min-width="$helper.getColumnWidth(6)" label="订单编号" prop="caseNumber">
          <template slot-scope="scope">
            <el-button @click="openExecutionPage(scope.row)" type="text">{{scope.row.caseNumber}}</el-button>
          </template>
        </el-table-column>
        <el-table-column :min-width="$helper.getColumnWidth(3)" label="客户姓名" prop="personalName"></el-table-column>
        <el-table-column :min-width="$helper.getColumnWidth(4)" label="手机号" prop="mobileNo"></el-table-column>
        <el-table-column :min-width="$helper.getColumnWidth(5)" label="身份证号" prop="idCard"></el-table-column>
        <el-table-column :min-width="$helper.getColumnWidth(4)" label="地区" prop="area" show-overflow-tooltip></el-table-column>
        <el-table-column :min-width="$helper.getColumnWidth(4)" label="案件金额(元)" prop="caseMoney"></el-table-column>
        <el-table-column :min-width="$helper.getColumnWidth(4)" label="欠款金额(元)" prop="overdueAmount"></el-table-column>
        <el-table-column :formatter="row => $common.isNotValue(row.overduePeriod) ? '':`M${row.overduePeriod}`" :min-width="$helper.getColumnWidth(3)" label="逾期期数" prop="overduePeriod"></el-table-column>
        <el-table-column :min-width="$helper.getColumnWidth(3)" label="逾期天数" prop="overdueDays"></el-table-column>
        <el-table-column :min-width="$helper.getColumnWidth(3)" label="产品类型" prop="productCategory"></el-table-column>
        <el-table-column :min-width="$helper.getColumnWidth(3)" label="产品名称" prop="productName"></el-table-column>
        <el-table-column :formatter="(row) => $filter.dictConvert(row.turnSource,'TurnSource')" :min-width="$helper.getColumnWidth(3)" label="流转来源" prop="turnSource"></el-table-column>
        <el-table-column :min-width="$helper.getColumnWidth(5)" label="案件流入时间" prop="caseAllocationTime">
          <template slot-scope="scope">{{scope.row.caseAllocationTime|dateTimeFormat}}</template>
        </el-table-column>
        <el-table-column :formatter="(row) => $filter.dictConvert(row.followupBack,'FollowupBack')" :min-width="$helper.getColumnWidth(3)" label="行动代码" prop="followupBack"></el-table-column>
        <el-table-column :formatter="(row) => $filter.dictConvert(row.lawerStatus,'LawerStatus')" :min-width="$helper.getColumnWidth(5)" label="诉讼状态" prop="lawerStatus"></el-table-column>
        <el-table-column :min-width="$helper.getColumnWidth(4)" label="反欺诈结果" prop="unCheatResult"></el-table-column>
        <el-table-column :min-width="$helper.getColumnWidth(10)" label="案件标签" prop="labelName"></el-table-column>
      </template>
    </data-box>
    <!--弹框-分案-->
    <el-dialog :close-on-click-modal="false" :show-close="false" :visible.sync="dialog.selectEntrusted" @close="dialog.selectEntrusted = false" @open="$nextTick(()=>$refs['select-entrusted'].refresh())" title="选择受托方">
      <select-entrusted :isLawsuit="false" :selectedCaseIds="selectedCaseIds" @close="dialog.selectEntrusted=false" @success="refreshData" ref="select-entrusted"></select-entrusted>
    </el-dialog>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies, Layout, Auth } from "~/core/decorator";

import NumberRange from "~/components/common/number-range.vue";
import selectEntrusted from "~/components/outsource-manage/case-allot/select-entrusted.vue"; // 选择受托方
import { namespace } from "vuex-class";
import { PageService } from "~/utils/page.service";
import { SystemParamService } from "~/services/management-service/system-param.service";
import { OutsourceStayService } from "~/services/domain-service/outsource-stay-manage.service";
import { SortService } from "~/utils/sort.service";
import { CASE_CHANNEL, MENU_CHANNEL } from "~/config/enum.config";
import GetLabelName from "~/components/labeling-strategy/get-label-name.vue";

@Auth(1002)
@Layout("workspace")
@Component({
  components: {
    GetLabelName,
    NumberRange,
    selectEntrusted
  }
})
export default class StayManage extends Vue {
  @Dependencies(SystemParamService)
  private sysParamService: SystemParamService;
  @Dependencies(PageService)
  private pageService: PageService;
  @Dependencies(SortService)
  private sortService: SortService;
  @Dependencies(OutsourceStayService)
  private outsourceStayService: OutsourceStayService;

  private dialog: any = {
    selectEntrusted: false,
    caseDistribution: false
  };
  private queryModel: any = {
    batchNumber: "",
    caseNumber: "",
    personalName: "",
    area: "",
    mobileNo: "",
    idCard: "",
    localAddress: "",
    currentCollector: "",
    overduePeriod: "",
    turnSource: "",
    productCategory: "",
    productName: "",
    followInTime: [],
    followupBack: "",
    outAmount: {
      max: "",
      min: ""
    },
    caseMoney: { min: "", max: "" },
    overdueDays: {
      max: "",
      min: ""
    },
    labelName: []
  };
  private stayDataList: any[] = []; //数据列表
  private selectionList: any[] = []; //选中数据
  private caseDistributionDataList: any = {}; //选中数据
  private temp: any = {}; //选中数据
  private tempData: any = [];

  private mounted() {
    this.refreshData();
  }

  private division() {
    if (this.selectionList.length === 0) {
      this.$message.info("请选择待分配案件");
      return;
    }
    this.dialog.selectEntrusted = true;
  }

  private refreshData() {
    // 默认加载列表
    this.outsourceStayService
      .searchPendingList(this.queryModel, this.pageService, this.sortService)
      .subscribe(data => {
        this.stayDataList = data;
        this.selectionList = [];
      });
  }

  private get selectedCaseIds() {
    return this.selectionList.map(v => v.id);
  }

  /**
   * 进入查看执行页
   */
  private openExecutionPage(row) {
    this.$router.openCaseDetail(row.id, {
      menuChannel: MENU_CHANNEL.Outsource_await,
      hiddenCaseList: true,
      hiddenAction: true
    });
  }

  // 重置numberRange
  private follFeedback() {
    this.queryModel.outAmount = { min: "", max: "" };
    this.queryModel.overdueDays = { min: "", max: "" };
    this.queryModel.caseMoney = { min: "", max: "" };
  }
}
</script>

<style lang="less">
</style>
