<!-- 调解作业-全部案件池 -->
<template>
  <section class="page all-case-pool">
    <!-- 表单查询区域 -->
    <data-form :model="allCaseModel" @onSearch="refreshData()" :page="pageService" @handleResetForm="resetData">
      <template slot="inputs">
        <el-form-item label="客户号：" prop="caseNumber">
          <el-select class="myselect" :popper-append-to-body="false" collapse-tags multiple v-model="allCaseModel.caseNumberSel" v-if="allCaseModel.caseNumberSel && allCaseModel.caseNumberSel.length" @remove-tag="$nextTick(() => fitleValue.caseNumberSel=[],allCaseModel.caseNumbers=[],allCaseModel.caseNumber='',$forceUpdate())">
          </el-select>
          <el-input v-model.trim="allCaseModel.caseNumber" v-else>
            <i class="el-icon-notebook-2" slot="suffix" @click="dialog.findMoreInfo=true,fitleValue.type='caseNumberSel',fitleValue.title='客户号',fitleValue.code='caseNumbers'"></i>
          </el-input>
        </el-form-item>
        <el-form-item label="客户姓名：" prop="customerName">
          <el-input v-model.trim="allCaseModel.customerName"></el-input>
        </el-form-item>
         <el-form-item label="渠道客户标识：" prop="channelCustNo">
          <el-select class="myselect" :popper-append-to-body="false" collapse-tags multiple v-model="allCaseModel.channelCustNoSel" v-if="allCaseModel.channelCustNoSel && allCaseModel.channelCustNoSel.length" @remove-tag="fitleValue.channelCustNoSel=[],allCaseModel.channelCustNos=[],allCaseModel.channelCustNo='',$forceUpdate()">
          </el-select>
          <el-input v-model.trim="allCaseModel.channelCustNo" v-else>
            <i class="el-icon-notebook-2" slot="suffix" @click="dialog.findMoreInfo=true,fitleValue.type='channelCustNoSel',fitleValue.title='渠道客户标识',fitleValue.code='channelCustNos'"></i>
          </el-input>
        </el-form-item>
        <el-form-item label="申请人名称：" prop="applyName">
          <el-input v-model.trim="allCaseModel.applyName"></el-input>
        </el-form-item>
        <el-form-item label="分案时间：" prop="distributeTime">
          <el-date-picker type="daterange" :editable="false" v-model="allCaseModel.distributeTime" placeholder="选择日期时间" clearable>
          </el-date-picker>
        </el-form-item>
        <el-form-item label="逾期天数：" prop="overdueDays">
          <el-input-number v-model="allCaseModel.overdueDaysMin" :controls="false" class="ipt-number"></el-input-number>
          <span style="margin: 0 5px;">-</span>
          <el-input-number v-model="allCaseModel.overdueDaysMax" :controls="false" class="ipt-number"></el-input-number>
        </el-form-item>
        <el-form-item label="申请调解金额：" prop="medMoney">
          <el-input-number v-model="allCaseModel.medMoneyMin" :controls="false" class="ipt-number"></el-input-number>
          <span style="margin: 0 5px;">-</span>
          <el-input-number v-model="allCaseModel.medMoneyMax" :controls="false" class="ipt-number"></el-input-number>
        </el-form-item>
        <el-form-item label="逾期总金额：" prop="overMoney">
          <el-input-number v-model="allCaseModel.overMoneyMin" :controls="false" class="ipt-number"></el-input-number>
          <span style="margin: 0 5px;">-</span>
          <el-input-number v-model="allCaseModel.overMoneyMax" :controls="false" class="ipt-number"></el-input-number>
        </el-form-item>
        <el-form-item label="欠款总本金：" prop="casePrincipal">
          <el-input-number v-model="allCaseModel.casePrincipalMin" :controls="false" class="ipt-number"></el-input-number>
          <span style="margin: 0 5px;">-</span>
          <el-input-number v-model="allCaseModel.casePrincipalMax" :controls="false" class="ipt-number"></el-input-number>
        </el-form-item>
        <el-form-item label="当日跟进状态：" prop="followupStatus">
          <el-select v-model="allCaseModel.followupStatus" clearable>
            <el-option v-for="{index,name,code} in $dict.getDictData('FollowupStatus')" :label="name" :value="code" :key="index"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="案件状态：" prop="caseStatus">
           <el-select v-model="allCaseModel.caseStatus" clearable>
             <el-option
            :key="index"
            :label="name"
            :value="code"
            v-for="{ index, name, code } in $dict.getDictData('MedCaseStatus')"
          ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="调解立案日期：" prop="medFilingDate">
          <el-date-picker type="daterange" :editable="false" v-model="allCaseModel.medFilingDate" placeholder="选择日期时间" clearable>
          </el-date-picker>
        </el-form-item>
        <el-form-item label="调解截止日期：" prop="medExpiryDate">
          <el-date-picker type="daterange" :editable="false" v-model="allCaseModel.medExpiryDate" placeholder="选择日期时间" clearable>
          </el-date-picker>
        </el-form-item>
        <el-form-item label="助理调解截止日期：" prop="assistCaseExpireDate">
          <el-date-picker type="daterange" :editable="false" v-model="allCaseModel.assistCaseExpireDate" placeholder="选择日期时间" clearable>
          </el-date-picker>
        </el-form-item>
        <el-form-item label="客户标签：" prop="custTags">
          <el-select class="select-multiple-tag" collapse-tags multiple v-model="allCaseModel.custTags" clearable>
            <el-option v-for="(item, index) in custTagOps" :label="item" :value="item" :key="index"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="最近电话码时间:" prop="latelyFollowupTime">
         <el-date-picker type="datetimerange" :editable="false" v-model="allCaseModel.latelyFollowupTime" value-format="yyyy-MM-dd HH:mm:ss" :default-time="['00:00:00','23:59:59']" placeholder="选择日期时间" clearable>
          </el-date-picker>
        </el-form-item>
        <el-form-item label="规则名称：" prop="ruleName">
          <el-input v-model.trim="allCaseModel.ruleName"></el-input>
        </el-form-item>
        <el-form-item label-width="120px" label="调解员：">
          <el-input style="width: 95px; margin-right:10px" placeholder='主任' v-model.trim="allCaseModel.directorRealName" />
          <el-input style="width: 95px; margin-right:10px" placeholder='调解员' v-model.trim="allCaseModel.collectorRealName" />
          <el-checkbox v-model="allCaseModel.collectionType">助理调解员</el-checkbox>
        </el-form-item>
      </template>
    </data-form>

    <!-- 列表区域 -->
    <data-box :data="allCaseList" :selectionList.sync="selectionList" @onPageChange="refreshData"  :multisort="true" :page="pageService" hiddenIndex ref="data-box">

      <!-- 列表头部左侧筛选区域 -->
      <template slot="buttons">
        <el-radio-group v-model="caseType" size="mini" @change="handleTab">
          <el-radio-button label="ALL" data-btn-id="17">在调案件</el-radio-button>
          <el-radio-button label="HC" data-btn-id="22">历史案件</el-radio-button>
        </el-radio-group>
      </template>

      <template slot="append">
        <el-button @click="handworkFn" :disabled="selectionList.length === 0" v-auth="992">手工分配</el-button>
      </template>

      <!-- 列表内容区域 -->
      <template slot="columns">
        <el-table-column label="客户号" prop="caseNumber" show-overflow-tooltip></el-table-column>
        <el-table-column label="渠道客户标识" prop="channelCustNo" show-overflow-tooltip></el-table-column>
        <el-table-column label="客户姓名" prop="customerName" show-overflow-tooltip></el-table-column>
        <el-table-column label="申请人名称" prop="applyName" show-overflow-tooltip></el-table-column>
        <el-table-column label="案件状态" prop="caseStatusDesc" show-overflow-tooltip></el-table-column>
        <el-table-column label="规则名称" prop="ruleName" show-overflow-tooltip></el-table-column>
        <el-table-column label="调解员" prop="currentCollectorRealName" show-overflow-tooltip></el-table-column>
        <el-table-column label="调解立案日期" prop="medFilingDate" show-overflow-tooltip width="100px"></el-table-column>
        <el-table-column label="调解截止日期" prop="medExpiryDate" show-overflow-tooltip width="100px"></el-table-column>
        <el-table-column label="助理调解员" prop="assistCollectorRealName" show-overflow-tooltip></el-table-column>
        <el-table-column label="助理调解截止日期" prop="assistCaseExpireDate" show-overflow-tooltip width="100px"></el-table-column>
        <el-table-column label="逾期天数" prop="overdueDays" show-overflow-tooltip></el-table-column>
        <el-table-column label="当天还款金额" prop="todayMoney" show-overflow-tooltip width="100px"></el-table-column>
        <el-table-column label="申请调解金额" prop="medMoney" show-overflow-tooltip width="100px"></el-table-column>
        <el-table-column label="逾期总金额" prop="totalOverdueAmount" show-overflow-tooltip width="90px"></el-table-column>
        <el-table-column label="欠款总本金" prop="totalUnpaidPrincipal" show-overflow-tooltip width="90px"></el-table-column>
        <el-table-column label="电话码" prop="phoneCode" show-overflow-tooltip>
        <template slot-scope="scope">
            <span>{{getTelCodeName(scope.row.phoneCode)}}</span>
          </template>
        </el-table-column>
        <el-table-column label="最近电话码时间" prop="latelyFollowupTime" show-overflow-tooltip width="110px"></el-table-column>
        <el-table-column label="分案时间" prop="distributeTime" :formatter="(row) => $filter.dateTimeFormat(row.distributeTime)" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip> </el-table-column>
        <el-table-column label="操作" fixed="right">
          <template slot-scope="scope">
            <el-button type="text" v-auth="994" @click="viewDetails(scope.row)">进入</el-button>
          </template>
        </el-table-column>
      </template>
    </data-box>

    <!-- 手工分配 -->
    <el-dialog title="手工分配" @close="closeHandwork('handwork-dom')" :center="true" :visible.sync="dialog.handworkFlag" width="1000px" :close-on-click-modal="false" :close-on-press-escape="false">
      <med-collection-allocation :entranceType="'TEL_ALL'" :urlid="992" :model="handworkModel" :caseNumbers="caseNumbers" type="handworkAllocation" @success="refreshData({resetSelectList: true})" @close="dialog.handworkFlag = false" v-if="dialog.handworkFlag" ref="handwork-dom"></med-collection-allocation>
    </el-dialog>

    <!-- 表单查询区域客户号、渠道客户标识多数据输入弹框 -->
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
import { SortService } from "~/utils/sort.service";
import { namespace, State } from "vuex-class";
import { getFilterField } from '~/utils/case-pool';
import MedCollectionAllocation from "~/components/med-collection-manage/med-collection-allocation.vue";
import { WORK_TYPE, COLLECTION_TYPE, PEMISSION_TYPE } from "~/config/enum.config";
import { Watch } from "vue-property-decorator";
const Sort = namespace('sort');
const SoftphoneMutations = namespace('softphone');
const MediationWorkbenchStore = namespace('mediation-workbench');
@Auth(990)
@Layout("workspace")
@Component({
  components: {
    MedCollectionAllocation,
  }
})
export default class AllCasePool extends Vue {
  @MediationWorkbenchStore.Mutation private setCaseEventType;
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(MedCaseManageService) private medCaseManageService: MedCaseManageService;
  @Dependencies(SortService) private sortService: SortService;


