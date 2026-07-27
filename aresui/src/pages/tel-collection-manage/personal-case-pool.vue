<!--电催 - 个人案件池 -->
<template>
  <section class="page personal-case-pool" data-area-id="1">
    <data-form :formBtnPos="true" :model="personalCaseModel" @onSearch="refreshData(true)" :page="pageService"
      @handleResetForm="resetData" :traceValues="searchFormTraceValues">
      <template slot="inputs">
        <el-form-item label="客户号：" :prop="personalCaseModel.caseNumbersSel &&
            personalCaseModel.caseNumbersSel.length
            ? 'caseNumbersSel'
            : 'caseNumbers'
          ">
          <el-select :popper-append-to-body="false" collapse-tags multiple v-model="personalCaseModel.caseNumbersSel"
            v-if="
              personalCaseModel.caseNumbersSel &&
              personalCaseModel.caseNumbersSel.length
            " @remove-tag="handleTagRemove('caseNumbers')" />
          <el-input placeholder="请输入" v-model.trim="personalCaseModel.caseNumbers" v-else>
            <i class="el-icon-notebook-2" slot="suffix" @click="handleClickFormRuleConfig('caseNumbers')"></i>
          </el-input>
        </el-form-item>
        <el-form-item label="客户姓名：" prop="customerName">
          <el-input placeholder="请输入" v-model.trim="personalCaseModel.customerName"></el-input>
        </el-form-item>
        <el-form-item label="属性：" prop="attribute">
          <el-select v-model="personalCaseModel.attribute" clearable>
            <el-option label="普通" value="NORMAL"></el-option>
            <el-option label="协催" value="HELP"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="分案时间：" prop="distributeTime">
          <el-date-picker type="daterange" :editable="false" v-model="personalCaseModel.distributeTime"
            placeholder="选择日期时间" clearable>
          </el-date-picker>
        </el-form-item>
        <el-form-item label="当日跟进状态：" prop="followupStatus">
          <el-select v-model="personalCaseModel.followupStatus" clearable>
            <el-option v-for="{ index, name, code } in $dict.getDictData('FollowupStatus')" :label="name" :value="code"
              :key="index"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="逾期天数：" prop="overdueDays">
          <el-input-number v-model="personalCaseModel.overdueDaysMin" :controls="false"
            class="ipt-number"></el-input-number>
          <span style="margin: 0 5px;">-</span>
          <el-input-number v-model="personalCaseModel.overdueDaysMax" :controls="false"
            class="ipt-number"></el-input-number>
        </el-form-item>
        <el-form-item label="逾期总金额：" prop="overdueAmount">
          <el-input-number v-model="personalCaseModel.overMoneyMin" :controls="false"
            class="ipt-number"></el-input-number>
          <span style="margin: 0 5px;">-</span>
          <el-input-number v-model="personalCaseModel.overMoneyMax" :controls="false"
            class="ipt-number"></el-input-number>
        </el-form-item>
        <el-form-item label="任务标记：" prop="handworkCodes">
          <el-select class="select-multiple-tag" collapse-tags multiple v-model="personalCaseModel.handworkCodes"
            clearable>
            <el-option v-for="item in taskList" :label="item.paramName" :value="item.paramCode"
              :key="item.paramCode"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="客户API属性：" prop="apiCustomer">
          <el-select v-model="personalCaseModel.apiCustomer" clearable>
            <el-option label="HB" value="HB" />
            <el-option label="MIX" value="MIX" />
            <el-option label="API" value="API" />
          </el-select>
        </el-form-item>
        <el-form-item label="uid：" :prop="personalCaseModel.uidsSel &&
            personalCaseModel.uidsSel.length
            ? 'uidsSel'
            : 'uids'
          ">
          <el-select :popper-append-to-body="false" collapse-tags multiple v-model="personalCaseModel.uidsSel" v-if="
            personalCaseModel.uidsSel &&
            personalCaseModel.uidsSel.length
          " @remove-tag="handleTagRemove('uids')" />
          <el-input placeholder="请输入uid" v-model.trim="personalCaseModel.uids" v-else>
            <i class="el-icon-notebook-2" slot="suffix" @click="handleClickFormRuleConfig('uids')"></i>
          </el-input>
        </el-form-item>
        <el-form-item label="欠款总金额：" prop="totalAmountOwed">
          <el-input-number v-model="personalCaseModel.totalUnpaidAmountMin" :controls="false"
            class="ipt-number"></el-input-number>
          <span style="margin: 0 5px;">-</span>
          <el-input-number v-model="personalCaseModel.totalUnpaidAmountMax" :controls="false"
            class="ipt-number"></el-input-number>
        </el-form-item>
        <el-form-item label="承诺还款留案案件：" label-width='150px' prop="isRetainedCase">
          <el-select v-model="personalCaseModel.isRetainedCase" clearable>
            <el-option label="是" value="true"></el-option>
            <el-option label="否" value="false"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="客户标签：" prop="custTags">
          <el-select class="select-multiple-tag" collapse-tags multiple v-model="personalCaseModel.custTags" clearable>
            <el-option v-for="(item, index) in custTagOps" :label="item" :value="item" :key="index"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="个人备注：" prop="caseRemark">
          <el-input style="width: 400px" placeholder="请输入" clearable v-model="personalCaseModel.caseRemark" />
        </el-form-item>
        <el-form-item label="催收达成：" prop="attribute">
          <el-select v-model="personalCaseModel.collectionAchieve" clearable>
            <el-option label="是" value="Y"></el-option>
            <el-option label="否" value="N"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="是否停催：" prop="stopCollectionStatus">
          <el-select v-model="personalCaseModel.stopCollectionStatus">
            <el-option label="是" value="YES"></el-option>
            <el-option label="否" value="NO"></el-option>
          </el-select>
        </el-form-item>

      </template>
    </data-form>
    <data-box :data="personalCaseList" @onPageChange="onPageChange" :page="pageService" :multisort="true" hiddenIndex
      ref="data-box" :selectionList.sync="selectionList">
      <template slot="buttons">
        <el-radio-group v-model="caseType" size="mini" @change="handleTab">
          <el-radio-button label="ALL" data-btn-id="17">全部</el-radio-button>
          <el-radio-button label="NEW" data-btn-id="18">新案</el-radio-button>
          <el-radio-button label="OLD" data-btn-id="19">存量案</el-radio-button>
          <el-radio-button label="PTP" data-btn-id="20">PTP案</el-radio-button>
          <el-radio-button label="YQ" data-btn-id="21">逾期未结案</el-radio-button>
          <el-radio-button label="HR" data-btn-id="22">呼入案</el-radio-button>
        </el-radio-group>
      </template>
      <template slot="append">
        <el-dropdown trigger="click" style="margin-right: 10px" @command="handleAiCommand">
          <el-button @click="handleClickAI" v-auth="251560010267" data-btn-id="4">
            AI辅助
            <i class="el-icon-arrow-down el-icon--right"></i>
          </el-button>

          <el-dropdown-menu slot="dropdown">
            <el-dropdown-item :key="v" v-for="v in aiOps" :command="v">
              {{ v === "MANUAL" ? "手动选案" : "策略选案" }}
            </el-dropdown-item>
          </el-dropdown-menu>
        </el-dropdown>
        <el-button @click="smartRecommend" v-auth="202004" data-btn-id="5">智能推荐</el-button>
        <el-button @click="recommendSort()" v-auth="25156001025" data-btn-id="6">推荐排序</el-button>
        <el-button @click="multiCall" v-auth="202003" v-loading.fullscreen.lock="fullscreenLoading"
          data-btn-id="7">一键多呼</el-button>
        <el-button v-auth="202002" @click="allDeductions" data-btn-id="12">全量扣款</el-button>
      </template>
      <template slot="columns">
        <el-table-column label="客户号" prop="caseNumber" show-overflow-tooltip></el-table-column>
        <el-table-column label="Uid" prop="uid" show-overflow-tooltip></el-table-column>
        <el-table-column label="客户姓名" prop="customerName" show-overflow-tooltip></el-table-column>
        <el-table-column label="逾期天数" prop="overdueDays" :min-width="$helper.getColumnWidth(4.5)" show-overflow-tooltip
          sortable='custom'></el-table-column>
        <el-table-column label="当天还款金额" prop="todayMoney" :min-width="$helper.getColumnWidth(5)" show-overflow-tooltip
          sortable='custom'></el-table-column>
        <el-table-column label="逾期总金额" prop="totalOverdueAmount" :formatter="row => row.totalOverdueAmount.toFixed(2)"
          :min-width="$helper.getColumnWidth(5)" show-overflow-tooltip sortable='custom'></el-table-column>
        <el-table-column label="欠款总金额" prop="totalUnpaidAmount" :formatter="row => row.totalUnpaidAmount.toFixed(2)"
          :min-width="$helper.getColumnWidth(4.5)" show-overflow-tooltip sortable='custom'></el-table-column>
        <el-table-column label="欠款总本金" prop="totalUnpaidPrincipal"
          :formatter="row => row.totalUnpaidPrincipal ? row.totalUnpaidPrincipal.toFixed(2) : ''"
          :min-width="$helper.getColumnWidth(4.5)" show-overflow-tooltip sortable='custom'></el-table-column>
        <el-table-column label="电话码" prop="phoneCode" show-overflow-tooltip>
          <template slot-scope="scope">
            <span>{{ getTelCodeName(scope.row.phoneCode) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="最近电话码时间" prop="latelyFollowupTime" :min-width="$helper.getColumnWidth(5.2)"
          show-overflow-tooltip sortable='custom'></el-table-column>
        <el-table-column prop="distributeTime" label="分案时间"
          :formatter="(row) => $filter.dateTimeFormat(row.distributeTime)" :min-width="$helper.getColumnWidth(4)"
          show-overflow-tooltip sortable='custom'> </el-table-column>
        <el-table-column label="最近App登录日期" prop="latelyLoginTime" :min-width="$helper.getColumnWidth(6)"
          sortable='custom' show-overflow-tooltip></el-table-column>
        <el-table-column label="个人备注" width="100">
          <template slot-scope="{ row }">
            <el-tooltip effect="dark" :content="row.caseRemark" :disabled="!row.caseRemark" placement="top">
              <el-button v-if="row.caseRemark !== undefined && row.caseRemark !== ''" class="column_remark" type="text"
                @click="handleClickRemark(row)">
                {{ row.caseRemark }}
              </el-button>
              <el-button v-else class="column_remark" type="text" @click="handleClickRemark(row)">
                ...
              </el-button>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right">
          <template slot-scope="scope">
            <el-button type="text" v-auth="202001" @click="goCollectionWorkbench(scope)" data-btn-id="23" :data-btn-attach-value="scope.row.caseNumber" :disabled="scope.row.stopCollectionStatus === 'YES'">进入</el-button>
          </template>
        </el-table-column>
      </template>
    </data-box>

    <ai-assist-modal ref="ai-assist-modal" :modalInfoRes="modalInfoRes" :selectionList="selectionList" />

    <el-dialog title="一键多呼" @close="handleCloseMultiCall" :before-close="onMultiCallBeforeClose"
      :visible.sync="dialog.callType" :close-on-click-modal="false" width="600px" data-area-id="8">
      <template>
        <div>
          <el-form :model="multiCallForm" :rules="rules" label-width="100px" ref="multiCallForm">
            <el-form-item label="线路类型：" prop="circuitType">
              <el-radio-group v-model="multiCallForm.circuitType" @change="handleCircuitTypeChange">
                <el-radio v-auth="251560010297" label="common">常规</el-radio>
                <el-radio v-auth="251560010306" label="sim">云电话</el-radio>
                <el-radio v-auth="251560010298" label="adjust">调解</el-radio>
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
            <el-button @click="cancel" data-btn-id="10">取消</el-button>
            <el-button @click="confirm" data-btn-id="9">确定</el-button>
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

    <el-dialog title="个人备注修改" :visible.sync="remarkModalVisible" :before-close="handleRemarkModalClose" width="30%"
      :close-on-click-modal="false" append-to-body>
      <el-form :model="remarkForm" ref="remarkForm" label-width="100px">
        <el-form-item label="个人备注:" prop="desc" :rules="[
          { required: true, message: '请输入个人备注', trigger: 'change' },
          { pattern: /^(?!.*\d{7,})(?!.*%).+/, message: '不允许出现连续7位的数字以及 %', trigger: 'change' },
        ]">
          <el-input type="textarea" :rows="3" v-model="remarkForm.desc" maxlength="100" show-word-limit />
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button class="bgf" @click="handleRemarkModalClose">
          取 消
        </el-button>
        <el-button type="primary" @click="handleClickRemarkSubmit">
          确 定
        </el-button>
      </span>
    </el-dialog>
    <batch-config-modal ref="batchConfigModal" @handleBatchConfigConfirm="handleBatchConfigConfirm" />
    <full-deduction-modal ref="full-deduction-modal" />
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Auth, Layout, Dependencies } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { TelCaseManageService } from "~/services/domain-service/tel-case-manage.service";
import { MultiCallService } from "~/services/domain-service/multi-call.service";
import { ConstantConfigService } from "~/services/management-service/constantconfig.service";
import { namespace, State, Mutation } from "vuex-class";
import { Watch, Ref } from "vue-property-decorator";
import { WORK_TYPE, COLLECTION_TYPE, ERROR_CODE_LIST, PEMISSION_TYPE, AGENT_TYPE } from "~/config/enum.config";
import { getFilterField } from '~/utils/case-pool';
import { RecommendService } from "~/services/domain-service/recommend.service";
import { SoftphoneService } from '~/services/common-service/softphone.service';
import { AiParameterConfigurationConfig } from "~/services/traffic-settings/ai-parameter-configuration-config";

