<template>
  <section class="component inventory-vehicle">
    <data-form :model="dataForm" @onSearch="refreshData" @handleResetForm="handleResetForm" :page="pageService">
      <template slot="inputs">
        <el-form-item label="订单号" prop="caseNumber">
          <el-input v-model="dataForm.caseNumber"></el-input>
        </el-form-item>
        <el-form-item label="批次号" prop="batchNumber">
          <el-input v-model="dataForm.batchNumber"></el-input>
        </el-form-item>
        <el-form-item label="委托方" prop="principalId">
          <el-select v-model="dataForm.principalId" placeholder="请选择" clearable>
            <el-option v-for="{index,name,id} in principalList.content" :key="index" :label="name" :value="id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="客户姓名" prop="personalName">
          <el-input v-model="dataForm.personalName"></el-input>
        </el-form-item>
        <el-form-item label="身份证号" prop="idCard">
          <el-input v-model="dataForm.idCard"></el-input>
        </el-form-item>
        <el-form-item label="放款日期" prop="loanDate">
          <el-date-picker type="daterange" :editable="false" v-model="dataForm.loanDate" placeholder="选择日期时间" clearable>
          </el-date-picker>
        </el-form-item>
        <el-form-item label="手机号" prop="mobileNo">
          <el-input v-model="dataForm.mobileNo"></el-input>
        </el-form-item>
        <el-form-item label="上牌地" prop="boardAddress">
          <el-input v-model="dataForm.boardAddress"></el-input>
        </el-form-item>
        <el-form-item label="车牌号" prop="plateNum">
          <el-input v-model="dataForm.plateNum"></el-input>
        </el-form-item>
        <el-form-item label="车辆状态" prop="warehouseCarStatus">
          <el-select v-model="dataForm.warehouseCarStatus" placeholder="请选择" clearable>
            <el-option v-for="{index,name,code} in $dict.getDictData('WarehouseCarStatus')" :key="index" :label="name" :value="code"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="业务团队" prop="partnerName">
          <el-input v-model="dataForm.partnerName"></el-input>
        </el-form-item>
        <el-form-item label="贷款银行" prop="bankName">
          <el-input v-model="dataForm.bankName"></el-input>
        </el-form-item>
        <el-form-item label="催收总金额" prop="overdueAmount">
          <number-range v-model="dataForm.overdueAmount" :isInteger="true"></number-range>
        </el-form-item>
        <el-form-item label="业务承接地" prop="businessAddress">
          <el-input v-model="dataForm.businessAddress"></el-input>
        </el-form-item>
        <el-form-item label="所属机构" prop="deptName">
          <el-input v-model="dataForm.deptName"></el-input>
        </el-form-item>
        <el-form-item label="所属人" prop="applyRealName">
          <el-input v-model="dataForm.applyRealName"></el-input>
        </el-form-item>
        <el-form-item label="车库" prop="garageName">
          <el-input v-model="dataForm.garageName"></el-input>
        </el-form-item>
        <el-form-item label="库管" prop="userName">
          <el-input v-model="dataForm.userName"></el-input>
        </el-form-item>
        <el-form-item label="入库时间" prop="applyTime">
          <el-date-picker type="datetimerange" :editable="false" v-model="dataForm.applyTime" placeholder="选择日期时间" clearable></el-date-picker>
        </el-form-item>
      </template>
    </data-form>
    <data-box :data="dataSet" @onPageChange="refreshData" :page="pageService" :selectionList.sync='selectionList'>
      <template slot="buttons">
        <el-button @click="onClickChangeInfo()" v-auth="1537">变更归属信息</el-button>
      </template>
      <template slot="columns">
        <el-table-column label="操作" :min-width="$helper.getColumnWidth(5)">
          <template slot-scope="scope">
            <el-button @click="onClickInGarage(scope.row)" type="text" v-show="scope.row.applyId === userId && scope.row.warehouseCarStatus==='IN_WAREHOUSE_REJECT'" v-auth="1538">入库申请</el-button>
            <el-button @click="onClickOutGarage(scope.row)" type="text" v-show="scope.row.applyId === userId && (scope.row.warehouseCarStatus === 'OUT_WAREHOUSE_REJECT' || scope.row.warehouseCarStatus === 'IN_WAREHOUSE_FINISH')" v-auth="1539">出库申请</el-button>
          </template>
        </el-table-column>
        <el-table-column prop="caseNumber" label="订单编号" :min-width="$helper.getColumnWidth(6)">
          <template slot-scope="scope">
            <el-button type="text" @click="openExecutionPage(scope.row)">{{scope.row.caseNumber}}</el-button>
          </template>
        </el-table-column>
        <el-table-column prop="batchNumber" label="批次号" :min-width="$helper.getColumnWidth(5)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="principalName" label="委托方" :min-width="$helper.getColumnWidth(5)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="personalName" label="客户姓名" :min-width="$helper.getColumnWidth(5)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="idCard" label="身份证号" :min-width="$helper.getColumnWidth(5)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="loanDate" label="放款日期" :formatter="(row) => $filter.dateFormat(row.loanDate)" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="mobileNo" label="手机号" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="boardAddress" label="上牌地" :min-width="$helper.getColumnWidth(3)">
        </el-table-column>
        <el-table-column prop="plateNum" label="车牌号" :min-width="$helper.getColumnWidth(3)">
        </el-table-column>
        <el-table-column prop="warehouseCarStatus" label="车辆状态" :formatter="(row) => $filter.dictConvert(row.warehouseCarStatus,'WarehouseCarStatus')" :min-width="$helper.getColumnWidth(5)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="partnerName" label="业务团队" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="bankName" label="贷款银行" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="overdueAmount" label="催收总金额" :min-width="$helper.getColumnWidth(6)" :formatter="(row) =>  $filter.toThousands(row.overdueAmount)">
        </el-table-column>
        <el-table-column prop="businessAddress" label="业务承接地" :min-width="$helper.getColumnWidth(4)">
        </el-table-column>
        <el-table-column prop="deptName" label="所属机构" :min-width="$helper.getColumnWidth(5)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="applyRealName" label="所属人" :min-width="$helper.getColumnWidth(5)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="garageName" label="车库" :min-width="$helper.getColumnWidth(5)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="userName" label="库管" :min-width="$helper.getColumnWidth(5)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="applyTime" label="入库时间" :min-width="$helper.getColumnWidth(5)" show-overflow-tooltip :formatter="(row) => $filter.dateTimeFormat(row.applyTime)">
        </el-table-column>
        <el-table-column prop="updateTime" label="最近一次编辑时间" :min-width="$helper.getColumnWidth(5)" show-overflow-tooltip :formatter="(row) => $filter.dateTimeFormat(row.updateTime)">
        </el-table-column>
        <el-table-column prop="updateRealName" label="最近一次编辑人" :min-width="$helper.getColumnWidth(5)" show-overflow-tooltip>
        </el-table-column>
      </template>
    </data-box>

    <el-dialog title="入库申请" :center="true" :visible.sync="dialog.warehouseShow" width="665px" :show-close="false" :close-on-click-modal="false" :close-on-press-escape="false" @open="$nextTick(() => $refs['warehousing-apply'].getGarageList())">
      <warehousing-apply ref="warehousing-apply" :isCarManageMenu="true" :carFrameNo="carFrameNo" :rowData="rowData" @close="dialog.warehouseShow=false;refreshData()" />
    </el-dialog>

    <el-dialog title="出库申请" :center="true" :visible.sync="dialog.checkoutShow" width="665px" :show-close="false" :close-on-click-modal="false" :close-on-press-escape="false" @open="$nextTick(() => $refs['outgoing-application'].getUserList())">
      <outgoing-application @close="dialog.checkoutShow=false;refreshData()" :rowData="rowData" ref="outgoing-application" />
    </el-dialog>

    <el-dialog title="变更归属信息" :center="true" :visible.sync="dialog.changeInfoShow" width="400px" :show-close="false" :close-on-click-modal="false" :close-on-press-escape="false">
      <change-info @close="dialog.changeInfoShow = false;refreshData()" ref="change-info" :selectionList="selectionList" />
    </el-dialog>
  </section>