  @State private telCodeList;
  @State private userData
  @Sort.State private multiSort;
  @Sort.State private filterTab;

  @SoftphoneMutations.Mutation private setIsReadonly;

  private allCaseModel: any = {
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
    assistCaseExpireDate: [],
    assistCaseExpireDateStart: undefined,
    assistCaseExpireDateEnd: undefined,
    custTags: [],
    latelyFollowupTime: [],
    latelyFollowupTimeStart: undefined,
    latelyFollowupTimeEnd: undefined,
    ruleName: '',
    directorRealName: '',
    collectorRealName: '',
    collectionType: ''
 };
  private fitleValue: any = {
    value: '',
    type: '',
    code: ''
  };
  private countLimit: boolean = false
  private allCaseList: any = [];
  private selectionList: any = [];
  private caseType = 'ALL';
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
  private caseNumbers: any = [];
  private custTagOps = [];
  private routePath = this.$route.path;

  // 租户切换
  @Watch('userData.selectTenant.tenantName') private updateTenantName() {
    if (!this.userData.selectTenant) return;
    this.resetData();
    this.caseType = 'ALL';
    this.pageService.reset();
    (this.$refs['data-box'] as any).clearSelection();
    this.allCaseList = [];
    this.refreshData();
    this.tagEffectiveNameList();
  }

