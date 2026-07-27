<!-- 调解作业-团队案件池 -->
<template>
  <section class="page team-case-pool" data-area-id="35">
    <!-- 表单查询区域 -->
    <data-form :formBtnPos="true" :model="teamCaseModel" @onSearch="onSearch" :page="pageService" @handleResetForm="resetData" :traceValues="searchFormTraceValues">
      <template slot="inputs">
        <el-form-item label-width="120px" label="客户号：" prop="caseNumber" class="ddd">
          <el-select class="myselect" :popper-append-to-body="false" collapse-tags multiple v-model="teamCaseModel.caseNumberSel" v-if="teamCaseModel.caseNumberSel && teamCaseModel.caseNumberSel.length" @remove-tag="fitleValue.caseNumberSel=[],teamCaseModel.caseNumbers=[],teamCaseModel.caseNumber='',$forceUpdate()">
          </el-select>
          <el-input v-model.trim="teamCaseModel.caseNumber" v-else>
            <i class="el-icon-notebook-2" slot="suffix" @click="dialog.findMoreInfo=true,fitleValue.type='caseNumberSel',fitleValue.title='客户号',fitleValue.code='caseNumbers'"></i>
          </el-input>
        </el-form-item>
        <el-form-item label-width="120px" label="客户姓名：" prop="customerName">
          <el-input v-model.trim="teamCaseModel.customerName"></el-input>
        </el-form-item>
        <el-form-item label-width="120px" label="渠道客户标识：" prop="channelCustNo">
          <el-select class="myselect" :popper-append-to-body="false" collapse-tags multiple v-model="teamCaseModel.channelCustNoSel" v-if="teamCaseModel.channelCustNoSel && teamCaseModel.channelCustNoSel.length" @remove-tag="fitleValue.channelCustNoSel=[],teamCaseModel.channelCustNos=[],teamCaseModel.channelCustNo='',$forceUpdate()">
          </el-select>
          <el-input v-model.trim="teamCaseModel.channelCustNo" v-else>
            <i class="el-icon-notebook-2" slot="suffix" @click="dialog.findMoreInfo=true,fitleValue.type='channelCustNoSel',fitleValue.title='渠道客户标识',fitleValue.code='channelCustNos'"></i>
          </el-input>
        </el-form-item>
        <el-form-item label-width="120px" label="申请人名称：" prop="applyName">
          <el-input v-model.trim="teamCaseModel.applyName"></el-input>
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
        <el-form-item label-width="120px" label="申请调解金额：" prop="medMoney">
          <el-input-number v-model="teamCaseModel.medMoneyMin" :controls="false" class="ipt-number"></el-input-number>
          <span style="margin: 0 5px;">-</span>
          <el-input-number v-model="teamCaseModel.medMoneyMax" :controls="false" class="ipt-number"></el-input-number>
        </el-form-item>
        <el-form-item label-width="120px" label="逾期总金额：" prop="overMoney">
          <el-input-number v-model="teamCaseModel.overMoneyMin" :controls="false" class="ipt-number"></el-input-number>
          <span style="margin: 0 5px;">-</span>
          <el-input-number v-model="teamCaseModel.overMoneyMax" :controls="false" class="ipt-number"></el-input-number>
        </el-form-item>
        <el-form-item label-width="120px" label="欠款总本金：" prop="casePrincipal">
          <el-input-number v-model="teamCaseModel.casePrincipalMin" :controls="false" class="ipt-number"></el-input-number>
          <span style="margin: 0 5px;">-</span>
          <el-input-number v-model="teamCaseModel.casePrincipalMax" :controls="false" class="ipt-number"></el-input-number>
        </el-form-item>
        <el-form-item label-width="120px" label="当日跟进状态：" prop="followupStatus">
          <el-select v-model="teamCaseModel.followupStatus" clearable>
            <el-option v-for="{index,name,code} in $dict.getDictData('FollowupStatus')" :label="name" :value="code" :key="index"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label-width="120px" label="案件状态：" prop="caseStatus">
          <el-select v-model="teamCaseModel.caseStatus" clearable>
             <el-option
            :key="index"
            :label="name"
            :value="code"
            v-for="{ index, name, code } in $dict.getDictData('MedCaseStatus')"
          ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label-width="120px" label="调解立案日期：" prop="medFilingDate">
          <el-date-picker type="daterange" :editable="false" v-model="teamCaseModel.medFilingDate" placeholder="选择日期时间" clearable>
          </el-date-picker>
        </el-form-item>
        <el-form-item label-width="120px" label="调解截止日期：" prop="medExpiryDate">
          <el-date-picker type="daterange" :editable="false" v-model="teamCaseModel.medExpiryDate" placeholder="选择日期时间" clearable>
          </el-date-picker>
        </el-form-item>
        <el-form-item label-width="120px" label="任务标记：" prop="handworkCodes">
          <el-select class="select-multiple-tag" v-model="teamCaseModel.handworkCodes" collapse-tags multiple clearable>
            <el-option v-for="item in taskList" :label="item.paramName" :value="item.paramCode" :key="item.paramCode"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label-width="120px" label="客户标签：" prop="custTags">
          <el-select class="select-multiple-tag" collapse-tags multiple clearable v-model="teamCaseModel.custTags">
            <el-option v-for="(item, index) in custTagOps" :label="item" :value="item" :key="index" />
          </el-select>
        </el-form-item>
        <el-form-item label-width="120px" label="调解员：">
          <el-input style="width: 95px; margin-right:10px" placeholder='主任' v-model.trim="teamCaseModel.directorRealName" />
          <el-input style="width: 95px; margin-right:10px" placeholder='调解员' v-model.trim="teamCaseModel.collectorRealName" />
          <el-checkbox v-model="teamCaseModel.collectionType">助理调解员</el-checkbox>
        </el-form-item>
      </template>
    </data-form>

    <!-- 列表区域 -->
    <data-box :data="teamCaseList" :selectionList.sync="selectionList" @onPageChange="refreshData(true)" :page="pageService" :multisort="true" hiddenIndex ref="data-box">
      <!-- 列表头部左侧筛选区域 -->
      <template slot="buttons">
        <el-radio-group v-model="caseType" size="mini" @change="handleTab" style="margin-right:10px">
          <el-radio-button label="ALL" data-btn-id="38">在调案件</el-radio-button>
          <el-radio-button label="NEW" data-btn-id="39">新案</el-radio-button>
          <el-radio-button label="OLD" data-btn-id="40">存量案</el-radio-button>
          <el-radio-button label="HR" data-btn-id="43">呼入案</el-radio-button>
          <el-radio-button label="HC" data-btn-id="22">历史案件</el-radio-button>
        </el-radio-group>
      </template>

      <!-- 列表头部右侧按钮区域 -->
      <template slot="append">
        <el-button @click="handworkFn" :disabled="selectionList.length === 0" v-auth="944" data-btn-id="49">手工分配</el-button>
      </template>

      <!-- 列表表格内容区域 -->
      <template slot="columns">
        <el-table-column label="客户号" prop="caseNumber" show-overflow-tooltip></el-table-column>
        <el-table-column label="渠道客户标识" prop="channelCustNo" show-overflow-tooltip></el-table-column>
        <el-table-column label="客户姓名" prop="customerName" show-overflow-tooltip></el-table-column>
        <el-table-column label="申请人名称" prop="applyName" show-overflow-tooltip></el-table-column>
        <el-table-column label="案件状态" prop="caseStatusDesc" show-overflow-tooltip></el-table-column>
        <el-table-column label="调解员" prop="currentCollectorRealName" show-overflow-tooltip></el-table-column>
        <el-table-column label="助理调解员" prop="assistCollectorRealName" show-overflow-tooltip></el-table-column>
        <el-table-column label="调解立案日期" prop="medFilingDate" show-overflow-tooltip :min-width="$helper.getColumnWidth(4)" sortable='custom'></el-table-column>
        <el-table-column label="调解截止日期" prop="medExpiryDate" show-overflow-tooltip :min-width="$helper.getColumnWidth(4)" sortable='custom'></el-table-column>
        <el-table-column label="逾期天数" prop="overdueDays" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip sortable='custom'></el-table-column>
        <el-table-column label="当天还款金额" prop="todayMoney" show-overflow-tooltip :min-width="$helper.getColumnWidth(4.8)" sortable='custom'></el-table-column>
        <el-table-column label="申请调解金额" prop="medMoney" show-overflow-tooltip :min-width="$helper.getColumnWidth(4.8)" sortable='custom'></el-table-column>
        <el-table-column label="逾期总金额" prop="totalOverdueAmount"  show-overflow-tooltip :min-width="$helper.getColumnWidth(4.5)" sortable='custom'></el-table-column>
        <el-table-column label="欠款总本金" :min-width="$helper.getColumnWidth(4.5)" prop="totalUnpaidPrincipal"  show-overflow-tooltip sortable='custom'></el-table-column>
        <el-table-column label="电话码" prop="phoneCode" show-overflow-tooltip>
          <template slot-scope="scope">
            <span>{{getTelCodeName(scope.row.phoneCode)}}</span>
          </template>
        </el-table-column>
        <el-table-column label="最近电话码时间" prop="latelyFollowupTime" show-overflow-tooltip :min-width="$helper.getColumnWidth(5.3)" sortable="custom"></el-table-column>
        <el-table-column label="分案时间" prop="distributeTime" :formatter="(row) => $filter.dateTimeFormat(row.distributeTime)" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip sortable='custom'></el-table-column>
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
            <el-button type="text" v-auth="946" @click="viewDetails(scope)" :data-btn-id="66" :data-btn-attach-value="scope.row.caseNumber">进入</el-button>
          </template>
        </el-table-column>
      </template>
    </data-box>

    <!-- 手工分配 -->
    <el-dialog title="手工分配" @close="closeHandwork('handwork-dom')" :center="true" :visible.sync="dialog.handworkFlag" width="1000px" :close-on-click-modal="false" :close-on-press-escape="false" :before-close="onHandworkBeforeClose" data-area-id="50">
      <med-collection-allocation :entranceType="'TEL_ALL'" :urlid="944" :model="handworkModel" :caseNumbers="caseNumbers" type="handworkAllocation" @success="refreshData({resetSelectList: true})" @close="dialog.handworkFlag = false" v-if="dialog.handworkFlag" ref="handwork-dom"  unique="team" :traceValues="handworkAllocationTraceValues"></med-collection-allocation>
    </el-dialog>

    <!-- 列表查询区域客户号和渠道客户标识批量输入弹框 -->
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

    <!-- 个人备注修改 -->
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
import { namespace, State } from "vuex-class";
import { ConstantConfigService } from "~/services/management-service/constantconfig.service";
import { getFilterField } from '~/utils/case-pool';
import { Watch } from "vue-property-decorator";
import { MedCaseManageService } from "~/services/domain-service/med-case-manage.service";
import MedCollectionAllocation from "~/components/med-collection-manage/med-collection-allocation.vue";
import { PEMISSION_TYPE} from "~/config/enum.config";

