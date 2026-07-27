<!-- 委外客户列表 -->
<template>
  <section class="page outsource-client-list" v-loading="loading">
    <data-form :model="clientModel"  @onSearch="refreshData" :page="pageService" @handleResetForm="resetData">
      <template slot="inputs">
        <el-form-item label="客户号：" prop="caseNumber">
          <el-input class="myselect" clearable @clear="onComplexInpClear('caseNumber')" :popper-append-to-body="false" collapse-tags multiple v-model="fitleValue.caseNumberValue" v-if="fitleValue.caseNumberValue && fitleValue.caseNumberValue.length" @remove-tag="fitleValue.caseNumberValue=undefined,clientModel.caseNumberList=undefined,clientModel.caseNumber='',$forceUpdate()">
          </el-input>
          <el-input v-model.trim="clientModel.caseNumber" placeholder="支持输入多个客户号" v-else>
            <i class="el-icon-notebook-2" slot="suffix" @click="dialog.findMoreInfo=true,fitleValue.type='caseNumberValue',fitleValue.title='客户号',fitleValue.code='caseNumberList'"></i>
          </el-input>
        </el-form-item>
        <el-form-item label="批次号：" prop="batchNo">
          <el-input class="myselect" clearable @clear="onComplexInpClear('batchNo')" :popper-append-to-body="false" collapse-tags multiple v-model="fitleValue.batchNoValue" v-if="fitleValue.batchNoValue && fitleValue.batchNoValue.length" @remove-tag="fitleValue.batchNoValue=undefined,clientModel.batchNoList=undefined,clientModel.batchNo='',$forceUpdate()">
          </el-input>
          <el-input v-model.trim="clientModel.batchNo" placeholder="支持输入多个批次号" v-else>
            <i class="el-icon-notebook-2" slot="suffix" @click="dialog.findMoreInfo=true,fitleValue.type='batchNoValue',fitleValue.title='批次号',fitleValue.code='batchNoList'"></i>
          </el-input>
        </el-form-item>
        <el-form-item label="uid：" prop="uid">
          <el-input class="myselect" clearable @clear="onComplexInpClear('uid')" :popper-append-to-body="false" collapse-tags multiple v-model="fitleValue.uidValue" v-if="fitleValue.uidValue && fitleValue.uidValue.length" @remove-tag="fitleValue.uidValue=undefined,clientModel.uidList=undefined,clientModel.uid='',$forceUpdate()">
          </el-input>
          <el-input v-model.trim="clientModel.uid" placeholder="支持输入多个uid" v-else>
            <i class="el-icon-notebook-2" slot="suffix" @click="dialog.findMoreInfo=true,fitleValue.type='uidValue',fitleValue.title='uid',fitleValue.code='uidList'"></i>
          </el-input>
        </el-form-item>
        <el-form-item label="外包公司：" prop="companyCode">
          <el-input class="myselect" clearable @clear="onComplexInpClear('companyCode')" :popper-append-to-body="false" collapse-tags multiple v-model="fitleValue.companyCodeValue" v-if="fitleValue.companyCodeValue && fitleValue.companyCodeValue.length" @remove-tag="fitleValue.companyCodeValue=undefined,clientModel.companyCodeList=undefined,clientModel.companyCode='',$forceUpdate()">
          </el-input>
          <el-input v-model.trim="clientModel.companyCode" placeholder="支持输入多个外包公司" v-else>
            <i class="el-icon-notebook-2" slot="suffix" @click="dialog.findMoreInfo=true,fitleValue.type='companyCodeValue',fitleValue.title='外包公司',fitleValue.code='companyCodeList'"></i>
          </el-input>
        </el-form-item>
        <el-form-item label="状态：" prop="customerStatus">
          <el-select v-model="clientModel.customerStatus" clearable>
            <el-option label="委外中" value="IN_THE_OUTSOURCING"></el-option>
            <el-option label="已留案" value="LEAVE_A_CASE"></el-option>
            <el-option label="已回收" value="RECOVERED"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="人工标识：" prop="manualFlag">
          <el-input v-model="clientModel.manualFlag"></el-input>
        </el-form-item>
        <el-form-item label="批次手别：" prop="handLevel">
          <el-select v-model="clientModel.handLevel" multiple collapse-tags clearable>
            <el-option v-for="(item, index) in handLevelList" :key="index" :label="item.paramName" :value="item.paramCode"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="规则码：" prop="ruleName">
          <el-input v-model="clientModel.ruleName"></el-input>
        </el-form-item>
        <el-form-item label="委外到期日期：" prop="entrustEndDate">
          <el-date-picker v-model="clientModel.entrustEndDate" value-format="yyyy-MM-dd" type="daterange" start-placeholder="开始日期" end-placeholder="结束日期" clearable></el-date-picker>
        </el-form-item>
        <el-form-item label="委外开始日期：" prop="entrustStartDate">
          <el-date-picker v-model="clientModel.entrustStartDate" value-format="yyyy-MM-dd" type="daterange" start-placeholder="开始日期" end-placeholder="结束日期" clearable></el-date-picker>
        </el-form-item>
        <el-form-item label="逾期天数：" prop="overdueDays">
          <el-input-number v-model="clientModel.overdueDaysMin" :controls="false" class="ipt-number"></el-input-number>
          <span style="margin: 0 5px;">-</span>
          <el-input-number v-model="clientModel.overdueDaysMax" :controls="false" class="ipt-number"></el-input-number>
        </el-form-item>
        <el-form-item label="逾期阶段：" prop="overdueStatus">
          <el-select v-model="clientModel.overdueStatus" multiple collapse-tags clearable>
            <el-option v-for="item in overdueStatusList" :key="item.value" :label="item.label" :value="item.value"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="实际回收日期" prop="approval">
          <el-date-picker v-model="clientModel.realityRecycle" value-format="yyyy-MM-dd" type="daterange" start-placeholder="开始日期" end-placeholder="结束日期" clearable></el-date-picker>
        </el-form-item>
      </template>
    </data-form>
    <data-box :data="clientData" rowKey="id" :selectionList.sync="selectionList" @onPageChange="changePage" :page="pageService" ref="outer-box">
      <template slot="buttons">
        <el-dropdown @command="dropdownClickHandle" style="margin-right: 10px">
          <el-button type="primary">
            收回<i class="el-icon-arrow-down el-icon--right"></i>
          </el-button>
          <el-dropdown-menu slot="dropdown">
            <el-dropdown-item command="takeBack('takeBackFlag')" v-auth="25153001">批量收回</el-dropdown-item>
            <el-dropdown-item :disabled="loading" command="takeBack('totalRecovery')" v-auth="25150001002">全量收回</el-dropdown-item>
          </el-dropdown-menu>
        </el-dropdown>
        <el-dropdown @command="dropdownClickHandle">
          <el-button type="primary">
            留案<i class="el-icon-arrow-down el-icon--right"></i>
          </el-button>
          <el-dropdown-menu slot="dropdown">
            <el-dropdown-item command="takeBack('leaveFlag')" v-auth="25153002">批量留案</el-dropdown-item>
            <el-dropdown-item :disabled="loading" command="takeBack('totalKeep')" v-auth="25150001001">全量留案</el-dropdown-item>
          </el-dropdown-menu>
        </el-dropdown>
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
        <el-table-column label="客户姓名" prop="customerName" show-overflow-tooltip></el-table-column>
        <el-table-column label="批次号" prop="batchNo" show-overflow-tooltip></el-table-column>
        <el-table-column label="规则码" prop="ruleName" show-overflow-tooltip></el-table-column>
        <el-table-column label="外包公司" prop="companyName" show-overflow-tooltip></el-table-column>
        <el-table-column label="状态" prop="customerStatus" :formatter="row => $filter.dictConvert(row.customerStatus, 'OutCustomerStatus')" show-overflow-tooltip></el-table-column>
        <el-table-column label="手别" prop="handLevel" show-overflow-tooltip></el-table-column>
        <el-table-column label="委外开始日期" prop="entrustStartDate" show-overflow-tooltip width="100"></el-table-column>
        <el-table-column label="委外到期日期" prop="entrustEndDate" show-overflow-tooltip width="100"></el-table-column>
        <el-table-column label="实际回收日期" prop="realityRecycleDate" show-overflow-tooltip width="100"></el-table-column>
        <el-table-column label="订单笔数" prop="orderCount" show-overflow-tooltip></el-table-column>
        <el-table-column label="逾期天数" prop="overdueDays" show-overflow-tooltip></el-table-column>
        <el-table-column label="逾期总额" prop="totalOverdueAmount" show-overflow-tooltip></el-table-column>
        <el-table-column label="欠款总额" prop="totalUnpaidAmount" show-overflow-tooltip></el-table-column>
        <el-table-column label="逾期阶段" prop="overdueStatus" :formatter="row => $filter.dictConvert(`M${row.overdueStatus}`, 'OverduePeriodStatus')" show-overflow-tooltip></el-table-column>
        <el-table-column label="人工标识" prop="manualFlag" show-overflow-tooltip></el-table-column>
        <el-table-column label="更新时间" prop="updatedAt" show-overflow-tooltip></el-table-column>
        <el-table-column label="操作" fixed="right">
          <template slot-scope="scope">
            <el-button type="text" @click="viewDetails(scope)" v-auth="25153003">进入</el-button>
          </template>
        </el-table-column>
      </template>
    </data-box>

    <!-- 收回 -->
    <el-dialog title="收回" :center="true" :visible.sync="dialog.takeBackFlag" width="500px" :close-on-click-modal="false" :close-on-press-escape="false">
      以选 <span>{{selectionList.length}}</span> 个客户，是否确认收回？
      <div class="confirm-button">
        <el-button @click="dialog.takeBackFlag = false" class="bgf">取 消</el-button>
        <el-button  :disabled="loading" @click="customerOperation('RECOVERED')">确 定</el-button>
      </div>
    </el-dialog>

    <!-- 留案 -->
    <el-dialog title="留案" :center="true" :visible.sync="dialog.leaveFlag" width="500px" :close-on-click-modal="false" :close-on-press-escape="false">
      <el-form :model="leaveModel" :rules="rules" label-width="110px" ref="leave-form">
        <el-form-item label="已选客户总数：" prop="selectedCustomNum">
          <span>{{selectionList.length}}</span>
        </el-form-item>
        <el-form-item label="委外到期日期：" prop="entrustEndDate">
          <span>{{leaveModel.entrustEndDate}}</span>
        </el-form-item>
        <el-form-item label="留案到期日期：" prop="leaveDueDate">
          <el-date-picker :picker-options="$common.datePickDisabledDateCustomer(leaveModel.entrustEndDateNew, 1)" placeholder="请选择日期" type="date" v-model="leaveModel.leaveDueDate" value-format="yyyy-MM-dd"></el-date-picker>
        </el-form-item>
      </el-form>
      <div class="confirm-button">
        <el-button @click="closeLeave" class="bgf">取 消</el-button>
        <el-button @click="customerOperation('LEAVE_A_CASE')">确 定</el-button>
      </div>
    </el-dialog>

    <!-- 全量留案 -->
    <el-dialog title="全量留案" :center="true" :visible.sync="dialog.totalKeep" width="500px" :close-on-click-modal="false" :close-on-press-escape="false">
      <el-form :model="leaveModel" :rules="rules" label-width="110px" ref="leave-form">
        <p style="font-size: 12px">已选客户总数：{{this.batchPre.count}}</p>
        <el-form-item label="留案到期日期：" prop="leaveDueDate">
          <el-date-picker placeholder="请选择日期" type="date" v-model="leaveModel.leaveDueDate" value-format="yyyy-MM-dd"></el-date-picker>
        </el-form-item>
      </el-form>
      <div class="confirm-button">
        <el-button @click="dialog.totalKeep=false,leaveModel.leaveDueDate=null" class="bgf">取 消</el-button>
        <el-button :disabled="loading" @click="takeBackAllCallback">确 定</el-button>
      </div>
    </el-dialog>
    <el-dialog
      @close="fitleValue.value=undefined,countLimit=false"
      :title="fitleValue.title" :center="true" :visible.sync="dialog.findMoreInfo" width="500px" :close-on-click-modal="false" :close-on-press-escape="false"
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
import { OutsourceCaseService } from "~/services/outsource-service/outsource-case.service";
import { ConstantConfigService } from "~/services/management-service/constantconfig.service";
import { namespace, State } from "vuex-class";
import { Form as ElForm } from "element-ui";
import { nullStringToUndefined } from '~/utils/nullStringToUndefined';
import { WORK_TYPE, COLLECTION_TYPE , PEMISSION_TYPE} from "~/config/enum.config";
import { Watch } from "vue-property-decorator";

