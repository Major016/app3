<template>
  <!-- 外访案件管理-停催案件池-页面 -->
  <section class="page visit-stop-case-manage">
    <data-form :model="model" :page="pageService" :rules="rules" @handleResetForm="follFeedback" @onSearch="refreshData">
      <template slot="inputs">
        <el-form-item label="订单编号" prop="caseNumber">
          <el-input v-model="model.caseNumber"></el-input>
        </el-form-item>
        <el-form-item label="批次号" prop="batchNumber">
          <el-input v-model="model.batchNumber"></el-input>
        </el-form-item>
        <el-form-item label="委托方" prop="principalId">
          <el-select v-model="model.principalId" placeholder="请选择" clearable>
            <el-option v-for="{index,name,id} in principalList.content" :key="index" :label="name" :value="id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="客户姓名" prop="personalName">
          <el-input v-model="model.personalName"></el-input>
        </el-form-item>
        <el-form-item label="身份证号" prop="idCard">
          <el-input v-model="model.idCard"></el-input>
        </el-form-item>
        <el-form-item label="放款日期" prop="loanDate">
          <el-date-picker type="daterange" :editable="false" v-model="model.loanDate" placeholder="选择日期时间" clearable>
          </el-date-picker>
        </el-form-item>
        <el-form-item label="手机号" prop="mobileNo">
          <el-input v-model="model.mobileNo"></el-input>
        </el-form-item>
        <el-form-item label="业务团队" prop="partnerName">
          <el-input v-model="model.partnerName"></el-input>
        </el-form-item>
        <el-form-item label="机构" prop="deptId">
          <select-department v-model="model.deptId" @on-select-change="(id, code) => departemntChange(id, code)"></select-department>
        </el-form-item>
        <el-form-item label="催收员" prop="currentCollectorRealName">
          <el-input v-model="model.currentCollectorRealName"></el-input>
        </el-form-item>
        <el-form-item label="部门催收剩余天数" prop="partCollectionRemainingDays">
          <number-range v-model="model.partCollectionRemainingDays" :isInteger="true"></number-range>
        </el-form-item>
        <el-form-item label="个人催收剩余天数" prop="personalCollectionRemainingDays">
          <number-range v-model="model.personalCollectionRemainingDays" :isInteger="true"></number-range>
        </el-form-item>
        <el-form-item label="贷款银行" prop="bankName">
          <el-input v-model="model.bankName"></el-input>
        </el-form-item>
        <el-form-item label="催收总金额" prop="overdueAmount">
          <number-range v-model="model.overdueAmount"></number-range>
        </el-form-item>
        <el-form-item label="业务承接地" prop="businessAddress">
          <el-input v-model="model.businessAddress"></el-input>
        </el-form-item>
        <el-form-item label="上牌地" prop="boardAddress">
          <el-input v-model="model.boardAddress"></el-input>
        </el-form-item>
        <el-form-item label="车牌号" prop="carNo">
          <el-input v-model="model.carNo"></el-input>
        </el-form-item>
        <el-form-item label="案件来源" prop="dataFromSource">
          <el-select v-model="model.dataFromSource" placeholder="请选择" clearable>
            <el-option v-for="{index,name,code} in $dict.getDictData('DataFromSource')" :key="index" :label="name" :value="code"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="案件流入时间" prop="followInTime">
          <el-date-picker type="datetimerange" :editable="false" v-model="model.followInTime" placeholder="选择日期时间" clearable>
          </el-date-picker>
        </el-form-item>
        <el-form-item label="停催时间" prop="pauseTime">
          <el-date-picker type="datetimerange" :editable="false" v-model="model.pauseTime" placeholder="选择日期时间" clearable>
          </el-date-picker>
        </el-form-item>
      </template>
    </data-form>
    <data-box :data="dataSet" :page="pageService" :selectionList.sync="selectionList" :sort="sortService" @onPageChange="refreshData" ref="data-box">
      <template slot="buttons">
        <!-- <el-button @click="manualDivision" v-auth="616">重新分案</el-button> -->
        <el-button @click="activeClick" v-auth="617">停催激活</el-button>
        <el-button @click="dealManualPartReturnCase" v-auth="272">委托方回收</el-button>
      </template>
      <template slot="columns">
        <el-table-column prop="caseNumber" label="订单编号" :min-width="$helper.getColumnWidth(6)">
          <template slot-scope="scope">
            <el-button type="text" @click="openExecutionPage(scope.row)">{{scope.row.caseNumber}}</el-button>
          </template>
        </el-table-column>
        <el-table-column prop="batchNumber" label="批次号" :min-width="$helper.getColumnWidth(6)">
        </el-table-column>
        <el-table-column prop="principalName" label="委托方" :min-width="$helper.getColumnWidth(4)">
        </el-table-column>
        <el-table-column prop="personalName" label="客户姓名" :min-width="$helper.getColumnWidth(3)">
        </el-table-column>
        <el-table-column prop="idCard" label="身份证号" :min-width="$helper.getColumnWidth(6)">
        </el-table-column>
        <el-table-column prop="loanDate" label="放款日期" :formatter="(row) => $filter.dateFormat(row.loanDate)" :min-width="$helper.getColumnWidth(5)">
        </el-table-column>
        <el-table-column prop="mobileNo" label="手机号" :min-width="$helper.getColumnWidth(4)">
        </el-table-column>
        <el-table-column prop="partnerName" label="业务团队" :min-width="$helper.getColumnWidth(4)">
        </el-table-column>
        <el-table-column prop="bankName" label="贷款银行" :min-width="$helper.getColumnWidth(4)">
        </el-table-column>
        <el-table-column prop="partCollectionRemainingDays" label="部门催收剩余天数" :min-width="$helper.getColumnWidth(3)">
        </el-table-column>
        <el-table-column prop="personalCollectionRemainingDays" label="个人催收剩余天数" :min-width="$helper.getColumnWidth(3)">
        </el-table-column>
        <el-table-column prop="deptName" label="机构" show-overflow-tooltip :min-width="$helper.getColumnWidth(4)">
        </el-table-column>
        <el-table-column prop="currentCollectorRealName" label="催收员" :min-width="$helper.getColumnWidth(4)">
        </el-table-column>
        <!-- <el-table-column prop="leaveCaseFlag" label="留案标识" :min-width="$helper.getColumnWidth(3)" :formatter="(row) => $filter.dictConvert(row.leaveCaseFlag,'CommonFlag')">
        </el-table-column>
        <el-table-column prop="leaveDueDate" label="留案到期日期" :min-width="$helper.getColumnWidth(5)" :formatter="(row) => $filter.dateFormat(row.leaveDueDate)">
        </el-table-column>
        <el-table-column prop="telAssistflag" label="电催协催标识" :min-width="$helper.getColumnWidth(3)" :formatter="(row) => $filter.dictConvert(row.telAssistflag,'CommonFlag')">
        </el-table-column>
        <el-table-column prop="legalAssistFlag" label="法务协催标识" :min-width="$helper.getColumnWidth(3)" :formatter="(row) => $filter.dictConvert(row.legalAssistFlag,'CommonFlag')">
        </el-table-column> -->
        <el-table-column prop="riskFlag" label="风险客户标识" :min-width="$helper.getColumnWidth(3)" :formatter="(row) => $filter.dictConvert(row.riskFlag,'CommonFlag')">
        </el-table-column>
        <el-table-column prop="loanAmount" label="贷款金额" :min-width="$helper.getColumnWidth(4)" :formatter="(row) =>  $filter.toThousands(row.loanAmount)">
        </el-table-column>
        <el-table-column prop="loanPeriod" label="贷款期数" :min-width="$helper.getColumnWidth(4)">
        </el-table-column>
        <el-table-column prop="overdueStage" label="逾期阶段" :min-width="$helper.getColumnWidth(4)">
        </el-table-column>
        <el-table-column prop="overdueDays" label="逾期天数" :min-width="$helper.getColumnWidth(3)">
        </el-table-column>
        <el-table-column prop="overdueAmount" label="催收总金额" :min-width="$helper.getColumnWidth(6)" :formatter="(row) =>  $filter.toThousands(row.overdueAmount)">
        </el-table-column>
        <el-table-column prop="businessAddress" label="业务承接地" :min-width="$helper.getColumnWidth(4)">
        </el-table-column>
        <el-table-column prop="boardAddress" label="上牌地" :min-width="$helper.getColumnWidth(3)">
        </el-table-column>
        <el-table-column prop="carNo" label="车牌号" :min-width="$helper.getColumnWidth(3)">
        </el-table-column>
        <el-table-column prop="gpsAmount" label="gps个数" :min-width="$helper.getColumnWidth(3)">
        </el-table-column>
        <el-table-column prop="dataFromSource" label="案件来源" :formatter="(row) => $filter.dictConvert(row.dataFromSource,'DataFromSource')" :min-width="$helper.getColumnWidth(4)">
        </el-table-column>
        <el-table-column prop="followInTime" label="案件流入时间" :formatter="(row) => $filter.dateTimeFormat(row.followInTime)" :min-width="$helper.getColumnWidth(5)">
        </el-table-column>
        <el-table-column prop="pauseTime" label="停催时间" :formatter="(row) => $filter.dateTimeFormat(row.pauseTime)" :min-width="$helper.getColumnWidth(5)">
        </el-table-column>
        <el-table-column prop="pauseDueTime" label="停催到期时间" :formatter="(row) => $filter.dateTimeFormat(row.pauseDueTime)" :min-width="$helper.getColumnWidth(5)">
        </el-table-column>
      </template>
    </data-box>
    <el-dialog :close-on-click-modal="false" :close-on-press-escape="false" :show-close="false" :visible.sync="dialog.ManualDivision" title="重新分案" width="800px" @open="$nextTick(()=>$refs['case-allot'].refreshDept())">
      <case-allot :fromChannel="caseChannel" @close="dialog.ManualDivision=false" @refreshList="refreshData" again ref='case-allot'></case-allot>
    </el-dialog>
    <!--申请弹框-->
    <el-dialog :close-on-click-modal="false" :close-on-press-escape="false" :show-close="false" :title="`${applyType.name}申请`" :visible.sync="dialog.apply" width="800px">
      <pause-apply :applyType="applyType.value" :caseIds="selectedCaseIds" @close="dialog.apply = false;refreshData();"></pause-apply>
    </el-dialog>
    <el-dialog :close-on-click-modal="false" :close-on-press-escape="false" :show-close="false" title="委托方回收" :visible.sync="dialog.principalRecovery" width="400px">
      <principal-recovery :ids="selectedCaseIds" @close="dialog.principalRecovery = false;refreshData();" />
    </el-dialog>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies, Layout, Auth } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { SortService } from "~/utils/sort.service";