  private get getTelCodeName() {
    return code => {
      if (!Array.isArray(this.telCodeList)) return '';
      const idx = this.telCodeList.findIndex(item => item.telephoneCode === code);
      return idx > -1 ? this.telCodeList[idx].phoneCodeParaphrase : "";
    }
  }

  private created() {
    this.tagEffectiveNameList();
    this.refreshData();
  }

  private fitleValueConfirm() {
    const list: any[] = this.fitleValue?.value?.split('\n').filter(i => i).map((i) => i.trim())
    if (!list || !list.length) {
      return;
    }
    if (list.length > 500) {
      this.countLimit = true;
      return;
    }
    this.allCaseModel[this.fitleValue.type] = ['批量数据'];
    this.allCaseModel[this.fitleValue.code] = list;
    this.allCaseModel[this.fitleValue.code.substring(0, this.fitleValue.code.length -1)
    ] = '';
    this.dialog.findMoreInfo = false;
    this.fitleValue.value = '';
  }

  private tagEffectiveNameList() {
    this.medCaseManageService.tagEffectiveNameList({}).subscribe((res)=>{
      this.custTagOps = Array.isArray(res.data) ? res.data : [];
    })
  }

  private refreshData(params?) {
    this.selectionList = [];
    try {
      if (params && params.resetSelectList) {
        this.selectionList = [];
      }

      // 日期数据处理
      this.$set(this.allCaseModel, 'distributeTimeStart', this.$filter.dateRanageFormat(this.allCaseModel.distributeTime).start);
      this.$set(this.allCaseModel, 'distributeTimeEnd', this.$filter.dateRanageFormat(this.allCaseModel.distributeTime).end);

      this.$set(this.allCaseModel, 'medFilingDateStart', this.$filter.dateRanageFormat(this.allCaseModel.medFilingDate).start);
      this.$set(this.allCaseModel, 'medFilingDateEnd', this.$filter.dateRanageFormat(this.allCaseModel.medFilingDate).end);

      this.$set(this.allCaseModel, 'medExpiryDateStart', this.$filter.dateRanageFormat(this.allCaseModel.medExpiryDate).start);
      this.$set(this.allCaseModel, 'medExpiryDateEnd', this.$filter.dateRanageFormat(this.allCaseModel.medExpiryDate).end);

      this.$set(this.allCaseModel, 'assistCaseExpireDateStart', this.$filter.dateRanageFormat(this.allCaseModel.assistCaseExpireDate).start);
      this.$set(this.allCaseModel, 'assistCaseExpireDateEnd', this.$filter.dateRanageFormat(this.allCaseModel.assistCaseExpireDate).end);

      const latelyFollowupTime = this.allCaseModel.latelyFollowupTime;
      const [latelyFollowupTimeStart = '', latelyFollowupTimeEnd = ''] = Array.isArray(latelyFollowupTime) ? latelyFollowupTime : [];
      this.$set(this.allCaseModel, 'latelyFollowupTimeStart', latelyFollowupTimeStart);
      this.$set(this.allCaseModel, 'latelyFollowupTimeEnd', latelyFollowupTimeEnd);

      let param: any = {};
      Object.keys(this.allCaseModel).map((item) => {
        if (this.allCaseModel[item] !== undefined && this.allCaseModel[item] !== null && this.allCaseModel[item]?.length !== 0 && this.allCaseModel[item] !== '') {
          param[item] = this.allCaseModel[item];
        }
      });

      delete param.caseNumber;
      delete param.caseNumberSel;
      delete param.channelCustNo;
      delete param.channelCustNoSel;
      delete param.distributeTime;
      delete param.medFilingDate;
      delete param.medExpiryDate;
      delete param.assistCaseExpireDate;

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
        caseNumbers: this.allCaseModel.caseNumber
          ? [this.allCaseModel.caseNumber]
          : this.allCaseModel.caseNumbers?.length
          ? [...(this.allCaseModel.caseNumbers || [])]
          : undefined,
        channelCustNos: this.allCaseModel.channelCustNo
          ? [this.allCaseModel.channelCustNo]
          : this.allCaseModel.channelCustNos?.length
          ? [...(this.allCaseModel.channelCustNos || [])]
          : undefined,
        sorts: sortArr,
        collectionType: this.allCaseModel.collectionType ? "ASSIST" : "MAJOR"
      };

      this.medCaseManageService.allCasePool(param, this.pageService).subscribe(res => {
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
      path: `/mediation-workbench/${this.$common.Encrypt(row.caseNumber)}`,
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
    assistCaseExpireDate: [],
    assistCaseExpireDateStart: undefined,
    assistCaseExpireDateEnd: undefined,
    custTags: [],
    latelyFollowupTime: [],
    latelyFollowupTimeStart: undefined,
    latelyFollowupTimeEnd: undefined,
    ruleName: '',
    directorRealName: '',
    collectorRealName: '',
    collectionType: ''
    };
    this.pageService.pageSize = 20;
    (this.$refs['data-box'] as any).resetSort();
  }

  private handleTab() {
    const path = this.$route.path;
    getFilterField(path, this.caseType);
    this.pageService.pageIndex = 1;
    this.refreshData(true);
  }

  /**
   * 判断是否符合分配条件
   */
  private isCanHandleFn(flag) {
    const params = {
      caseNumbers: this.selectionList.map(item => item.caseNumber)
    };
    this.medCaseManageService.isCanAllot(params).subscribe(res => {
      if (typeof res === "number") {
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
