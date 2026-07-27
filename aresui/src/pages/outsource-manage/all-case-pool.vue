<!-- 委外 - 全部案件池 -->
<template>
  <section class="page">
    <data-form
      :model="teamModel"
      @onSearch="refreshData(true)"
      :page="pageService"
      @handleResetForm="resetData"
    >
      <template slot="inputs">
        <el-form-item label="客户号：" prop="caseNumber">
          <el-input
            class="myselect"
            clearable
            @clear="onComplexInpClear('caseNumber')"
            :popper-append-to-body="false"
            collapse-tags
            multiple
            v-model="fitleValue.caseNumberValue"
            v-if="
              fitleValue.caseNumberValue && fitleValue.caseNumberValue.length
            "
            @remove-tag="
              (fitleValue.caseNumberValue = undefined),
                (teamModel.caseNumberList = undefined),
                (teamModel.caseNumber = ''),
                $forceUpdate()
            "
          >
          </el-input>
          <el-input
            v-model.trim="teamModel.caseNumber"
            placeholder="支持输入多个客户号"
            v-else
          >
            <i
              class="el-icon-notebook-2"
              slot="suffix"
              @click="
                (dialog.findMoreInfo = true),
                  (fitleValue.type = 'caseNumberValue'),
                  (fitleValue.title = '客户号'),
                  (fitleValue.code = 'caseNumberList')
              "
            ></i>
          </el-input>
        </el-form-item>
        <el-form-item label="uid：" prop="uid">
          <el-input
            class="myselect"
            clearable
            @clear="onComplexInpClear('uid')"
            :popper-append-to-body="false"
            collapse-tags
            multiple
            v-model="fitleValue.uidValue"
            v-if="fitleValue.uidValue && fitleValue.uidValue.length"
            @remove-tag="
              (fitleValue.uidValue = undefined),
                (teamModel.uidList = undefined),
                (teamModel.uid = ''),
                $forceUpdate()
            "
          >
          </el-input>
          <el-input
            v-model.trim="teamModel.uid"
            placeholder="支持输入多个uid"
            v-else
          >
            <i
              class="el-icon-notebook-2"
              slot="suffix"
              @click="
                (dialog.findMoreInfo = true),
                  (fitleValue.type = 'uidValue'),
                  (fitleValue.title = 'uid'),
                  (fitleValue.code = 'uidList')
              "
            ></i>
          </el-input>
        </el-form-item>
        <el-form-item label="客户姓名：" prop="customerName">
          <el-input v-model.trim="teamModel.customerName" clearable></el-input>
        </el-form-item>

        <el-form-item label="逾期天数：" prop="overdueDays">
          <el-input-number
            v-model="teamModel.overdueDaysMin"
            :controls="false"
            class="ipt-number"
          ></el-input-number>
          <span style="margin: 0 5px;">-</span>
          <el-input-number
            v-model="teamModel.overdueDaysMax"
            :controls="false"
            class="ipt-number"
          ></el-input-number>
        </el-form-item>
        <el-form-item label="手别：" prop="handLevel">
          <el-select v-model="teamModel.handLevel" clearable>
            <el-option
              v-for="(item, index) in handLevelList"
              :key="index"
              :label="item.paramName"
              :value="item.paramCode"
            ></el-option>
          </el-select>
        </el-form-item>

        <el-form-item label="客户标签：" prop="custTag">
          <el-input v-model="teamModel.custTag"></el-input>
        </el-form-item>

        <el-form-item label="案件状态：" prop="collectionStatus">
          <el-select v-model="teamModel.collectionStatus" clearable>
            <el-option label="出催" value="出催"></el-option>
            <el-option label="入催" value="入催"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="是否停催客户：" prop="stopCollectionStatus">
          <el-select v-model="teamModel.stopCollectionStatus" clearable>
            <el-option
              v-for="(item, index) in stopCollectionStatusOptions"
              :key="index"
              :label="item.name"
              :value="item.code"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="委外状态：" prop="customerStatus">
          <el-select v-model="teamModel.customerStatus" clearable>
            <el-option
              v-for="(item, index) in customerStatusOptions"
              :key="index"
              :label="item.name"
              :value="item.code"
            ></el-option>
          </el-select>
        </el-form-item>

        <el-form-item label="委外开始日期：" prop="entrustStartDate">
          <el-date-picker
            v-model="teamModel.entrustStartDate"
            value-format="yyyy-MM-dd"
            type="daterange"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            clearable
          ></el-date-picker>
        </el-form-item>
        <el-form-item label="委外到期日期：" prop="entrustEndDate">
          <el-date-picker
            v-model="teamModel.entrustEndDate"
            value-format="yyyy-MM-dd"
            type="daterange"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            clearable
          ></el-date-picker>
        </el-form-item>
      </template>
    </data-form>
    <data-box
      :data="teamData"
      @onPageChange="refreshData"
      :page="pageService"
      :multisort="true"
      rowKey="uidKey"
    >
      <template slot="columns">
        <el-table-column
          label="当天还款金额"
          show-overflow-tooltip
          sortable="custom"
          :formatter="row => (row.todayMoney ? row.todayMoney.toFixed(2) : '')"
          prop="todayMoney"
          width="120px"
        ></el-table-column>

        <el-table-column
          label="客户号"
          prop="caseNumber"
          show-overflow-tooltip
        ></el-table-column>
        <el-table-column
          label="uid"
          prop="uid"
          show-overflow-tooltip
        ></el-table-column>
        <el-table-column
          label="客户姓名"
          prop="customerName"
          show-overflow-tooltip
        ></el-table-column>
        <el-table-column
          label="批次号"
          prop="batchNo"
          show-overflow-tooltip
        ></el-table-column>
        <el-table-column
          label="手别"
          prop="handLevel"
          show-overflow-tooltip
          sortable="custom"
        ></el-table-column>
        <el-table-column
          label="案件状态"
          prop="collectionStatus"
          show-overflow-tooltip
        ></el-table-column>
        <el-table-column
          label="委外状态"
          prop="customerStatus"
          show-overflow-tooltip
          :formatter="formatterCustomerStatus"
        ></el-table-column>
        <el-table-column
          label="是否停催客户"
          prop="stopCollectionStatus"
          show-overflow-tooltip
          :formatter="formatterStopCollection"
        ></el-table-column>
        <el-table-column
          label="逾期天数"
          prop="overdueDays"
          width="100px"
          show-overflow-tooltip
          sortable="custom"
        ></el-table-column>
        <el-table-column
          label="订单笔数"
          prop="orderCount"
          show-overflow-tooltip
        ></el-table-column>
        <el-table-column
          label="委外开始日期"
          prop="entrustStartDate"
          :min-width="$helper.getColumnWidth(5)"
          show-overflow-tooltip
          sortable="custom"
        ></el-table-column>
        <el-table-column
          label="委外到期日期"
          prop="entrustEndDate"
          :min-width="$helper.getColumnWidth(5)"
          show-overflow-tooltip
          sortable="custom"
        ></el-table-column>
      </template>
    </data-box>

    <el-dialog
      @close="(fitleValue.value = undefined), (countLimit = false)"
      :title="fitleValue.title"
      :center="true"
      :visible.sync="dialog.findMoreInfo"
      width="500px"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
    >
      <div v-if="dialog.findMoreInfo">
        支持输入多条数据，每行一条，最多500条！
        <el-input
          type="textarea"
          :rows="5"
          v-model="fitleValue.value"
          @input="countLimit = false"
        >
        </el-input>
        <p v-if="countLimit" style="color: red">
          已输入{{
            this.fitleValue.value.split("\n")
              ? this.fitleValue.value.split("\n").length
              : ""
          }}条, 超出最大限制500条。
        </p>
        <div class="operate-buttons">
          <el-button
            @click="
              (dialog.findMoreInfo = false),
                (fitleValue.value = undefined),
                (countLimit = false)
            "
            class="bgf"
            >取消</el-button
          >
          <el-button @click="fitleValueConfirm">确定</el-button>
        </div>
      </div>
    </el-dialog>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Auth, Layout, Dependencies } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { ConstantConfigService } from "~/services/management-service/constantconfig.service";
