<!-- 团队案件池 -->
<template>
  <section class="page team-case-pool" data-area-id="35">
    <data-form :formBtnPos="true" :model="teamCaseModel" @onSearch="onSearch" :page="pageService" @handleResetForm="resetData" :traceValues="searchFormTraceValues">
      <template slot="inputs">
        <el-form-item label-width="120px" label="客户号：" prop="caseNumber" class="ddd">
          <el-select class="myselect" :popper-append-to-body="false" collapse-tags multiple v-model="teamCaseModel.caseNumberValue" v-if="teamCaseModel.caseNumberValue && teamCaseModel.caseNumberValue.length" @remove-tag="fitleValue.caseNumberValue=undefined,teamCaseModel.caseNumberList=undefined,teamCaseModel.caseNumber='',$forceUpdate()">
          </el-select>
          <el-input v-model.trim="teamCaseModel.caseNumber" v-else>
            <i class="el-icon-notebook-2" slot="suffix" @click="dialog.findMoreInfo=true,fitleValue.type='caseNumberValue',fitleValue.title='客户号',fitleValue.code='caseNumberList'"></i>
          </el-input>
        </el-form-item>
        <el-form-item label-width="120px" label="客户姓名：" prop="customerName">
          <el-input v-model.trim="teamCaseModel.customerName"></el-input>
        </el-form-item>
        <el-form-item label-width="120px" label="任务标记：" prop="handworkCodes">
          <el-select class="select-multiple-tag" v-model="teamCaseModel.handworkCodes" collapse-tags multiple clearable>
            <el-option v-for="item in taskList" :label="item.paramName" :value="item.paramCode" :key="item.paramCode"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label-width="120px" label="当日跟进状态：" prop="followupStatus">
          <el-select v-model="teamCaseModel.followupStatus" clearable>
            <el-option v-for="{index,name,code} in $dict.getDictData('FollowupStatus')" :label="name" :value="code" :key="index"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label-width="120px" label="分案时间：" prop="distributeTime">
          <el-date-picker type="daterange" :editable="false" v-model="teamCaseModel.distributeTime" placeholder="选择日期时间" clearable>
          </el-date-picker>
        </el-form-item>
        <el-form-item label-width="120px" label="逾期天数：" prop="overdueDays">
          <el-input-number v-model="teamCaseModel.overdueDaysMin" :controls="false" class="ipt-number"></el-input-number>
          <span style="margin: 0 5px;">-</span>
          <el-input-number v-model="teamCaseModel.overdueDaysMax" :controls="false" class="ipt-number"></el-input-number>
        </el-form-item>
        <el-form-item label-width="120px" label="逾期总金额：" prop="overdueAmount">
          <el-input-number v-model="teamCaseModel.overMoneyMin" :controls="false" class="ipt-number"></el-input-number>
          <span style="margin: 0 5px;">-</span>
          <el-input-number v-model="teamCaseModel.overMoneyMax" :controls="false" class="ipt-number"></el-input-number>
        </el-form-item>
        <el-form-item label-width="120px" label="欠款总金额：" prop="totalAmountOwed">
          <el-input-number v-model="teamCaseModel.totalUnpaidAmountMin" :controls="false" class="ipt-number"></el-input-number>
          <span style="margin: 0 5px;">-</span>
          <el-input-number v-model="teamCaseModel.totalUnpaidAmountMax" :controls="false" class="ipt-number"></el-input-number>
        </el-form-item>
        <el-form-item label-width='120px' label="承诺还款案件：" prop="isRetainedCase">
          <el-select v-model="teamCaseModel.isRetainedCase" clearable>
            <el-option label="是" value="true"></el-option>
            <el-option label="否" value="false"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label-width="120px" label="客户标签：" prop="custTags">
          <el-select class="select-multiple-tag" collapse-tags multiple clearable v-model="teamCaseModel.custTags">
            <el-option v-for="(item, index) in custTagOps" :label="item" :value="item" :key="index" />
          </el-select>
        </el-form-item>
        <el-form-item label-width="120px" label="uid：" prop="uid">
          <el-select class="myselect" :popper-append-to-body="false" collapse-tags multiple v-model="teamCaseModel.uidValue" v-if="teamCaseModel.uidValue && teamCaseModel.uidValue.length" @remove-tag="fitleValue.uidValue=undefined,teamCaseModel.uidList=undefined,teamCaseModel.uid='',$forceUpdate()">
          </el-select>
          <el-input v-model.trim="teamCaseModel.uid" v-else>
            <i class="el-icon-notebook-2" slot="suffix" @click="dialog.findMoreInfo=true,fitleValue.type='uidValue',fitleValue.title='uid',fitleValue.code='uidList'"></i>
          </el-input>
        </el-form-item>
        <el-form-item label-width="120px" label="客户API属性：" prop="apiCustomer">
          <el-select v-model="teamCaseModel.apiCustomer" clearable>
            <el-option label="HB" value="HB" />
            <el-option label="MIX" value="MIX" />
            <el-option label="API" value="API" />
          </el-select>
        </el-form-item>
        <el-form-item label-width="120px" label="队列：" prop="ruleCodes">
          <el-select class="select-multiple-tag" v-model="teamCaseModel.ruleCodes" collapse-tags multiple clearable filterable>
            <el-option v-for="item in dlOps" :label="item.queueName" :value="item.ruleCode" :key="item.ruleCode"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label-width="120px" label="主任/催员：">
          <el-input style="width: 95px; margin-right:10px" placeholder='主任' v-model.trim="teamCaseModel.directorRealName" />
          <el-input style="width: 95px" placeholder='催员' v-model.trim="teamCaseModel.collectorRealName" />
        </el-form-item>
         <el-form-item label-width="120px">
            <el-radio-group v-model="teamCaseModel.collectionType" >
              <el-radio label="MAJOR">主催</el-radio>
              <el-radio label="ASSIST">协催</el-radio>
            </el-radio-group>
            <el-input  style="visibility: hidden;"></el-input>
        </el-form-item>
        <el-form-item label-width="120px" label="是否停催：" prop="stopCollectionStatus">
          <el-select v-model="teamCaseModel.stopCollectionStatus">
            <el-option label="是" value="YES"></el-option>
            <el-option label="否" value="NO"></el-option>
          </el-select>
        </el-form-item>
      </template>
    </data-form>
    <data-box :data="teamCaseList" :selectionList.sync="selectionList" @onPageChange="refreshData(true)" :page="pageService" :multisort="true" hiddenIndex ref="data-box">
      <template slot="buttons">
        <el-radio-group v-model="caseType" size="mini" @change="handleTab" style="margin-right:10px">
          <el-radio-button label="ALL" data-btn-id="38">全部</el-radio-button>
          <el-radio-button label="NEW" data-btn-id="39">新案</el-radio-button>
          <el-radio-button label="OLD" data-btn-id="40">存量案</el-radio-button>
          <el-radio-button label="PTP" data-btn-id="41">PTP案</el-radio-button>
          <el-radio-button label="YQ" data-btn-id="42">逾期未结案</el-radio-button>
          <el-radio-button label="HR" data-btn-id="43">呼入案</el-radio-button>
        </el-radio-group>
      </template>
      <template slot="append">
        <el-button @click="handStop" :disabled="selectionList.length === 0" v-auth="203005" data-btn-id="44">手工停呼</el-button>
        <el-button @click="handworkFn" :disabled="selectionList.length === 0" v-auth="203001" data-btn-id="49">手工分配</el-button>
        <el-button @click="uploadFn" v-auth="203002" data-btn-id="54">上传分配</el-button>
        <el-button @click="recyleFn" :disabled="selectionList.length === 0" v-auth="203003" data-btn-id="61">回收案件</el-button>
      </template>
      <template slot="columns">
        <el-table-column label="客户号" prop="caseNumber" show-overflow-tooltip></el-table-column>
        <el-table-column label="Uid" prop="uid" show-overflow-tooltip></el-table-column>
        <el-table-column label="客户姓名" prop="customerName" show-overflow-tooltip></el-table-column>
        <el-table-column label="催收员" prop="currentCollectorRealName" show-overflow-tooltip></el-table-column>
        <el-table-column label="协催催收员" prop="assistCollectorRealName" show-overflow-tooltip :min-width="$helper.getColumnWidth(4)"></el-table-column>
        <el-table-column label="协催到期日期" prop="assistCaseExpireDate" show-overflow-tooltip :min-width="$helper.getColumnWidth(4)" :formatter="row => $filter.dateFormat(row.assistCaseExpireDate)"></el-table-column>
        <el-table-column label="逾期天数" prop="overdueDays" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip sortable='custom'></el-table-column>
        <el-table-column label="当天还款金额" prop="todayMoney" show-overflow-tooltip :min-width="$helper.getColumnWidth(4.8)" sortable='custom'></el-table-column>
        <el-table-column label="逾期总金额" prop="totalOverdueAmount" :formatter="row => row.totalOverdueAmount.toFixed(2)" show-overflow-tooltip :min-width="$helper.getColumnWidth(4.5)" sortable='custom'></el-table-column>
        <el-table-column label="欠款总金额" prop="totalUnpaidAmount" :formatter="row => row.totalUnpaidAmount.toFixed(2)" show-overflow-tooltip :min-width="$helper.getColumnWidth(4.5)" sortable='custom'></el-table-column>
        <el-table-column label="欠款总本金" :min-width="$helper.getColumnWidth(4.5)" prop="totalUnpaidPrincipal" :formatter="row => row.totalUnpaidPrincipal ? row.totalUnpaidPrincipal.toFixed(2) : ''" show-overflow-tooltip sortable='custom'></el-table-column>
        <el-table-column label="电话码" prop="phoneCode" show-overflow-tooltip>
          <template slot-scope="scope">
            <span>{{getTelCodeName(scope.row.phoneCode)}}</span>
          </template>
        </el-table-column>
        <el-table-column label="最近电话码时间" prop="latelyFollowupTime" show-overflow-tooltip :min-width="$helper.getColumnWidth(5.3)" sortable="custom"></el-table-column>
        <el-table-column label="分案时间" prop="distributeTime" :formatter="(row) => $filter.dateTimeFormat(row.distributeTime)" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip sortable='custom'></el-table-column>
        <el-table-column label="最近App登录日期" prop="latelyLoginTime" :min-width="$helper.getColumnWidth(5)" sortable='custom' show-overflow-tooltip></el-table-column>
        <el-table-column label="个人备注" width="100">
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
            <el-button type="text" v-auth="203004" @click="viewDetails(scope)" :data-btn-id="66" :data-btn-attach-value="scope.row.caseNumber">进入</el-button>
          </template>
        </el-table-column>
      </template>
    </data-box>
    <!-- 手工分配 -->
    <el-dialog title="手工分配" @close="closeHandwork('handwork-dom')" :center="true" :visible.sync="dialog.handworkFlag" width="1000px" :close-on-click-modal="false" :close-on-press-escape="false" :before-close="onHandworkBeforeClose" data-area-id="50" destroy-on-close>
      <tel-collection-allocation :entranceType="'TEL_TEAM'" :urlid="203001" :model="handworkModel" :caseNumbers="caseNumbers" type="handworkAllocation" @success="refreshData(false, { resetSelectList: true })" @close="dialog.handworkFlag = false" v-if="dialog.handworkFlag" ref="handwork-dom" unique="team" :traceValues="handworkAllocationTraceValues"></tel-collection-allocation>
    </el-dialog>
    <!-- 上传分配 -->
    <el-dialog title="上传分配" @close="closeHandwork('upload-dom')" :center="true" :visible.sync="dialog.uploadFlag" width="1000px" :close-on-click-modal="false" :close-on-press-escape="false" :before-close="onUploadBeforeClose" data-area-id="55" destroy-on-close>
      <tel-collection-allocation :entranceType="'TEL_TEAM'" :urlid="203002" :model="uploadModel" :uploadUrl="uploadUrl" :caseNumbers="caseNumbers" type="uploadAllocation" @sendUploadParams="getUploadParams" @success="refreshData(false, { resetSelectList: true })" @close="dialog.uploadFlag = false" v-if="dialog.uploadFlag" ref="upload-dom" unique="team"  :traceValues="uploadAllocationTraceValues"></tel-collection-allocation>
    </el-dialog>
    <!-- 手动回收 :urlid="203003" -->
    <el-dialog title="回收案件" @close="closeHandwork('recyle-case')" :before-close="onRecyleBeforeClose" :center="true" :visible.sync="dialog.recyleFlag" width="500px" :close-on-click-modal="false" :close-on-press-escape="false" :data-area-id="62">
      <recyle-case :selectionList="selectionList" :selectedCaseSum="selectedCaseSum" :mainSum="mainSum" :helpSum="helpSum" :mainAndHelpSum="mainAndHelpSum" @success="refreshData(false, { resetSelectList: true })" @close="dialog.recyleFlag = false"  v-if="dialog.recyleFlag" ref="recyle-case" :traceValues="recyleCaseTraceValues"></recyle-case>
    </el-dialog>
    <el-dialog
      @close="fitleValue.value=undefined,countLimit=false"
      :title="fitleValue.title" :center="true" :visible.sync="dialog.findMoreInfo" width="500px" :close-on-click-modal="false" :close-on-press-escape="false"
    >
      <div v-if="dialog.findMoreInfo">
        支持输入多条数据，每行一条，最多500条！
        <el-input type="textarea" :rows="5" v-model="fitleValue.value" @input="countLimit=false">
        </el-input>
        <p v-if="countLimit" style="color: red">已输入{{this.fitleValue.value && this.fitleValue.value.split('\n') ? this.fitleValue.value.split('\n').length : ''}}条, 超出最大限制500条。</p>
        <div class="operate-buttons">
          <el-button @click="dialog.findMoreInfo=false, fitleValue.value=undefined,countLimit=false" class="bgf">取消</el-button>
          <el-button @click="fitleValueConfirm">确定</el-button>
        </div>
      </div>
    </el-dialog>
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
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Auth, Layout, Dependencies } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { TelCaseManageService } from "~/services/domain-service/tel-case-manage.service";
import { namespace, State } from "vuex-class";
import TelCollectionAllocation from "~/components/telephone-collection-manage/tel-collection-allocation.vue";
import RecyleCase from "~/components/telephone-collection-manage/recyle-case.vue";
import { ConstantConfigService } from "~/services/management-service/constantconfig.service";
import { WORK_TYPE, COLLECTION_TYPE, PEMISSION_TYPE } from "~/config/enum.config";
import app from "~/config/app.config";
import { NetService } from "~/utils/net.service";
import { commonService } from "~/config/server";
import { getFilterField } from '~/utils/case-pool';
import { Watch } from "vue-property-decorator";

