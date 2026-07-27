<!-- 委外 - 个人案件池 -->
<template>
  <section class="page" data-area-id="67">
    <data-form :model="personalModel" @onSearch="refreshData(true)" :page="pageService" @handleResetForm="resetData"
      :traceValues="searchFormTraceValues">
      <template slot="inputs">
        <el-form-item label="客户号：" prop="caseNumber">
          <el-input class="myselect" clearable @clear="onComplexInpClear('caseNumber')" :popper-append-to-body="false"
            collapse-tags multiple v-model="fitleValue.caseNumberValue"
            v-if="fitleValue.caseNumberValue && fitleValue.caseNumberValue.length"
            @remove-tag="fitleValue.caseNumberValue = undefined, personalModel.caseNumberList = undefined, personalModel.caseNumber = '', $forceUpdate()">
          </el-input>
          <el-input v-model.trim="personalModel.caseNumber" placeholder="支持输入多个客户号" v-else>
            <i class="el-icon-notebook-2" slot="suffix"
              @click="dialog.findMoreInfo = true, fitleValue.type = 'caseNumberValue', fitleValue.title = '客户号', fitleValue.code = 'caseNumberList'"></i>
          </el-input>
        </el-form-item>
        <el-form-item label="uid：" prop="uid">
          <el-input class="myselect" clearable @clear="onComplexInpClear('uid')" :popper-append-to-body="false"
            collapse-tags multiple v-model="fitleValue.uidValue"
            v-if="fitleValue.uidValue && fitleValue.uidValue.length"
            @remove-tag="fitleValue.uidValue = undefined, personalModel.uidList = undefined, personalModel.uid = '', $forceUpdate()">
          </el-input>
          <el-input v-model.trim="personalModel.uid" placeholder="支持输入多个uid" v-else>
            <i class="el-icon-notebook-2" slot="suffix"
              @click="dialog.findMoreInfo = true, fitleValue.type = 'uidValue', fitleValue.title = 'uid', fitleValue.code = 'uidList'"></i>
          </el-input>
        </el-form-item>
        <el-form-item label="API标识：" prop="apiCus">
          <el-input v-model.trim="personalModel.apiCus"></el-input>
        </el-form-item>
        <el-form-item label="逾期天数：" prop="overdueDays">
          <el-input-number v-model="personalModel.overdueDaysMin" :controls="false"
            class="ipt-number"></el-input-number>
          <span style="margin: 0 5px;">-</span>
          <el-input-number v-model="personalModel.overdueDaysMax" :controls="false"
            class="ipt-number"></el-input-number>
        </el-form-item>
        <el-form-item label="欠款总本金：" prop="totalUnpaidPrincipal">
          <el-input-number v-model="personalModel.casePrincipalMin" :controls="false"
            class="ipt-number"></el-input-number>
          <span style="margin: 0 5px;">-</span>
          <el-input-number v-model="personalModel.casePrincipalMax" :controls="false"
            class="ipt-number"></el-input-number>
        </el-form-item>
        <el-form-item label="批次号：" prop="batchNo">
          <el-input v-model="personalModel.batchNo" placeholder="支持输入多个批次号"></el-input>
        </el-form-item>
        <el-form-item label="批次手别：" prop="handLevel">
          <el-select v-model="personalModel.handLevel" clearable>
            <el-option v-for="(item, index) in handLevelList" :key="index" :label="item.paramName"
              :value="item.paramCode"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="人工标识：" prop="manualFlag">
          <el-input v-model="personalModel.manualFlag"></el-input>
        </el-form-item>
        <el-form-item label="委外开始日期：" prop="entrustStartDate">
          <el-date-picker v-model="personalModel.entrustStartDate" value-format="yyyy-MM-dd" type="daterange"
            start-placeholder="开始日期" end-placeholder="结束日期" clearable></el-date-picker>
        </el-form-item>
        <el-form-item label="委外到期日期：" prop="entrustEndDate">
          <el-date-picker v-model="personalModel.entrustEndDate" value-format="yyyy-MM-dd" type="daterange"
            start-placeholder="开始日期" end-placeholder="结束日期" clearable></el-date-picker>
        </el-form-item>
        <el-form-item label="客户标签：" prop="custTag">
          <el-input v-model="personalModel.custTag"></el-input>
        </el-form-item>
        <el-form-item label="逾期总金额：" prop="totalOverdueAmount">
          <el-input-number v-model="personalModel.totalOverdueAmountMin" :controls="false"
            class="ipt-number"></el-input-number>
          <span style="margin: 0 5px;">-</span>
          <el-input-number v-model="personalModel.totalOverdueAmountMax" :controls="false"
            class="ipt-number"></el-input-number>
        </el-form-item>
        <el-form-item label="当天还款金额：" prop="todayMoney">
          <el-input-number v-model="personalModel.todayMoneyMin" :min="0" :controls="false"
            class="ipt-number"></el-input-number>
          <span style="margin: 0 5px;">-</span>
          <el-input-number v-model="personalModel.todayMoneyMax" :min="0" :controls="false"
            class="ipt-number"></el-input-number>
        </el-form-item>
        <el-form-item label="最近电话码：" prop="phoneCode">
          <el-select v-model="personalModel.phoneCode" clearable>
            <el-option v-for="(item, index) in obtainPhoneCodeList" :key="index" :label="item.phoneCodeParaphrase"
              :value="item.telephoneCode"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="最近电话码时间:" prop="latelyFollowupTime">
          <el-date-picker type="datetimerange" :editable="false" v-model="personalModel.latelyFollowupTime"
            value-format="yyyy-MM-dd HH:mm:ss" :default-time="['00:00:00', '23:59:59']" placeholder="选择日期时间" clearable>
          </el-date-picker>
        </el-form-item>
        <el-form-item label="客户姓名：" prop="personalName">
          <el-input v-model="personalModel.customerName"></el-input>
        </el-form-item>
        <el-form-item label="任务标记：" prop="handworkCode">
          <el-select v-model="personalModel.handworkCode" clearable>
            <el-option v-for="item in taskList" :label="item.paramName" :value="item.paramCode"
              :key="item.paramCode"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="属性：" prop="attribute">
          <el-select v-model="personalModel.attribute" clearable>
            <el-option label="普通" value="NORMAL" />
            <el-option label="协催" value="HELP" />
          </el-select>
        </el-form-item>
        <el-form-item label="催收达成：" prop="attribute">
          <el-select v-model="personalModel.collectionAchieve" clearable>
            <el-option label="是" value="Y"></el-option>
            <el-option label="否" value="N"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="有无协催：" prop="assistCollectorFlag">
          <el-select v-model="personalModel.assistCollectorFlag" clearable>
            <el-option label="有" value="YES" />
            <el-option label="无" value="NO" />
          </el-select>
        </el-form-item>
        <el-form-item label="是否停催：" prop="stopCollectionStatus">
          <el-select v-model="personalModel.stopCollectionStatus">
            <el-option label="是" value="YES"></el-option>
            <el-option label="否" value="NO"></el-option>
          </el-select>
        </el-form-item>
      </template>
    </data-form>
    <data-box :data="personalData" :selectionList.sync="selectionList" @onPageChange="refreshData" :page="pageService"
      hiddenIndex :multisort="true" ref="data-box">
      <template slot="buttons">
        <el-radio-group v-model="caseType" size="mini" @change="handleTab">
          <el-radio-button label="ALL" data-btn-id="70">全部</el-radio-button>
          <el-radio-button label="NEW" data-btn-id="71">新案</el-radio-button>
          <el-radio-button label="OLD" data-btn-id="72">存量案</el-radio-button>
          <el-radio-button label="PTP" data-btn-id="73">PTP案</el-radio-button>
          <el-radio-button label="HR" data-btn-id="74">呼入案</el-radio-button>
        </el-radio-group>
      </template>
      <template slot="append">
        <el-dropdown trigger="click" style="margin-right: 10px" @command="handleAiCommand">
          <el-button @click="handleClickAI" v-auth="251560010268" data-btn-id="75">
            AI辅助
            <i class="el-icon-arrow-down el-icon--right"></i>
          </el-button>

          <el-dropdown-menu slot="dropdown">
            <el-dropdown-item :key="v" v-for="v in aiOps" :command="v">
              {{ v === "MANUAL" ? "手动选案" : "策略选案" }}
            </el-dropdown-item>
          </el-dropdown-menu>
        </el-dropdown>
        <el-button @click="multiCall" v-auth="25156002" v-loading.fullscreen.lock="fullscreenLoading"
          data-btn-id="76">一键多呼</el-button>
        <el-button v-auth="202005" @click="allDeductions">全量扣款</el-button>
      </template>
      <template slot="columns">
        <el-table-column label="当天还款金额" sortable='custom' show-overflow-tooltip
          :formatter="row => row.todayMoney ? row.todayMoney.toFixed(2) : ''" prop="todayMoney"
          width="120px"></el-table-column>
        <el-table-column label="客户号" prop="caseNumber" show-overflow-tooltip></el-table-column>
        <el-table-column label="uid" prop="uid" show-overflow-tooltip></el-table-column>
        <el-table-column label="客户姓名" prop="customerName" show-overflow-tooltip></el-table-column>
        <el-table-column label="批次号" prop="batchNo" show-overflow-tooltip></el-table-column>
        <el-table-column label="手别" prop="handLevel" show-overflow-tooltip sortable='custom'></el-table-column>
        <el-table-column label="逾期总额" show-overflow-tooltip
          :formatter="row => row.totalOverdueAmount ? row.totalOverdueAmount.toFixed(2) : ''" prop="totalOverdueAmount"
          sortable='custom' width="100px"></el-table-column>
        <el-table-column label="欠款总额" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip
          :formatter="row => row.totalUnpaidAmount ? row.totalUnpaidAmount.toFixed(2) : ''" prop="totalUnpaidAmount"
          sortable='custom'></el-table-column>
        <el-table-column label="逾期天数" prop="overdueDays" sortable='custom' width="100px"
          show-overflow-tooltip></el-table-column>
        <el-table-column label="最近电话码" prop="phoneCode" width="100px" show-overflow-tooltip>
          <template slot-scope="scope">
            <span>
              {{
                (obtainPhoneCodeList.findIndex(i => i.telephoneCode === scope.row.phoneCode)) >= 0 ?
                  obtainPhoneCodeList[obtainPhoneCodeList.findIndex(i => i.telephoneCode ===
                    scope.row.phoneCode)].phoneCodeParaphrase : ''
              }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="最近电话码日期" prop="latelyFollowupTime" :min-width="$helper.getColumnWidth(6)"
          sortable='custom' show-overflow-tooltip></el-table-column>
        <el-table-column label="API渠道集" prop="apiChannelList" show-overflow-tooltip></el-table-column>
        <el-table-column label="API标识" prop="apiCustomer" show-overflow-tooltip></el-table-column>
        <el-table-column label="最近还款日期" prop="lastRepaymentTime" :min-width="$helper.getColumnWidth(5)"
          sortable='custom' show-overflow-tooltip></el-table-column>
        <el-table-column label="订单笔数" prop="orderCount" show-overflow-tooltip></el-table-column>
        <el-table-column label="最近登陆日期" prop="latelyLoginTime" :min-width="$helper.getColumnWidth(5)" sortable='custom'
          show-overflow-tooltip></el-table-column>
        <el-table-column label="委外到期日期" prop="entrustEndDate" :min-width="$helper.getColumnWidth(5)" sortable='custom'
          show-overflow-tooltip></el-table-column>
        <!--        <el-table-column label="外包公司" prop="outsourceName" show-overflow-tooltip></el-table-column>-->
        <!--        <el-table-column label="委外开始日期" prop="entrustStartDate" width="100" show-overflow-tooltip></el-table-column>-->
        <!--        <el-table-column label="欠款总本金" :min-width="$helper.getColumnWidth(4.5)" show-overflow-tooltip :formatter="row => row.totalUnpaidPrincipal ? row.totalUnpaidPrincipal.toFixed(2) : ''" prop="totalUnpaidPrincipal"></el-table-column>-->
        <!--        <el-table-column label="逾期阶段" show-overflow-tooltip prop="overdueStatus" :formatter="row => $filter.dictConvert(`M${row.overdueStatus}`, 'OverduePeriodStatus')"></el-table-column>-->
        <!--        <el-table-column label="经办" show-overflow-tooltip prop="currentCollectorRealName"></el-table-column>-->
        <!--        <el-table-column label="人工标识" prop="handworkCode" show-overflow-tooltip></el-table-column>-->
        <el-table-column label="操作" fixed="right">
          <template slot-scope="scope">
            <el-button type="text" @click="goCollectionWorkbench(scope)" v-auth="25156001" data-btn-id="81" :data-btn-attach-value="scope.row.caseNumber" :disabled="scope.row.stopCollectionStatus === 'YES'">进入</el-button>
          </template>
        </el-table-column>
      </template>
    </data-box>
    <el-dialog title="一键多呼" @close="handleCloseMultiCall" :before-close="onMultiCallBeforeClose"
      :visible.sync="dialog.callType" :close-on-click-modal="false" width="600px" data-area-id="77">
      <template>
        <div>
          <el-form :model="multiCallForm" :rules="rules" label-width="100px" ref="multiCallForm">
            <el-form-item label="线路类型：" prop="circuitType">
              <el-radio-group v-model="multiCallForm.circuitType" @change="handleCircuitTypeChange">
                <el-radio v-auth="251560010295" label="common">常规</el-radio>
                <el-radio v-auth="251560010307" label="sim">云电话</el-radio>
                <el-radio v-auth="251560010296" label="adjust">调解</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="号码类型：" prop="checkedTypes">
              <el-checkbox :indeterminate="isIndeterminate" v-model="checkAll"
                @change="handleCheckAllChange">全部</el-checkbox>
              <div style="margin: 15px 0;"></div>
              <el-checkbox-group v-model="checkedTypes" @change="handleCheckedCitiesChange" :disabled="isDisabled">
                <el-checkbox v-for="el in showNumberTypeList" :label="el.paramName"
                  :key="el.id">{{ el.paramName }}</el-checkbox>
              </el-checkbox-group>
            </el-form-item>
          </el-form>

          <div class="confirm-button">
            <el-button @click="cancel" data-btn-id="79">取消</el-button>
            <el-button @click="confirm" data-btn-id="78">确定</el-button>
          </div>
        </div>
      </template>
    </el-dialog>
    <el-dialog title="一键多呼发起确认" @close="handleCloseMultiConfirmCall" :visible.sync="multiCallConfirmDialog.visible"
      :close-on-click-modal="false" width="600px" data-area-id="8">
      <template>
        <div class="call-muli-confirm-content">
          <div>
            <i class="el-icon-warning el-icon-warning-style"></i>
            <span>是否将已选择的客户名单追加到当前未开始的一键多呼活动中？</span>
          </div>
          <div class="pl20">选择“否”：名单将取消追加；</div>
          <div class="pl20">选择“是”：名单将追加，并支持再次追加，但需在面板中开始活动；</div>
          <div class="pl20">选择“是，并直接开始”：名单将追加，活动将直接开始；</div>
          <div class="call-muli-confirm-button">
            <el-button @click="doubleCancel" data-btn-id="10" class="cancel-button">否</el-button>
            <el-button @click="doubleConfirm" data-btn-id="9">是</el-button>
            <el-button @click="doubleConfirmBegin" data-btn-id="9">是，并直接开始</el-button>
          </div>
        </div>
      </template>
    </el-dialog>

    <el-dialog @close="fitleValue.value = undefined, countLimit = false" :title="fitleValue.title" :center="true"
      :visible.sync="dialog.findMoreInfo" width="500px" :close-on-click-modal="false" :close-on-press-escape="false">
      <div v-if="dialog.findMoreInfo">
        支持输入多条数据，每行一条，最多500条！
        <el-input type="textarea" :rows="5" v-model="fitleValue.value" @input="countLimit = false">
        </el-input>
        <p v-if="countLimit" style="color: red">已输入{{ this.fitleValue.value.split('\n') ?
          this.fitleValue.value.split('\n').length : ''}}条, 超出最大限制500条。</p>
        <div class="operate-buttons">
          <el-button @click="dialog.findMoreInfo = false, fitleValue.value = undefined, countLimit = false"
            class="bgf">取消</el-button>
          <el-button @click="fitleValueConfirm">确定</el-button>
        </div>
      </div>
    </el-dialog>
    <ai-assist-modal ref="ai-assist-modal" :modalInfoRes="modalInfoRes" :selectionList="selectionList" />
    <full-deduction-modal ref="full-deduction-modal" />
  </section>
</template>

<script lang="ts">
import Vue from 'vue';
import Component from 'vue-class-component';
import { Layout, Dependencies } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { MultiCallService } from "~/services/domain-service/multi-call.service";
import { ConstantConfigService } from "~/services/management-service/constantconfig.service";
import { OutsourceCaseService } from "~/services/outsource-service/outsource-case.service";
import { namespace, State } from "vuex-class";
import { Watch } from "vue-property-decorator";
import { CustomerGroupManageService } from "~/services/domain-service/customer-group-manage.service";
import { AiParameterConfigurationConfig } from "~/services/traffic-settings/ai-parameter-configuration-config";
import { nullStringToUndefined } from '~/utils/nullStringToUndefined';
import { WORK_TYPE, COLLECTION_TYPE, ERROR_CODE_LIST, PEMISSION_TYPE, AGENT_TYPE } from "~/config/enum.config";
import { getFilterField } from '~/utils/case-pool';
import { TelCaseManageService } from "~/services/domain-service/tel-case-manage.service";

const CollectionWorkbenchStore = namespace('collection-workbench');
const Softphone = namespace('softphone');
const Sort = namespace('sort');

@Layout("workspace")
@Component({
  components: {
    AiAssistModal: () => import("~/pages/tel-collection-manage/components/ai-assist-modal.vue"),
    FullDeductionModal: () => import("~/pages/tel-collection-manage/components/full-deduction-modal.vue")
  }
})
export default class OutsourcePersonCasePool extends Vue {
  @Dependencies(TelCaseManageService) private telCaseManageService: TelCaseManageService;
  @Dependencies(CustomerGroupManageService) private customerGroupManageService: CustomerGroupManageService;
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(ConstantConfigService) private constantConfigService: ConstantConfigService;
  @Dependencies(MultiCallService) private multiCallService: MultiCallService;
  @Dependencies(OutsourceCaseService) private outsourceCaseService: OutsourceCaseService;
  @Dependencies(AiParameterConfigurationConfig)
  private aiParameterConfigurationConfig: AiParameterConfigurationConfig;

  @Softphone.State private isLogin: boolean;
  @Softphone.State private isReady: boolean;
  @CollectionWorkbenchStore.Mutation private setBaseCaseInfo;
  @CollectionWorkbenchStore.Mutation private setCaseEventType;
  @State private userData;
  @State(state => state.workCall) private workCallData;
  @Sort.State private multiSort;
  @Sort.State private filterTab;

  private aiOps = [];
  private modalInfoRes = [];

  private multiCallForm = {
    checkedTypes: [],
    circuitType: ''
  };
  private rules: any = {
    checkedTypes: [{ required: true, message: " ", trigger: "blur" }],
    circuitType: [{ required: true, message: " ", trigger: "change" }]
  };

  private personalModel: any = {
    attribute: "",
    caseNumber: "",
    caseNumberList: undefined,
    uid: "",
    uidList: undefined,
    // apiChannelList: "",
    apiCus: "",
    overdueDaysMin: undefined,
    overdueDaysMax: undefined,
    casePrincipalMin: undefined,
    casePrincipalMax: undefined,
    batchNo: "",
    custTag: "",
    handLevel: "",
    manualFlag: "",
    entrustEndDate: [],
    entrustStartDate: [],
    latelyFollowupTime: [],
    totalOverdueAmountMin: undefined,
    totalOverdueAmountMax: undefined,
    todayMoneyMin: undefined,
    todayMoneyMax: undefined,
    phoneCode: '',
    customerName: '',
    handworkCode: '',
    collectionAchieve:'N',
    stopCollectionStatus: "NO"
  };
  private selectionList: any[] = [];
  private multiCallTypeNo: any[] = [];
  private custTagInduceList: any[] = [];
  private numberTypeList: any[] = [];
  private showNumberTypeList: any[] = []
  private dialog = { callType: false, findMoreInfo: false };
  private multiCallConfirmDialog = { visible: false } // 一键多呼二次确认弹窗
  private checkedTypes: any[] = [];
  private checkAll: boolean = false;
  private isIndeterminate: boolean = false;
  private fullscreenLoading: boolean = false;
  private isDisabled: boolean = false;
  private handLevelList = [];
  private personalData: any = [];
  private flag = false;
  private taskList: any = [];
  private obtainPhoneCodeList: any = [];
  private countLimit: boolean = false;
  private fitleValue: any = {
    value: '',
    type: '',
    code: ''
  };
  private caseType = 'ALL';
  private searchFormTraceValues = { search: 68, reset: 69 }
  private routePath = this.$route.path;

  // 租户切换
  @Watch('userData.selectTenant.tenantName') private updateTenantName() {
    if (!this.userData.selectTenant) return;
    this.resetSearch();
    this.caseType = 'ALL';
    this.pageService.reset();
    (this.$refs['data-box'] as any).clearSelection();
    this.refreshData();
  }

  @Watch('checkAll')
  private checkAllChange(val) {
    this.isDisabled = val
  }

  private async created() {
    this.getConstant();
    // this.getAllCTList();
    this.getMultiCallDialNo();
    await this.getTaskList();
    this.refreshData();
  }

  private mounted() {
    (this.$refs['data-box'] as any).defaultSort([{ overdueDays: 'ascending' }, { totalUnpaidAmount: 'descending' }], true); // 默认排序
  }

  private allDeductions() {
    this.telCaseManageService.batchFrontData({}).subscribe((res) => {
      if (!ERROR_CODE_LIST.includes(res) && this.$refs['full-deduction-modal']) {
        (this.$refs['full-deduction-modal'] as any).visible = true;
        (this.$refs['full-deduction-modal'] as any).modalData = { ...res.data };
      }
    });
  }

  private getAllCTList() {
    this.customerGroupManageService
      .getEffectTags()
      .subscribe(data => {
        this.custTagInduceList = Array.isArray(data) ? data : [];
      });
  }
  /**
   * check表单信息
   */
  private checkSearchRule() {
    const { todayMoneyMin, todayMoneyMax } = this.personalModel
    if (todayMoneyMin || todayMoneyMax) { // 当天还款金额有数据
      if ((todayMoneyMin || todayMoneyMin === 0) && (todayMoneyMax || todayMoneyMax === 0)) {
        if (todayMoneyMin > todayMoneyMax) {
          this.$message.error('当天还款金额最大值需要大于或等于最小值！')
          return false
        }
      } else {
        this.$message.error('当天还款金额是闭合区间，请输入完整！')
        return false
      }
    }
    return true
  }

  private refreshData(flag?) {
    const ruleResult = this.checkSearchRule()
    if (!ruleResult) return false

    this.flag = flag;
    const [entrustEndDateMin = '', entrustEndDateMax = ''] = Array.isArray(this.personalModel.entrustEndDate) ? this.personalModel.entrustEndDate : [];
    const [entrustStartDateMin = '', entrustStartDateMax = ''] = Array.isArray(this.personalModel.entrustStartDate) ? this.personalModel.entrustStartDate : [];
    const [latelyFollowupTimeMin = '', latelyFollowupTimeMax = ''] = Array.isArray(this.personalModel.latelyFollowupTime) ? this.personalModel.latelyFollowupTime : [];
    let params = {
      ...this.personalModel,
      entrustEndDateMin,
      entrustEndDateMax,
      entrustStartDateMin,
      entrustStartDateMax,
      latelyFollowupTimeMin,
      latelyFollowupTimeMax,
    }
    delete params.entrustEndDate
    delete params.entrustStartDate
    delete params.latelyFollowupTime
    if (this.caseType !== 'ALL') {
      const filterTab = this.filterTab[this.routePath]
      params = { ...params, ...filterTab }
    }
    const oldSort = this.multiSort[this.routePath]
    this.outsourceCaseService.viewOutSourcePersonageCasePool(nullStringToUndefined(params), this.pageService, oldSort).subscribe(res => {
      this.personalData = Array.isArray(res) ? res : [];
    })
  }

  private getTaskList() {
    return new Promise<void>(resolve => {
      this.constantConfigService.queryConstant({ parentParamCode: "taskTsgs" }).subscribe(res => {
        this.taskList = Array.isArray(res.content) ? res.content : [];
        resolve();
      })
    })
  }

  private getConstant() {
    this.constantConfigService.queryConstant({ parentParamCode: "collectionHand", paramStatus: 1 }).subscribe(res => {
      this.handLevelList = Array.isArray(res.content) ? res.content : [];
    })

    this.constantConfigService.queryConstant({ parentParamCode: "taskTsgs" }).subscribe(res => {
      this.taskList = Array.isArray(res.content) ? res.content : [];
    })

    this.constantConfigService.obtainPhoneCodeList({ size: 100 }).subscribe(res => {
      this.obtainPhoneCodeList = Array.isArray(res.content) ? res.content : [];
    })
  }

  private resetData() {
    this.resetSearch();
    this.pageService.reset();
    (this.$refs['data-box'] as any).resetSort();
  }

  private goCollectionWorkbench(scope) {
    let params = {
      index: scope.$index + 1,
      currentCaseNumber: scope.row.caseNumber,
      page: this.pageService.pageIndex - 1,
      size: this.pageService.pageSize,
      type: 1
    }
    if (this.flag) {
      const sortField = this.multiSort[this.$route.path]
      params = { ...params, ...this.personalModel, ...sortField }
    }
    this.setBaseCaseInfo(params);
    this.setCaseEventType('OUTER-PERSON');
    this.$router.push({
      path: `/collection-workbench/${this.$common.Encrypt(scope.row.caseNumber)}`,
      query: {
        from: WORK_TYPE.OUTER_PERSON,
        type: COLLECTION_TYPE.OUTER,
        permission: PEMISSION_TYPE.OUTER_PERSONAL
      }
    });
  }

  private handleCheckedCitiesChange(value) {
    const checkedCount = value.length;
    this.checkAll = checkedCount === this.showNumberTypeList.length;
    this.isIndeterminate = checkedCount > 0 && checkedCount < this.showNumberTypeList.length;
  }

  /**
   * @description: 获取号码类型
   */
  private getNumberTypeList() {
    return new Promise<void>((reslove, reject) => {
      this.constantConfigService
        .queryConstant({ parentParamCode: "multiCallTypeNo", paramStatus: 1 })
        .subscribe(res => {
          this.numberTypeList = Array.isArray(res.content) ? res.content : [];
          reslove(res)
        }, err => reject(err));
    })
  }

  /**
   * @description: 客户拨打数
   */
  private getMultiCallDialNo() {
    this.constantConfigService
      .queryConstant({ paramCode: "multiCallDialNo" })
      .subscribe(res => {
        this.multiCallTypeNo = Array.isArray(res.content) ? res.content : [];
      });
  }

  private handleClickAI() {
    this.aiOps = [];
    this.aiParameterConfigurationConfig
      .aiassistOperateGetOptType({})
      .subscribe((res) => {
        if (res !== 422 && res !== 400 && res !== 500) {
          this.aiOps = res;
        }
      });
  }

  private handleAiCommand(command) {
    const setArr = (res) => {
      const obj = {};
      const arr = res.reduce((a, b) => {
        if (!obj[b.phoneType]) {
          obj[b.phoneType] = true && a.push(b);
        }
        return a;
      }, []);
      return arr;
    };
    switch (command) {
      default:
      case "MANUAL":
        if (!this.selectionList.length) {
          return this.$message.warning("请先挑选需要AI辅助的案件!");
        }
        this.aiParameterConfigurationConfig
          .aiassistOperateManual({})
          .subscribe((res) => {
            if (res !== 400 && res !== 422 && res !== 500) {
              const arr = setArr(res);
              this.modalInfoRes = res;
              if (this.$refs["ai-assist-modal"]) {
                (this.$refs["ai-assist-modal"] as any).modalInfo.phoneTypeOptions = arr;
                (this.$refs["ai-assist-modal"] as any).modelName = command;
                (this.$refs["ai-assist-modal"] as any).visible = true;
              }
            }
          });
        break;
      case "STRATEGY":
        this.aiParameterConfigurationConfig
          .aiassistOperateStrategy({})
          .subscribe((res) => {
            if (res !== 400 && res !== 422 && res !== 500) {
              const arr = setArr(res);
              this.modalInfoRes = res;
              if (this.$refs["ai-assist-modal"]) {
                (this.$refs["ai-assist-modal"] as any).modalInfo.phoneTypeOptions = arr;
                (this.$refs["ai-assist-modal"] as any).modelName = command;
                (this.$refs["ai-assist-modal"] as any).visible = true;
              }
            }
          });
        break;
    }
  }

  /**
   * @description: 根据线路类型，展示不同的号码类型
   */
  private getShowNumberTypeList(circuitType) {
    let showNumberTypeList: any[] = []
    if (circuitType === 'common' || circuitType === 'sim') {
      showNumberTypeList = JSON.parse(JSON.stringify(this.numberTypeList));
    } else if (circuitType === 'adjust') {
      showNumberTypeList = this.numberTypeList?.filter(item => item.paramCode === "myself");
    }
    return showNumberTypeList;
  }

  // 线路类型改变
  private handleCircuitTypeChange(value) {
    // 线路类型进行切换，需要清空「号码类型」已选则的内容。
    // 线路类型选中“调解”线路，是否可选调解依据用户权限判断，但选择“调解”线路后，只能选“本人(注册号码)”
    this.checkedTypes = [];
    this.checkAll = false;
    this.showNumberTypeList = this.getShowNumberTypeList(value);
  }

  /**
   * @description: 一键多呼
   */
  private multiCall() {
    if (this.userData.agentType === AGENT_TYPE.DUYAN) {
      this.$message.warning('度言或自研话务暂不支持一键多呼')
      return;
    }
    // 已选中的案件存在 stopCollectionStatus 为 YES 的案件，则提示
    const existStopCollectionCase = this.selectionList.some(item => item.stopCollectionStatus === 'YES');
    if (existStopCollectionCase) {
      this.$message.warning('一键多呼发起的案件中包含停催的案件，请检查');
      return;
    }

    const workCallData = this.workCallData;
    const dataSet = workCallData?.dataSet||{};
    if(dataSet?.status){
      if(dataSet?.status ==='INIT' && dataSet?.isCrossDay){
          this.$message.warning('存在跨天过期的活动，需先结束当前任务后，再重新发起！');
           return;
      }
      if (["RUNNING", "PAUSED"].includes(dataSet?.status)) {
        this.$message.warning('需要先结束当前任务后，再重新发起!');
        return;
      }
    }

    if (!workCallData.isEnd) {
      this.$message.warning('当前存在进行中的一键多呼，请结束外呼后再发起新的一键多呼任务。');
      return;
    }
    if (this.isLogin && this.isReady) {
      if (!this.selectionList.length) {
        this.$message.warning('至少选择一个客户')
      } else {
        const [multiCallTypeNo = { paramValue: 0 }] = this.multiCallTypeNo;
        if (this.selectionList.length > Number(multiCallTypeNo.paramValue)) {
          this.$message.warning(`您的一键多呼数为${multiCallTypeNo.paramValue}，请重新选择`)
        } else {
          this.fullscreenLoading = true
          this.getNumberTypeList().then((data: any) => {
            if (data.content.length) {
              const vm = new Vue();
              const controlResource = vm.$store.state.controlResource || [];

              let defCircuitType = ''
              if (controlResource.findIndex(x => x.id === 251560010295) > -1) {
                defCircuitType = 'common';
              } else if (controlResource.findIndex(x => x.id === 251560010307) > -1) {
                defCircuitType = 'sim';
              } else if (controlResource.findIndex(x => x.id === 251560010296) > -1) {
                defCircuitType = 'adjust';
              }
              this.multiCallForm = {
                checkedTypes: [],
                circuitType: defCircuitType,
              };
              this.checkedTypes = [];
              this.dialog.callType = true
              this.isIndeterminate = false
              this.checkAll = false
              this.showNumberTypeList = this.getShowNumberTypeList(this.multiCallForm.circuitType);
            } else {
              this.$message.warning('请先配置号码类型常量')
            }
            this.fullscreenLoading = false
          }).catch(() => console.log('getNumberTypeListError'))

        }
      }
    } else {
      this.$message.warning('请先签入坐席或就绪坐席')
    }
  }

  private confirm() {
    this.$store.commit('workCall/setShowClose', false, { root: true });
    if (this.checkedTypes.length === 0) {
      this.$message.warning("请选择号码类型");
    } else if (!this.multiCallForm?.circuitType?.length) {
      this.$message.warning("请选择线路类型");
    } else {
      this.dialog.callType = false
      this.multiCallConfirmDialog.visible = true;
    }
  }

  private cancel() {
    this.dialog.callType = false
    this.checkedTypes = []
    this.isIndeterminate = false
    this.checkAll = false
  }

  private callMultiConfirm(dialImmediately) {
    const timeStr = this.$filter.dateTimeFormat(new Date()).slice(0, -3).replace(/\s|:|-/g, '')
    const campaignName = `YJDH_${this.userData.userName}_${timeStr}`
    const params: any = { caseNumbers: [], contactTypes: this.checkedTypes, campaignName, circuitType: this.multiCallForm.circuitType, dialImmediately, telService: this.userData.agentType }
    this.selectionList.forEach(v => params.caseNumbers.push(v.caseNumber))
    this.multiCallService.findPersonalPhone(params).subscribe((res) => {
      switch (res.status) {
        case "0":
          this.$store.commit("workCall/setDataSet", res.data, { root: true });
          if (dialImmediately) {
            this.$store.commit("workCall/setIsEnd", false, { root: true });
          }
          this.$store.commit("workCall/setDialogWorkcall", true, {
            root: true,
          });
          break;

        default:
          this.$store.commit("workCall/setDataSet", {}, { root: true });
          this.$store.commit("workCall/setIsEnd", true, { root: true });
          this.$store.commit("workCall/setDialogWorkcall", false, {
            root: true,
          });
          break;
      }
      this.doubleCancel();
    });
  }

  private doubleConfirm() {
    this.callMultiConfirm(false)
  }

  private doubleCancel() {
    this.multiCallConfirmDialog.visible = false;
    this.cancel()
  }

  private doubleConfirmBegin() {
    this.multiCallConfirmDialog.visible = false;
    this.callMultiConfirm(true)
  }

  private handleCloseMultiCall() {
    this.dialog.callType = false;
  }

  private handleCloseMultiConfirmCall() {
    this.multiCallConfirmDialog.visible = false
  }

  private handleCheckAllChange(val) {
    const arr: any = []
    this.showNumberTypeList.map(v => {
      arr.push(v.paramName)
    })
    this.checkedTypes = val ? arr : [];
    this.isIndeterminate = false;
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
    this.personalModel[this.fitleValue.code] = list;
    this.personalModel[this.fitleValue.code.replace('List', '')] = '';
    this.dialog.findMoreInfo = false;
    this.fitleValue.value = '';
  }

  private onComplexInpClear(name) {
    this.fitleValue[name + 'Value'] = undefined;
    this.personalModel[name + 'List'] = undefined;
    this.personalModel[name] = '';
    this.$forceUpdate();
  }

  private handleTab() {
    const path = this.$route.path
    getFilterField(path, this.caseType)
    this.pageService.pageIndex = 1
    this.refreshData()
  }

  private resetSearch() {
    this.personalModel = {
      caseNumber: "",
      uid: "",
      overdueDaysMin: undefined,
      overdueDaysMax: undefined,
      casePrincipalMin: undefined,
      casePrincipalMax: undefined,
      custTag: "",
      apiCus: "",
      batchNo: "",
      handLevel: "",
      manualFlag: "",
      entrustEndDate: [],
      entrustStartDate: [],
      latelyFollowupTime: [],
      totalOverdueAmountMin: undefined,
      totalOverdueAmountMax: undefined,
      todayMoneyMin: undefined,
      todayMoneyMax: undefined,
      phoneCode: '',
      collectionAchieve: "N",
      stopCollectionStatus: "NO"
    }
    this.fitleValue = {};
  }

  private onMultiCallBeforeClose(done) {
    done();
    window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 77, xBtnId: 80 })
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

.call-muli-confirm-content {
  font-weight: 600;

  .el-icon-warning-style {
    color: #ff9900;
    margin-right: 6px;
  }

  .pl20 {
    padding-left: 20px;
  }

  .call-muli-confirm-button {
    text-align: right;
    margin-top: 30px;
  }

  .cancel-button {
    background-color: white !important;
    color: #606266 !important;
    border-color: #dcdfe6 !important;

    &:hover {
      background-color: #ecf5ff !important;
      color: #409eff !important;
      border-color: #c6e2ff !important;
    }
  }
}
</style>