const SoftphoneModule = namespace("softphone");
const CollectionWorkbenchStore = namespace('collection-workbench');
Component.registerHooks(["beforeRouteEnter"]);
const Sort = namespace('sort');
const caseBack = namespace("case-back");

@Auth(202)
@Layout("workspace")
@Component({
  components: {
    AiAssistModal: () => import("./components/ai-assist-modal.vue"),
    BatchConfigModal: () => import("~/components/batch-config-modal/index.vue"),
    FullDeductionModal: () => import("./components/full-deduction-modal.vue"),
  }
})
export default class PersonalCasePool extends Vue {
  @CollectionWorkbenchStore.Mutation private setCaseEventType;
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(TelCaseManageService) private telCaseManageService: TelCaseManageService;
  @Dependencies(MultiCallService) private multiCallService: MultiCallService;
  @Dependencies(ConstantConfigService) private constantConfigService: ConstantConfigService;
  @Dependencies(RecommendService) private recommendService: RecommendService;
  @Dependencies(SoftphoneService) private softphoneService: SoftphoneService;
  @Dependencies(AiParameterConfigurationConfig)
  private aiParameterConfigurationConfig: AiParameterConfigurationConfig;

  @State private userData
  @State private telCodeList;
  @State(state => state.softphone) private isPrepare
  @State(state => state.workCall) private workCallData;
  @Sort.State private multiSort;
  @Sort.State private recommendField;
  @Sort.Mutation private setRecommend;
  @Sort.Mutation private resetRecommend;
  @Sort.State private filterTab;
  @CollectionWorkbenchStore.Mutation private setBaseCaseInfo;
  @SoftphoneModule.State private message: any;
  @SoftphoneModule.State private isLogin: any;
  @SoftphoneModule.State private isReady: any;
  @SoftphoneModule.State private sessionId: string;
  @SoftphoneModule.Mutation private setAutoCaseNumber;
  @Mutation private setRecommendStartTime;
  @caseBack.Action private closeCase;