</template>

<script lang="ts">
import Vue from 'vue'
import Component from 'vue-class-component'
import { State, namespace } from "vuex-class";
import { Auth, Layout, Dependencies } from '~/core/decorator';
import DataBox from '~/components/common/data-box.vue'
import DataForm from '~/components/common/data-form.vue'
import { PageService } from '~/utils/page.service'
import { ApplyType, CASE_CHANNEL, MENU_CHANNEL } from "~/config/enum.config";
import NumberRange from '~/components/common/number-range.vue';
import WarehousingApply from '~/components/apply-component/warehousing-apply.vue'
import OutgoingApplication from '~/components/car-management/outgoing-application.vue'
import { CarManageService } from "~/services/domain-service/car-manage.service";
import ChangeInfo from '~/components/car-management/changeInfo.vue'
const CollectionExecutionModule = namespace("collection-execution");

@Auth(1533)
@Layout('workspace')
@Component({
  components: {
    DataBox,
    DataForm,
    NumberRange,
    WarehousingApply,
    OutgoingApplication,
    ChangeInfo
  }
})

export default class InventoryVehicle extends Vue {
  @Dependencies(PageService)
  private pageService: PageService;
  @Dependencies(CarManageService)
  private carManageService: CarManageService;
  @State private principalList: any;
  @State private userData
  private dataForm: any = {
    principalId: "",
    batchNumber: "",
    mobileNo: "",
    personalName: "",
    overdueAmount: { min: "", max: "" },
    caseNumber: '',
    principalName: '',
    partnerName: '',
    bankName: '',
    businessAddress: '',
    boardAddress: '',
    carNo: '',
    idCard: '',
    loanDate: [],
    applyRealName: '',
    applyTime: [],
    warehouseCarStatus: '',
    userName: '',
    garageName: '',
    deptName: ''
  };
  private carFrameNo: any = ''
  private dataSet: any = []
  private dialog: any = {
    warehouseShow: false,
    checkoutShow: false,
    changeInfoShow: false
  }
  private selectionList: any = []
  private rowData: any = {}

