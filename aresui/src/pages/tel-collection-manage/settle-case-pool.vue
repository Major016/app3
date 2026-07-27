<!-- 出催案件池 -->
<template>
  <section class="page">
    <data-form :model="settleCaseModel" @onSearch="refreshData" :page="pageService" @handleResetForm="resetForm">
      <template slot="inputs">
        <el-form-item label="客户号：" prop="caseNumber">
          <el-input v-model.trim="settleCaseModel.caseNumber"></el-input>
        </el-form-item>
        <el-form-item label="规则名称：" prop="ruleName">
          <el-input v-model.trim="settleCaseModel.ruleName"></el-input>
        </el-form-item>
        <el-form-item label="逾期天数：" prop="overdueDays">
          <el-input-number v-model="settleCaseModel.overdueDaysMin" :controls="false" class="ipt-number"></el-input-number>
          <span style="margin: 0 5px;">-</span>
          <el-input-number v-model="settleCaseModel.overdueDaysMax" :controls="false" class="ipt-number"></el-input-number>
        </el-form-item>
        <el-form-item label="逾期阶段：" prop="overdueStatusClone">
          <el-select v-model="overdueStatusClone" multiple collapse-tags clearable>
            <el-option label="M0" value="0"></el-option>
            <el-option label="M1" value="1"></el-option>
            <el-option label="M2" value="2"></el-option>
            <el-option label="M3" value="3"></el-option>
            <el-option label="M4" value="4"></el-option>
            <el-option label="M5" value="5"></el-option>
            <el-option label="M6" value="6"></el-option>
            <el-option label="M6+" value="7"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="逾期总金额：" prop="overdueAmount">
          <el-input-number v-model="settleCaseModel.overMoneyMin" :controls="false" class="ipt-number"></el-input-number>
          <span style="margin: 0 5px;">-</span>
          <el-input-number v-model="settleCaseModel.overMoneyMax" :controls="false" class="ipt-number"></el-input-number>
        </el-form-item>
        <el-form-item label="欠款总金额：" prop="totalAmountOwed">
          <el-input-number v-model="settleCaseModel.totalUnpaidAmountMin" :controls="false" class="ipt-number"></el-input-number>
          <span style="margin: 0 5px;">-</span>
          <el-input-number v-model="settleCaseModel.totalUnpaidAmountMax" :controls="false" class="ipt-number"></el-input-number>
        </el-form-item>
        <el-form-item label="客户标签：" prop="custTag">
          <el-input v-model.trim="settleCaseModel.custTag"></el-input>
        </el-form-item>
      </template>
    </data-form>
    <data-box :data="settleCaseList" @onPageChange="refreshData" :page="pageService" hiddenIndex ref="data-box">
      <template slot="columns">
        <el-table-column label="客户号" prop="caseNumber" show-overflow-tooltip></el-table-column>
        <el-table-column label="Uid" prop="uid" show-overflow-tooltip></el-table-column>
        <el-table-column label="客户姓名" prop="customerName" show-overflow-tooltip></el-table-column>
        <el-table-column label="规则名称" prop="ruleName" show-overflow-tooltip></el-table-column>
        <el-table-column label="逾期天数" prop="overdueDays" show-overflow-tooltip></el-table-column>
        <el-table-column label="逾期阶段" prop="overdueStatus" :formatter="row => $filter.dictConvert(`M${row.overdueStatus}`, 'OverduePeriodStatus')" show-overflow-tooltip></el-table-column>
        <el-table-column label="逾期总金额" prop="totalOverdueAmount" :formatter="row => row.totalOverdueAmount.toFixed(2)" show-overflow-tooltip></el-table-column>
        <el-table-column label="欠款总金额" prop="totalUnpaidAmount" :formatter="row => row.totalUnpaidAmount.toFixed(2)" show-overflow-tooltip></el-table-column>
        <el-table-column label="电话码" prop="phoneCode" show-overflow-tooltip>
          <template slot-scope="scope">
            <span>{{getTelCodeName(scope.row.phoneCode)}}</span>
          </template>
        </el-table-column>
        <el-table-column label="最近电话码时间" prop="latelyFollowupTime" show-overflow-tooltip width="110px"></el-table-column>
        <el-table-column label="出催日期" prop="overDate" show-overflow-tooltip></el-table-column>
        <el-table-column label="操作">
          <template slot-scope="scope">
            <el-button type="text" v-auth="205001" @click="viewDetails(scope.row)">进入</el-button>
          </template>
        </el-table-column>
      </template>
    </data-box>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Auth, Layout, Dependencies } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { TelCaseManageService } from "~/services/domain-service/tel-case-manage.service";