const SoftphoneMutations = namespace('softphone');
const CollectionWorkbenchStore = namespace('collection-workbench');

@Layout("workspace")
@Component({
  components: {}
})
export default class OutsourceClientList extends Vue {
  @CollectionWorkbenchStore.Mutation private setCaseEventType;
  @CollectionWorkbenchStore.Mutation private setSpecialSceneType;

  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(OutsourceCaseService) private outsourceCaseService: OutsourceCaseService;
  @Dependencies(ConstantConfigService) private constantConfigService: ConstantConfigService;
  @State private userData

  @SoftphoneMutations.Mutation private setIsReadonly;

  private flagType: string = 'totalRecovery';
  private clientModel: any = {
    caseNumberList: undefined,
    batchNoList: undefined,
    uidList: undefined,
    companyCodeList: undefined,
    caseNumber: "",
    batchNo: "",
    companyCode: "",
    customerStatus: "",
    manualFlag: "",
    handLevel: [],
    ruleName: "",
    entrustEndDate: [],
    entrustStartDate: [this.$common.defaultDate("start", 90, true),this.$common.defaultDate("end", true)],
    overdueDaysMin: undefined,
    overdueDaysMax: undefined,
    overdueStatus: "",
    custTagInduce: "1",
    custTag: "",
    realityRecycle: undefined
  };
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
  private clientData: any = [];
  private caseAmount = 0;
  private batchPre: any = {};
  private totalUnpaidAmount = 0;
  private loading: boolean = false;
  private selectionList: any = [];
  private dialog = {
    takeBackFlag: false,
    totalKeep: false,
    leaveFlag: false,
    findMoreInfo: false
  };
  private leaveModel: any = {
    selectedCustomNum: 0,
    entrustEndDate: "",
    leaveDueDate: null
  };
  private rules = {
    leaveDueDate: [
      { required: true, message: "请选择留案到期日期", trigger: "change" }
    ]
  };
  private handLevelList = [];
  private countLimit: boolean = false;
  private fitleValue: any = {
    value: '',
    type: '',
    code: ''
  };