import { Getter, namespace, State } from "vuex-class";
import NumberRange from "~/components/common/number-range.vue";
import { VisitCaseManageService } from "~/services/domain-service/visit-case-manage.service";
import CaseAllot from "~/components/distribution-common/case-allot.vue";
import { ApplyType, CASE_CHANNEL, MENU_CHANNEL } from "~/config/enum.config";
import GetLabelName from "~/components/labeling-strategy/get-label-name.vue";
import PauseApply from "~/components/apply-component/pause-apply.vue"
import SelectDepartment from "~/components/business-component/select-department.vue";
import PrincipalRecovery from "~/components/apply-component/principal-recovery.vue";

const AllotModule = namespace("case-allot");

@Auth(606)
@Layout("workspace")
@Component({
  components: {
    GetLabelName,
    NumberRange,
    CaseAllot,
    PauseApply,
    SelectDepartment,
    PrincipalRecovery
  }
})
export default class VisitStopCaseManage extends Vue {
  @Dependencies(PageService)
  private pageService: PageService;
  @Dependencies(SortService)
  private sortService: SortService;
  @Dependencies(VisitCaseManageService)
  private visitCaseManageService: VisitCaseManageService;
  @Getter
  private visitDepartmentData;
  @AllotModule.Mutation private updateCaseIds;
  @State private principalList: any;

