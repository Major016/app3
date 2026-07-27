<!--调解作业-个人案件池 -->
<template>
  <section class="page personal-case-pool" data-area-id="1">
    <!-- 表单查询区域 -->
    <data-form :formBtnPos="true" :model="personalCaseModel" @onSearch="refreshData(true)" :page="pageService" @handleResetForm="resetData" :traceValues="searchFormTraceValues">
      <template slot="inputs">
        <el-form-item label-width="120px" label="客户号：" prop="caseNumber" class="ddd">
          <el-select class="myselect" :popper-append-to-body="false" collapse-tags multiple v-model="personalCaseModel.caseNumberSel" v-if="personalCaseModel.caseNumberSel && personalCaseModel.caseNumberSel.length" @remove-tag="fitleValue.caseNumberSel=[],personalCaseModel.caseNumbers=[],personalCaseModel.caseNumber='',$forceUpdate()">
          </el-select>
          <el-input v-model.trim="personalCaseModel.caseNumber" v-else>
            <i class="el-icon-notebook-2" slot="suffix" @click="dialog.findMoreInfo=true,fitleValue.type='caseNumberSel',fitleValue.title='客户号',fitleValue.code='caseNumbers'"></i>
          </el-input>
        </el-form-item>
        <el-form-item label="客户姓名：" prop="customerName">
          <el-input placeholder="请输入" v-model.trim="personalCaseModel.customerName"></el-input>
        </el-form-item>
        <el-form-item label-width="120px" label="渠道客户标识：" prop="channelCustNo">
          <el-select class="myselect" :popper-append-to-body="false" collapse-tags multiple v-model="personalCaseModel.channelCustNoSel" v-if="personalCaseModel.channelCustNoSel && personalCaseModel.channelCustNoSel.length" @remove-tag="fitleValue.channelCustNoSel=[],personalCaseModel.channelCustNos=[],personalCaseModel.channelCustNo='',$forceUpdate()">
          </el-select>
          <el-input v-model.trim="personalCaseModel.channelCustNo" v-else>
            <i class="el-icon-notebook-2" slot="suffix" @click="dialog.findMoreInfo=true,fitleValue.type='channelCustNoSel',fitleValue.title='渠道客户标识',fitleValue.code='channelCustNos'"></i>
          </el-input>
        </el-form-item>
        <el-form-item label="申请人名称：" prop="applyName">
          <el-input placeholder="请输入" v-model.trim="personalCaseModel.applyName"></el-input>
        </el-form-item>
        <el-form-item label="分案时间：" prop="distributeTime">
          <el-date-picker type="daterange" :editable="false" v-model="personalCaseModel.distributeTime" placeholder="选择日期时间" clearable>
          </el-date-picker>
        </el-form-item>
        <el-form-item label="逾期天数：" prop="overdueDays">
          <el-input-number v-model="personalCaseModel.overdueDaysMin" :controls="false" class="ipt-number"></el-input-number>
          <span style="margin: 0 5px;">-</span>
          <el-input-number v-model="personalCaseModel.overdueDaysMax" :controls="false" class="ipt-number"></el-input-number>
        </el-form-item>
        <el-form-item label="申请调解金额：" prop="medMoney">
          <el-input-number v-model="personalCaseModel.medMoneyMin" :controls="false" class="ipt-number"></el-input-number>
          <span style="margin: 0 5px;">-</span>
          <el-input-number v-model="personalCaseModel.medMoneyMax" :controls="false" class="ipt-number"></el-input-number>
        </el-form-item>
        <el-form-item label="逾期总金额：" prop="overMoney">
          <el-input-number v-model="personalCaseModel.overMoneyMin" :controls="false" class="ipt-number"></el-input-number>
          <span style="margin: 0 5px;">-</span>
          <el-input-number v-model="personalCaseModel.overMoneyMax" :controls="false" class="ipt-number"></el-input-number>
        </el-form-item>
        <el-form-item label="欠款总本金：" prop="casePrincipal">
          <el-input-number v-model="personalCaseModel.casePrincipalMin" :controls="false" class="ipt-number"></el-input-number>
          <span style="margin: 0 5px;">-</span>
          <el-input-number v-model="personalCaseModel.casePrincipalMax" :controls="false" class="ipt-number"></el-input-number>
        </el-form-item>
        <el-form-item label="当日跟进状态：" prop="followupStatus">
          <el-select v-model="personalCaseModel.followupStatus" clearable>
            <el-option v-for="{index,name,code} in $dict.getDictData('FollowupStatus')" :label="name" :value="code" :key="index"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="案件状态：" prop="caseStatus">
          <el-select v-model="personalCaseModel.caseStatus" clearable>
          <el-option
            :key="index"
            :label="name"
            :value="code"
            v-for="{ index, name, code } in $dict.getDictData('MedCaseStatus')"
          ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="调解立案日期：" prop="medFilingDate">
          <el-date-picker type="daterange" :editable="false" v-model="personalCaseModel.medFilingDate" placeholder="选择日期时间" clearable>
          </el-date-picker>
        </el-form-item>
        <el-form-item label="调解截止日期：" prop="medExpiryDate">
          <el-date-picker type="daterange" :editable="false" v-model="personalCaseModel.medExpiryDate" placeholder="选择日期时间" clearable>
          </el-date-picker>
        </el-form-item>
        <el-form-item label="任务标记：" prop="handworkCodes">
          <el-select class="select-multiple-tag" collapse-tags multiple v-model="personalCaseModel.handworkCodes" clearable>
            <el-option v-for="item in taskList" :label="item.paramName" :value="item.paramCode" :key="item.paramCode"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="客户标签：" prop="custTags">
          <el-select class="select-multiple-tag" collapse-tags multiple v-model="personalCaseModel.custTags" clearable>
            <el-option v-for="(item, index) in custTagOps" :label="item" :value="item" :key="index"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="个人备注：" prop="caseRemark">
          <el-input style="width: 400px" placeholder="请输入" clearable v-model="personalCaseModel.caseRemark"/>
        </el-form-item>

      </template>
    </data-form>

    <!-- 列表区域 -->
    <data-box :data="personalCaseList" @onPageChange="refreshData" :page="pageService" :multisort="true" hiddenIndex ref="data-box" :selectionList.sync="selectionList">

      <!-- 列表头部左侧筛选区域 -->
      <template slot="buttons">
        <el-radio-group v-model="caseType" size="mini" @change="handleTab">
          <el-radio-button label="ALL" data-btn-id="17">在调案件</el-radio-button>
          <el-radio-button label="NEW" data-btn-id="18">新案</el-radio-button>
          <el-radio-button label="OLD" data-btn-id="19">存量案</el-radio-button>
          <el-radio-button label="HR" data-btn-id="22">呼入案</el-radio-button>
          <el-radio-button label="HC" data-btn-id="22">历史案件</el-radio-button>
        </el-radio-group>
      </template>

      <!-- 列表头部右侧按钮区域 -->
      <template slot="append">
        <el-button @click="multiCall" v-auth="909" v-loading.fullscreen.lock="fullscreenLoading" data-btn-id="7">一键多呼</el-button>
      </template>

      <!-- 列表表格内容区域 -->
      <template slot="columns">
        <el-table-column label="客户号" prop="caseNumber" show-overflow-tooltip></el-table-column>
        <el-table-column label="渠道客户标识" prop="channelCustNo" show-overflow-tooltip></el-table-column>
        <el-table-column label="客户姓名" prop="customerName" show-overflow-tooltip></el-table-column>
        <el-table-column label="申请人名称" prop="applyName" show-overflow-tooltip></el-table-column>
        <el-table-column label="案件状态" prop="caseStatusDesc" show-overflow-tooltip></el-table-column>
        <el-table-column label="调解立案日期" prop="medFilingDate" show-overflow-tooltip sortable='custom'></el-table-column>
        <el-table-column label="调解截止日期" prop="medExpiryDate" show-overflow-tooltip sortable='custom'></el-table-column>
        <el-table-column label="申请调解金额" prop="medMoney" :min-width="$helper.getColumnWidth(5)" show-overflow-tooltip sortable='custom'></el-table-column>
        <el-table-column label="逾期天数" prop="overdueDays" :min-width="$helper.getColumnWidth(4.5)" show-overflow-tooltip sortable='custom'></el-table-column>
        <el-table-column label="当天还款金额" prop="todayMoney" :min-width="$helper.getColumnWidth(5)" show-overflow-tooltip sortable='custom'></el-table-column>
        <el-table-column label="逾期总金额" prop="totalOverdueAmount"  :min-width="$helper.getColumnWidth(5)" show-overflow-tooltip sortable='custom'></el-table-column>
        <el-table-column label="欠款总本金" prop="totalUnpaidPrincipal"  :min-width="$helper.getColumnWidth(4.5)" show-overflow-tooltip sortable='custom'></el-table-column>
        <el-table-column label="电话码" prop="phoneCode" show-overflow-tooltip>
          <template slot-scope="scope">
            <span>{{getTelCodeName(scope.row.phoneCode)}}</span>
          </template>
        </el-table-column>
        <el-table-column label="最近电话码时间" prop="latelyFollowupTime" :min-width="$helper.getColumnWidth(5.2)" show-overflow-tooltip sortable='custom'></el-table-column>
        <el-table-column label="分案时间" prop="distributeTime" :formatter="(row) => $filter.dateTimeFormat(row.distributeTime)" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip sortable='custom'> </el-table-column>
        <el-table-column v-if="caseType !== 'HC'" label="个人备注" width="100">
          <template slot-scope="{ row }">
            <el-tooltip
              effect="dark"
              :content="row.caseRemark"
              :disabled="!row.caseRemark"
              placement="top"
            >
              <el-button
                v-if="row.caseRemark !== undefined && row.caseRemark !== ''"
                class="column_remark"
                type="text"
                @click="handleClickRemark(row)"
                >
                {{ row.caseRemark }}
                </el-button>
                <el-button
                  v-else
                  class="column_remark"
                  type="text"
                  @click="handleClickRemark(row)"
                  >
                  ...
                </el-button>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right">
          <template slot-scope="scope">
            <el-button type="text" v-auth="908" @click="goCollectionWorkbench(scope)" data-btn-id="23" :data-btn-attach-value="scope.row.caseNumber">进入</el-button>
          </template>
        </el-table-column>
      </template>
    </data-box>

    <!-- 一键多呼弹框 -->
    <el-dialog title="一键多呼" @close="handleCloseMultiCall" :before-close="onMultiCallBeforeClose" :visible.sync="dialog.callType" :close-on-click-modal="false" width="600px" data-area-id="8">
      <template>
        <div>
          <el-form
            :model="multiCallForm"
            :rules="rules"
            label-width="100px"
            ref="multiCallForm"
          >
            <el-form-item label="号码类型：" prop="checkedTypes">
              <el-checkbox :indeterminate="isIndeterminate" v-model="checkAll" @change="handleCheckAllChange">全部</el-checkbox>
              <div style="margin: 15px 0;"></div>
              <el-checkbox-group v-model="checkedTypes" @change="handleCheckedCitiesChange" :disabled="isDisabled">
                <el-checkbox v-for="el in numberTypeList" :label="el.paramName" :key="el.id">{{el.paramName}}</el-checkbox>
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

    <!-- 一键多呼发起确认 -->
     <el-dialog title="一键多呼发起确认" @close="handleCloseMultiConfirmCall"  :visible.sync="multiCallConfirmDialog.visible" :close-on-click-modal="false" width="600px" data-area-id="8">
      <template>
        <div class="call-muli-confirm-content">
          <div>
            <i class="el-icon-warning el-icon-warning-style"  ></i>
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


    <!-- 个人备注修改弹框 -->
    <el-dialog
      title="个人备注修改"
      :visible.sync="remarkModalVisible"
      :before-close="handleRemarkModalClose"
      width="30%"
      :close-on-click-modal="false"
      append-to-body
    >
      <el-form :model="remarkForm" ref="remarkForm" label-width="100px">
        <el-form-item
          label="个人备注:"
          prop="desc"
          :rules="[
            { required: true, message: '请输入个人备注', trigger: 'change' },
            { pattern: /^(?!.*\d{7,})(?!.*%).+/, message: '不允许出现连续7位的数字以及 %', trigger: 'change' },
          ]"
        >
          <el-input
            type="textarea"
            :rows="3"
            v-model="remarkForm.desc"
            maxlength="100"
            show-word-limit
          />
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
import { MedCaseManageService } from "~/services/domain-service/med-case-manage.service";
import { MultiCallService } from "~/services/domain-service/multi-call.service";
import { ConstantConfigService } from "~/services/management-service/constantconfig.service";
import { namespace, State, Mutation } from "vuex-class";
import { Watch, Ref } from "vue-property-decorator";
import { WORK_TYPE, COLLECTION_TYPE, PEMISSION_TYPE, AGENT_TYPE } from "~/config/enum.config";
import { getFilterField } from '~/utils/case-pool';
import { RecommendService } from "~/services/domain-service/recommend.service";
import { SoftphoneService } from '~/services/common-service/softphone.service';
import { AiParameterConfigurationConfig } from "~/services/traffic-settings/ai-parameter-configuration-config";