  @Watch('dialog', { deep: true }) private updateMessage(newDialog) {
    if(newDialog.leaveFlag || newDialog.totalKeep) {
      this.leaveModel = {
        ...this.leaveModel,
        leaveDueDate: null
      }
      const form = this.$refs['leave-form'] as ElForm;
      if (form && form.resetFields) {
        form.resetFields();
        form.validate()
      }
    }
  }

  // 租户切换
  @Watch('userData.selectTenant.tenantName') private updateTenantName(newVal, oldVal) {
    if (!this.userData.selectTenant) return;
    this.resetData();
    this.pageService.reset();
    (this.$refs['outer-box'] as any).clearSelection();
    this.caseAmount = 0;
    this.totalUnpaidAmount = 0;
    this.clientData = [];
  }

  private created() {
    this.pageService.pageSizeOpts = [20, 40, 60, 100, 200, 500]
    this.refreshData();

    this.getConstant();
  }

  private changePage (query, call) {
    this.refreshData()
  }

  private refreshData(query?, callback?) {
    if (query && query.resetSelectList) {
      this.selectionList = [];
    }
    this.selectionList = [];
    const [entrustEndDateMin = '', entrustEndDateMax = ''] = Array.isArray(this.clientModel.entrustEndDate) ? this.clientModel.entrustEndDate : [];
    const [entrustStartDateMin = '', entrustStartDateMax = ''] = Array.isArray(this.clientModel.entrustStartDate) ? this.clientModel.entrustStartDate : [];
    const [realityRecycleDateMin = '', realityRecycleDateMax = ''] = Array.isArray(this.clientModel.realityRecycle) ? this.clientModel.realityRecycle : [];
    const params = {
      caseNumberList: this.clientModel.caseNumberList,
      batchNoList: this.clientModel.batchNoList,
      uidList: this.clientModel.uidList,
      companyCodeList: this.clientModel.companyCodeList,
      batchNo: this.clientModel.batchNo,
      caseNumbers: this.clientModel.caseNumber,
      companyCode: this.clientModel.companyCode,
      customerStatus: this.clientModel.customerStatus,
      entrustStartDateMin,
      entrustStartDateMax,
      entrustEndDateMin,
      entrustEndDateMax,
      realityRecycleDateMin,
      realityRecycleDateMax,
      overdueDaysMin: this.clientModel.overdueDaysMin,
      overdueDaysMax: this.clientModel.overdueDaysMax,
      overdueStatus: this.clientModel.overdueStatus,
      handLevel: this.clientModel.handLevel.join(","),
      ruleName: this.clientModel.ruleName,
      uid: this.clientModel.uid,
      manualFlag: this.clientModel.manualFlag
    };
    params.overdueStatus = params.overdueStatus ? params.overdueStatus.join(',') : params.overdueStatus;
    if (callback) {
      this.loading = true;
      this.outsourceCaseService.customerOperationBatchPre(params).subscribe(res => {
        this.loading = false;
        if (res.msg) {
          this.$message(res.msg);
          return;
        }
        this.batchPre = res;
        if (callback === 1) {
          this.takeBackAllCallback();
        } else if (callback === 2) {
          this.dialog.totalKeep = true;
        }
      }, () => {
        this.loading = false;
      })
    } else {
      this.outsourceCaseService.viewOutSourceCustomer(nullStringToUndefined(params), this.pageService).subscribe(res => {
        this.clientData = Array.isArray(res) ? res : [];
      })
    }
     this.getCaseAndAmount();
  }

