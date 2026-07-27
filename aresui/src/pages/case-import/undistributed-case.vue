<template>
  <!--案件导入-待分配案件-->
  <section class="page undistributed-case">
    <data-form
      :model="importModel"
      @onSearch="refreshData"
      :page="pageService"
      :rules="rules"
      @handleResetForm="follFeedback"
    >
      <template slot="inputs">
        <el-form-item label="账户号" prop="caseNumber">
          <el-input
            v-model.trim="importModel.caseNumber"
            clearable
          ></el-input>
        </el-form-item>
        <el-form-item label="客户号" prop="personalNo">
          <el-input
            v-model.trim="importModel.personalNo"
            clearable
            :maxlength="20"
          ></el-input>
        </el-form-item>
        <el-form-item label="客户姓名" prop="personalName">
          <el-input
            v-model.trim="importModel.personalName"
            clearable
            :maxlength="20"
          ></el-input>
        </el-form-item>
        <el-form-item label="证件号" prop="idCard">
          <el-input
            v-model.trim="importModel.idCard"
            clearable
            :maxlength="20"
          ></el-input>
        </el-form-item>
        <el-form-item label="账户总金额" prop="caseMoney">
          <number-range v-model="importModel.caseMoney"></number-range>
        </el-form-item>
        <el-form-item label="账户逾期总金额" prop="overdueAmount">
          <number-range v-model="importModel.overdueAmount"></number-range>
        </el-form-item>
        <el-form-item label="逾期期数" prop="overduePeriod">
          <number-range v-model="importModel.overduePeriod"></number-range>
        </el-form-item>
        <el-form-item label="逾期天数" prop="overdueDays">
          <number-range v-model="importModel.overdueDays"></number-range>
        </el-form-item>
        <!-- <el-form-item label="还款日" prop="payDate">
          <number-range v-model="importModel.payDate"></number-range>
        </el-form-item>
        <el-form-item label="账单日" prop="billDate">
          <number-range v-model="importModel.billDate"></number-range>
        </el-form-item> -->
        <el-form-item label="还款日" prop="payDate">
          <el-date-picker
            type="daterange"
            :editable="false"
            v-model="importModel.payDate"
            placeholder="选择日期时间"
            clearable
          />
          <!-- <number-range v-model="model.payDate"></number-range> -->
        </el-form-item>
        <el-form-item label="账单日" prop="billDate">
          <el-date-picker
            type="daterange"
            :editable="false"
            v-model="importModel.billDate"
            placeholder="选择日期时间"
            clearable
          />
          <!-- <number-range v-model="model.billDate"></number-range> -->
        </el-form-item>
        <el-form-item label="手机号" prop="mobileNo">
          <el-input
            v-model.trim="importModel.mobileNo"
            :maxlength="11"
            clearable
          ></el-input>
        </el-form-item>
        <el-form-item label="产品编号" prop="productNo">
          <el-input
            v-model.trim="importModel.productNo"
            clearable
            :maxlength="20"
          ></el-input>
        </el-form-item>
        <el-form-item label="渠道号" prop="channelCode">
          <el-select
            clearable
            placeholder="请选择"
            v-model="importModel.channelCode"
          >
            <el-option
              :key="index"
              :label="name"
              :value="code"
              v-for="{ index, name, code } in $dict.getDictData(
                'QueueCategory'
              )"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="队列代码" prop="queueCode">
          <el-input
            v-model.trim="importModel.queueCode"
            :maxlength="20"
            clearable
          ></el-input>
        </el-form-item>
        <el-form-item label="入催原因码" prop="reasonCode">
          <el-select
            v-model="importModel.reasonCode"
            placeholder="请选择"
            clearable
          >
            <el-option
              v-for="item in $dict.getDictData('ReasonCode')"
              :key="item.code"
              :label="item.name"
              :value="item.code"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="客群" prop="customersCode">
          <el-input v-model.trim="importModel.customersCode"></el-input>
        </el-form-item>
        <el-form-item label="队列时间" prop="queueDate">
          <el-date-picker
            type="daterange"
            :editable="false"
            v-model="importModel.queueDate"
            placeholder="选择日期时间"
            clearable
          >
          </el-date-picker>
        </el-form-item>
        <el-form-item label="进入渠道时间" prop="channelDate">
          <el-date-picker
            type="daterange"
            :editable="false"
            v-model="importModel.channelDate"
            placeholder="选择日期时间"
            clearable
          >
          </el-date-picker>
        </el-form-item>
        <el-form-item label="AT" prop="at">
          <el-input
            v-model.trim="importModel.at"
            clearable
            :maxlength="20"
          ></el-input>
        </el-form-item>
        <el-form-item label="CT" prop="ct">
          <el-input
            v-model.trim="importModel.ct"
            clearable
            :maxlength="20"
          ></el-input>
        </el-form-item>
      </template>
    </data-form>
    <data-box
      :data="importDataSet"
      :selectionList.sync="selectionList"
      @onPageChange="refreshData"
      :page="pageService"
      :isSelectAll="isSelectAll"
    >
      <template slot="buttons">
        <el-button
          @click="manualDistruibute"
          :disabled="selectionList.length === 0 && !isSelectAll"
          v-auth="109"
          >分案</el-button
        >
        <el-button
          @click="
            isSelectAll = true;
            selectionList = [];
          "
          v-auth="103"
          v-if="!isSelectAll"
          :disabled="importDataSet.length === 0"
          >选择全部</el-button
        >
        <el-button
          @click="
            isSelectAll = false;
            selectionList = [];
          "
          v-if="isSelectAll"
          type="danger"
          class="cancel-select-all"
          >取消选择全部</el-button
        >
      </template>
      <template slot="caseTotalInfo">
        <case-total-info :caseInfoData="caseTotalData" />
      </template>
      <template slot="columns">
        <!--数据列区域-->
        <el-table-column
          prop="caseInfo.caseNumber"
          label="账户号"
          :min-width="$helper.getColumnWidth(6)"
          show-overflow-tooltip
        >
          <template slot-scope="scope">
            <a @click="openExecutionPage(scope.row)">{{
              scope.row.caseNumber
            }}</a>
          </template>
        </el-table-column>
        <el-table-column
          prop="personalNo"
          label="客户号"
          :min-width="$helper.getColumnWidth(5)"
          show-overflow-tooltip
        />
        <el-table-column
          prop="personalName"
          label="客户姓名"
          :min-width="$helper.getColumnWidth(5)"
        />
        <el-table-column
          prop="idCard"
          label="证件号"
          :min-width="$helper.getColumnWidth(6)"
        />
        <el-table-column
          prop="mobileNo"
          label="手机号"
          :min-width="$helper.getColumnWidth(4)"
        />
        <el-table-column
          prop="productNo"
          label="产品编号"
          :min-width="$helper.getColumnWidth(5)"
        />
        <el-table-column
          prop="caseMoney"
          label="账户总金额"
          :min-width="$helper.getColumnWidth(5)"
          :formatter="row => $filter.toThousands(row.caseMoney)"
          sortable
        />
        <el-table-column
          prop="overdueAmount"
          label="账户逾期总金额"
          :min-width="$helper.getColumnWidth(6)"
          :formatter="row => $filter.toThousands(row.overdueAmount)"
          sortable
        />
        <el-table-column
          prop="payDate"
          label="还款日"
          :min-width="$helper.getColumnWidth(4)"
          :formatter="row => $filter.dateFormat(row.payDate)"
          sortable
        />
        <el-table-column
          prop="billDate"
          label="账单日"
          :min-width="$helper.getColumnWidth(4)"
          :formatter="row => $filter.dateFormat(row.billDate)"
          sortable
        />
        <el-table-column
          prop="overduePeriod"
          label="逾期期数"
          :min-width="$helper.getColumnWidth(4)"
          sortable
        />
        <el-table-column
          prop="overdueDays"
          label="逾期天数"
          :min-width="$helper.getColumnWidth(4)"
          sortable
        />
        <el-table-column
          prop="queueCode"
          label="队列代码"
          :min-width="$helper.getColumnWidth(3)"
        />
        <el-table-column
          prop="reasonCode"
          label="入催原因码"
          :min-width="$helper.getColumnWidth(4)"
          :formatter="row => $filter.dictConvert(row.reasonCode, 'ReasonCode')"
        />
        <el-table-column
          prop="channelCode"
          show-overflow-tooltip
          label="渠道号"
          :min-width="$helper.getColumnWidth(4)"
          :formatter="
            row => $filter.dictConvert(row.channelCode, 'QueueCategory')
          "
        />
        <el-table-column
          prop="customersCode"
          label="客群"
          :min-width="$helper.getColumnWidth(6)"
        />
        <el-table-column
          prop="queueDate"
          label="队列时间"
          :min-width="$helper.getColumnWidth(6)"
          :formatter="row => $filter.dateFormat(row.queueDate)"
          sortable
        />
        <el-table-column
          prop="inChannelDate"
          label="进入渠道时间"
          :min-width="$helper.getColumnWidth(6)"
          :formatter="row => $filter.dateFormat(row.inChannelDate)"
          sortable
        />
      </template>
    </data-box>
    <!--案件分配弹框-->
    <transfer-model
      :dialogOpen="transferDialog"
      :selectionList="selectionList"
      @dialogCancel="dialogCancel"
      @agentClose="dialogCancel"
      @confirmTransferDialog="
        confirmTransferDialog();
        dialogCancel();
      "
      :allData="allData"
      :type="type"
      :searchQuery="paramsHandler()"
    ></transfer-model>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies, Layout, Auth } from "~/core/decorator";
