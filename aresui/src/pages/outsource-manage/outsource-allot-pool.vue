<!-- 委外待分配池 -->
<template>
  <section class="page outsource-allot-pool">
    <data-form :model="poolModel" @onSearch="init(true)" :page="pageService" @handleResetForm="resetData">
      <template slot="inputs">
        <el-form-item label="客户号：" prop="caseNumber">
          <el-input
            clearable
            @clear="onComplexInpClear('caseNumber')"
            :popper-append-to-body="false"
            collapse-tags multiple
            v-model="fitleValue.caseNumberValue"
            v-if="fitleValue.caseNumberValue && fitleValue.caseNumberValue.length"
          ></el-input>
          <el-input v-model.trim="poolModel.caseNumber" placeholder="支持输入多个客户号" v-else>
            <i
              class="el-icon-notebook-2"
              slot="suffix"
              @click="dialog.findMoreInfo=true,fitleValue.type='caseNumberValue',fitleValue.title='客户号',fitleValue.code='caseNumberList'"
            ></i>
          </el-input>
        </el-form-item>
        <el-form-item label="uid：" prop="uid">
          <el-input
            clearable
            @clear="onComplexInpClear('uid')"
            :popper-append-to-body="false"
            collapse-tags
            multiple
            v-model="fitleValue.uidValue"
            v-if="fitleValue.uidValue && fitleValue.uidValue.length"
          ></el-input>
          <el-input v-model.trim="poolModel.uid" placeholder="支持输入多个uid" v-else>
            <i
              class="el-icon-notebook-2"
              slot="suffix"
              @click="dialog.findMoreInfo=true,fitleValue.type='uidValue',fitleValue.title='uid',fitleValue.code='uidList'"
            ></i>
          </el-input>
        </el-form-item>
        <el-form-item label="API标识：" prop="apiCustomer">
          <el-input v-model.trim="poolModel.apiCustomer"></el-input>
        </el-form-item>
        <el-form-item label="逾期天数：" prop="overdueDays">
          <el-input-number v-model="poolModel.overdueDaysMin" :controls="false" class="ipt-number"></el-input-number>
          <span style="margin: 0 5px;">-</span>
          <el-input-number v-model="poolModel.overdueDaysMax" :controls="false" class="ipt-number"></el-input-number>
        </el-form-item>
        <el-form-item label="逾期阶段：" prop="overdueStatus">
          <el-select v-model="poolModel.overdueStatus" multiple collapse-tags clearable>
            <el-option v-for="item in overdueStatusList" :key="item.value" :label="item.label" :value="item.value"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="规则码：" prop="ruleName">
          <el-input v-model="poolModel.ruleName"></el-input>
        </el-form-item>
        <el-form-item label="客户标签：" prop="custTag">
          <el-input v-model="poolModel.custTag"></el-input>
        </el-form-item>
        <el-form-item label="规避前手：" prop="preCompanyName">
          <div class="induce-box">
            <el-select v-model="poolModel.preInduce" class="select-min">
              <el-option label="包含" :value="1"></el-option>
              <el-option label="不包含" :value="2"></el-option>
            </el-select>
            <el-input v-model="poolModel.preCompanyName"></el-input>
          </div>
        </el-form-item>
        <el-form-item label="是否特殊客户：" prop="isSpecialCustomer">
          <el-select v-model="poolModel.isSpecialCustomer">
            <el-option label="是" value="0"></el-option>
            <el-option label="否" value="1"></el-option>
          </el-select>
        </el-form-item>
      </template>
    </data-form>
    <data-box :data="poolData" :selectionList.sync="selectionList" @onPageChange="refreshData(false)" ref="multipleTable" :page="pageService">
      <template slot="buttons">
        <el-button @click="batchOut" v-auth="25151001">批量委外</el-button>
        <el-button @click="allOut" v-auth="25151002">全量委外</el-button>
      </template>
      <template slot="caseTotalInfo">
        <div class="info-box">
          客户总数：
          <span class="show-num">{{caseAmount}}</span>
          ，欠款总金额：
          <span class="show-num">{{totalUnpaidAmount}}</span>
        </div>
      </template>
      <template slot="columns">
        <el-table-column label="客户号" prop="caseNumber" show-overflow-tooltip></el-table-column>
        <el-table-column label="uid" prop="uid" show-overflow-tooltip></el-table-column>
        <el-table-column label="API渠道集" prop="apiChannelList" show-overflow-tooltip></el-table-column>
        <el-table-column label="API标识" prop="apiCustomer" show-overflow-tooltip></el-table-column>
        <el-table-column label="客户姓名" prop="customerName" show-overflow-tooltip></el-table-column>
        <el-table-column label="逾期天数" prop="overdueDays" show-overflow-tooltip></el-table-column>
        <el-table-column label="逾期阶段" prop="overdueStatus" :formatter="row => $filter.dictConvert(`M${row.overdueStatus}`, 'OverduePeriodStatus')" show-overflow-tooltip></el-table-column>
        <el-table-column label="逾期总额" prop="totalOverdueAmount" show-overflow-tooltip></el-table-column>
        <el-table-column label="欠款总额" prop="totalUnpaidAmount" show-overflow-tooltip></el-table-column>
        <el-table-column label="规则码" prop="ruleName" show-overflow-tooltip></el-table-column>
        <el-table-column label="更新时间" prop="updatedAt" show-overflow-tooltip></el-table-column>
        <el-table-column label="城市" prop="customerCity" show-overflow-tooltip></el-table-column>
        <el-table-column label="操作">
          <template slot-scope="scope">
            <el-button type="text" @click="view(scope)" v-auth="25151003">查看</el-button>
          </template>
        </el-table-column>
      </template>
    </data-box>

    <!-- 委外分配 -->
    <el-dialog title="委外分配" :center="true" :visible.sync="dialog.allotFlag" @close="closeAllot"  width="820px" :close-on-click-modal="false" :close-on-press-escape="false">
      <outsource-allot @success="init(true)" @close="dialog.allotFlag = false" :caseAmount="selectedCaseAmount"
                       :totalUnpaidAmount="selectedTotalUnpaidAmount" :caseNumbers="caseNumbers" :isFullData="isFullData" :poolModel="poolModel" ref="outsource-allot"></outsource-allot>
    </el-dialog>
    <el-dialog
      @close="fitleValue.value=undefined,countLimit=false"
      :title="fitleValue.title"
      :center="true"
      :visible.sync="dialog.findMoreInfo"
      width="500px"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
    >
      <div v-if="dialog.findMoreInfo">
        支持输入多条数据，每行一条，最多500条！
        <el-input type="textarea" :rows="5" v-model="fitleValue.value" @input="countLimit=false">
        </el-input>
        <p v-if="countLimit" style="color: red">已输入{{this.fitleValue.value.split('\n') ? this.fitleValue.value.split('\n').length : ''}}条, 超出最大限制500条。</p>
        <div class="operate-buttons">
          <el-button @click="dialog.findMoreInfo=false, fitleValue.value=undefined,countLimit=false" class="bgf">取消</el-button>
          <el-button @click="fitleValueConfirm">确定</el-button>
        </div>
      </div>
    </el-dialog>
  </section>