const CollectionWorkbenchStore = namespace('collection-workbench');
const SoftphoneMutations = namespace('softphone');
const Sort = namespace('sort');

@Auth(203)
@Layout("workspace")
@Component({
  components: {
    TelCollectionAllocation,
    RecyleCase
  }
})
export default class TeamCasePool extends Vue {
  @CollectionWorkbenchStore.Mutation private setCaseEventType;
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(TelCaseManageService) private telCaseManageService: TelCaseManageService;
  @Dependencies(ConstantConfigService) private constantConfigService: ConstantConfigService;

  @State private telCodeList;
  @Sort.State private multiSort;
  @Sort.State private filterTab;
  @CollectionWorkbenchStore.Mutation private setBaseCaseInfo;
  @SoftphoneMutations.Mutation private setIsReadonly;
  @State private userData

  private teamCaseModel: any = {
    caseRemark: "",
    ruleCodes: [],
    collectionType: "MAJOR",
    collectorRealName: "",
    directorRealName: "",
    caseNumber: "",
    caseNumberValue: undefined,
    customerName: "",
    uid: "",
    uidValue: undefined,
    overMoneyMin: undefined,
    overMoneyMax: undefined,
    overdueDaysMin: undefined,
    overdueDaysMax: undefined,
    totalUnpaidAmountMin: undefined,
    totalUnpaidAmountMax: undefined,
    custTags: [],
    caseExpireDateStart: "",
    caseExpireDateEnd: "",
    distributeTime: [],
    handworkCodes: [],
    followupStatus: '',
    isRetainedCase: undefined,
    apiCustomer: "",
    stopCollectionStatus: "NO"
    // collectionAchieve:"N"
  };
  private fitleValue: any = {
    value: '',
    type: '',
    code: ''
  };
  private remarkModalVisible = false;
  private remarkForm = {
    caseNumber: '',
    desc: '',
  };
  private custTagOps = [];
  private dlOps: any = [];
  private teamCaseList: any = [];
  private saveDate: any = null;
  private countLimit: boolean = false
  private selectionList: any = [];
  private flag = false;
  private taskList = [];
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
  private caseNumbers: any = "";
  private turnProperty = "";
  private selectedCaseSum = 0;
  private mainSum = 0;
  private helpSum = 0;
  private mainAndHelpSum = 0;
  private caseType: string = 'ALL';
  private searchFormTraceValues = { search: 36, reset: 37 }
  private handworkAllocationTraceValues = { areaId: 50, confirm: 51, cancel: 52, close: 53 }
  private uploadAllocationTraceValues = { areaId: 55, templateDown: 56, upload: 57, confirm: 58, cancel: 59, close: 60 }
  private recyleCaseTraceValues = { areaId: 62, confirm: 63, cancel: 64, close: 65 }
  private routePath = this.$route.path;

