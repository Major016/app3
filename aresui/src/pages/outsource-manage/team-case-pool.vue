<!-- 委外 - 团队案件池 -->
<template>
  <section class="page" data-area-id="82">
    <data-form :model="teamModel" @onSearch="refreshData(true)" :page="pageService" @handleResetForm="resetData" :traceValues="searchFormTraceValues">
      <template slot="inputs">
        <el-form-item label="客户号：" prop="caseNumber">
          <el-input class="myselect" clearable @clear="onComplexInpClear('caseNumber')" :popper-append-to-body="false" collapse-tags multiple v-model="fitleValue.caseNumberValue" v-if="fitleValue.caseNumberValue && fitleValue.caseNumberValue.length" @remove-tag="fitleValue.caseNumberValue=undefined,teamModel.caseNumberList=undefined,teamModel.caseNumber='',$forceUpdate()">
          </el-input>
          <el-input v-model.trim="teamModel.caseNumber" placeholder="支持输入多个客户号" v-else>
            <i class="el-icon-notebook-2" slot="suffix" @click="dialog.findMoreInfo=true,fitleValue.type='caseNumberValue',fitleValue.title='客户号',fitleValue.code='caseNumberList'"></i>
          </el-input>
        </el-form-item>
        <el-form-item label="uid：" prop="uid">
          <el-input class="myselect" clearable @clear="onComplexInpClear('uid')" :popper-append-to-body="false" collapse-tags multiple v-model="fitleValue.uidValue" v-if="fitleValue.uidValue && fitleValue.uidValue.length" @remove-tag="fitleValue.uidValue=undefined,teamModel.uidList=undefined,teamModel.uid='',$forceUpdate()">
          </el-input>
          <el-input v-model.trim="teamModel.uid" placeholder="支持输入多个uid" v-else>
            <i class="el-icon-notebook-2" slot="suffix" @click="dialog.findMoreInfo=true,fitleValue.type='uidValue',fitleValue.title='uid',fitleValue.code='uidList'"></i>
          </el-input>
        </el-form-item>
        <el-form-item label="API标识：" prop="apiCus">
          <el-input v-model.trim="teamModel.apiCus"></el-input>
        </el-form-item>
        <el-form-item label="逾期天数：" prop="overdueDays">
          <el-input-number v-model="teamModel.overdueDaysMin" :controls="false" class="ipt-number"></el-input-number>
          <span style="margin: 0 5px;">-</span>
          <el-input-number v-model="teamModel.overdueDaysMax" :controls="false" class="ipt-number"></el-input-number>
        </el-form-item>
        <el-form-item label="欠款总本金：" prop="totalUnpaidPrincipal">
          <el-input-number v-model="teamModel.casePrincipalMin" :controls="false" class="ipt-number"></el-input-number>
          <span style="margin: 0 5px;">-</span>
          <el-input-number v-model="teamModel.casePrincipalMax" :controls="false" class="ipt-number"></el-input-number>
        </el-form-item>
        <el-form-item label="案件状态：" prop="allocatedStatus">
          <el-select v-model="teamModel.allocatedStatus" clearable>
            <el-option label="已分配" value="ALLOCATED"></el-option>
            <el-option label="待分配" value="TO_BE_DISTRIBUTED"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="批次号：" prop="batchNo">
          <el-input v-model="teamModel.batchNo" placeholder="支持输入多个批次号"></el-input>
        </el-form-item>
        <el-form-item label="批次手别：" prop="handLevel">
          <el-select v-model="teamModel.handLevel" clearable>
            <el-option v-for="(item, index) in handLevelList" :key="index" :label="item.paramName" :value="item.paramCode"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="人工标识：" prop="manualFlag">
          <el-input v-model="teamModel.manualFlag"></el-input>
        </el-form-item>
        <el-form-item label="委外开始日期：" prop="entrustStartDate">
          <el-date-picker v-model="teamModel.entrustStartDate" value-format="yyyy-MM-dd" type="daterange" start-placeholder="开始日期" end-placeholder="结束日期" clearable></el-date-picker>
        </el-form-item>
        <el-form-item label="委外到期日期：" prop="entrustEndDate">
          <el-date-picker v-model="teamModel.entrustEndDate" value-format="yyyy-MM-dd" type="daterange" start-placeholder="开始日期" end-placeholder="结束日期" clearable></el-date-picker>
        </el-form-item>
        <el-form-item label="客户标签：" prop="custTag">
          <el-input v-model="teamModel.custTag"></el-input>
        </el-form-item>
        <el-form-item label="催收员：" prop="currentCollectorRealName">
          <el-input v-model="teamModel.currentCollectorRealName"></el-input>
        </el-form-item>
        <el-form-item label="协催催收员：" prop="assistCollectorRealName">
          <el-input v-model="teamModel.assistCollectorRealName"></el-input>
        </el-form-item>
        <el-form-item label="逾期总金额：" prop="totalOverdueAmount">
          <el-input-number v-model="teamModel.totalOverdueAmountMin" :controls="false" class="ipt-number"></el-input-number>
          <span style="margin: 0 5px;">-</span>
          <el-input-number v-model="teamModel.totalOverdueAmountMax" :controls="false" class="ipt-number"></el-input-number>
        </el-form-item>
        <el-form-item label="当天还款金额：" prop="todayMoney">
          <el-input-number v-model="teamModel.todayMoneyMin" :min="0"  :controls="false" class="ipt-number"></el-input-number>
          <span style="margin: 0 5px;">-</span>
          <el-input-number v-model="teamModel.todayMoneyMax" :min="0"  :controls="false" class="ipt-number"></el-input-number>
        </el-form-item>
        <el-form-item label="最近电话码：" prop="phoneCode">
          <el-select v-model="teamModel.phoneCode" clearable>
            <el-option v-for="(item, index) in obtainPhoneCodeList" :key="index" :label="item.phoneCodeParaphrase" :value="item.telephoneCode"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="最近电话码时间:" prop="latelyFollowupTime">
          <el-date-picker type="datetimerange" :editable="false" v-model="teamModel.latelyFollowupTime" value-format="yyyy-MM-dd HH:mm:ss" :default-time="['00:00:00','23:59:59']" placeholder="选择日期时间" clearable>
          </el-date-picker>
        </el-form-item>
        <el-form-item label="规则码:" prop="ruleName">
          <el-input v-model="teamModel.ruleName"></el-input>
        </el-form-item>
        <el-form-item label="客户姓名：" prop="customerName">
          <el-input v-model.trim="teamModel.customerName" clearable></el-input>
        </el-form-item>
        <el-form-item label="是否停催：" prop="stopCollectionStatus">
          <el-select v-model="teamModel.stopCollectionStatus">
            <el-option label="是" value="YES"></el-option>
            <el-option label="否" value="NO"></el-option>
          </el-select>
        </el-form-item>
      </template>
    </data-form>
    <data-box :data="teamData" :selectionList.sync="selectionList" :multisort="true" @onPageChange="refreshData" :page="pageService" ref="data-box">
      <template slot="buttons">
        <el-radio-group v-model="caseType" size="mini" @change="handleTab">
          <el-radio-button label="ALL" data-btn-id="85">全部</el-radio-button>
          <el-radio-button label="NEW" data-btn-id="86">新案</el-radio-button>
          <el-radio-button label="OLD" data-btn-id="87">存量案</el-radio-button>
          <el-radio-button label="PTP" data-btn-id="88">PTP案</el-radio-button>
          <el-radio-button label="HR" data-btn-id="89">呼入案</el-radio-button>
        </el-radio-group>
      </template>
      <template slot="append">
        <el-button :disabled="selectionList.length === 0" @click="handleAllot" v-auth="25155001" data-btn-id="90">手工分配</el-button>
        <el-button :disabled="selectionList.length === 0" @click="recycle" v-auth="25155002" data-btn-id="97">手动回收</el-button>
      </template>
      <template slot="columns">
        <el-table-column label="当天还款金额" show-overflow-tooltip sortable='custom' :formatter="row => row.todayMoney ? row.todayMoney.toFixed(2) : ''" prop="todayMoney" width="120px"></el-table-column>
        <el-table-column label="催收员" prop="currentCollectorRealName" show-overflow-tooltip></el-table-column>
        <el-table-column label="协催催收员" prop="assistCollectorRealName" show-overflow-tooltip></el-table-column>
        <el-table-column label="客户号" prop="caseNumber" show-overflow-tooltip></el-table-column>
        <el-table-column label="uid" prop="uid" show-overflow-tooltip></el-table-column>
        <el-table-column label="客户姓名" prop="customerName" show-overflow-tooltip></el-table-column>
        <el-table-column label="批次号" prop="batchNo" show-overflow-tooltip></el-table-column>
        <el-table-column label="手别" prop="handLevel" show-overflow-tooltip sortable='custom'></el-table-column>
        <el-table-column label="逾期总额" prop="totalOverdueAmount" width="100px" :formatter="row => row.totalOverdueAmount && row.totalOverdueAmount.toFixed ? row.totalOverdueAmount.toFixed(2) : ''" show-overflow-tooltip sortable='custom'></el-table-column>
        <el-table-column label="欠款总额" :min-width="$helper.getColumnWidth(4)"  sortable='custom' prop="totalUnpaidAmount" :formatter="row => row.totalUnpaidAmount && row.totalUnpaidAmount.toFixed ? row.totalUnpaidAmount.toFixed(2) : ''" show-overflow-tooltip></el-table-column>
        <el-table-column label="逾期天数" prop="overdueDays" width="100px" show-overflow-tooltip sortable='custom'></el-table-column>
        <el-table-column label="最近电话码" prop="phoneCode" width="100px" show-overflow-tooltip>
          <template slot-scope="scope">
            <span>
              {{
                (obtainPhoneCodeList.findIndex(i => i.telephoneCode === scope.row.phoneCode)) >= 0 ?
                  obtainPhoneCodeList[obtainPhoneCodeList.findIndex(i => i.telephoneCode === scope.row.phoneCode)].phoneCodeParaphrase : ''
              }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="最近电话码时间" prop="latelyFollowupTime" :min-width="$helper.getColumnWidth(6)" show-overflow-tooltip sortable='custom'></el-table-column>
        <el-table-column label="API渠道集" prop="apiChannelList" show-overflow-tooltip></el-table-column>
        <el-table-column label="API标识" prop="apiCustomer" show-overflow-tooltip></el-table-column>
        <el-table-column label="最近还款日期" prop="lastRepaymentTime" :min-width="$helper.getColumnWidth(5)" show-overflow-tooltip sortable='custom'></el-table-column>
        <el-table-column label="订单笔数" prop="orderCount" show-overflow-tooltip></el-table-column>
        <el-table-column label="最近登陆日期" prop="latelyLoginTime" :min-width="$helper.getColumnWidth(5)" show-overflow-tooltip sortable='custom'></el-table-column>
        <el-table-column label="委外到期日期" prop="entrustEndDate" :min-width="$helper.getColumnWidth(5)" show-overflow-tooltip sortable='custom'></el-table-column>
        <el-table-column label="操作" fixed="right">
          <template slot-scope="scope">
            <el-button type="text" @click="viewDetails(scope)" v-auth="25155003" data-btn-id="102" :data-btn-attach-value="scope.row.caseNumber">进入</el-button>
          </template>
        </el-table-column>
      </template>
    </data-box>

    <!-- 手工分配 -->
    <el-dialog title="手工分配" :center="true" :visible.sync="dialog.allotFalg" width="1050px" :close-on-click-modal="false" :close-on-press-escape="false" data-area-id="91" :before-close="onAllotBeforeClose">
      <el-form :model="allotModel" :rules="rules" ref="allot-dialog" label-position="left" label-width="120px">
        <el-row>
          <el-col :span="12">
            <el-form-item label="案件总数：" prop="caseSum">
              <span>{{selectionList.length}}</span>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="逾期总金额合计：" prop="totalOverdueAmountSum">
              <span>{{totalOverdueAmountSum}}</span>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="分配属性：" prop="turnProperty">
              <el-select
                @change="changeTurn"
                v-model="allotModel.turnProperty"
                clearable
                :disabled="turnPropertyDisabled"
              >
                <el-option
                  v-auth="251560010279"
                  label="普通分配"
                  value="MAJOR"
                />
                <el-option
                  v-auth="251560010280"
                  label="协催分配"
                  value="ASSIST"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col v-if="allotModel.turnProperty === 'ASSIST'" :span="12">
            <el-form-item
              label="协催天数："
              prop="assistDays"
            >
              <el-input
                v-model="allotModel.assistDays"
                type="number"
              ></el-input>
              <el-tooltip
                effect="dark"
                content="若计算出的协催到期日大于留存到期日，则同留存到期日保持一致。"
                placement="top"
              >
                <i class="el-icon-question" style="margin-left: 10px"></i>
              </el-tooltip>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="资源填充方式：" prop="distributionMode">
              <el-select v-model="allotModel.distributionMode" clearable>
                <el-option label="户数均分" value="NUMBER_AVERAGE"></el-option>
                <el-option label="金额注水" value="NUMBER_WATER"></el-option>
                <el-option label="户数均分（不考虑存量）" value="NUM_AVG_NOSTOCK_RANDOM_SNAKE"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="已勾选资源数量：" prop="selectedNum">
              <el-input v-model="allotModel.selectedNum" :disabled="true"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="金额维度" prop="amountType" v-if="allotModel.distributionMode === 'NUM_AVG_NOSTOCK_RANDOM_SNAKE'">
              <el-radio v-for="(v, i) in sumDimensionality" :key="i" v-model="allotModel.amountType" :label="v.value">{{v.label}}</el-radio>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="设置催收资源：" prop="setResource">
          <collection-resource
            v-if="dialog.allotFalg"
            checkSelection="true"
            :loading="btnLoading"
            @changeSelectList="(list) => (allotModel.selectedNum = list.length)"
            :departmentData="departmentData"
            :expandDefault="expandDefault"
            @close="dialog.allotFalg = false"
            @commit="getResourceCommit"
            deptType="OUTER"
            :traceValues="resourceTraceValues"
          />
        </el-form-item>
      </el-form>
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
    <el-dialog :visible.sync="recycleVisible" :close-on-click-modal="false" append-to-body title="回收案件" width="500px" data-area-id="98" :before-close="onRecycleBeforeClose">
      <section class="component">
        <div>
          <p>选中案件数量：{{selectRecycleInfo.selectedCaseSum}}；仅有普通催收员案件数量：{{selectRecycleInfo.mainSum}}；仅有协催催收员案件数：{{selectRecycleInfo.helpSum}};
            两者均有案件数：{{selectRecycleInfo.mainAndHelpSum}}
          </p>
          <span>回收案件：</span>
          <el-radio-group v-model="recycleType" style="margin-top: 5px;">
            <el-radio :label="2" :disabled="selectRecycleInfo.helpSum === 0 && selectRecycleInfo.mainAndHelpSum === 0">回收协催</el-radio>
            <el-radio :label="3" :disabled="selectRecycleInfo.mainAndHelpSum === 0 && selectRecycleInfo.mainSum === 0">两者均回收</el-radio>
          </el-radio-group>
          <div class="confirm-button">
            <el-button @click="handleCloseRecycleModel" class="bgf" data-btn-id="100">取消</el-button>
            <el-button @click="handleConfirmRecycleModel" data-btn-id="99">确定</el-button>
          </div>
        </div>
      </section>
    </el-dialog>
  </section>
</template>

<script lang="ts">
import Vue from 'vue';
import Component from 'vue-class-component';
import { Layout, Dependencies } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { ConstantConfigService } from "~/services/management-service/constantconfig.service";
import { OutsourceCaseService } from "~/services/outsource-service/outsource-case.service";
import { DepartmentService } from "~/services/management-service/department.service";
import CollectionResource from "~/components/queue-manage/collection-resource.vue";
import { namespace, State } from "vuex-class";
import { nullStringToUndefined } from '~/utils/nullStringToUndefined';
import { WORK_TYPE, COLLECTION_TYPE , PEMISSION_TYPE} from "~/config/enum.config";
import { getFilterField } from '~/utils/case-pool';
import { Watch } from "vue-property-decorator";
import { sumDimensionality } from '~/utils/options';

const CollectionWorkbenchStore = namespace('collection-workbench');
const SoftphoneMutations = namespace('softphone');
const Sort = namespace('sort');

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
  @Dependencies(DepartmentService) private departmentService: DepartmentService;

  @CollectionWorkbenchStore.Mutation private setBaseCaseInfo;
  @CollectionWorkbenchStore.Mutation private setCaseEventType;
  @Sort.State private multiSort;
  @Sort.State private filterTab;
  @State private userData
  @Sort.Mutation private setMultiSort;
  @SoftphoneMutations.Mutation private setIsReadonly;

  @State private controlResource;

  private sumDimensionality = sumDimensionality;

  private teamModel: any = {
    amountType:'',
    assistCollectorRealName: "",
    caseNumber: "",
    uid: "",
    queueCode: "",
    apiCus: "",
    overdueDaysMin: undefined,
    overdueDaysMax: undefined,
    casePrincipalMin: undefined,
    casePrincipalMax: undefined,
    allocatedStatus: "",
    custTag: "",
    batchNo: "",
    handLevel: "",
    manualFlag: "",
    entrustEndDate: [],
    entrustStartDate: [],
    latelyFollowupTime: [],
    totalOverdueAmountMin: undefined,
    totalOverdueAmountMax: undefined,
    todayMoneyMax: undefined,
    todayMoneyMin: undefined,
    phoneCode: '',
    currentCollectorRealName: '',
    ruleName: '',
    stopCollectionStatus: "NO"
  };
  private selectRecycleInfo = {
    selectedCaseSum: 0,
    mainSum: 0,
    helpSum: 0,
    mainAndHelpSum: 0,
  }
  private recycleType = null;
  private turnPropertyDisabled = false;
  private recycleVisible = false;
  private ruleCodeList = [];
  private handLevelList = [];
  private teamData: any = [];
  private obtainPhoneCodeList: any = [];
  private selectionList: any = [];
  private dialog = {
    allotFalg: false,
    findMoreInfo: false
  };
  private allotModel: any = {
    turnProperty: "",
    distributionMode: "",
    selectedNum: "",
    setResource: "",
    assistDays: "",
  };
  private totalOverdueAmountSum = 0;
  private rules = {
    turnProperty: [
      { required: true, message: "请选择分配属性", trigger: "change" }
    ],
    distributionMode: [
      { required: true, message: "请选择资源填充方式", trigger: "change" }
    ],
    assistDays: [
      { required: true, message: "请输入协催天数", trigger: "change" }
    ],
    amountType: [
      { required: true, message: "请选择金额维度", trigger: "change" }
    ]
  };
  private departmentData: any = [];
  private expandDefault = [];
  private flag = false;
  private btnLoading: boolean = false;
  private taskList: any = [];
  private countLimit: boolean = false;
  private fitleValue: any = {
    value: '',
    type: '',
    code: ''
  };
  private caseType = 'ALL';
  private searchFormTraceValues = { search: 83, reset: 84 }
  private resourceTraceValues = { confirm: 92, cancel: 93, search: 95, reset: 96 }
  private turnProperty = false;
  private routePath = this.$route.path;

  // 租户切换
  @Watch('userData.selectTenant.tenantName') private updateTenantName() {
  if (!this.userData.selectTenant) return;
    this.resetSearch();
    this.caseType = 'ALL';
    this.pageService.reset();
    (this.$refs['data-box'] as any).clearSelection();
    this.teamData = [];
  }

  @Watch('dialog.allotFalg') private changeAllotFalg(newVal) {
    if (!newVal) {
      (this.$refs["allot-dialog"] as any).resetFields();
    }
  }

  private async created() {
    this.pageService.pageSizeOpts = [20, 40, 60, 100, 200, 500]
    this.getConstant();
    await this.getTaskList();
    (this.$refs['data-box'] as any).defaultSort([{ overdueDays: 'ascending' }, { totalUnpaidAmount: 'descending'}], true); // 默认排序
  }

  private majorBtn() {
    // 主催权限
    const x = (this.controlResource || []).findIndex((x) => x.id === 251560010279) > -1;
    // 协催权限
    const y = (this.controlResource || []).findIndex((x) => x.id === 251560010280) > -1;

    // 勾选分主催的人数
    let currentCollectorRealName = 0;
    this.selectionList.forEach(item => {
      if (item.currentCollectorRealName) {
        currentCollectorRealName += 1;
      }
    });

    // 主催协催权限都有
    if (x && y) {
      if (currentCollectorRealName === this.selectionList.length && !this.turnProperty) {
        this.allotModel.turnProperty = "ASSIST";
        this.turnPropertyDisabled = true;
      } else if (currentCollectorRealName !== this.selectionList.length && !this.turnProperty) {
        this.allotModel.turnProperty = "";
        this.turnPropertyDisabled = true;
      } else if (currentCollectorRealName === this.selectionList.length && this.turnProperty) {
        this.allotModel.turnProperty = "MAJOR";
        this.turnPropertyDisabled = false;
      } else if (currentCollectorRealName !== this.selectionList.length && this.turnProperty) {
        this.allotModel.turnProperty = "MAJOR";
        this.turnPropertyDisabled = true;
      }
    }

    // 有主催，无协催权限
    if (x && !y) {
      if (currentCollectorRealName === this.selectionList.length && !this.turnProperty) {
        this.allotModel.turnProperty = "";
        this.turnPropertyDisabled = true;
      } else if (currentCollectorRealName !== this.selectionList.length && !this.turnProperty) {
        this.allotModel.turnProperty = "";
        this.turnPropertyDisabled = true;
      } else if (currentCollectorRealName === this.selectionList.length && this.turnProperty) {
        this.allotModel.turnProperty = "MAJOR";
        this.turnPropertyDisabled = false;
      } else if (currentCollectorRealName !== this.selectionList.length && this.turnProperty) {
        this.allotModel.turnProperty = "MAJOR";
        this.turnPropertyDisabled = true;
      }
    }

    // 无主催，有协催
    if (!x && y) {
      if (currentCollectorRealName === this.selectionList.length && !this.turnProperty) {
        this.allotModel.turnProperty = "ASSIST";
        this.turnPropertyDisabled = true;
      } else if (currentCollectorRealName !== this.selectionList.length && !this.turnProperty) {
        this.allotModel.turnProperty = "";
        this.turnPropertyDisabled = true;
      } else if (currentCollectorRealName === this.selectionList.length && this.turnProperty) {
        this.allotModel.turnProperty = "";
        this.turnPropertyDisabled = false;
      } else if (currentCollectorRealName !== this.selectionList.length && this.turnProperty) {
        this.allotModel.turnProperty = "";
        this.turnPropertyDisabled = true;
      }
    }

    // 无主催，无协催
    if (!x && !y) {
      if (!this.turnProperty) {
        this.allotModel.turnProperty = "";
        this.turnPropertyDisabled = true;
      } else if (currentCollectorRealName === this.selectionList.length && this.turnProperty) {
        this.allotModel.turnProperty = "";
        this.turnPropertyDisabled = false;
      } else if (currentCollectorRealName !== this.selectionList.length && this.turnProperty) {
        this.allotModel.turnProperty = "";
        this.turnPropertyDisabled = true;
      }
    }
  }

  private handleCloseRecycleModel() {
    this.recycleVisible = false;
    this.recycleType = null;
  }

  private handleConfirmRecycleModel() {
    if (!this.recycleType) {
      this.$message("请选择回收方式");
      return;
    }
    const caseNumber = this.selectionList.map((item) => item.caseNumber);
    this.outsourceCaseService
      .cancelAllot({ caseNumber, type: this.recycleType })
      .subscribe((res) => {
        if (res !== 422 && res !== 500) {
          this.recycleVisible = false;
          this.$message.success("操作成功");
          this.refreshData(true);
          this.recycleType = null;
          this.selectionList = [];
        }
      });
  }

  /**
   * check表单信息
   */
  private checkSearchRule () {
    const {todayMoneyMin, todayMoneyMax} = this.teamModel
    if (todayMoneyMin || todayMoneyMax) { // 当天还款金额有数据
      if ( (todayMoneyMin || todayMoneyMin === 0) && (todayMoneyMax || todayMoneyMax === 0) ) {
        if (todayMoneyMin > todayMoneyMax ) {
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
  private refreshData(flag?, params?) {
    const ruleResult = this.checkSearchRule()
    if (!ruleResult) return false
    if (params && params.resetSelectList) {
      this.selectionList = [];
    }
    this.flag = flag;
    const teamModel = JSON.parse(JSON.stringify(this.teamModel));
    const [entrustEndDateMin = '', entrustEndDateMax = ''] = Array.isArray(this.teamModel.entrustEndDate) ? this.teamModel.entrustEndDate : [];
    const [entrustStartDateMin = '', entrustStartDateMax = ''] = Array.isArray(this.teamModel.entrustStartDate) ? this.teamModel.entrustStartDate : [];
    const [latelyFollowupTimeMin = '', latelyFollowupTimeMax = ''] = Array.isArray(this.teamModel.latelyFollowupTime) ? this.teamModel.latelyFollowupTime : [];
    teamModel.entrustEndDateMin = entrustEndDateMin;
    teamModel.entrustEndDateMax = entrustEndDateMax;
    teamModel.entrustStartDateMin = entrustStartDateMin;
    teamModel.entrustStartDateMax = entrustStartDateMax;
    teamModel.latelyFollowupTimeMin = latelyFollowupTimeMin;
    teamModel.latelyFollowupTimeMax = latelyFollowupTimeMax;
    delete teamModel.entrustEndDate;
    delete teamModel.entrustStartDate;
    delete teamModel.latelyFollowupTime;
    let param = { ...teamModel }
    if (this.caseType !== 'ALL') {
      const filterTab = this.filterTab[this.routePath]
      param = { ...param, ...filterTab }
    }
    const oldSort = this.multiSort[this.routePath]
    this.outsourceCaseService.outSourceTeamCasePool(nullStringToUndefined(param), this.pageService, oldSort).subscribe(res => {
      this.teamData = Array.isArray(res) ? res : [];
    })
  }

  private resetData() {
    this.resetSearch();
    (this.$refs['data-box'] as any).resetSort();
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
    });
    this.constantConfigService.obtainPhoneCodeList({ size: 100 }).subscribe(res => {
      this.obtainPhoneCodeList = Array.isArray(res.content) ? res.content : [];
    })
  }

  private handleAllot() {
    if (this.selectionList.length === 0) {
      this.$message("请选择需要操作的数据");
      return;
    }
    this.totalOverdueAmountSum = this.selectionList.map(item => +item.totalOverdueAmount.toFixed(2)).reduce((prev, next) => {
      return +(prev + next).toFixed(2);
    })
    this.outSourceAllotJudge();
    this.departmentControllerCurrentDepartment({
      deptType: "OUTER",
      collectionType: "MAJOR",
    }, 'isFrist');
  }

  private changeTurn(turnProperty) {
    switch (turnProperty) {
      case "MAJOR":
        this.departmentControllerCurrentDepartment({
          deptType: "OUTER",
          collectionType: "MAJOR",
        });
        break;
      case "ASSIST":
        this.departmentControllerCurrentDepartment({
            deptType: "OUTER",
            collectionType: "ASSIST",
          });
        break;
      default:
        break;
    }
  }

  private onAllotBeforeClose(done) {
    done();
    window.$$TraceSdk?.trace?.({ label: '手工分配Modal-关闭icon', xAreaId: 91, xBtnId: 94 })
  }

  private onRecycleBeforeClose(done) {
    done();
    window.$$TraceSdk?.trace?.({ label: '手工回收Modal-关闭icon', xAreaId: 98, xBtnId: 101 })
  }

  private recycle() {
    if (this.selectionList.length === 0) {
      this.$message("请选择需要操作的数据");
      return;
    }
    if (!this.selectionList.every(item => item.allocatedStatus === "ALLOCATED")) {
      this.$message("只能选择已分配状态的案件，请重新选择");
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
    });
    this.selectRecycleInfo = {
      selectedCaseSum: this.selectionList.length,
      mainSum,
      helpSum,
      mainAndHelpSum,
    }
    this.recycleVisible = true;
  }

  private viewDetails(scope) {
    let params = {
      index: scope.$index + 1,
      currentCaseNumber: scope.row.caseNumber,
      page: this.pageService.pageIndex - 1,
      size: this.pageService.pageSize,
      type: 2
    }
    if (this.flag) {
      const sortField = this.multiSort[this.$route.path];
      params = { ...params, ...this.teamModel, ...sortField }
    }
    this.setBaseCaseInfo(params);
    this.setCaseEventType('OUTER-TEAM');
    if(scope?.row?.stopCollectionStatus === 'YES'){
        this.setIsReadonly(true);
    }
    this.$router.push({
      path: `/collection-workbench/${this.$common.Encrypt(scope.row.caseNumber)}`,
      query: {
        from: WORK_TYPE.OUTER_TEAM,
        type: COLLECTION_TYPE.OUTER,
        permission: PEMISSION_TYPE.OUTER_TEAM
      }
    });
  }

  private outSourceAllotJudge() {
    this.turnProperty = false;
    const caseNumbers = this.selectionList.map((v) => v.caseNumber);
    this.departmentService
      .outSourceAllotJudge({ caseNumbers })
      .subscribe((res) => {
        this.turnProperty = res.turnProperty;
        this.majorBtn();
      });
  }

  private departmentControllerCurrentDepartment(params, isFrist?) {
    this.departmentService
      .departmentControllerCurrentDepartment(params)
      .subscribe((res) => {
        if (Array.isArray(res)) {
          const data = this.$common.generateTreeData(res, {
            keyName: "id",
            parentKeyName: "parentId",
          });
          this.departmentData = data;
          if (Array.isArray(this.departmentData)) {
            const [departmentData = {}] = this.departmentData;
            const { deptCode = this.expandDefault } = departmentData;
            // 树选中高亮
            departmentData._selected = true;
            this.expandDefault = deptCode;
            if (isFrist) {
              this.dialog.allotFalg = true;
            }
          }
        }
      });
  }

  private getResourceCommit(selectionList) {
    this.btnLoading = true;
    const form: any = this.$refs["allot-dialog"];
    form.validate(valid => {
      if (valid) {
        const caseNumbers = this.selectionList.map(item => item.caseNumber);
        const params: any = {
          amountType: this.allotModel.distributionMode === 'NUM_AVG_NOSTOCK_RANDOM_SNAKE' ? this.allotModel.amountType : undefined,
          distributionMode: this.allotModel.distributionMode,
          caseNumbers,
          handleResponses: Array.isArray(selectionList) ? selectionList.map(item => ({
            "proportion": item.proportion,
            "userId": item.id,
            "caseSwitch": item.caseSwitch,
            "deptCode": item.deptCode,
            "deptId": item.deptId,
            "deptName": item.deptName,
            "employeeNumber": item.employeeNumber,
            "id": item.id,
            "isAdmin": item.isAdmin,
            "realName": item.realName,
          })) : [],
          turnProperty: this.allotModel.turnProperty,
          assistDays: this.allotModel.turnProperty === "ASSIST" ? this.allotModel.assistDays : undefined,
        }

        this.outsourceCaseService.outerManualAllot(params).subscribe((res) => {
          if (res !== 500 && res !== 422) {
            this.$message.success("操作成功")
            form.resetFields();
            this.dialog.allotFalg = false;
            this.btnLoading = false;
            this.refreshData(false, { resetSelectList: true });
          }
        }, () => this.btnLoading = false);
      } else {
        this.btnLoading = false;
      }
    })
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
    this.teamModel[this.fitleValue.code] = list;
    this.teamModel[this.fitleValue.code.replace('List', '')] = '';
    this.dialog.findMoreInfo = false;
    this.fitleValue.value = '';
  }

  private onComplexInpClear(name) {
    this.fitleValue[name + 'Value'] = undefined;
    this.teamModel[name + 'List'] = undefined;
    this.teamModel[name] = '';
    this.$forceUpdate();
  }

  private handleTab() {
    const path = this.$route.path
    getFilterField(path, this.caseType)
    this.pageService.pageIndex = 1
    this.refreshData(true)
  }

  private resetSearch() {
    this.teamModel = {
      caseNumber: "",
      uid: "",
      overdueDaysMin: undefined,
      overdueDaysMax: undefined,
      casePrincipalMin: undefined,
      casePrincipalMax: undefined,
      allocatedStatus: "",
      custTag: "",
      batchNo: "",
      handLevel: "",
      manualFlag: "",
      entrustEndDate: [],
      entrustStartDate: [],
      latelyFollowupTime: [],
      totalOverdueAmountMin: undefined,
      totalOverdueAmountMax: undefined,
      phoneCode: '',
      currentCollectorRealName: '',
      todayMoneyMax: undefined,
      todayMoneyMin: undefined,
      ruleName: '',
      stopCollectionStatus: "NO"
      // collectionAchieve:"N"
    };
    this.fitleValue = {};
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
