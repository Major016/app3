<template>
  <!-- 短信发送查询 -->
  <section class="page case-record-query">
    <data-form :model="searchModel" @onSearch="refreshData" :page="pageService">
      <template slot="inputs">
        <el-form-item label="账户号" prop="caseNumber">
          <el-input v-model="searchModel.caseNumber" maxlength="20"></el-input>
        </el-form-item>
        <el-form-item label="客户号" prop="batchNumber">
          <el-input v-model.trim="searchModel.batchNumber" maxlength="20"></el-input>
        </el-form-item>
        <el-form-item label="客户姓名" prop="principalId">
          <el-select v-model="searchModel.principalId" placeholder="请选择" clearable>
            <el-option v-for="{index,name,id} in principalList.content" :key="index" :label="name" :value="id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="身份证号" prop="personalName">
          <el-input v-model.trim="searchModel.personalName" maxlength="20"></el-input>
        </el-form-item>
        <el-form-item label="手机号" prop="partnerName">
          <el-input v-model.trim="searchModel.partnerName"  maxlength="11"></el-input>
        </el-form-item>
        <el-form-item label="申请人" prop="partnerName">
          <el-input v-model.trim="searchModel.partnerName" maxlength="20"></el-input>
        </el-form-item>
        <el-form-item label="申请时间" prop="bankName">
          <el-date-picker type="daterange" :editable="false" v-model="searchModel.createTime" placeholder="选择日期时间" clearable>
          </el-date-picker>
        </el-form-item>
        <el-form-item label="留案原因" prop="applyDescription">
          <el-select v-model="searchModel.applyDescription">
            <el-option v-for="item in leaveCode" :key="item.id" :label="item.name" :value="item.name"></el-option>
          </el-select>
        </el-form-item>
      </template>
    </data-form>

    <data-box :data="dataSet" @onPageChange="refreshData" :page="pageService">
      <template slot="columns">
        <!--数据列区域-->
        <el-table-column prop="caseNumber" label="账户号" :min-width="$helper.getColumnWidth(6)">
          <template slot-scope="scope">
            <el-button type="text" @click="openExecutionPage(scope.row)">{{scope.row.caseNumber}}</el-button>
          </template>
        </el-table-column>
        <el-table-column prop="batchNumber" label="客户姓名" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip></el-table-column>
        <el-table-column prop="principalName" label="手机号" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip></el-table-column>
        <el-table-column prop="personalName" label="身份证号" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="idCard" label="申请人" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="mobileNo" label="留案原因" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="partnerName" label="申请时间" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="messageStatus" label="操作" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
          <template slot-scope='scope'>
            <span @click="showRecored(scope.row)">查看审批记录</span>
          </template>
        </el-table-column>
      </template>
    </data-box>
    <!-- 查看审批记录 -->
    <el-dialog title="提示" :visible.sync="dialogVisible" width="60%" :before-close="handleClose">
      <data-box :data="dataSet" @onPageChange="refreshData">
        <template slot="columns">
          <!--数据列区域-->
          <el-table-column prop="approvalRealName" label="审批人姓名" :min-width="$helper.getColumnWidth(6)" />
          <el-table-column prop="applyStatus" label="审批状态" :min-width="$helper.getColumnWidth(4)">
            <template slot-scope="scope">
              <div> {{$filter.dictConvert(scope.row.applyStatus,'ApplyStatus')}}</div>
            </template>
          </el-table-column>
          <el-table-column :formatter="(row) => $filter.dateTimeFormat(row.approvalTime)" :min-width="$helper.getColumnWidth(5)" label="审批时间" prop="approvalTime" show-overflow-tooltip></el-table-column>
          <el-table-column prop="applyStatus" label="审批结果" :min-width="$helper.getColumnWidth(4)">
            <template slot-scope="scope">
              <div> {{$filter.dictConvert(scope.row.applyStatus,'ApplyStatus')}}</div>
            </template>
          </el-table-column>
        </template>
      </data-box>
      <span slot="footer" class="dialog-footer">
        <el-button type="primary" @click="dialogVisible = false">关闭</el-button>
      </span>
    </el-dialog>
  </section>
</template>

<script lang="ts">
import Vue from "vue"
import Component from "vue-class-component"
import { Auth, Layout, Dependencies } from "~/core/decorator"
import { PageService } from "~/utils/page.service"
import DataForm from "~/components/common/data-form.vue"
import DataBox from "~/components/common/data-box.vue"
import { SortService } from "~/utils/sort.service"
import NumberRange from "~/components/common/number-range.vue"
import { SynthesizeQueryService } from "~/services/domain-service/synthesize-query.service"
import { CaseApplyRecordService } from '~/services/domain-service/case-apply-record.service'
import { namespace, Getter, Mutation,State } from "vuex-class"
import { MENU_CHANNEL } from "../../config/enum.config"

@Layout("workspace")
@Component({
  components: {
    NumberRange
  }
})
export default class MessageSendRecordQuery extends Vue {
  @Dependencies(CaseApplyRecordService) private CaseApplyRecordService: CaseApplyRecordService
  @Dependencies(PageService) private pageService: PageService
  @Dependencies(SortService) private sortService: SortService
  @Dependencies(SynthesizeQueryService) private synthesizeQueryService: SynthesizeQueryService
  @State private principalList: any
  private searchModel: any = {
    caseNumber: "",
    batchNumber: '',
    principalName: '',
    personalName: "",
    idCard: '',
    messageStatus: "",
    operatorRealName: "",
    createTime: [],
    partnerName: '',
    bankName: '',
  }
  private dialogVisible: boolean = false
  private dataSet: any[] = []

  private mounted() {
    this.refreshData()
  }

  private refreshData() {
    this.synthesizeQueryService
      .queryMessageSendRecord(this.searchModel, this.pageService)
      .subscribe(data => (this.dataSet = data))
  }
  /**
   * 进入查看执行页
   */
  private openExecutionPage(row) {
    this.$router.openCaseDetail(row.caseId, {
      menuChannel: MENU_CHANNEL.Query_case_query,
      hiddenCaseList: true,
      hiddenAction: true
    })
  }

  private showRecored(id) { // 获取审批历史
    this.CaseApplyRecordService.recordHistoryByTaskId({ caseTaskId: id, applyCategory: 'LEAVE_CASE' }).subscribe(data => {
      this.dataSet = data
      this.dialogVisible = true
    })
  }

  private handleClose() {
    this.dataSet = []
    this.dialogVisible = false
  }
}
</script>
<style lang="less">
  .case-record-query{
    .el-dialog__footer{
      text-align: center !important;
    }
  }
</style>
