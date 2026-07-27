<!-- 全部案件池 -->
<template>
  <section class="page all-case-pool">
    <data-form :model="allCaseModel" @onSearch="refreshData()" :page="pageService" @handleResetForm="resetData">
      <template slot="inputs">
        <el-form-item label="客户号：" prop="caseNumber">
          <el-select class="myselect" :popper-append-to-body="false" collapse-tags multiple v-model="allCaseModel.caseNumberValue" v-if="allCaseModel.caseNumberValue && allCaseModel.caseNumberValue.length" @remove-tag="$nextTick(() => fitleValue.caseNumberValue=undefined,allCaseModel.caseNumberList=undefined,allCaseModel.caseNumber='',$forceUpdate())">
          </el-select>
          <el-input v-model.trim="allCaseModel.caseNumber" v-else>
            <i class="el-icon-notebook-2" slot="suffix" @click="dialog.findMoreInfo=true,fitleValue.type='caseNumberValue',fitleValue.title='客户号',fitleValue.code='caseNumberList'"></i>
          </el-input>
        </el-form-item>
        <el-form-item label="客户姓名：" prop="customerName">
          <el-input v-model.trim="allCaseModel.customerName"></el-input>
        </el-form-item>
        <el-form-item label="uid：" prop="uid">
          <el-select class="myselect" :popper-append-to-body="false" collapse-tags multiple v-model="allCaseModel.uidValue" v-if="allCaseModel.uidValue && allCaseModel.uidValue.length" @remove-tag="fitleValue.uidValue=undefined,allCaseModel.uidList=undefined,allCaseModel.uid='',$forceUpdate()">
          </el-select>
          <el-input v-model.trim="allCaseModel.uid" v-else>
            <i class="el-icon-notebook-2" slot="suffix" @click="dialog.findMoreInfo=true,fitleValue.type='uidValue',fitleValue.title='uid',fitleValue.code='uidList'"></i>
          </el-input>
        </el-form-item>
        <el-form-item label="规则名称：" prop="ruleName">
          <el-input v-model.trim="allCaseModel.ruleName"></el-input>
        </el-form-item>
        <el-form-item label="逾期天数：" prop="overdueDays">
          <el-input-number v-model="allCaseModel.overdueDaysMin" :controls="false" class="ipt-number"></el-input-number>
          <span style="margin: 0 5px;">-</span>
          <el-input-number v-model="allCaseModel.overdueDaysMax" :controls="false" class="ipt-number"></el-input-number>
        </el-form-item>
        <el-form-item label="逾期阶段：" prop="overdueStatusClone">
          <el-select v-model="overdueStatusClone" multiple collapse-tags clearable>
            <el-option v-for="item in overdueStatusList" :key="item.value" :label="item.label" :value="item.value"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="逾期总金额：" prop="totalOverdueAmount">
          <el-input-number v-model="allCaseModel.overMoneyMin" :controls="false" class="ipt-number"></el-input-number>
          <span style="margin: 0 5px;">-</span>
          <el-input-number v-model="allCaseModel.overMoneyMax" :controls="false" class="ipt-number"></el-input-number>
        </el-form-item>
        <el-form-item label="欠款总金额：" prop="totalAmountOwed">
          <el-input-number v-model="allCaseModel.totalUnpaidAmountMin" :controls="false" class="ipt-number"></el-input-number>
          <span style="margin: 0 5px;">-</span>
          <el-input-number v-model="allCaseModel.totalUnpaidAmountMax" :controls="false" class="ipt-number"></el-input-number>
        </el-form-item>
        <el-form-item label="案件状态：" prop="collectionStatus">
          <el-select v-model="allCaseModel.collectionStatus" clearable>
            <el-option label="出催" value="出催"></el-option>
            <el-option label="入催" value="入催"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="客户标签：" prop="custTag">
          <el-input v-model.trim="allCaseModel.custTag"></el-input>
        </el-form-item>
        <el-form-item label="留存到期日期：">
          <el-date-picker v-model.trim="saveDate" type="daterange" range-separator="-" value-format="yyyy-MM-dd"></el-date-picker>
        </el-form-item>
        <el-form-item label="催收员：" prop="currentCollectorRealName">
          <el-input v-model.trim="allCaseModel.currentCollectorRealName"></el-input>
        </el-form-item>
        <el-form-item label="协催催收员：" prop="assistCollectorRealName">
          <el-input v-model.trim="allCaseModel.assistCollectorRealName"></el-input>
        </el-form-item>
        <el-form-item label="协催到期日期：">
          <el-date-picker v-model="helpCollectionDate" type="daterange" range-separator="-" value-format="yyyy-MM-dd"></el-date-picker>
        </el-form-item>
        <el-form-item label="API标识：" prop="apiCustomer">
          <el-input v-model.trim="allCaseModel.apiCustomer"></el-input>
        </el-form-item>
        <el-form-item label="分案时间：" prop="distributeTime">
          <el-date-picker type="daterange" :editable="false" v-model="allCaseModel.distributeTime" placeholder="选择日期时间" clearable>
          </el-date-picker>
        </el-form-item>
        <el-form-item label="最近电话码时间:" prop="latelyFollowupTime">
          <el-date-picker type="datetimerange" :editable="false" v-model="allCaseModel.latelyFollowupTime" value-format="yyyy-MM-dd HH:mm:ss" :default-time="['00:00:00','23:59:59']" placeholder="选择日期时间" clearable>
          </el-date-picker>
        </el-form-item>
        <el-form-item label="当日跟进状态：" prop="followupStatus">
          <el-select v-model="allCaseModel.followupStatus" clearable>
            <el-option v-for="{index,name,code} in $dict.getDictData('FollowupStatus')" :label="name" :value="code" :key="index"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="承诺还款留案案件：" label-width='150px' prop="isRetainedCase">
          <el-select v-model="allCaseModel.isRetainedCase" clearable>
            <el-option label="是" value="true"></el-option>
            <el-option label="否" value="false"></el-option>
          </el-select>
        </el-form-item>
      </template>
    </data-form>
    <data-box :data="allCaseList" :selectionList.sync="selectionList" @onPageChange="refreshData" :page="pageService" hiddenIndex ref="data-box">
      <template slot="buttons">
        <el-button @click="handStop(206005)" :disabled="selectionList.length === 0" v-auth="206005">手工停呼</el-button>
        <el-button @click="handworkFn" :disabled="selectionList.length === 0" v-auth="206001">手工分配</el-button>
        <el-button @click="uploadFn" v-auth="206002">上传分配</el-button>
        <el-button @click="recyleFn" :disabled="selectionList.length === 0" v-auth="206003">回收案件</el-button>
      </template>
      <template slot="columns">
        <el-table-column label="客户号" prop="caseNumber" show-overflow-tooltip></el-table-column>
        <el-table-column label="Uid" prop="uid" show-overflow-tooltip></el-table-column>
        <el-table-column label="客户姓名" prop="customerName" show-overflow-tooltip></el-table-column>
        <el-table-column label="案件状态" prop="collectionStatus" show-overflow-tooltip></el-table-column>
        <el-table-column label="当天还款金额" prop="todayMoney" show-overflow-tooltip width="100px"></el-table-column>
        <el-table-column label="规则名称" prop="ruleName" show-overflow-tooltip></el-table-column>
        <el-table-column label="留存到期日期" prop="caseExpireDate" show-overflow-tooltip width="100px"></el-table-column>
        <el-table-column label="催收员" prop="currentCollectorRealName" show-overflow-tooltip></el-table-column>
        <el-table-column label="协催催收员" prop="assistCollectorRealName" show-overflow-tooltip width="90px"></el-table-column>
        <el-table-column label="协催到期日期" prop="assistCaseExpireDate" show-overflow-tooltip width="100px"></el-table-column>
        <el-table-column label="逾期天数" prop="overdueDays" show-overflow-tooltip></el-table-column>
        <el-table-column label="逾期阶段" prop="overdueStatus" :formatter="row => $filter.dictConvert(`M${row.overdueStatus}`, 'OverduePeriodStatus')" show-overflow-tooltip></el-table-column>
        <el-table-column label="逾期总金额" prop="totalOverdueAmount" :formatter="row => row.totalOverdueAmount && row.totalOverdueAmount.toFixed ? row.totalOverdueAmount.toFixed(2) : ''" show-overflow-tooltip width="90px"></el-table-column>
        <el-table-column label="欠款总金额" prop="totalUnpaidAmount" :formatter="row => row.totalUnpaidAmount && row.totalUnpaidAmount.toFixed ? row.totalUnpaidAmount.toFixed(2) : ''" show-overflow-tooltip width="90px"></el-table-column>
        <el-table-column label="电话码" prop="phoneCode" show-overflow-tooltip>
          <template slot-scope="scope">
            <span>{{getTelCodeName(scope.row.phoneCode)}}</span>
          </template>
        </el-table-column>
        <el-table-column label="最近电话码时间" prop="latelyFollowupTime" show-overflow-tooltip width="110px"></el-table-column>
        <el-table-column
          label="承诺还款留案案件"
          prop="ptpRetainedCaseFlag"
          width="150px"
          show-overflow-tooltip
        >
          <template slot-scope="scope">
            <span>{{getPtpRetainedCase(scope.row.ptpRetainedCaseFlag)}}</span>
          </template>
        </el-table-column>
        <el-table-column prop="distributeTime" label="分案时间" :formatter="(row) => $filter.dateTimeFormat(row.distributeTime)" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip> </el-table-column>
        <el-table-column label="API渠道集" prop="apiChannelList" show-overflow-tooltip></el-table-column>
        <el-table-column label="API标识" prop="apiCustomer" show-overflow-tooltip></el-table-column>
        <el-table-column label="操作" fixed="right">
          <template slot-scope="scope">
            <el-button type="text" v-auth="206004" @click="viewDetails(scope.row)">进入</el-button>
          </template>
        </el-table-column>
      </template>
    </data-box>
    <!-- 手工分配 -->
    <el-dialog title="手工分配" @close="closeHandwork('handwork-dom')" :center="true" :visible.sync="dialog.handworkFlag" width="1000px" :close-on-click-modal="false" :close-on-press-escape="false" destroy-on-close>
      <tel-collection-allocation :entranceType="'TEL_ALL'" :urlid="206001" :model="handworkModel" :caseNumbers="caseNumbers" type="handworkAllocation" @success="refreshData({resetSelectList: true})" @close="dialog.handworkFlag = false" v-if="dialog.handworkFlag" ref="handwork-dom"></tel-collection-allocation>
    </el-dialog>
    <!-- 上传分配 -->
    <el-dialog title="上传分配" @close="closeHandwork('upload-dom')" :center="true" :visible.sync="dialog.uploadFlag" width="1000px" :close-on-click-modal="false" :close-on-press-escape="false" destroy-on-close>
      <tel-collection-allocation :entranceType="'TEL_ALL'" :urlid="206002" :model="uploadModel" :uploadUrl="uploadUrl" :caseNumbers="caseNumbers" type="uploadAllocation" @sendUploadParams="getUploadParams" @success="refreshData({resetSelectList: true})" @close="dialog.uploadFlag = false" v-if="dialog.uploadFlag" ref="upload-dom"></tel-collection-allocation>
    </el-dialog>
    <!-- 手动回收 -->
    <el-dialog title="回收案件" @close="closeHandwork('recyle-case')" :center="true" :visible.sync="dialog.recyleFlag" width="500px" :close-on-click-modal="false" :close-on-press-escape="false">
      <recyle-case :urlid="206003" :selectionList="selectionList" :selectedCaseSum="selectedCaseSum" :mainSum="mainSum" :helpSum="helpSum" :mainAndHelpSum="mainAndHelpSum" @success="refreshData({resetSelectList: true})" @close="dialog.recyleFlag = false" ref="recyle-case"></recyle-case>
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
import Vue from "vue";
import Component from "vue-class-component";
import { Auth, Layout, Dependencies } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { TelCaseManageService } from "~/services/domain-service/tel-case-manage.service";
import { SortService } from "~/utils/sort.service";
import { namespace, State } from "vuex-class";
import TelCollectionAllocation from "~/components/telephone-collection-manage/tel-collection-allocation.vue";
import RecyleCase from "~/components/telephone-collection-manage/recyle-case.vue";
import app from "~/config/app.config";
import { NetService } from "~/utils/net.service";
import { commonService } from "~/config/server";
import { WORK_TYPE, COLLECTION_TYPE ,PEMISSION_TYPE } from "~/config/enum.config";
import { Watch } from "vue-property-decorator";