  private getConstant() {
    this.constantConfigService.queryConstant({ parentParamCode: "collectionHand", paramStatus: 1 }).subscribe(res => {
      this.handLevelList = Array.isArray(res.content) ? res.content : [];
    })
  }

  private getCaseAndAmount() {
    const [entrustEndDateMin = '', entrustEndDateMax = ''] = Array.isArray(this.clientModel.entrustEndDate) ? this.clientModel.entrustEndDate : [];
    const [entrustStartDateMin = '', entrustStartDateMax = ''] = Array.isArray(this.clientModel.entrustStartDate) ? this.clientModel.entrustStartDate : [];
    const [realityRecycleDateMin = '', realityRecycleDateMax = ''] = Array.isArray(this.clientModel.realityRecycle) ? this.clientModel.realityRecycle : [];

    const params = {
      caseNumberList: this.clientModel.caseNumberList,
      batchNoList: this.clientModel.batchNoList,
      uidList: this.clientModel.uidList,
      companyCodeList: this.clientModel.companyCodeList,
      batchNo: this.clientModel.batchNo,
      caseNumbers: this.clientModel.caseNumber,
      companyCode: this.clientModel.companyCode,
      customerStatus: this.clientModel.customerStatus,
      entrustStartDateMin,
      entrustStartDateMax,
      entrustEndDateMin,
      entrustEndDateMax,
      realityRecycleDateMin,
      realityRecycleDateMax,
      overdueDaysMin: this.clientModel.overdueDaysMin,
      overdueDaysMax: this.clientModel.overdueDaysMax,
      overdueStatus: this.clientModel.overdueStatus,
      handLevel: this.clientModel.handLevel.join(","),
      ruleName: this.clientModel.ruleName,
      uid: this.clientModel.uid,
      manualFlag: this.clientModel.manualFlag
    };
    params.overdueStatus = params.overdueStatus ? params.overdueStatus.join(',') : params.overdueStatus;
    this.outsourceCaseService.customerCaseAndAmount(nullStringToUndefined(params)).subscribe(res => {
      this.caseAmount = res.caseAmount;
      this.totalUnpaidAmount = res.totalUnpaidAmount;
    })
  }