</template>

<script lang="ts">
import Vue from 'vue';
import Component from 'vue-class-component';
import { Layout, Dependencies } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import OutsourceAllot from "~/components/system-manage/outsource-manage/outsource-allot.vue";
import { OutsourceCaseService } from "~/services/outsource-service/outsource-case.service";
import { namespace, State } from "vuex-class";
import { CustomerGroupManageService } from "~/services/domain-service/customer-group-manage.service";
import {nullStringToUndefined} from "~/utils/nullStringToUndefined";
import { WORK_TYPE, COLLECTION_TYPE, PEMISSION_TYPE } from "~/config/enum.config";
import { Watch } from "vue-property-decorator";

const SoftphoneMutations = namespace('softphone');
const CollectionWorkbenchStore = namespace('collection-workbench');

@Layout("workspace")
@Component({
  components: {
    OutsourceAllot
  }
})
export default class OursourceAllotPool extends Vue {
  @Dependencies(CustomerGroupManageService) private customerGroupManageService: CustomerGroupManageService;
  @CollectionWorkbenchStore.Mutation private setCaseEventType;
  @CollectionWorkbenchStore.Mutation private setSpecialSceneType;
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(OutsourceCaseService) private outsourceCaseService: OutsourceCaseService;
  @SoftphoneMutations.Mutation private setIsReadonly;
  @State private userData