  private get userId() {
    return this.userData.id
  }

  private refreshData() {
    this.carManageService.getAllWarehouseCar(this.paramsHandler(), this.pageService).subscribe(data => {
      this.dataSet = data
    }, error => { })
  }

  private paramsHandler() {
    const params = { ...this.dataForm }
    params.overdueAmountMax = this.dataForm.overdueAmount.max
    params.overdueAmountMin = this.dataForm.overdueAmount.min
    params.loanDateMin = this.$filter.dateRanageFormat(this.dataForm.loanDate).start
    params.loanDateMax = this.$filter.dateRanageFormat(this.dataForm.loanDate).end
    params.applyTimeMin = this.dataForm.applyTime.length ? this.$filter.dateTimeFormat(this.dataForm.applyTime[0]) : ''
    params.applyTimeMax = this.dataForm.applyTime.length ? this.$filter.dateTimeFormat(this.dataForm.applyTime[1]) : ''
    delete params.overdueAmount
    delete params.loanDate
    delete params.applyTime
    return params
  }

  private created() {
    this.refreshData()
  }

  private onClickInGarage(row) {
    this.dialog.warehouseShow = true
    this.rowData = row
    this.carFrameNo = row.carFrameNo
  }

  private onClickOutGarage(row) {
    this.rowData = row
    this.dialog.checkoutShow = true
  }

  /**
   * 进入查看执行页
   */
  private openExecutionPage(row) {
    this.$router.openCaseDetail(row.id, {
      menuChannel: MENU_CHANNEL.Car_garage,
      hiddenCaseList: true,
      hiddenAction: true
    })
  }

  private handleResetForm() {
    this.dataForm.overdueAmount = { min: "", max: "" };
  }

  private onClickChangeInfo() {
    if (!this.selectionList.length) return this.$message.error('请选择要变更的案件记录！')
    this.dialog.changeInfoShow = true
  }
}
</script>