  private model: any = {
    caseNumber: "",
    personalName: "",
    mobileNo: "",
    idCard: "",
    overdueAmount: {
      max: "",
      min: ""
    },
    loanDate: [],
    principalId: '',
    partCollectionRemainingDays: { min: '', max: '' },
    personalCollectionRemainingDays: { min: '', max: '' },
    bankName: '',
    businessAddress: '',
    boardAddress: '',
    carNo: '',
    dataFromSource: '',
    followInTime: [],
    deptId: '',
    currentCollectorRealName: '',
    pauseTime: [],
    partnerName: '',
    batchNumber: ''
  };
  private dialog = {
    ManualDivision: false,
    apply: false,
    principalRecovery: false
  };
  private applyType = ApplyType.active;
  private rules: any = {};
  private dataSet: any[] = [];
  private selectionList: any[] = [];
  private caseChannel = CASE_CHANNEL.visit;

  /**
   * 查询案件
   */
  private refreshData() {
    this.visitCaseManageService
      .visitPauseCasePool(this.paramsHandler(), this.pageService)
      .subscribe(
        data => {
          this.dataSet = data;
          this.selectionList = [];
        },
        ({ msg }) => { }
      );
  }

  private created() {
    this.refreshData();
  }

  private paramsHandler() {
    const params = { ...this.model }
    params.overdueAmountMax = this.model.overdueAmount ? this.model.overdueAmount.max : ""
    params.overdueAmountMin = this.model.overdueAmount ? this.model.overdueAmount.min : ""
    params.partCollectionRemainingDaysMax = params.partCollectionRemainingDays ? this.model.partCollectionRemainingDays.max : ""
    params.partCollectionRemainingDaysMin = params.partCollectionRemainingDays ? this.model.partCollectionRemainingDays.min : ""
    params.personalCollectionRemainingDaysMax = params.personalCollectionRemainingDays ? this.model.personalCollectionRemainingDays.max : ""
    params.personalCollectionRemainingDaysMin = params.personalCollectionRemainingDays ? this.model.personalCollectionRemainingDays.min : ""
    params.followInTimeMin = this.model.followInTime.length ? this.$filter.dateTimeFormat(this.model.followInTime[0]) : ''
    params.followInTimeMax = this.model.followInTime.length ? this.$filter.dateTimeFormat(this.model.followInTime[1]) : ''
    params.loanDateMin = this.$filter.dateRanageFormat(this.model.loanDate).start
    params.loanDateMax = this.$filter.dateRanageFormat(this.model.loanDate).end
    params.pauseTimeMin = this.model.pauseTime.length ? this.$filter.dateTimeFormat(this.model.pauseTime[0]) : ''
    params.pauseTimeMax = this.model.pauseTime.length ? this.$filter.dateTimeFormat(this.model.pauseTime[1]) : ''

    delete params.overdueAmount
    delete params.partCollectionRemainingDays
    delete params.personalCollectionRemainingDays
    delete params.followInTime
    delete params.loanDate
    delete params.pauseTime

    return params
  }