  @Ref("batchConfigModal") private batchConfigModal!: any;

  private multiCallForm = {
    checkedTypes: [],
    circuitType: ''
  };
  private rules: any = {
    checkedTypes: [{ required: true, message: " ", trigger: "blur" }],
    circuitType: [{ required: true, message: " ", trigger: "change" }]
  };
  private isFrist = true;
  private remarkModalVisible = false;
  private remarkForm = {
    caseNumber: "",
    desc: '',
  };
  private custTagOps = [];
  private aiOps = [];
  private modalInfoRes = [];
  private personalCaseModel: any = {
    caseRemark: "",
    caseNumbersSel: [],
    caseNumbersList: [],
    caseNumbers: "",
    customerName: "",
    uidsSel: [],
    uidsList: [],
    uids: "",
    ruleName: "",
    overMoneyMin: undefined,
    overMoneyMax: undefined,
    overdueDaysMin: undefined,
    overdueDaysMax: undefined,
    totalUnpaidAmountMin: undefined,
    totalUnpaidAmountMax: undefined,
    custTags: [],
    attribute: "",
    handworkCodes: "",
    distributeTime: [],
    followupStatus: '',
    isRetainedCase: undefined,
    apiCustomer: "",
    collectionAchieve:"N",
    stopCollectionStatus: "NO"
  };
  private personalCaseList: any = [];
  private selectionList: any = [];
  private caseType = 'ALL';
  private flag: any = false;
  private taskList = [];
  private dialog = { callType: false }
  private multiCallConfirmDialog = { visible: false } // 一键多呼二次确认弹窗
  private numberTypeList: any[] = []
  private showNumberTypeList: any[] = []
  private multiCallTypeNo: any[] = []
  private checkedTypes: any[] = []
  private checkAll: boolean = false
  private isIndeterminate: boolean = false
  private fullscreenLoading: boolean = false
  private isDisabled: boolean = false
  private recommendClickFlag: boolean = false;
  private searchFormTraceValues = { search: 2, reset: 3 }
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