import NumberRange from "~/components/common/number-range.vue";
import { PageService } from "~/utils/page.service";
import { State } from "vuex-class";
import { CaseInfoService } from "../../services/domain-service/case-info.service";
import { MENU_CHANNEL } from "~/config/enum.config";
import TransferModel from "~/components/telephone-collection-manage/transferDialog.vue";
import CaseTotalInfo from "~/components/common/case-total-info.vue";

@Auth(101)
@Layout("workspace")
@Component({
  components: {
    TransferModel,
    NumberRange,
    CaseTotalInfo
  }
})
export default class UndistributedCase extends Vue {
  @State public principalList: any;
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(CaseInfoService) private CaseInfoService: CaseInfoService;

  private allData: any[] = [];
  private transferDialog: boolean = false;
  private isSelectAll: boolean = false;
  private type: string = "case";
  private caseTotalData: any = {};
  private importModel: any = {
    queueDate: { max: "", min: "" },
    at: "",
    ct: "",
    channelDate: { max: "", min: "" },
    customersCode: "",
    personalNo: "",
    reasonCode: "",
    productNo: "",
    channelCode: "",
    caseMoney: { max: "", min: "" },
    overdueDays: { max: "", min: "" },
    billDate: { max: "", min: "" },
    payDate: { max: "", min: "" },
    overduePeriod: { max: "", min: "" },
    overdueAmount: { max: "", min: "" },
    queueCode: "",
    mobileNo: "",
    personalName: "",
    caseNumber: "",
    carNo: "",
    idCard: ""
  };
  private dialog: any = { manual: false };