const SoftphoneMutations = namespace('softphone');
const CollectionWorkbenchStore = namespace('collection-workbench');
@Auth(206)
@Layout("workspace")
@Component({
  components: {
    TelCollectionAllocation,
    RecyleCase
  }
})
export default class AllCasePool extends Vue {
  @CollectionWorkbenchStore.Mutation private setCaseEventType;
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(TelCaseManageService) private telCaseManageService: TelCaseManageService;
  @Dependencies(SortService) private sortService: SortService;


  @State private telCodeList;
  @State private userData

  @SoftphoneMutations.Mutation private setIsReadonly;

  private allCaseModel: any = {
    caseNumber: "",
    caseNumberValue: undefined,
    customerName: "",
    uid: "",
    uidValue: undefined,
    currentCollectorRealName: "",
    assistCollectorRealName: "",
    caseExpireDateStart: "",
    caseExpireDateEnd: "",
    assistCaseExpireDateStart: "",
    assistCaseExpireDateEnd: "",
    overMoneyMin: undefined,
    overMoneyMax: undefined,
    totalUnpaidAmountMin: undefined,
    totalUnpaidAmountMax: undefined,
    custTag: "",
    overdueDaysMin: undefined,
    overdueDaysMax: undefined,
    overdueStatus: "",
    collectionStatus: "",
    distributeTime: [],
    latelyFollowupTime: [],
    followupStatus: '',
    isRetainedCase: undefined,
    // apiChannelList: "",
    apiCustomer: "",
  };
  private saveDate: any = null;
  private fitleValue: any = {
    value: '',
    type: '',
    code: ''
  };
  private countLimit: boolean = false
  private helpCollectionDate: any = null;
  private allCaseList: any = [];
  private selectionList: any = [];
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
  private overdueStatusClone = [];
  private dialog = {
    findMoreInfo: false,
    handworkFlag: false,
    uploadFlag: false,
    recyleFlag: false,
    handStopFlag: false
  };
  private handworkModel = {
    caseSum: 0,
    overdueAmountSum: 0,
    turnProperty: "",
    ruleCode: "",
    helpDate: "",
    distributionMode: "",
    selectedNum: 0
  };
  private uploadModel = {
    caseSum: 0,
    overdueAmountSum: 0,
    turnProperty: "",
    ruleCode: "",
    helpDate: "",
    distributionMode: "",
    selectedNum: 0
  };
  private caseNumbers: any = [];
  private selectedCaseSum = 0;
  private mainSum = 0;
  private helpSum = 0;
  private mainAndHelpSum = 0;