  /**
   * 重置dataRange
   */
  private follFeedback() {
    this.model.overdueAmount = { min: "", max: "" };
    this.model.partCollectionRemainingDays = { min: '', max: '' }
    this.model.personalCollectionRemainingDays = { min: '', max: "" }
  }

  private activeClick() {
    if (this.selectionList.length === 0) {
      this.$message(`请选择要${this.applyType.name}的案件`);
      return;
    }
    this.dialog.apply = true;
  }

  private departemntChange(id, code) { }


  /**
   * 手动分案
   */
  private manualDivision() {
    if (this.selectionList.length === 0) {
      this.$message.info("请选择要分配的案件");
      return;
    }
    const currentDate: any = new Date();
    const findBeforFlag = this.selectionList.some(
      x => x.pauseDueTime && x.pauseDueTime > currentDate
    );
    if (findBeforFlag) {
      this.$message("您选择的案件中含有未到期案件，不能重新分案");
      return;
    }
    this.updateCaseIds(this.selectionList.map(v => v.id));
    this.dialog.ManualDivision = true;
  }

  private get selectedCaseIds() {
    return this.selectionList.map(v => v.id);
  }

  /**
   * 进入查看执行页
   */
  private openExecutionPage(row) {
    this.$router.openCaseDetail(row.id, {
      menuChannel: MENU_CHANNEL.Visit_closed,
      hiddenCaseList: true,
      hiddenAction: true
    });
  }
  /**
   * 委托方回收
   */
  private dealManualPartReturnCase() {
    if (this.selectionList.length !== 0) {
      this.dialog.principalRecovery = true;
    } else {
      this.$message(`请选择要进行委托方回收的案件`);
    }
  }
}
</script>

<style lang="less" scoped>
</style>