  // 表单验证规则
  private rules = {
    mobileNo: [{ validator: this.$validator.phoneNumber, trigger: "change" }],
    idCard: [{ validator: this.$validator.idCard, trigger: "change" }]
  };

  private importDataSet: any = [];
  private selectionList: any[] = [];
  private caseDetail: any = {};

  private mounted() {
    this.refreshData();
  }

  private paramsHandler() {
    const params = { ...this.importModel };
    params.overdueAmountMax = this.importModel.overdueAmount.max;
    params.overdueAmountMin = this.importModel.overdueAmount.min;
    params.overduePeriodMax = this.importModel.overduePeriod.max;
    params.overduePeriodMin = this.importModel.overduePeriod.min;
    params.caseMoneyMax = this.importModel.caseMoney.max;
    params.caseMoneyMin = this.importModel.caseMoney.min;
    params.overdueDaysMax = this.importModel.overdueDays.max;
    params.overdueDaysMin = this.importModel.overdueDays.min;
    params.payDateMax = this.$filter.dateRanageFormat(
      this.importModel.payDate
    ).end;
    params.payDateMin = this.$filter.dateRanageFormat(
      this.importModel.payDate
    ).start;
    params.channelDateMax = this.$filter.dateRanageFormat(
      this.importModel.channelDate
    ).end;
    params.channelDateMin = this.$filter.dateRanageFormat(
      this.importModel.channelDate
    ).start;
    params.queueDateMax = this.$filter.dateRanageFormat(
      this.importModel.queueDate
    ).end;
    params.queueDateMin = this.$filter.dateRanageFormat(
      this.importModel.queueDate
    ).start;
    // params.payDateMax = this.importModel.payDate.max
    // params.payDateMin = this.importModel.payDate.min
    params.billDateMax = this.$filter.dateRanageFormat(
      this.importModel.billDate
    ).end;
    params.billDateMin = this.$filter.dateRanageFormat(
      this.importModel.billDate
    ).start;
    // params.billDateMax = this.importModel.billDate.max
    // params.billDateMin = this.importModel.billDate.min
    delete params.channelDate;
    delete params.queueDate;
    delete params.caseMoney;
    delete params.overdueDays;
    delete params.billDate;
    delete params.payDate;
    delete params.overduePeriod;
    delete params.overdueAmount;
    return params;
  }