import { OutsourceCaseService } from "~/services/outsource-service/outsource-case.service";
import CollectionResource from "~/components/queue-manage/collection-resource.vue";
import { nullStringToUndefined } from "~/utils/nullStringToUndefined";
import {
  stopCollectionStatusOptions,
  stopCollectionStatusEnum,
  customerStatusOptions,
  customerStatusEnum
} from "~/config/dictionaries/dictionaries.config";
import { namespace, State } from "vuex-class";
import { Watch } from "vue-property-decorator";

const Sort = namespace('sort');

@Auth(25158)
@Layout("workspace")
@Component({
  components: {
    CollectionResource
  }
})
export default class OutsourceTeamCasePool extends Vue {
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(ConstantConfigService) private constantConfigService: ConstantConfigService;
  @Dependencies(OutsourceCaseService) private outsourceCaseService: OutsourceCaseService;
  @Sort.State private multiSort;
  @State private userData

  private teamModel: any = {
    caseNumber: "",
    uid: "",
    queueCode: "",
    apiCustomer: "",
    overdueDaysMin: undefined,
    overdueDaysMax: undefined,
    collectionStatus: "",
    stopCollectionStatus: "",
    customerStatus: "",
    custTag: "",
    batchNo: "",
    handLevel: "",
    entrustEndDate: [],
    entrustStartDate: []
  };
  private handLevelList = [];
  private stopCollectionStatusOptions = stopCollectionStatusOptions;
  private customerStatusOptions = customerStatusOptions;
  private teamData: any = [];
  private obtainPhoneCodeList: any = [];
  private dialog = {
    findMoreInfo: false
  };

