<template>
  <!--综合查询-->
  <section class="page outsource-commission" data-area-id="103">
    <data-form :model="model" @onSearch="refreshData" autoSearch :page="pageService" @handleResetForm="resetData" :traceValues="searchFormTraceValues">
      <template slot="inputs">
        <el-form-item label="客户号：" prop="caseNumber">
          <el-select class="myselect" :popper-append-to-body="false" collapse-tags multiple v-model="model.caseNumberValue" v-if="model.caseNumberValue && model.caseNumberValue.length" @remove-tag="fitleValue.caseNumberValue=undefined,model.caseNumberList=undefined,model.caseNumber='',$forceUpdate()">
          </el-select>
          <el-input v-model.trim="model.caseNumber" v-else>
            <i class="el-icon-notebook-2" slot="suffix" @click="dialog.findMoreInfo=true,fitleValue.type='caseNumberValue',fitleValue.title='客户号',fitleValue.code='caseNumberList'"></i>
          </el-input>
        </el-form-item>
        <el-form-item label="UID：" prop="uid">
          <el-select class="myselect" :popper-append-to-body="false" collapse-tags multiple v-model="model.uidValue" v-if="model.uidValue && model.uidValue.length" @remove-tag="fitleValue.uidValue=undefined,model.uidList=undefined,model.uid='',$forceUpdate()">
          </el-select>
          <el-input v-model.trim="model.uid" v-else>
            <i class="el-icon-notebook-2" slot="suffix" @click="dialog.findMoreInfo=true,fitleValue.type='uidValue',fitleValue.title='uid',fitleValue.code='uidList'"></i>
          </el-input>
        </el-form-item>
        <el-form-item label="电话号码：" prop="mobileNo">
          <el-input v-model.trim="model.mobileNo" clearable></el-input>
        </el-form-item>
        <el-form-item label="API标识：" prop="apiCustomer">
          <el-input v-model.trim="model.apiCustomer"></el-input>
        </el-form-item>
        <el-form-item label="订单号：" prop="orderNo">
          <el-input v-model.trim="model.orderNo" clearable></el-input>
        </el-form-item>
        <el-form-item label="逾期天数：" prop="overdueDays">
          <number-range v-model="model.overdueDays"></number-range>
        </el-form-item>
        <el-form-item label="逾期阶段：" prop="overdueStatusList">
          <el-select v-model="model.overdueStatusList" clearable multiple collapse-tags placeholder="请选择">
            <el-option v-for="{ index, name, code } in $dict.getDictData( 'OverduePeriodStatus' )" :key="index" :label="name" :value="code">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="逾期总金额：" prop="overMoney">
          <number-range v-model="model.overMoney"></number-range>
        </el-form-item>
        <el-form-item label="总欠款金额：" prop="totalUnpaidAmount">
          <number-range v-model="model.totalUnpaidAmount"></number-range>
        </el-form-item>
        <el-form-item label="规则名称：" prop="ruleName">
          <el-input v-model.trim="model.ruleName" clearable></el-input>
        </el-form-item>
        <el-form-item label="案件状态：" prop="collectionStatus">
          <el-select v-model="model.collectionStatus" placeholder="请选择" clearable>
            <el-option v-for="{ index, name, code } in $dict.getDictData( 'CustomFollowType' )" :key="index" :label="name" :value="code"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="组织机构：" prop="deptIdList">
          <tree-select :data="departmentData" v-model="model.deptIdList" :props="{label:'deptName',children:'children'}" default-expand-all filterable show-checkbox clearable></tree-select>
        </el-form-item>
        <el-form-item label="催收员：" prop="handleNo">
          <el-input v-model.trim="model.handleNo" clearable></el-input>
        </el-form-item>
        <el-form-item label="客户停催：" prop="stopCollectionStatus">
          <el-select v-model="model.stopCollectionStatus" placeholder="请选择" clearable>
            <el-option v-for="{ index, name, code } in customersStop" :key="index" :label="name" :value="code"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="分案状态：" prop="allocatedStatus">
          <el-select v-model="model.allocatedStatus" placeholder="请选择" clearable>
            <el-option v-for="{ index, name, code } in $dict.getDictData( 'AllocatedStatus' )" :key="index" :label="name" :value="code"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="停催截止日期：" prop="leaveDueDate">
          <el-date-picker type="daterange" :editable="false" value-format="yyyy-MM-dd" v-model="model.leaveDueDate" placeholder="选择日期时间" clearable>
          </el-date-picker>
        </el-form-item>
      </template>
    </data-form>
    <data-box @onPageChange="refreshData" :data="dataSet" :page="pageService">
      <template slot="columns">
        <el-table-column prop="caseNumber" label="客户号" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip> </el-table-column>
        <el-table-column prop="uid" label="uid" :min-width="$helper.getColumnWidth(7)" show-overflow-tooltip> </el-table-column>
        <el-table-column label="API渠道集" prop="apiChannelList" show-overflow-tooltip></el-table-column>
        <el-table-column label="API标识" prop="apiCustomer" show-overflow-tooltip></el-table-column>
        <el-table-column prop="customerName" label="客户姓名" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip> </el-table-column>
        <el-table-column prop="collectionStatus" label="案件状态" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip> </el-table-column>
        <el-table-column prop="allocatedStatus" label="分案状态" :min-width="$helper.getColumnWidth(3)" :formatter="(row) => $filter.dictConvert(row.allocatedStatus,'AllocatedStatus')" show-overflow-tooltip> </el-table-column>
        <el-table-column prop="ruleName" label="规则名称" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip> </el-table-column>
        <el-table-column prop="overdueDays" label="逾期天数" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip> </el-table-column>
        <el-table-column prop="overdueStage" label="逾期阶段" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip> </el-table-column>
        <el-table-column prop="totalOverdueAmount" label="逾期总金额" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip> </el-table-column>
        <el-table-column prop="totalUnpaidAmount" label="总欠款金额" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip> </el-table-column>
        <el-table-column prop="deptName" label="组织机构" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip> </el-table-column>
        <el-table-column prop="currentCollectorRealName" label="催收员" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="phoneCode" label="电话码" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="phoneCodeDate" label="最近电话码时间" :formatter="row => $filter.dateTimeFormat(row.phoneCodeDate)" :min-width="$helper.getColumnWidth(5)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="stopCollectionStatus" label="客户停催" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="stopOverDate" label="停催截止日期" :formatter="row => $filter.dateTimeFormat(row.stopOverDate)" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column label="操作" :min-width="$helper.getColumnWidth(4)">
          <template slot-scope="scope">
            <el-button @click="enter(scope)" type="text" v-auth="12101001" data-btn-id="106" :data-btn-attach-value="scope.row.caseNumber">进入</el-button>
            <el-button @click="addRemark(scope)" type="text" v-auth="12101002" data-btn-id="107" :data-btn-attach-value="scope.row.caseNumber">注记</el-button>
          </template>
        </el-table-column>
      </template>
    </data-box>

    <el-dialog title="新增注记" @close="dialog.remark = false" :before-close="onBeforeCloseRemark" :visible.sync="dialog.remark" :close-on-click-modal="false" :show-close="true" width="500px" data-area-id="108" :data-area-attach-value="modifyData.caseNumber">
      <el-form :model="modelRemark" :rules="rules" ref="add-remark" label-width="125px">
        <el-form-item label="注记内容" prop="contents">
          <el-input type="textarea" v-model.trim="modelRemark.contents" :autosize="{ minRows: 2, maxRows: 4 }" :maxlength="200" show-word-limit></el-input>
        </el-form-item>
        <div class="operate-buttons">
          <el-button @click="close" data-btn-id="110">取消</el-button>
          <el-button @click="submit" data-btn-id="109">保存</el-button>
        </div>
      </el-form>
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
        <el-input type="textarea" :rows="5" v-model="fitleValue.value" @input="countLimit=false"></el-input>
        <p v-if="countLimit" style="color: red">已输入{{ this.fitleValue.value.split('\n') ? this.fitleValue.value.split('\n').length : '' }}条, 超出最大限制500条。</p>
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
import { Layout, Dependencies, Auth } from "~/core/decorator";
import { CaseTurnRecordService } from "~/services/domain-service/case-turn-record.service"
import { PageService } from "~/utils/page.service";
import NumberRange from "~/components/common/number-range.vue";
import { namespace, Getter, State } from "vuex-class";
import treeSelect from './wb-tree-select/index.vue';
import { WORK_TYPE ,PEMISSION_TYPE} from "~/config/enum.config";
import { Watch } from "vue-property-decorator";