  /**
   * 团案统计
   */
  private getCaseAmount() {
    this.CaseInfoService.getAllDistributeCaseInfosAmount(
      this.paramsHandler()
    ).subscribe(data => {
      this.caseTotalData = data;
    });
  }

  private refreshData() {
    if (
      this.importModel.caseNumber &&
      this.$validator.regex.isChineseComma.test(this.importModel.caseNumber)
    )
      return this.$message.error("请用英文逗号！");
    this.getCaseAmount();
    // 获取待分配案件
    const request: any = {
      ...this.paramsHandler()
    };
    this.CaseInfoService.getAllDistributeCaseInfos(
      request,
      this.pageService
    ).subscribe(data => {
      this.importDataSet = data;
      this.selectionList = [];
    });
  }

  private dialogCancel() {
    this.transferDialog = false;
  }

  private confirmTransferDialog() {
    // 确定转派
    this.refreshData();
    this.isSelectAll = false;
  }

  private selectAll(type) {
    this.isSelectAll = type;
  }

  private manualDistruibute() {
    // 分案
    this.isSelectAll
      ? (this.allData = this.importDataSet)
      : (this.allData = []);
    this.transferDialog = true;
  }

  /**
   * 重置numberRange
   */
  private follFeedback() {
    this.importModel.channelDate = { min: "", max: "" };
    this.importModel.queueDate = { min: "", max: "" };
    this.importModel.caseMoney = { min: "", max: "" };
    this.importModel.overdueDays = { min: "", max: "" };
    this.importModel.billDate = { min: "", max: "" };
    this.importModel.payDate = { min: "", max: "" };
    this.importModel.overduePeriod = { min: "", max: "" };
  }

  /**
   * 进入查看执行页
   */
  private openExecutionPage(row) {
    this.$router.openCaseDetail(row.id, {
      menuChannel: MENU_CHANNEL.Case_await,
      hiddenAction: true,
      hiddenRemark: true
    });
  }
  // /**
  //  * 导出案件
  //  */
  // private exportCaseInfo() {
  //   const ids = this.selectionList.map(v => v.id)
  //   const request: any = {
  //     ...this.importModel,
  //     caseIds: ids
  //   }
  //   this.CaseInfoService
  //     .distributeCaseInfosExport(request)
  //     .subscribe(data => this.$common.downloadFile(data.url))
  // }

  // /**
  //  * 导出催记
  //  */
  // private exportFollowup() {
  //   const ids = this.selectionList.map(v => v.id)
  //   const request: any = {
  //     ...this.importModel,
  //     caseIds: ids
  //   }
  //   this.CaseInfoService
  //     .distributeCaseInfosExportFollow(request)
  //     .subscribe(data => this.$common.downloadFile(data.url))
  // }
}
</script>

<style lang="less">
.undistributed-case {
  .dialog-title {
    text-align: center;
    margin-bottom: 26px;
  }
  .el-form-item__label {
    width: 130px !important;
  }
  .cancel-select-all {
    line-height: 26px;
    padding: 0;
    min-width: 100px;
    font-size: 12px;
    font-weight: 400;
  }
}
</style>