  private countLimit: boolean = false;
  private fitleValue: any = {
    value: "",
    type: "",
    code: ""
  };
  private routePath = this.$route.path;

  // 租户切换
  @Watch('userData.selectTenant.tenantName') private updateTenantName() {
    if (!this.userData.selectTenant) return;
    this.resetData();
    this.pageService.reset();
    this.teamData = [];
  }

  private async created() {
    this.pageService.pageSizeOpts = [20, 40, 60, 100, 200, 500];
    this.getConstant();
  }

  private formatterStopCollection(row, column) {
    return stopCollectionStatusEnum[row.stopCollectionStatus];
  }
  private formatterCustomerStatus(row, column) {
    return customerStatusEnum[row.customerStatus];
  }

  private refreshData(flag?, params?) {
    const dataOfModel = JSON.parse(JSON.stringify(this.teamModel));
    const {
      entrustEndDate,
      entrustStartDate,
      uid,
      uidList,
      caseNumber,
      caseNumberList,
      ...restData
    } = dataOfModel;
    const [entrustEndDateMin = "", entrustEndDateMax = ""] = Array.isArray(
      entrustEndDate
    )
      ? entrustEndDate
      : [];

    const [entrustStartDateMin = "", entrustStartDateMax = ""] = Array.isArray(
      entrustStartDate
    )
      ? entrustStartDate
      : [];

    const queryParams = {
      ...restData,
      entrustEndDateMin,
      entrustEndDateMax,
      entrustStartDateMin,
      entrustStartDateMax,
      uidList: uidList || (uid ? [uid] : undefined),
      caseNumberList: caseNumberList || (caseNumber ? [caseNumber] : undefined)
    };
    const oldSort = this.multiSort[this.routePath]
    this.outsourceCaseService
      .viewOutSourceAllCasePool(
        nullStringToUndefined(queryParams),
        this.pageService,
        oldSort
      )
      .subscribe(res => {
        this.teamData = Array.isArray(res) ? this.makeUidKeyForList(res) : [];
      });
  }

  private makeUidKeyForList(list: any[]) {
    return list.map((item, index) => ({
      ...item,
      uidKey: `${item.caseNumber}_${index}`
    }));
  }

  private resetData() {
    this.teamModel = {
      caseNumber: "",
      uid: "",
      overdueDaysMin: undefined,
      overdueDaysMax: undefined,
      collectionStatus: "",
      custTag: "",
      batchNo: "",
      handLevel: "",
      stopCollectionStatus: "",
      customerStatus: "",
      entrustEndDate: [],
      entrustStartDate: []
    };
    this.fitleValue = {};
  }

  private getConstant() {
    this.constantConfigService
      .queryConstant({ parentParamCode: "collectionHand", paramStatus: 1 })
      .subscribe(res => {
        this.handLevelList = Array.isArray(res.content) ? res.content : [];
      });
    this.constantConfigService
      .obtainPhoneCodeList({ size: 100 })
      .subscribe(res => {
        this.obtainPhoneCodeList = Array.isArray(res.content)
          ? res.content
          : [];
      });
  }

  private fitleValueConfirm() {
    const list: any[] = this.fitleValue?.value?.split("\n").filter(i => i);
    if (!list || !list.length) {
      return;
    }
    if (list.length > 500) {
      this.countLimit = true;
      return;
    }
    this.fitleValue[this.fitleValue.type] = ["批量数据"];
    this.teamModel[this.fitleValue.code] = list;
    this.teamModel[this.fitleValue.code.replace("List", "")] = "";
    this.dialog.findMoreInfo = false;
    this.fitleValue.value = "";
  }

  private onComplexInpClear(name) {
    this.fitleValue[name + "Value"] = undefined;
    this.teamModel[name + "List"] = undefined;
    this.teamModel[name] = "";
    this.$forceUpdate();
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