  // 租户切换
  @Watch('userData.selectTenant.tenantName') private updateTenantName() {
    if (!this.userData.selectTenant) return;
    this.resetData();
    this.pageService.reset();
    (this.$refs['data-box'] as any).clearSelection();
    this.allCaseList = [];
  }

  private get getTelCodeName() {
    return code => {
      if (!Array.isArray(this.telCodeList)) return '';
      const idx = this.telCodeList.findIndex(item => item.telephoneCode === code);
      return idx > -1 ? this.telCodeList[idx].phoneCodeParaphrase : "";
    }
  }
  private get getPtpRetainedCase() {
    return ptpRetainedCaseFlag => ptpRetainedCaseFlag ? '是' : '否'
  }

  private get uploadUrl() {
    return [
      app.url.server,
      NetService.generateRequestUrl(
        commonService.uploadFileController.uploadLocalAll
      ),
    ].join("/");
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
    this.allCaseModel[this.fitleValue.type] = ['批量数据'];
    this.allCaseModel[this.fitleValue.code] = list;
    this.allCaseModel[this.fitleValue.code.replace('List', '')] = '';
    this.dialog.findMoreInfo = false;
    this.fitleValue.value = '';
  }
  private created() {
    // this.refreshData();
  }

  private refreshData(params?) {
    this.selectionList = [];
    try {
      if (params && params.resetSelectList) {
        this.selectionList = [];
      }
      this.$set(this.allCaseModel, 'distributeTimeStart', this.$filter.dateRanageFormat(this.allCaseModel.distributeTime).start);
      this.$set(this.allCaseModel, 'distributeTimeEnd', this.$filter.dateRanageFormat(this.allCaseModel.distributeTime).end);
      const latelyFollowupTime = this.allCaseModel.latelyFollowupTime;
      const [latelyFollowupTimeStart = '', latelyFollowupTimeEnd = ''] = Array.isArray(latelyFollowupTime) ? latelyFollowupTime : [];
      this.$set(this.allCaseModel, 'latelyFollowupTimeStart', latelyFollowupTimeStart);
      this.$set(this.allCaseModel, 'latelyFollowupTimeEnd', latelyFollowupTimeEnd);
      this.allCaseModel.overdueStatus = this.overdueStatusClone.join(",");
      const [caseExpireDateStart = '', caseExpireDateEnd = ''] = Array.isArray(this.saveDate) ? this.saveDate : [];
      this.allCaseModel.caseExpireDateStart = caseExpireDateStart;
      this.allCaseModel.caseExpireDateEnd = caseExpireDateEnd;
      const [assistCaseExpireDateStart = '', assistCaseExpireDateEnd = ''] = Array.isArray(this.helpCollectionDate) ? this.helpCollectionDate : [];
      this.allCaseModel.assistCaseExpireDateStart = assistCaseExpireDateStart;
      this.allCaseModel.assistCaseExpireDateEnd = assistCaseExpireDateEnd;
      const param = {};
      Object.keys(this.allCaseModel).map((item) => {
        if (this.allCaseModel[item] !== undefined && this.allCaseModel[item] !== null && this.allCaseModel[item].length !== 0 && this.allCaseModel[item] !== '') {
          param[item] = this.allCaseModel[item];
        }
      });
      this.telCaseManageService.allCasePool(param, this.pageService, this.sortService).subscribe(res => {
        this.allCaseList = Array.isArray(res) ? res : [];
      })
    } catch(err) {
      console.log(err);
    }
  }

