<template>
  <!--Inbound查询-->
  <section class="page outsource-commission">
    <data-form :model="model" @onSearch="refreshData" autoSearch :page="pageService" @handleResetForm="resetData">
      <template slot="inputs">
        <el-form-item label="客户号：" prop="caseNumber">
          <el-select class="myselect" :popper-append-to-body="false" collapse-tags multiple v-model="model.caseNumberValue" v-if="model.caseNumberValue && model.caseNumberValue.length" @remove-tag="fitleValue.caseNumberValue=undefined,model.caseNumberList=undefined,model.caseNumber='',$forceUpdate()">
          </el-select>
          <el-input v-model.trim="model.caseNumber" v-else>
            <i class="el-icon-notebook-2" slot="suffix" @click="dialog.findMoreInfo=true,fitleValue.type='caseNumberValue',fitleValue.title='客户号',fitleValue.code='caseNumberList'"></i>
          </el-input>
        </el-form-item>
        <el-form-item label="uid：" prop="uid">
          <el-select class="myselect" :popper-append-to-body="false" collapse-tags multiple v-model="model.uidValue" v-if="model.uidValue && model.uidValue.length" @remove-tag="fitleValue.uidValue=undefined,model.uidList=undefined,model.uid='',$forceUpdate()">
          </el-select>
          <el-input v-model.trim="model.uid" v-else>
            <i class="el-icon-notebook-2" slot="suffix" @click="dialog.findMoreInfo=true,fitleValue.type='uidValue',fitleValue.title='uid',fitleValue.code='uidList'"></i>
          </el-input>
        </el-form-item>
        <!-- <el-form-item label="API渠道集：" prop="apiChannelList">
          <el-input v-model.trim="model.apiChannelList"></el-input>
        </el-form-item> -->
        <el-form-item label="API标识：" prop="apiCustomer">
          <el-input v-model.trim="model.apiCustomer"></el-input>
        </el-form-item>
        <el-form-item label="客户姓名：" prop="personalName">
          <el-input v-model.trim="model.personalName" clearable></el-input>
        </el-form-item>
        <el-form-item label="身份证：" prop="idCard">
          <el-input v-model.trim="model.idCard" clearable></el-input>
        </el-form-item>
        <el-form-item label="手机号：" prop="mobileNo">
          <el-input v-model.trim="model.mobileNo" clearable></el-input>
        </el-form-item>
        <el-form-item label="订单号：" prop="orderNo">
          <el-input v-model.trim="model.orderNo" clearable></el-input>
        </el-form-item>
      </template>
    </data-form>
    <data-box @onPageChange="refreshData" :data="dataSet" :page="pageService" rowKey="id">
      <template slot="columns">
        <el-table-column prop="caseNumber" label="客户号" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="uid" label="uid" :min-width="$helper.getColumnWidth(7)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column label="API渠道集" prop="apiChannelList" show-overflow-tooltip></el-table-column>
        <el-table-column label="API标识" prop="apiCustomer" show-overflow-tooltip></el-table-column>
        <el-table-column prop="customerName" label="客户姓名" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="collectionStatus" label="案件状态" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="ruleName" label="规则名称" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip> </el-table-column>
        <el-table-column prop="overdueDays" label="逾期天数" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip> </el-table-column>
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
            <el-button @click="viewDetails(scope.row)" type="text" v-auth="12104001">进入</el-button>
          </template>
        </el-table-column>
      </template>
    </data-box>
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
import { Layout, Dependencies, Auth } from "~/core/decorator";
import { CaseTurnRecordService } from "~/services/domain-service/case-turn-record.service"
import { PageService } from "~/utils/page.service";
import { namespace, State } from "vuex-class";
import {DepartmentService} from "~/services/management-service/department.service";
import { Watch } from "vue-property-decorator";

const SoftphoneMutations = namespace('softphone');
const CollectionWorkbenchStore = namespace('collection-workbench');

// @Auth(2329)
@Layout("workspace")
@Component({
  components: {}
})

export default class InboundQuery extends Vue {
  @CollectionWorkbenchStore.Mutation private setCaseEventType;
  @Dependencies(DepartmentService) private departmentService: DepartmentService;
  @Dependencies(CaseTurnRecordService) private CaseTurnRecordService: CaseTurnRecordService
  @Dependencies(PageService) private pageService: PageService;
  @SoftphoneMutations.Mutation private setIsReadonly;
  @State private userData
  private countLimit: boolean = false
  // 数据列表
  private dataSet: any[] = [];
  // 当前行数据
  private rowData: any = null;
  private model: any = {
    caseNumber: "",
    caseNumberValue: undefined,
    customerName: "",
    uid: "",
    queueCode: "",
    // apiChannelList: "",
    apiCustomer: "",
    personalName: '',
    orderNo: '',
    idCard: '',
    mobileNo: '',
  };
  private dialog: any = {
    findMoreInfo: false,
  };
  private fitleValue: any = {
    value: '',
    type: '',
    code: ''
  };
  private resetData() {
    this.model = {
      caseNumber: "",
      caseNumberValue: undefined,
      customerName: "",
      uid: "",
      queueCode: "",
      // apiChannelList: "",
      apiCustomer: "",
      personalName: '',
      orderNo: '',
      idCard: '',
      mobileNo: '',
    };
  }

  // 租户切换
  @Watch('userData.selectTenant.tenantName') private updateTenantName(newVal, oldVal) {
    if (!this.userData.selectTenant) return;
    this.resetData();
    this.pageService.reset();
    this.dataSet = [];
  }

  private refreshData() {
    const param = {};
    Object.keys(this.model).map((item) => {
      if (this.model[item] !== undefined && this.model[item].length !== 0 && this.model[item] !== '') {
        param[item] = this.model[item];
      }
    });
    this.CaseTurnRecordService
      .inBoundQuery(param, this.pageService)
      .subscribe(data => {
        this.dataSet = Array.isArray(data) ? data : [];
      });
  }

  private viewDetails(row) {
    this.setIsReadonly(true);
    this.setCaseEventType('INBOUND');
    /**
     * inbound 只留返回按钮
     * auth: &from=5
     * FIXME: inbound入口工作台不展示按钮，不传from:5
     */
    this.$router.push({
      path: `/${this.userData.isMediationTenant ? 'mediation-workbench': 'collection-workbench'}/${this.$common.Encrypt(row.caseNumber)}`,
      query: {
        uid: row.uid,
      }
    });
  }
  private mounted() {
    // this.refreshData();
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