const SoftphoneMutations = namespace('softphone');
const CollectionWorkbenchStore = namespace('collection-workbench');

const genModel = () => ({
  mobileNo: '',
  caseNumber: "",
  caseNumberValue: undefined,
  customerName: "",
  uid: "",
  queueCode: "",
  // apiChannelList: "",
  apiCustomer: "",
  orderNo: '',
  deptIdList: [],
  overdueDays: { max: '', min: '' },
  overdueStatusList: [],
  overMoney: { max: '', min: '' },
  totalUnpaidAmount: { max: '', min: '' },
  collectionStatus: '',
  handleNo: '',
  allocatedStatus: '',
  ruleName: '',
  stopCollectionStatus: '',
  leaveDueDate: []
});

// @Auth(2329)
@Layout("workspace")
@Component({
  components: {
    NumberRange,
    treeSelect
  }
})
export default class IntegratedQuery extends Vue {
  @CollectionWorkbenchStore.Mutation private setCaseEventType;
  @Dependencies(CaseTurnRecordService) private CaseTurnRecordService: CaseTurnRecordService
  @Dependencies(PageService) private pageService: PageService;
  @SoftphoneMutations.Mutation private setIsReadonly;
  @CollectionWorkbenchStore.Mutation private setBaseCaseInfo;
  @Getter private departmentData;
  @State private userData
  private customersStop = [{ name: '是', code: '1' }, { name: '否', code: '0' }]
  private dataSet: any[] = [];
  private dialog: any = {
    remark: false,
    findMoreInfo: false,
  };
  private fitleValue: any = {
    value: '',
    type: '',
    code: ''
  };
  private modifyData: any = {};
  private model: any = genModel();
  private modelTemp: any = {};
  private modelRemark = {
    caseNumber: '',
    contents: ''
  }
  private countLimit: boolean = false
  private rules = {
    contents: { required: true, message: '请输入注记内容', trigger: "blur" },
  }
  private searchFormTraceValues = { search: 104, reset: 105 }