const MediationWorkbenchStore = namespace('mediation-workbench');
const Sort = namespace('sort');

@Auth(942)
@Layout("workspace")
@Component({
  components: {
    MedCollectionAllocation
  }
})
export default class TeamCasePool extends Vue {
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(ConstantConfigService) private constantConfigService: ConstantConfigService;
  @Dependencies(MedCaseManageService) private medCaseManageService: MedCaseManageService;

  @State private telCodeList;
  @Sort.State private multiSort;
  @Sort.State private filterTab;
  @MediationWorkbenchStore.Mutation private setCaseEventType;
  @MediationWorkbenchStore.Mutation private setBaseCaseInfo;
  @State private userData

  private teamCaseModel: any = {
    caseNumbers: [],
    caseNumberSel: [],
    caseNumber: "",
    customerName: '',
    channelCustNo: '',
    channelCustNoSel: [],
    channelCustNos: [],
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
    custTags: [],
    directorRealName: '',
    collectorRealName: '',
    collectionType: ''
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
  private teamCaseList: any = [];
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
  private caseNumbers: any = "";
  private caseType: string = 'ALL';
  private searchFormTraceValues = { search: 36, reset: 37 }
  private handworkAllocationTraceValues = { areaId: 50, confirm: 51, cancel: 52, close: 53 }
  private routePath = this.$route.path;

  // 租户切换
  @Watch('userData.selectTenant.tenantName') private updateTenantName() {
    if (!this.userData.selectTenant) return;
    this.resetSearch();
    this.caseType = 'ALL';
    this.pageService.reset();
    (this.$refs['data-box'] as any).clearSelection();
    this.teamCaseList = [];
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
    this.teamCaseModel[this.fitleValue.code.substring(0, this.fitleValue.code.length -1)
    ] = '';
    this.dialog.findMoreInfo = false;
    this.fitleValue.value = '';
  }

  private tagEffectiveNameList() {
    this.medCaseManageService.tagEffectiveNameList({}).subscribe((res) => {
      this.custTagOps = Array.isArray(res.data) ? res.data : [];
    })
  }

  private created() {
    this.getTaskList();
    this.tagEffectiveNameList();
    this.refreshData();
  }

  private mounted() {
    this.pageService.pageSize = 20;
    // (this.$refs['data-box'] as any).defaultSort([{ overdueDays: 'ascending' }, { totalUnpaidAmount: 'descending'}], true); // 默认排序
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

  private getTaskList() {
    const parentParamCode = this.userData.isMediationTenant ? "medTaskTags" : "taskTsgs"
    this.constantConfigService.queryConstant({ parentParamCode }).subscribe(res => {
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

      this.$set(this.teamCaseModel, 'medFilingDateStart', this.$filter.dateRanageFormat(this.teamCaseModel.medFilingDate).start)
      this.$set(this.teamCaseModel, 'medFilingDateEnd', this.$filter.dateRanageFormat(this.teamCaseModel.medFilingDate).end)

      this.$set(this.teamCaseModel, 'medExpiryDateStart', this.$filter.dateRanageFormat(this.teamCaseModel.medExpiryDate).start)
      this.$set(this.teamCaseModel, 'medExpiryDateEnd', this.$filter.dateRanageFormat(this.teamCaseModel.medExpiryDate).end)

      let param: any = {};
      Object.keys(this.teamCaseModel).map((item) => {
        if (this.teamCaseModel[item] !== undefined && this.teamCaseModel[item] !== null && this.teamCaseModel[item]?.length !== 0 && this.teamCaseModel[item] !== '') {
          param[item] = this.teamCaseModel[item];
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
        caseNumbers: this.teamCaseModel.caseNumber
          ? [this.teamCaseModel.caseNumber]
          : this.teamCaseModel.caseNumbers?.length
          ? [...(this.teamCaseModel.caseNumbers || [])]
          : undefined,
        channelCustNos: this.teamCaseModel.channelCustNo
          ? [this.teamCaseModel.channelCustNo]
          : this.teamCaseModel.channelCustNos?.length
          ? [...(this.teamCaseModel.channelCustNos || [])]
          : undefined,
        sorts: sortArr,
        collectionType: this.teamCaseModel.collectionType ? "ASSIST" : "MAJOR"
      };

      this.medCaseManageService.teamCasePool(param, this.pageService).subscribe(res => {
        this.teamCaseList = Array.isArray(res) ? res : [];
      })
    } catch(err) {
      console.log(err);
    }
  }

    private onHandworkBeforeClose(done) {
    done();
    window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: this.handworkAllocationTraceValues.areaId, xBtnId: this.handworkAllocationTraceValues.close });
  }

  // 点击进入
  private viewDetails(scope) {
    const sortArr = this.multiSort[this.$route.path]?.map(item => {
        const key = Object.keys(item)?.[0]
        return key ? `${key},${item[key]}` : ""
      }).filter(item => !!item)

    let params: any = {
      currentCaseNumber: scope.row.caseNumber,
      page: scope.$index + 1 + (this.pageService.pageSize * (this.pageService.pageIndex - 1)),
      size: this.pageService.pageSize,
      sorts: sortArr,
      type: 2
    }
    if (this.flag) {
      const sortField = this.multiSort[this.$route.path]
      params = {
        ...params,
        ...this.teamCaseModel,
        caseNumbers: this.teamCaseModel.caseNumber
          ? [this.teamCaseModel.caseNumber]
          : this.teamCaseModel.caseNumbers.length
          ? [...this.teamCaseModel.caseNumbers]
          : undefined,
        channelCustNos: this.teamCaseModel.channelCustNo
          ? [this.teamCaseModel.channelCustNo]
          : this.teamCaseModel.channelCustNos.length
          ? [...this.teamCaseModel.channelCustNos]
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
    this.setCaseEventType('TERMCASE');
    this.$router.push({
      path: `/mediation-workbench/${this.$common.Encrypt(scope.row.caseNumber)}`,
      query: {
        uid: scope.row.uid,
        type: "tel",
        // 历史案件不需要做操作，仅需有返回按钮
        from: this.caseType === 'HC' ? '99999' : '1',
        permission: PEMISSION_TYPE.TEL_TEAM,
      }
    });
  }

  private resetData() {
    this.pageService.pageSize = 20;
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
    this.medCaseManageService.isCanAllot(params).subscribe(res => {
      if (res === 422) {
        return
      }
      this.caseNumbers = params.caseNumbers;
      this.handworkModel.ruleCode = res.ruleCode ? res.ruleCode.ruleCode : "";
      this.handworkModel.turnProperty = res.turnProperty;
      this.handworkModel.distributionMode = res.distributionMode;
      this.handworkModel.caseSum = this.selectionList.length;
      const overdueAmountSum = this.selectionList.map(item => +item.totalOverdueAmount.toFixed(2)).reduce((prev, curr, idx, arr) => {
        return +(prev + curr).toFixed(2);
      })
      this.handworkModel.overdueAmountSum = overdueAmountSum;
      this.dialog[flag] = true;
    })
  }

  /**
   * 手工分配
   */
  private handworkFn() {
    this.isCanHandleFn('handworkFlag');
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
    this.caseNumbers = [];
  }

  private handleTab() {
    const path = this.$route.path;
    getFilterField(path, this.caseType);
    this.pageService.pageIndex = 1;
    this.refreshData(true);
  }

  private resetSearch() {
    this.teamCaseModel = {
    caseNumbers: [],
    caseNumberSel: [],
    caseNumber: "",
    customerName: '',
    channelCustNo: '',
    channelCustNoSel: [],
      channelCustNos: [],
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
    custTags: [],
    directorRealName: '',
    collectorRealName: '',
    collectionType: ''
    };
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