  private viewDetails(row) {
    this.setIsReadonly(true);
    this.setCaseEventType('ALLCASE');
    this.$router.push({
      path: `/collection-workbench/${this.$common.Encrypt(row.caseNumber)}`,
      query: {
        uid: row.uid,
        type: COLLECTION_TYPE.TEL,
        from: WORK_TYPE.TEL_ALL,
        permission: PEMISSION_TYPE.TEL_ALL
      }
    });
  }

  private resetData() {
    this.allCaseModel = {
      caseNumber: "",
      customerName: "",
      uid: "",
      currentCollectorRealName: "",
      assistCollectorRealName: "",
      caseExpireDateStart: "",
      caseExpireDateEnd: "",
      assistCaseExpireDateStart: "",
      assistCaseExpireDateEnd: "",
      overMoneyMin: undefined,
      overMoneyMax: undefined,
      totalUnpaidAmountMin: undefined,
      totalUnpaidAmountMax: undefined,
      custTag: "",
      overdueDaysMin: undefined,
      overdueDaysMax: undefined,
      overdueStatus: "",
      collectionStatus: "",
      distributeTime: [],
      latelyFollowupTime: [],
      followupStatus: '',
      isRetainedCase: undefined,

    };
    this.saveDate = null;
    this.helpCollectionDate = null;
    this.overdueStatusClone = [];
  }