  // 租户切换
  @Watch('userData.selectTenant.tenantName') private updateTenantName(newVal, oldVal) {
    if (!this.userData.selectTenant) return;
    this.resetData();
    this.pageService.reset();
    this.dataSet = [];
  }

  private resetData() {
    this.model = {
      mobileNo: '',
      caseNumber: "",
      caseNumberValue: undefined,
      customerName: "",
      uid: "",
      queueCode: "",
      // apiChannelList: "",
      apiCustomer: "",
      orderNo: '',
      deptIdList: [],
      overdueDays: { max: '', min: '' },
      overdueStatusList: [],
      overMoney: { max: '', min: '' },
      totalUnpaidAmount: { max: '', min: '' },
      collectionStatus: '',
      handleNo: '',
      allocatedStatus: '',
      ruleName: '',
      stopCollectionStatus: '',
      leaveDueDate: []
    };
  }
  private refreshData() {
    const params = { ...this.model }
    params.overdueDaysMax = params.overdueDays.max
    params.overdueDaysMin = params.overdueDays.min
    delete params.overdueDays
    params.overMoneyMax = params.overMoney.max
    params.overMoneyMin = params.overMoney.min
    delete params.overMoney
    params.totalUnpaidAmountMax = params.totalUnpaidAmount.max
    params.totalUnpaidAmountMin = params.totalUnpaidAmount.min
    delete params.totalUnpaidAmount
    params.leaveDueDateMax = this.$filter.dateRanageFormat(this.model.leaveDueDate).start
    params.leaveDueDateMin = this.$filter.dateRanageFormat(this.model.leaveDueDate).end
    delete params.leaveDueDate
    params.deptIdStr = params.deptIdList.length > 0 ? params.deptIdList.join(',') : ''
    params.overdueStatusStr = params.overdueStatusList.length > 0 ? params.overdueStatusList.join(',') : ''
    delete params.deptIdList
    delete params.overdueStatusList
    Object.keys(params).map((item) => {
      if (params[item] && params[item].length === 0 || params[item] === '') {
        delete params[item];
      }
    });
    this.CaseTurnRecordService
      .caseSearch(params, this.pageService)
      .subscribe(data => {
        this.dataSet = Object.prototype.toString.call(data) === "[object Array]" ? data : [];
        this.modelTemp = params;
      });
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
    this.model[this.fitleValue.type] = ['批量数据'];
    this.model[this.fitleValue.code] = list;
    this.model[this.fitleValue.code.replace('List', '')] = '';
    this.dialog.findMoreInfo = false;
    this.fitleValue.value = '';
  }

  private enter(scope) {
    const { row, $index } = scope;
    const params = {
      index: $index + 1,
      currentCaseNumber: row.caseNumber,
      page: this.pageService.pageIndex - 1,
      size: this.pageService.pageSize,
      type: 1
    }
    this.setBaseCaseInfo({ ...params, ...this.modelTemp })
    this.setIsReadonly(false);
    this.setCaseEventType('INTEGRAED');
    this.$router.push({
      path: `/${this.userData.isMediationTenant ? 'mediation-workbench': 'collection-workbench'}/${this.$common.Encrypt(row.caseNumber)}`,
      query: {
        uid: row.uid,
        from: WORK_TYPE.ALLS,
        permission: PEMISSION_TYPE.COMPREHENSIVE_QUERY
      }
    });
  }
  /**
   * 注记
   */
  private addRemark(scope) {
    this.modifyData = { ...scope.row };
    this.dialog.remark = true;
  }

  private onBeforeCloseRemark(done) {
    done();
    window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 108, xBtnId: 111, xAreaAttachValue: this.modifyData.caseNumber })
  }

  /**
   * 提交审批
   */
  private submit() {
    const form: any = this.$refs["add-remark"];
    form.validate(valid => {
      if (!valid) return
      this.modelRemark.caseNumber = this.modifyData.caseNumber
      this.CaseTurnRecordService.addCaseRemark(this.modelRemark)
        .subscribe(data => {
          this.refreshData()
          this.close()
        });
    })
  }
  private close() {
    const note: any = this.$refs["add-remark"];
    note.resetFields()
    this.dialog.remark = false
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
/deep/ .myselect {
  .el-icon-arrow-up:before {
    content: none!important;
  }
  .el-select-dropdown {
    display: none!important;
  }
}
</style>