  private resetData() {
    this.clientModel = {
      caseNumber: "",
      batchNo: "",
      companyCode: "",
      customerStatus: "",
      entrustEndDate: [],
      entrustStartDate: [this.$common.defaultDate("start", 90, true),this.$common.defaultDate("end", true)],
      overdueDaysMin: undefined,
      overdueDaysMax: undefined,
      overdueStatus: "",
      custTagInduce: "1",
      custTag: "",
      handLevel: []
    };
    this.fitleValue = {};
  }

  private dropdownClickHandle(command) {
    switch (command) {
      case "takeBack('takeBackFlag')": this.takeBack('takeBackFlag');break
      case "takeBack('totalRecovery')": this.totalRecovery('totalRecovery');break
      case "takeBack('leaveFlag')": this.takeBack('leaveFlag');break
      case "takeBack('totalKeep')": this.totalRecovery('totalKeep');break
    }
  }

  private takeBackAllCallback() {
    const [entrustEndDateMin = '', entrustEndDateMax = ''] = Array.isArray(this.clientModel.entrustEndDate) ? this.clientModel.entrustEndDate : [];
    const [entrustStartDateMin = '', entrustStartDateMax = ''] = Array.isArray(this.clientModel.entrustStartDate) ? this.clientModel.entrustStartDate : [];
    const params = {
      caseNumberList: this.clientModel.caseNumberList,
      batchNoList: this.clientModel.batchNoList,
      uidList: this.clientModel.uidList,
      companyCodeList: this.clientModel.companyCodeList,
      batchType: this.flagType,
      leaveDueDate: this.leaveModel.leaveDueDate,
      batchNo: this.clientModel.batchNo,
      caseNumbers: this.clientModel.caseNumber,
      companyCode: this.clientModel.companyCode,
      customerStatus: this.clientModel.customerStatus,
      entrustStartDateMin,
      entrustStartDateMax,
      entrustEndDateMin,
      entrustEndDateMax,
      overdueDaysMin: this.clientModel.overdueDaysMin,
      overdueDaysMax: this.clientModel.overdueDaysMax,
      overdueStatus: this.clientModel.overdueStatus ? this.clientModel.overdueStatus.join(',') : this.clientModel.overdueStatus,
      handLevel: this.clientModel.handLevel.join(","),
      ruleName: this.clientModel.ruleName,
      uid: this.clientModel.uid,
      manualFlag: this.clientModel.manualFlag
    };
    if (this.flagType === 'totalRecovery') {
      this.$confirm(`已选${this.batchPre.count}个客户，是否确认收回?`, "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
      }).then(() => {
        this.loading = true;
        this.outsourceCaseService.customerOperationBatch(params).subscribe(res => {
          this.$message.success('成功！');
          this.loading = false;
          this.refreshData();
        }, () => {
          this.loading = false;
        })
      }).catch(() => {
        return;
      })
    } else {
      this.loading = true;
      this.dialog.totalKeep = false;
      if (new Date(this.batchPre.leaveDueDate.substr(0, 10)).getTime() <= new Date(this.leaveModel.leaveDueDate).getTime()) {
        this.outsourceCaseService.customerOperationBatch(params).subscribe(res => {
          this.$message.success('成功！');
          this.loading = false;
          this.refreshData();
        }, () => {
          this.loading = false;
        })
      } else {
        this.loading = false;
        this.$message.error(`留案时间必须大于等于${this.batchPre.leaveDueDate}`)
      }
    }
  }

  private async totalRecovery(flagType) {
    if (!this.clientModel.customerStatus) {
      this.$message('仅支持对至少带有“状态”查询条件的筛选结果，进行全量操作');
      this.dialog.totalKeep = false;
      return;
    }
    if (this.clientModel.customerStatus === 'RECOVERED') {
      this.$message('请选择”委外中“或”已留案“状态的客户');
      return;
    }
    this.flagType = flagType;
    if (flagType === 'totalRecovery') {
      this.refreshData({},  1);
    } else {
      this.refreshData({},  2);
    }
  }

  private takeBack(flagType) {
    if (this.selectionList.length === 0) {
      this.$message("请选择客户");
      return;
    }
    const isPending = this.selectionList.every(item => item.customerStatus === "IN_THE_OUTSOURCING" || item.customerStatus === "LEAVE_A_CASE");
    if (!isPending) {
      this.$message("请选择【委外中】或【已留案】状态的客户");
      return;
    }
    if (flagType === "leaveFlag") {
      const entrustEndDateList = this.selectionList.map(item => new Date(item.entrustEndDate).getTime());
      const maxValue = Math.max(...entrustEndDateList);
      this.leaveModel = {
        ...this.leaveModel,
        entrustEndDate: this.$common.formatDate('yyyy-mm-dd',  new Date(maxValue)),
        entrustEndDateNew: new Date(this.$common.formatDate('yyyy-mm-dd',  new Date(maxValue))) <  new Date(this.$common.formatDate('yyyy-mm-dd',  new Date())) ?
        this.$common.formatDate('yyyy-mm-dd',  new Date()) : this.$common.formatDate('yyyy-mm-dd',  new Date(maxValue))
      }
    }
    this.dialog[flagType] = true;
  }

  private validLeave(customerStatus) {
    return new Promise(resolve => {
      if (customerStatus === "LEAVE_A_CASE") {
        const form = this.$refs['leave-form'] as ElForm;
        form.validate(valid => {
          if (valid) {
            resolve(true);
          } else {
            resolve(false);
          }
        })
      } else {
        resolve(true);
      }
    })
  }

  private async customerOperation(customerStatus) {
    const valid = await this.validLeave(customerStatus);
    if (!valid) {
      return;
    }
    const customerOptRequests = this.selectionList.map(item => {
      return { batchNo: item.batchNo, caseNumber: item.caseNumber };
    });
    const params = { customerOptRequests, customerStatus, leaveDueDate: "" };
    if (customerStatus === "LEAVE_A_CASE") {
      if (new Date(this.$common.formatDate('yyyy-mm-dd',  new Date(this.leaveModel.leaveDueDate))) <  new Date(this.$common.formatDate('yyyy-mm-dd',  new Date()))) {
        this.$message('批量留案日期不得小于当天')
        return
      }
      params.leaveDueDate = this.leaveModel.leaveDueDate;
    }
    this.outsourceCaseService.customerOperation(params).subscribe(res => {
      this.dialog = {
        takeBackFlag: false,
        leaveFlag: false,
        totalKeep: false,
        findMoreInfo: false
      };
      this.refreshData({ resetSelectList: true });
      this.closeLeave();
    })
  }

  private viewDetails(scope) {
    this.setIsReadonly(true);
    this.setCaseEventType('OUTER-TEAM');
    this.setSpecialSceneType('OUTER-CLIENT');
    this.$router.push({
      path: `/collection-workbench/${this.$common.Encrypt(scope.row.caseNumber)}`,
      query: {
        uid: scope.row.uid,
        type: COLLECTION_TYPE.OUTER,
        from: WORK_TYPE.OUTER_USER,
        permission: PEMISSION_TYPE.OUTER_CUSTOMER_LIST
      }
    });
  }

  private closeLeave() {
    const form = this.$refs['leave-form'] as ElForm;
    if (form && form.resetFields) {
      form.resetFields();
    }
    this.dialog.leaveFlag = false;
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
    this.clientModel[this.fitleValue.code] = list;
    this.clientModel[this.fitleValue.code.replace('List', '')] = '';
    this.dialog.findMoreInfo = false;
    this.fitleValue.value = '';
  }

  private onComplexInpClear(name) {
    this.fitleValue[name + 'Value'] = undefined;
    this.clientModel[name + 'List'] = undefined;
    this.clientModel[name] = '';
    this.$forceUpdate();
  }
}
</script>

<style lang='less' scoped>
.ipt-number {
  width: 82px;
}
.ipt-number /deep/ .el-input {
  width: 82px !important;
  margin: 0 !important;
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