  private beforeRouteEnter(to, from, next) {
    next(vm => {
      const dataBox = vm.$refs['data-box'];
      if (dataBox) {
        dataBox.doLayout();
      }
    });
  }

  private tagEffectiveNameList() {
    this.telCaseManageService.tagEffectiveNameList({}).subscribe((res) => {
      this.custTagOps = Array.isArray(res.data) ? res.data : [];
    })
  }

  private created() {
    this.getTaskList();
    this.tagEffectiveNameList();
  }

  private mounted() {
    (this.$refs['data-box'] as any).defaultSort([{ overdueDays: 'ascending' }, { totalUnpaidAmount: 'descending' }]); // 默认排序
    this.getMultiCallDialNo();
  }


  private handleTagRemove(type) {
    if (type === "caseNumbers") {
      this.personalCaseModel.caseNumbersList = [];
      this.personalCaseModel.caseNumbersSel = [];
    } else {
      this.personalCaseModel.uidsList = [];
      this.personalCaseModel.uidsSel = [];
    }
  }

  private handleClickFormRuleConfig(type) {
    if (!this.batchConfigModal) return;
    this.batchConfigModal.batchConfigVisible = true;
    if (type === "caseNumbers") {
      this.batchConfigModal.fitleValue.type = "caseNumbersSel";
      this.batchConfigModal.fitleValue.title = "客户号";
      this.batchConfigModal.fitleValue.code = "caseNumbersList";
    } else {
      this.batchConfigModal.fitleValue.type = "uidsSel";
      this.batchConfigModal.fitleValue.title = "uid";
      this.batchConfigModal.fitleValue.code = "uidsList";
    }
  }