  private poolModel: any = {
    caseNumber: "",
    caseNumberList: undefined,
    uid: "",
    uidList: undefined,
    queueCode: "",
    apiCustomer: "",
    overdueDaysMin: undefined,
    overdueDaysMax: undefined,
    overdueStatus: "",
    ruleName: "",
    custTag: "",
    preInduce: "",
    isSpecialCustomer: "",
    preCompanyName: ""
  };
  private isBatchOut=false;
  private overdueStatusList = [
    {
      value: "0",
      label: "M0"
    }, {
      value: "1",
      label: "M1"
    }, {
      value: "2",
      label: "M2"
    }, {
      value: "3",
      label: "M3"
    }, {
      value: "4",
      label: "M4"
    }, {
      value: "5",
      label: "M5"
    }, {
      value: "6",
      label: "M6"
    }, {
      value: "7",
      label: "M6+"
    }
  ];
  private poolData: any[] = [];
  private selectionList: any = [];
  private custTagInduceList: any = [];
  private caseAmount = 0;
  private totalUnpaidAmount = 0;
  private selectedCaseAmount = 0;
  private selectedTotalUnpaidAmount = 0;
  private dialog = {
    allotFlag: false,
    findMoreInfo: false
  };
  private caseNumbers = [];
  private isFullData = false;
  private countLimit: boolean = false;
  private fitleValue: any = {
    value: '',
    type: '',
    code: ''
  };

  // 租户切换
  @Watch('userData.selectTenant.tenantName') private updateTenantName(newVal, oldVal) {
    if (!this.userData.selectTenant) return;
    this.resetData();
    this.pageService.reset();
    (this.$refs['multipleTable'] as any).clearSelection();
    this.caseAmount = 0;
    this.totalUnpaidAmount = 0;
    this.poolData = [];
  }

  private created() {
    this.refreshData();
    this.getCaseAndAmount();
    // this.getAllCTList();
  }

  private init(params?) {
    this.refreshData(params);
    this.caseNumbers = this.selectionList.map(item => item.caseNumber)
    const caseNumber = this.caseNumbers.join(",");
    const copyParams: any = JSON.parse(JSON.stringify(this.poolModel));
    copyParams.overdueStatus = copyParams.overdueStatus ? copyParams.overdueStatus.join(',') : copyParams.overdueStatus;
    this.getCaseAndAmount(copyParams);
  }

  private getAllCTList() {
    this.customerGroupManageService
      .getEffectTags()
      .subscribe(data => {
        this.custTagInduceList = Array.isArray(data) ? data : [];
      });
  }

  private refreshData(params?) {
    if (params) {
      this.selectionList = [];
      this.selectedCaseAmount = 0;
       (this.$refs['multipleTable'] as any).clearSelection();
    }
    const copyParams: any = JSON.parse(JSON.stringify(this.poolModel));
    copyParams.overdueStatus = copyParams.overdueStatus ? copyParams.overdueStatus.join(',') : copyParams.overdueStatus;
    this.outsourceCaseService.tobeDistributedForOutSource(nullStringToUndefined(copyParams), this.pageService).subscribe(res => {
      this.poolData = Array.isArray(res) ? res : [];
    })
  }