  /**
   * 判断是否符合分配条件
   */
  private isCanHandleFn(flag) {
    const params = {
      caseNumbers: this.selectionList.map(item => item.caseNumber)
    };
    this.telCaseManageService.isCanAllot(params).subscribe(res => {
      if (typeof res === "number") {
        return
      }
      this.caseNumbers = params.caseNumbers;
      this.handworkModel.ruleCode = res.ruleCode ? res.ruleCode.ruleCode : "";
      this.uploadModel.ruleCode = res.ruleCode ? res.ruleCode.ruleCode : "";
      this.handworkModel.turnProperty = res.turnProperty;
      this.uploadModel.turnProperty = res.turnProperty;
      this.handworkModel.distributionMode = res.distributionMode;
      this.uploadModel.distributionMode = res.distributionMode;
      // 如果已选案件数量为0，不打开分配弹窗
      if (this.selectionList.length === 0) {
        return;
      }
      this.handworkModel.caseSum = this.selectionList.length;
      this.uploadModel.caseSum = this.selectionList.length;
      const overdueAmountSum = this.selectionList.map(item => +item.totalOverdueAmount.toFixed(2)).reduce((prev, curr, idx, arr) => {
        return +(prev + curr).toFixed(2);
      }, 0);
      this.handworkModel.overdueAmountSum = overdueAmountSum;
      this.uploadModel.overdueAmountSum = overdueAmountSum;
      this.dialog[flag] = true;
    })
  }