  private handleBatchConfigConfirm(list) {
    this.batchConfigModal.batchConfigVisible = false;
    this.personalCaseModel[this.batchConfigModal.fitleValue.type] = [
      "批量数据",
    ];
    this.personalCaseModel[this.batchConfigModal.fitleValue.code] =
      list;
    this.personalCaseModel[
      this.batchConfigModal.fitleValue.code.replace("List", "")
    ] = "";
    this.batchConfigModal.fitleValue.value = "";
  }

  private onPageChange(pages) {
    if (this.isFrist) {
      this.pageService.pageIndex = 1;
      this.pageService.pageSize = 200;
      this.refreshData(true);
      this.isFrist = false;
    } else {
      this.pageService.pageIndex = pages.pageIndex;
      this.pageService.pageSize = pages.pageSize;
      this.refreshData(true);
    }
  }

  private refreshData(flag?) {
    try {
      this.$set(this.personalCaseModel, 'distributeTimeStart', this.$filter.dateRanageFormat(this.personalCaseModel.distributeTime).start)
      this.$set(this.personalCaseModel, 'distributeTimeEnd', this.$filter.dateRanageFormat(this.personalCaseModel.distributeTime).end)
      this.flag = flag;

      let param = {
        ...this.personalCaseModel,
        caseNumberList: this.personalCaseModel.caseNumbers
          ? [this.personalCaseModel.caseNumbers]
          : this.personalCaseModel.caseNumbersList.length
            ? [...this.personalCaseModel.caseNumbersList]
            : undefined,
        uidList: this.personalCaseModel.uids
          ? [this.personalCaseModel.uids]
          : this.personalCaseModel.uidsList.length
            ? [...this.personalCaseModel.uidsList]
            : undefined,
      };

      delete param.caseNumbers;
      delete param.caseNumbersList;
      delete param.caseNumbersSel;
      delete param.uids;
      delete param.uidsList;
      delete param.uidsSel;
      delete param.distributeTime;

      if (this.caseType !== 'ALL') {
        const filterTab = this.filterTab[this.routePath]
        param = { ...param, ...filterTab }
      }

      const oldSort = this.recommendField.length ? this.recommendField : this.multiSort[this.routePath];

      for (const item in param) {
        if (param[item] === '' || (Array.isArray(param[item]) && param[item].length === 0)) {
          param[item] = undefined
        }
      }
      this.telCaseManageService.personalCasePoolNew(param, this.pageService, oldSort).subscribe(res => {
        this.personalCaseList = Array.isArray(res) ? res : [];
      }, (err) => console.log(err));
    } catch (err) {
      console.log(err);
    }
  }