const SoftphoneModule = namespace("softphone");
const MediationWorkbenchStore = namespace('mediation-workbench');
Component.registerHooks([ "beforeRouteEnter" ]);
const Sort = namespace('sort');
const caseBack = namespace("case-back");

@Auth(906)
@Layout("workspace")
@Component({
  components: {}
})
export default class PersonalCasePool extends Vue {
  @MediationWorkbenchStore.Mutation private setCaseEventType;
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(MedCaseManageService) private medCaseManageService: MedCaseManageService;
  @Dependencies(MultiCallService) private multiCallService: MultiCallService;
  @Dependencies(ConstantConfigService) private constantConfigService: ConstantConfigService;
  @Dependencies(RecommendService) private recommendService: RecommendService;
  @Dependencies(SoftphoneService)  private softphoneService: SoftphoneService;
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
  @MediationWorkbenchStore.Mutation private setBaseCaseInfo;
  @SoftphoneModule.State private message: any;
  @SoftphoneModule.State private isLogin: any;
  @SoftphoneModule.State private isReady: any;
  @SoftphoneModule.State private sessionId: string;
  @SoftphoneModule.Mutation private setAutoCaseNumber;
  @Mutation private setRecommendStartTime;
  @caseBack.Action private closeCase;

  private countLimit: boolean = false
  private fitleValue: any = {
    value: '',
    type: '',
    code: ''
  };
  private multiCallForm = {
    checkedTypes: [],
  };
  private rules: any = {
    checkedTypes: [{ required: true, message: " ", trigger: "blur" }],
  };
  private remarkModalVisible = false;
  private remarkForm = {
    caseNumber: "",
    desc: '',
  };
  private custTagOps = [];
  private personalCaseModel: any = {
    caseNumberSel: [], // 客户号列表
    caseNumbers: [], // 客户号列表
    caseNumber: "", // 客户号列表
    customerName: '', // 客户姓名
    channelCustNo: '', // 渠道客户唯一标识【单个】
    channelCustNos: [], // 渠道客户唯一标识【批量】
    applyName: '', // 申请人名称
    distributeTime: [], // 分案时间
    distributeTimeStart: undefined, // 分案时间开始
    distributeTimeEnd: undefined, // 分案时间结束
    overdueDaysMin: undefined, // 逾期天数Min
    overdueDaysMax: undefined, // 逾期天数Max
    medMoneyMin: undefined, // 申请调解金额最小
    medMoneyMax: undefined, // 申请调解金额最大
    overMoneyMin: undefined, // 账户逾期总金额Min
    overMoneyMax: undefined, // 账户逾期总金额Max
    casePrincipalMin: undefined, // 欠款总本金Min
    casePrincipalMax: undefined, // 欠款总本金Max
    followupStatus: '', // 当日跟进状态 YES是 NO否
    caseStatus: '', // 调解案件状态：待审核AUDIT,已立案FILING,已过期EXPIRED,已撤案WITHDRAWN,已结案RESOLVED,已拒绝REJECTED,结案审批中RESOLVED_APPLYING,撤案审批中WITHDRAWN_APPLYING
    medFilingDate: [], // 调解立案日期
    medFilingDateStart: undefined, // 调解立案日期开始：yyyy-MM-dd
    medFilingDateEnd: undefined, // 调解立案日期结束：yyyy-MM-dd
    medExpiryDate: [], // 调解截至日期
    medExpiryDateStart: undefined, // 调解截至日期开始：yyyy-MM-dd
    medExpiryDateEnd: undefined, // 调解截至日期结束：yyyy-MM-dd
    handworkCodes: '', // 任务标记
    custTags: [], // 客户标签
    caseRemark: "", // 个人备注
  };
  private personalCaseList: any = [];
  private selectionList: any = [];
  private caseType = 'ALL';
  private flag: any = false;
  private taskList = [];
  private dialog = { callType: false, findMoreInfo: false }
  private multiCallConfirmDialog = { visible: false} // 一键多呼二次确认弹窗
  private numberTypeList: any[] = []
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
    this.getTaskList();
    this.tagEffectiveNameList();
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
    this.medCaseManageService.tagEffectiveNameList({}).subscribe((res)=>{
      this.custTagOps = Array.isArray(res.data) ? res.data : [];
    })
  }

  private created() {
    this.getTaskList();
    this.tagEffectiveNameList();
  }

  private mounted() {
    (this.$refs['data-box'] as any).defaultSort([{ medFilingDate: 'descending' }]); // 默认排序
    this.getMultiCallDialNo();
  }

  private fitleValueConfirm() {
    const list: any[] = this.fitleValue?.value?.split('\n').map(i => i.trim());
    if (!list || !list.length) {
      return;
    }
    if (list.length > 500) {
      this.countLimit = true;
      return;
    }
    this.personalCaseModel[this.fitleValue.type] = ['批量数据'];
    this.personalCaseModel[this.fitleValue.code] = list;
    this.personalCaseModel[this.fitleValue.code.substring(0, this.fitleValue.code.length -1)
    ] = '';
    this.dialog.findMoreInfo = false;
    this.fitleValue.value = '';
  }

  private refreshData(flag?) {
    try {
      this.$set(this.personalCaseModel, 'distributeTimeStart', this.$filter.dateRanageFormat(this.personalCaseModel.distributeTime).start)
      this.$set(this.personalCaseModel, 'distributeTimeEnd', this.$filter.dateRanageFormat(this.personalCaseModel.distributeTime).end)
      this.$set(this.personalCaseModel, 'medFilingDateStart', this.$filter.dateRanageFormat(this.personalCaseModel.medFilingDate).start)
      this.$set(this.personalCaseModel, 'medFilingDateEnd', this.$filter.dateRanageFormat(this.personalCaseModel.medFilingDate).end)
      this.$set(this.personalCaseModel, 'medExpiryDateStart', this.$filter.dateRanageFormat(this.personalCaseModel.medExpiryDate).start)
      this.$set(this.personalCaseModel, 'medExpiryDateEnd', this.$filter.dateRanageFormat(this.personalCaseModel.medExpiryDate).end)
      this.flag = flag;

      let param: any = {};
      Object.keys(this.personalCaseModel).map((item) => {
        if (this.personalCaseModel[item] !== undefined && this.personalCaseModel[item] !== null && this.personalCaseModel[item]?.length !== 0 && this.personalCaseModel[item] !== '') {
          param[item] = this.personalCaseModel[item];
        }
      });

      delete param.caseNumber;
      delete param.caseNumberSel;
      delete param.channelCustNo;
      delete param.channelCustNoSel;
      delete param.distributeTime;
      delete param.medFilingDate;
      delete param.medExpiryDate;

      if (this.caseType !== 'ALL') {
        const filterTab = this.filterTab[this.routePath]
        param = { ...param, ...filterTab }
      }

      const sortArr = this.multiSort[this.routePath]?.map(item => {
        const key = Object.keys(item)?.[0]
        return key ? `${key},${item[key]}` : ""
      }).filter(item => !!item)

      param = {
        ...param,
        caseNumbers: this.personalCaseModel.caseNumber
          ? [this.personalCaseModel.caseNumber]
          : this.personalCaseModel.caseNumbers?.length
          ? [...(this.personalCaseModel.caseNumbers || [])]
          : undefined,
        channelCustNos: this.personalCaseModel.channelCustNo
          ? [this.personalCaseModel.channelCustNo]
          : this.personalCaseModel.channelCustNos?.length
          ? [...(this.personalCaseModel.channelCustNos || [])]
          : undefined,
        sorts: this.recommendField.length ? this.recommendField : sortArr
      };

      this.medCaseManageService.personalCasePoolNew(param, this.pageService).subscribe(res => {
        this.personalCaseList = Array.isArray(res) ? res : [];
      }, (err) => console.log(err));
    } catch(err) {
      console.log(err);
    }
  }

  private getTaskList() {
    const parentParamCode = this.userData.isMediationTenant ? "medTaskTags" : "taskTsgs"
    this.constantConfigService.queryConstant({ parentParamCode }).subscribe(res => {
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
      if(valid) {
        this.medCaseManageService
          .addOrUpdateExtend({
            caseNumber: this.remarkForm.caseNumber,
            caseRemark: this.remarkForm.desc,
           })
          .subscribe((res) => {
            if(res !== 422 && res !== 500) {
              this.$message.success("操作成功");
              this.remarkModalVisible = false;
              this.refreshData();
            }
          });
      }
    });
  }

  /**
   * 列表操作列-点击进入
   * @param scope
   */
  private goCollectionWorkbench(scope) {
    const sortArr = this.multiSort[this.$route.path]?.map(item => {
        const key = Object.keys(item)?.[0]
        return key ? `${key},${item[key]}` : ""
      }).filter(item => !!item)

    let params: any = {
      currentCaseNumber: scope.row.caseNumber,
      page: scope.$index + 1 + (this.pageService.pageSize * (this.pageService.pageIndex - 1)),
      size: this.pageService.pageSize,
      type: 1,
      sorts: this.recommendField.length ? this.recommendField : sortArr
    }
    if (this.flag) {
      const sortField = this.multiSort[this.$route.path]
      params = {
        ...params,
        ...this.personalCaseModel,
        ...this.personalCaseModel,
        caseNumbers: this.personalCaseModel.caseNumber
          ? [this.personalCaseModel.caseNumber]
          : this.personalCaseModel.caseNumbers.length
          ? [...this.personalCaseModel.caseNumbers]
          : undefined,
        channelCustNos: this.personalCaseModel.channelCustNo
          ? [this.personalCaseModel.channelCustNo]
          : this.personalCaseModel.channelCustNos.length
          ? [...this.personalCaseModel.channelCustNos]
          : undefined
      };

      delete params.caseNumber;
      delete params.caseNumberSel;
      delete params.channelCustNo;
      delete params.channelCustNoSel;
      delete params.distributeTime;
      delete params.medFilingDate;
      delete params.medExpiryDate;
    }
    this.setBaseCaseInfo(params);
    this.setCaseEventType('PERSONCASE');
    this.$router.push({
      path: `/mediation-workbench/${this.$common.Encrypt(scope.row.caseNumber)}`,
      query: {
        uid: scope.row.uid,
        // 历史案件不需要做操作，仅需有返回按钮
        from: this.caseType === 'HC' ? '99999' : WORK_TYPE.TEL_PERSON,
        type: COLLECTION_TYPE.TEL,
        permission: PEMISSION_TYPE.TEL_PERSONAL
      }
    });
  }

  /**
   * @description: 一键多呼
   */
  private multiCall() {
    if (this.userData.agentType === AGENT_TYPE.DUYAN) {
      this.$message.warning('度言或自研话务暂不支持一键多呼')
      return;
    }
     const workCallData = this.workCallData;
   const dataSet = workCallData?.dataSet||{};
    if(dataSet?.status){
      if(dataSet?.status ==='INIT' && dataSet?.isCrossDay){
          this.$message.warning('存在跨天过期的活动，需先结束当前任务后，再重新发起！');
           return;
      }
      if(["RUNNING","PAUSED"].includes(dataSet?.status)){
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
          this.dialog.callType = true;
          this.multiCallForm = {
            checkedTypes: [],
          };
          /**
           * 调解业务 - 一键多呼联系人关系：本人(注册号码)、银行预留手机号
           */
           this.numberTypeList = [
            {
              "paramCode": "multiCallTypeNo_6",
              "paramName": "银行卡预留手机号",
            },
            {
              "paramCode": "myself",
              "paramName": "本人(注册号码)",
            },
          ];
        }
      }
    } else {
      this.$message.warning('请先签入坐席或就绪坐席')
    }
  }

  /**
   * 一键多呼弹框-点击确定
   */
   private confirm() {
    this.$store.commit('workCall/setShowClose', false, { root: true });
    if (this.checkedTypes.length === 0) {
      this.$message.warning("请选择号码类型");
    } else {
      this.dialog.callType = false
      this.multiCallConfirmDialog.visible= true;
    }
  }

  /**
   * 一键多呼弹框-点击取消
   */
  private cancel() {
    this.dialog.callType = false
    this.checkedTypes = []
    this.isIndeterminate = false
    this.checkAll = false
  }

  private doubleConfirm(){
     this.callMultiConfirm(false)
  }

  private doubleCancel(){
    this.multiCallConfirmDialog.visible= false;
    this.cancel()
  }

   private doubleConfirmBegin(){
     this.multiCallConfirmDialog.visible= false;
     this.callMultiConfirm(true)
  }

   private  callMultiConfirm(dialImmediately){
     const timeStr = this.$filter.dateTimeFormat(new Date()).slice(0, -3).replace(/\s|:|-/g, '')
    const campaignName = `YJDH_${this.userData.userName}_${timeStr}`
    const params: any = { caseNumbers: [], contactTypes: this.checkedTypes, campaignName, circuitType: 'adjust',dialImmediately ,telService:this.userData.agentType};
    this.selectionList.forEach(v => params.caseNumbers.push(v.caseNumber));
    this.multiCallService.findPersonalPhone(params).subscribe((res) => {
        switch (res.status) {
          case "0":
            this.$store.commit("workCall/setDataSet", res.data, { root: true });
            if(dialImmediately){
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

  private handleCloseMultiCall() {
    this.dialog.callType = false;
  }

 private handleCloseMultiConfirmCall(){
    this.multiCallConfirmDialog.visible = false
  }

  private handleCheckAllChange(val) {
    const arr: any = []
    this.numberTypeList.map(v => {
      arr.push(v.paramName)
    })
    this.checkedTypes = val ? arr : [];
    this.isIndeterminate = false;
  }

  private handleCheckedCitiesChange(value) {
    const checkedCount = value.length;
    this.checkAll = checkedCount === this.numberTypeList.length;
    this.isIndeterminate = checkedCount > 0 && checkedCount < this.numberTypeList.length;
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
    this.resetSearch();
    this.resetRecommend();
    (this.$refs['data-box'] as any).resetSort();
  }

  private handleTab() {
    const path = this.$route.path;
    getFilterField(path, this.caseType);
    this.pageService.pageIndex = 1;
    this.refreshData(true);
  }

  @Watch('message', { deep: true }) private updateMessage(newMessage) {
    const { messageType, eventType } = newMessage;
    if (messageType === 'AgentStatusChangedMessage') {
      // 禁止其他页面调用触发此处逻辑
      if (eventType === 'EVENT_AGENT_READY' && this.$route.path === '/mediation-business-manage/mediation-person-case-manage') {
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
          path: `/mediation-workbench/${this.$common.Encrypt(caseNumber)}`,
          query: {
            callType: '10',
            from: WORK_TYPE.TEL_PERSON,
            type: COLLECTION_TYPE.TEL,
            permission: PEMISSION_TYPE.TEL_PERSONAL
          }
        });
        this.setAutoCaseNumber('');
        this.setRecommendStartTime(this.$common.formatDate('yyyy-mm-dd HH:MM:SS',  new Date()));
      } else {
        this.$message({ message: res.message });
      }
    })
  }

  private resetSearch() {
    this.personalCaseModel = {
      caseNumberSel: [],
      caseNumbers: [],
      caseNumber: "",
      customerName: '',
      channelCustNo: '',
      channelCustNos: [],
      channelCustNoSel: [],
      applyName: '',
      distributeTime: [],
      distributeTimeStart: undefined,
      distributeTimeEnd: undefined,
      overdueDaysMin: undefined,
      overdueDaysMax: undefined,
      medMoneyMin: undefined,
      medMoneyMax: undefined,
      overMoneyMin: undefined,
      overMoneyMax: undefined,
      casePrincipalMin: undefined,
      casePrincipalMax: undefined,
      followupStatus: '',
      caseStatus: '',
      medFilingDate: [],
      medFilingDateStart: undefined,
      medFilingDateEnd: undefined,
      medExpiryDate: [],
      medExpiryDateStart: undefined,
      medExpiryDateEnd: undefined,
      handworkCodes: '',
      custTags: [],
      caseRemark: "", // 个人备注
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
.call-muli-confirm-content{
  font-weight:600;
  .el-icon-warning-style{
      color:#ff9900;
      margin-right: 6px;
  }
  .pl20{
    padding-left: 20px;
  }
  .call-muli-confirm-button{
    text-align: right;
    margin-top: 30px;
  }
  .cancel-button {
    background-color: white !important;
    color: #606266 !important;
    border-color:#dcdfe6 !important;
    &:hover {
      background-color: #ecf5ff !important;
      color: #409eff !important;
      border-color:#c6e2ff !important;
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
  > span {
    display: inline-block;
    width:100px;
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