  private getCaseAndAmount(params?) {
    this.outsourceCaseService.teamPoolCaseAndAmount(nullStringToUndefined(params) || this.poolModel).subscribe(res => {
      if (this.isBatchOut) {
        this.selectedCaseAmount = res.caseAmount;
        this.selectedTotalUnpaidAmount = res.totalUnpaidAmount;
      } else {
        this.caseAmount = res.caseAmount;
        this.totalUnpaidAmount = res.totalUnpaidAmount;
      }
      this.isBatchOut=false;
    })
  }

  private resetData() {
    this.poolModel = {
      caseNumber: "",
      caseNumberList: "",
      uid: "",
      uidList: "",
      overdueDaysMin: undefined,
      overdueDaysMax: undefined,
      overdueStatus: "",
      ruleName: "",
      custTag: "",
      preInduce: "",
      preCompanyName: "",
      specialCustomer: "",
      isSpecialCustomer: ""
    };
    this.fitleValue = {};
  }

  private view(scope) {
    this.setIsReadonly(true);
    this.setCaseEventType('OUTSOURCE');
    this.setSpecialSceneType('OUT-ASSIGNED');
    this.$router.push({
      path: `/collection-workbench/${this.$common.Encrypt(scope.row.caseNumber)}`,
      query: {
        uid: scope.row.uid,
        type: COLLECTION_TYPE.OUTER,
        from: WORK_TYPE.OUTER_ALLOT,
        permission: PEMISSION_TYPE.OUTER_WAIT_ALLOCATION_POOL
      }
    });
  }

  private closeAllot() {
    (this.$refs["outsource-allot"] as any).closeDialog();
  }

  private batchOut() {
    if (this.selectionList.length === 0) {
      this.$message("请选择案件");
      return;
    }
    this.isFullData = false;
    this.caseNumbers = this.selectionList.map(item => item.caseNumber)
    const caseNumber = this.caseNumbers.join(",");
    const copyParams: any = JSON.parse(JSON.stringify(this.poolModel));
    copyParams.overdueStatus = copyParams.overdueStatus ? copyParams.overdueStatus.join(',') : copyParams.overdueStatus;
    const params = { ...copyParams, caseNumber };
    this.isBatchOut = true;
    this.getCaseAndAmount(params);
    this.dialog.allotFlag = true;
  }

  private allOut() {
    if (this.poolData.length === 0) {
      this.$message("暂无数据可以操作");
      return;
    }
    this.isFullData = true;
    this.isBatchOut = true;
    const copyParams: any = JSON.parse(JSON.stringify(this.poolModel));
    copyParams.overdueStatus = copyParams.overdueStatus ? copyParams.overdueStatus.join(',') : copyParams.overdueStatus;
    this.getCaseAndAmount(copyParams);
    this.dialog.allotFlag = true;
  }

  private fitleValueConfirm() {
    const list: any[] = this.fitleValue?.value?.split('\n').filter(i => i);
    if (!list || !list.length) {
      return;
    }
    if (list.length > 500) {
      this.countLimit = true;
      return;
    }
    this.fitleValue[this.fitleValue.type] = ['批量数据'];
    this.poolModel[this.fitleValue.code] = list;
    this.poolModel[this.fitleValue.code.replace('List', '')] = '';
    this.dialog.findMoreInfo = false;
    this.fitleValue.value = '';
  }

  private onComplexInpClear(name) {
    this.fitleValue[name + 'Value'] = undefined;
    this.poolModel[name + 'List'] = undefined;
    this.poolModel[name] = '';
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
.induce-box {
  display: flex;
}
.select-min {
  width: 100px !important;
  margin-right: 10px;
}
.select-min /deep/ .el-input.el-input--suffix {
  width: 100% !important;
}
.info-box {
  background: #E7F7FF;
  border: 1px solid #BEE2F9;
  border-radius: 6px;
  margin: 10px 0;
  padding: 10px 30px;
  color: #606266;
  font-size: 14px;
  .show-num {
    color: #0D79FF;
    font-weight: bold;
  }
}
</style>