  private getTaskList() {
    this.constantConfigService.queryConstant({ parentParamCode: "taskTsgs" }).subscribe(res => {
      this.$nextTick(() => {
        this.taskList = Array.isArray(res.content) ? res.content : [];
      })
    })
  }

  private handleRemarkModalClose() {
    this.remarkModalVisible = false;
    this.remarkForm = {
      caseNumber: '',
      desc: '',
    };
    (this.$refs['remarkForm'] as HTMLFormElement).resetFields();
  }

  private handleClickRemark(row) {
    this.remarkForm = {
      caseNumber: row.caseNumber,
      desc: row.caseRemark,
    }
    this.remarkModalVisible = true;
  }

  private handleClickRemarkSubmit() {
    (this.$refs["remarkForm"] as HTMLFormElement).validate((valid) => {
      if (valid) {
        this.telCaseManageService
          .addOrUpdateExtend({
            caseNumber: this.remarkForm.caseNumber,
            caseRemark: this.remarkForm.desc,
          })
          .subscribe((res) => {
            if (res !== 422 && res !== 500) {
              this.$message.success("操作成功");
              this.remarkModalVisible = false;
              this.refreshData();
            }
          });
      }
    });
  }

  private goCollectionWorkbench(scope) {
    let params: any = {
      index: scope.$index + 1,
      currentCaseNumber: scope.row.caseNumber,
      page: this.pageService.pageIndex - 1,
      size: this.pageService.pageSize,
      type: 1
    }
    if (this.flag) {
      const sortField = this.multiSort[this.$route.path]
      params = {
        ...params,
        ...this.personalCaseModel,
        ...sortField,
        ...this.personalCaseModel,
        caseNumberList: this.personalCaseModel.caseNumbers
          ? [this.personalCaseModel.caseNumbers]
          : this.personalCaseModel.caseNumbersList.length
            ? [...this.personalCaseModel.caseNumbersList]
            : undefined,
        uidList: this.personalCaseModel.uids
          ? [this.personalCaseModel.uids]
          : this.personalCaseModel.uidsList.length
            ? [...this.personalCaseModel.uidsList]
            : undefined
      };

      delete params.caseNumbers;
      delete params.caseNumbersList;
      delete params.caseNumbersSel;
      delete params.uids;
      delete params.uidsList;
      delete params.uidsSel;
      delete params.distributeTime;
    }
    this.setBaseCaseInfo(params);
    this.setCaseEventType('PERSONCASE');
    this.$router.push({
      path: `/collection-workbench/${this.$common.Encrypt(scope.row.caseNumber)}`,
      query: {
        uid: scope.row.uid,
        from: WORK_TYPE.TEL_PERSON,
        type: COLLECTION_TYPE.TEL,
        permission: PEMISSION_TYPE.TEL_PERSONAL
      }
    });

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

  /**
   * @description: 一键多呼
   */
  private multiCall() {
    if (this.userData.agentType === AGENT_TYPE.DUYAN) {
      this.$message.warning('度言话务或自研暂不支持一键多呼')
      return;
     }

    // 已选中的案件存在 stopCollectionStatus 为 YES 的案件，则提示
    const existStopCollectionCase = this.selectionList.some(item => item.stopCollectionStatus === 'YES');
    if (existStopCollectionCase) {
      this.$message.warning('一键多呼发起的案件中包含停催的案件，请检查');
      return;
    }

    const workCallData = this.workCallData;
    const dataSet = workCallData?.dataSet || {};
    if (dataSet?.status) {
      if (dataSet?.status === 'INIT' && dataSet?.isCrossDay) {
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

    if (this.isPrepare.isLogin && this.isPrepare.isReady) {
      if (!this.selectionList.length) {
        this.$message.warning('至少选择一个客户')
      } else {
        const multiCallTypeObj = this.multiCallTypeNo?.length > 0 ? this.multiCallTypeNo[0] : {}
        if (this.selectionList.length > Number(multiCallTypeObj?.paramValue)) {
          this.$message.warning(`您的一键多呼数为${multiCallTypeObj?.paramValue}，请重新选择`)
        } else {
          this.fullscreenLoading = true
          this.getNumberTypeList().then((res: any) => {
            if (res?.content?.length) {
              this.dialog.callType = true;
              const vm = new Vue();
              const controlResource = vm.$store.state.controlResource || [];
              let defCircuitType = ''
              if (controlResource.findIndex(x => x.id === 251560010297) > -1) {
                defCircuitType = 'common';
              } else if (controlResource.findIndex(x => x.id === 251560010306) > -1) {
                defCircuitType = 'sim';
              } else if (controlResource.findIndex(x => x.id === 251560010298) > -1) {
                defCircuitType = 'adjust';
              }
              this.multiCallForm = {
                checkedTypes: [],
                circuitType: defCircuitType,
              };
              this.numberTypeList = Array.isArray(res.content) ? res.content : [];
              this.showNumberTypeList = this.getShowNumberTypeList(this.multiCallForm.circuitType)
            } else {
              this.$message.warning('请先配置号码类型常量')
            }
            this.fullscreenLoading = false
          })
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
    } else if (!this.multiCallForm.circuitType.length) {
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
    const params: any = {
      caseNumbers: [], contactTypes: this.checkedTypes, campaignName,
      circuitType: this.multiCallForm.circuitType, dialImmediately, telService: this.userData.agentType
    };
    this.selectionList.forEach(v => params.caseNumbers.push(v.caseNumber));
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


  // 线路类型改变
  private handleCircuitTypeChange(value) {
    // 线路类型进行切换，需要清空「号码类型」已选则的内容。
    // 线路类型选中“调解”线路，是否可选调解依据用户权限判断，但选择“调解”线路后，只能选“本人(注册号码)”
    this.checkedTypes = [];
    this.checkAll = false;
    this.showNumberTypeList = this.getShowNumberTypeList(value)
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
      })
  }
  @Watch('checkAll')

  private checkAllChange(val) {
    this.isDisabled = val
  }
  private resetData() {
    this.pageService.pageSize = 200;
    this.pageService.reset();
    this.resetSearch();
    this.resetRecommend();
    (this.$refs['data-box'] as any).resetSort();
  }

  private allDeductions() {
    this.telCaseManageService.batchFrontData({}).subscribe((res) => {
      if (!ERROR_CODE_LIST.includes(res)) {
        if (this.$refs['full-deduction-modal']) {
          (this.$refs['full-deduction-modal'] as any).visible = true;
          (this.$refs['full-deduction-modal'] as any).modalData = { ...res.data };
        }
      }
    });
  }

  private recommendSort() {
    (this.$refs['data-box'] as any).resetSort(true)
    this.setRecommend([{ recommendScore: 'asc' }, { totalOverdueAmount: 'desc' }])
    this.refreshData(true)
  }

  private handleTab() {
    const path = this.$route.path;
    getFilterField(path, this.caseType);
    this.pageService.pageIndex = 1;
    this.refreshData(true);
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
                (
                  this.$refs["ai-assist-modal"] as any
                ).modalInfo.phoneTypeOptions = arr;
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
   * 推荐-自动签入
   */
  private smartRecommend() {
    if (this.userData.agentType === AGENT_TYPE.DUYAN) {
      this.$message.warning('度言话务暂不支持智能推荐')
      return;
    }

    this.recommendClickFlag = true;
    if (!this.isLogin) { // 未签入
      this.softphoneService.agentOnline({}, this.sessionId).subscribe(res => {
        if (res.result === 0) {
          this.handleReady();
        }
      });
    } else if (this.isLogin && !this.isReady) { // 未就绪
      this.handleReady();
    } else {
      this.toRecommendWorkbench();
    }
  }

  /**
   * 坐席就绪
   */
  private handleReady() {
    this.softphoneService.agentReady({}, this.sessionId).subscribe(res => {
      window.$logReport(`HTTP gensyswss 就绪LOG_workUserInfo > ready(点击签入按钮回调中的就绪事件) ==> sessionId is ${this.sessionId};agentReadyRes is ${JSON.stringify(res)}`);
    })
  }

  @Watch('message', { deep: true }) private updateMessage(newMessage) {
    const { messageType, eventType } = newMessage;
    if (messageType === 'AgentStatusChangedMessage') {
      // 禁止其他页面调用触发此处逻辑
      if (eventType === 'EVENT_AGENT_READY' && this.$route.path === '/telephone-collection-manage/tel-person-case-manage') {
        if (!this.recommendClickFlag) return;
        this.toRecommendWorkbench();
      }
    }
  }

  /**
   * 智能推荐跳转工作台
   */
  private toRecommendWorkbench() {
    this.recommendClickFlag = false;
    this.recommendService.getPollCase('false').subscribe(res => {
      if (res.code === 200) {
        this.closeCase(); // 去除案件返回按钮
        const { caseNumber } = res.data;
        this.$router.push({
          path: `/collection-workbench/${this.$common.Encrypt(caseNumber)}`,
          query: {
            callType: '10',
            from: WORK_TYPE.TEL_PERSON,
            type: COLLECTION_TYPE.TEL,
            permission: PEMISSION_TYPE.TEL_PERSONAL,
          }
        });
        this.setAutoCaseNumber('');
        this.setRecommendStartTime(this.$common.formatDate('yyyy-mm-dd HH:MM:SS', new Date()));
      } else {
        this.$message({ message: res.message });
      }
    })
  }

  private resetSearch() {
    this.personalCaseModel = {
      caseRemark: "",
      caseNumbersSel: [],
      caseNumbersList: [],
      caseNumbers: "",
      customerName: "",
      uidsSel: [],
      uidsList: [],
      uids: "",
      ruleName: "",
      overMoneyMin: undefined,
      overMoneyMax: undefined,
      overdueDaysMin: undefined,
      overdueDaysMax: undefined,
      totalUnpaidAmountMin: undefined,
      totalUnpaidAmountMax: undefined,
      custTags: [],
      attribute: "",
      handworkCodes: "",
      distributeTime: [],
      followupStatus: '',
      isRetainedCase: undefined,
      apiCustomer: "",
      collectionAchieve:"N",
      stopCollectionStatus: "NO"
    };
  }

  private onMultiCallBeforeClose(done) {
    done();
    window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 8, xBtnId: 11 })
  }
}

</script>

<style lang="less" scoped>
.el-icon-notebook-2 {
  cursor: pointer;
  font-size: 18px;
  padding: 5px 1px 0 0;
  color: gray;
}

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

<style lang="less">
.page.personal-case-pool {
  .el-col-5 {
    width: 19.83333%;
  }
}

.column_remark {
  >span {
    display: inline-block;
    width: 100px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
}

.select-multiple-tag {
  .el-input {
    height: 100% !important;
  }

  .el-select__tags {
    max-width: 148px !important;

    .el-tag {
      max-width: 100px !important;
    }
  }
}
</style>