  // 租户切换
  @Watch('userData.selectTenant.tenantName') private updateTenantName() {
    if (!this.userData.selectTenant) return;
    this.resetSearch();
    this.caseType = 'ALL';
    this.pageService.reset();
    (this.$refs['data-box'] as any).clearSelection();
    this.teamCaseList = [];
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
        commonService.uploadFileController.uploadLocal
      ),
    ].join("/");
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
    this.teamCaseModel[this.fitleValue.type] = ['批量数据'];
    this.teamCaseModel[this.fitleValue.code] = list;
    this.teamCaseModel[this.fitleValue.code.replace('List', '')] = '';
    this.dialog.findMoreInfo = false;
    this.fitleValue.value = '';
  }

  private tagEffectiveNameList() {
    this.telCaseManageService.tagEffectiveNameList({}).subscribe((res) => {
      this.custTagOps = Array.isArray(res.data) ? res.data : [];
    })
  }

  private reqQueueNameRuleCodeList() {
    this.telCaseManageService.queueNameRuleCodeList({}).subscribe((res) => {
      this.dlOps = Array.isArray(res.data) ? res.data : [];
    });
  }

  private created() {
    this.getTaskList();
    this.reqQueueNameRuleCodeList();
    this.tagEffectiveNameList();
  }

  private mounted() {
    this.pageService.pageSize = 200;
    (this.$refs['data-box'] as any).defaultSort([{ overdueDays: 'ascending' }, { totalUnpaidAmount: 'descending'}], true); // 默认排序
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
        this.telCaseManageService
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

  private getTaskList() {
    this.constantConfigService.queryConstant({ parentParamCode: "taskTsgs" }).subscribe(res => {
      this.taskList = Array.isArray(res.content) ? res.content : [];
    })
  }

  private onSearch() {
    this.refreshData(true);
  }

  private refreshData(flag?, params?) {
    this.selectionList = [];
    try {
      this.flag = flag;
      if (params && params.resetSelectList) {
        this.selectionList = [];
      }
      this.$set(this.teamCaseModel, 'distributeTimeStart', this.$filter.dateRanageFormat(this.teamCaseModel.distributeTime).start)
      this.$set(this.teamCaseModel, 'distributeTimeEnd', this.$filter.dateRanageFormat(this.teamCaseModel.distributeTime).end)
      let param = {};
      Object.keys(this.teamCaseModel).map((item) => {
        if (this.teamCaseModel[item] !== undefined && this.teamCaseModel[item] !== null && this.teamCaseModel[item].length !== 0 && this.teamCaseModel[item] !== '') {
          param[item] = this.teamCaseModel[item];
        }
      });
      if (this.caseType !== 'ALL') {
        const filterTab = this.filterTab[this.routePath]
        param = { ...param, ...filterTab }
      }
      const oldSort = this.multiSort[this.routePath]

      for (const item in param) {
        if(param[item] === '' || (Array.isArray(param[item]) && param[item].length === 0)) {
          param[item] = undefined
        }
      }
      this.telCaseManageService.teamCasePool(param, this.pageService, oldSort).subscribe(res => {
        this.teamCaseList = Array.isArray(res) ? res : [];
      })
    } catch(err) {
      console.log(err);
    }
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
      const sortField = this.multiSort[this.$route.path]
      params = { ...params, ...this.teamCaseModel, ...sortField }
    }
    this.setBaseCaseInfo(params);
    this.setCaseEventType('TERMCASE');
    if(scope?.row?.stopCollectionStatus === 'YES'){
        this.setIsReadonly(true);
    }
    this.$router.push({
      path: `/collection-workbench/${this.$common.Encrypt(scope.row.caseNumber)}`,
      query: {
        uid: scope.row.uid,
        type: COLLECTION_TYPE.TEL,
        from: WORK_TYPE.TEL_TEAM,
        permission: PEMISSION_TYPE.TEL_TEAM
      }
    });
  }

  private resetData() {
    this.pageService.pageSize = 200;
    this.resetSearch();
    (this.$refs['data-box'] as any).resetSort();
  }

  /**
   * 判断是否符合分配条件
   */
  private isCanHandleFn(flag) {
    const params = {
      caseNumbers: this.selectionList.map(item => item.caseNumber)
    };
    this.telCaseManageService.isCanAllot(params).subscribe(res => {
      if (res === 422) {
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
  private handStop() {
    this.$confirm("是否确认对所选案件停止预测外呼", "提示", {
      distinguishCancelAndClose: true,
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning"
    }).then(() => {
      this.telCaseManageService.caseStop({ caseNumberList: this.selectionList.map(item => item.caseNumber) }).subscribe(res => {
        if (res.result === "200") {
          this.$message.success(res.description);
          this.refreshData({ resetSelectList: true });
        } else {
          this.$message.warning(res.description);
        }
        window.$$TraceSdk?.trace?.({ label: '手工停呼Modal-确定', xAreaId: 45, xBtnId: 46 })
      })
    }).catch((action) => {
      if (action === "cancel") {
        window.$$TraceSdk?.trace?.({ label: '手工停呼Modal-取消', xAreaId: 45, xBtnId: 47 })
      } else {
        window.$$TraceSdk?.trace?.({ label: '手工停呼Modal-关闭icon', xAreaId: 45, xBtnId: 48 })
      }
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
    // this.isCanHandleFn('uploadFlag');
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

  private handleTab() {
    const path = this.$route.path;
    getFilterField(path, this.caseType);
    this.pageService.pageIndex = 1;
    this.refreshData(true);
  }
  private resetSearch() {
    this.teamCaseModel = {
      caseRemark: "",
      ruleCodes: [],
      collectionType: "MAJOR",
      collectorRealName: "",
      directorRealName: "",
      caseNumber: "",
      caseNumberValue: undefined,
      customerName: "",
      uid: "",
      uidValue: undefined,
      overMoneyMin: undefined,
      overMoneyMax: undefined,
      overdueDaysMin: undefined,
      overdueDaysMax: undefined,
      totalUnpaidAmountMin: undefined,
      totalUnpaidAmountMax: undefined,
      custTags: [],
      caseExpireDateStart: "",
      caseExpireDateEnd: "",
      distributeTime: [],
      handworkCodes: [],
      followupStatus: '',
      isRetainedCase: undefined,
      apiCustomer: "",
      stopCollectionStatus: "NO"
      // collectionAchieve:"N"
    };
    this.saveDate = null;
  }

  private onHandworkBeforeClose(done) {
    done();
    window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: this.handworkAllocationTraceValues.areaId, xBtnId: this.handworkAllocationTraceValues.close });
  }
  private onUploadBeforeClose(done) {
    done();
    window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: this.uploadAllocationTraceValues.areaId, xBtnId: this.uploadAllocationTraceValues.close });
  }
  private onRecyleBeforeClose(done) {
    done();
    window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: this.recyleCaseTraceValues.areaId, xBtnId: this.recyleCaseTraceValues.close });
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
<style lang="less">
.page.team-case-pool {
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