  /**
   * 手工停呼
   */
  private handStop(urlid: number) {
    this.$confirm("是否确认对所选案件停止预测外呼", "提示", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning"
    }).then(() => {
      this.telCaseManageService.caseStop({ caseNumberList: this.selectionList.map(item => item.caseNumber), urlid }).subscribe(res => {
        if (res.result === "200") {
          this.$message.success(res.description);
          this.refreshData({ resetSelectList: true });
        } else {
          this.$message.warning(res.description);
        }
      })
    }).catch(() => {
      return false;
    })
  }

  /**
   * 手工分配
   */
  private handworkFn() {
    this.isCanHandleFn('handworkFlag');
  }

  /**
   * 上传分配
   */
  private uploadFn() {
    this.dialog.uploadFlag = true;
  }

  /**
   * 手动回收
   */
  private recyleFn() {
    if (this.selectionList.length === 0) {
      this.$message("请选择要回收的案件");
      return;
    }
    let mainSum = 0;
    let helpSum = 0;
    let mainAndHelpSum = 0;
    this.selectionList.forEach(item => {
      if (item.currentCollectorRealName && !item.assistCollectorRealName) {
        mainSum += 1;
      }
      if (item.assistCollectorRealName && !item.currentCollectorRealName) {
        helpSum += 1;
      }
      if (item.currentCollectorRealName && item.assistCollectorRealName) {
        mainAndHelpSum += 1;
      }
    })
    this.selectedCaseSum = this.selectionList.length;
    this.mainSum = mainSum;
    this.helpSum = helpSum;
    this.mainAndHelpSum = mainAndHelpSum;

    this.dialog.recyleFlag = true;
  }

  /**
   * 关闭弹框
   */
  private closeHandwork(ref) {
    const el = (this.$refs[ref] as any);
    if (el) {
      el.reset();
    }
    this.handworkModel = {
      caseSum: 0,
      overdueAmountSum: 0,
      turnProperty: "",
      ruleCode: "",
      helpDate: "",
      distributionMode: "",
      selectedNum: 0
    };
    this.uploadModel = {
      caseSum: 0,
      overdueAmountSum: 0,
      turnProperty: "",
      ruleCode: "",
      helpDate: "",
      distributionMode: "",
      selectedNum: 0
    };
    this.caseNumbers = [];
  }

  /**
   * 接收上传分配数据
   */
  private getUploadParams(params) {
    this.uploadModel = {
      caseSum: params.caseSum,
      overdueAmountSum: params.overdueAmountSum,
      turnProperty: params.turnProperty,
      ruleCode: params.ruleCode,
      helpDate: params.helpDate,
      distributionMode: params.distributionMode,
      selectedNum: params.selectedNum
    };
    this.caseNumbers = params.caseNumbers;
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
.select-min {
  width: 100px !important;
  margin-right: 10px;
}
.select-min /deep/ .el-input.el-input--suffix {
  width: 100% !important;
}
.el-icon-notebook-2 {
  cursor: pointer;
  font-size: 18px;
  padding: 5px 1px 0 0;
  color: gray;
}
/deep/ .myselect {
  .el-icon-arrow-up:before {
    content: none!important;
  }
  .el-select-dropdown {
    display: none!important;
  }
}
</style>