import { SortService } from "~/utils/sort.service";
import { namespace, State } from "vuex-class";
import { WORK_TYPE, COLLECTION_TYPE ,PEMISSION_TYPE} from "~/config/enum.config";
import { Watch } from "vue-property-decorator";

const SoftphoneMutations = namespace('softphone');
const CollectionWorkbenchStore = namespace('collection-workbench');

@Auth(205)
@Layout("workspace")
@Component({
  components: {}
})
export default class SettleCasePool extends Vue {
  @CollectionWorkbenchStore.Mutation private setCaseEventType;
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(TelCaseManageService) private telCaseManageService: TelCaseManageService;
  @Dependencies(SortService) private sortService: SortService;

  @State private telCodeList;
  @State private userData
  @SoftphoneMutations.Mutation private setIsReadonly;

  private settleCaseModel: any = {
    caseNumber: "",
    ruleName: "",
    overdueDaysMin: undefined,
    overdueDaysMax: undefined,
    overdueStatus: "",
    overMoneyMin: undefined,
    overMoneyMax: undefined,
    totalUnpaidAmountMin: undefined,
    totalUnpaidAmountMax: undefined,
    custTag: ""
  };
  private settleCaseList: any = [];
  private overdueStatusClone = [];

  private get getTelCodeName() {
    return code => {
      if (!Array.isArray(this.telCodeList)) return '';
      const idx = this.telCodeList.findIndex(item => item.telephoneCode === code);
      return idx > -1 ? this.telCodeList[idx].phoneCodeParaphrase : "";
    }
  }

  // 租户切换
  @Watch('userData.selectTenant.tenantName') private updateTenantName() {
    if (!this.userData.selectTenant) return;
    this.resetForm();
    this.pageService.reset();
    this.settleCaseList = [];
  }

  private refreshData() {
    this.settleCaseModel.overdueStatus = this.overdueStatusClone.join(",");
    this.telCaseManageService.settleCasePool(this.settleCaseModel, this.pageService, this.sortService).subscribe(res => {
      this.settleCaseList = Array.isArray(res) ? res : [];
    })
  }

  private resetForm() {
    this.settleCaseModel = {
      caseNumber: "",
      ruleName: "",
      overdueDaysMin: undefined,
      overdueDaysMax: undefined,
      overdueStatus: "",
      overMoneyMin: undefined,
      overMoneyMax: undefined,
      totalUnpaidAmountMin: undefined,
      totalUnpaidAmountMax: undefined,
      custTag: ""
    };
    this.overdueStatusClone = [];
  }

  private viewDetails(row) {
    this.setIsReadonly(true);
    this.setCaseEventType('SETTLECASE');
    this.$router.push({
      path: `/collection-workbench/${this.$common.Encrypt(row.caseNumber)}`,
      query: {
        uid: row.uid,
        type: COLLECTION_TYPE.TEL,
        from: WORK_TYPE.TEL_SETTLE,
        permission: PEMISSION_TYPE.OUT_CASE
      }
    });
  }
}
</script>

<style lang="less" scoped>
.ipt-number {
  width: 82px;
}
.ipt-number /deep/ .el-input {
  width: 82px !important;
  margin: 0 !important;
}
</style>
