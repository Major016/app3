<template>
  <!-- 电话停催管理 -->
  <section class="page outsource-commission">
    <data-form :model="model" @onSearch="refreshData" autoSearch :page="pageService" @handleResetForm="resetData">
      <template slot="inputs">
         <el-form-item label="客户号：" prop="caseNumber">
          <el-input type="textarea" :rows="1" v-model="model.caseNumber" @input="countLimit=false"></el-input>
        </el-form-item>
        <el-form-item label="UID：" prop="uid">
          <el-input type="textarea" :rows="1" v-model="model.uid" @input="countLimit=false"></el-input>
        </el-form-item>
        <el-form-item label="客户姓名：" prop="customerName">
          <el-input v-model.trim="model.customerName" clearable></el-input>
        </el-form-item>
        <el-form-item :label="titleByTenant+'原因：'" prop="stopReason">
          <el-select v-model="model.stopReason" placeholder="请选择" clearable>
            <el-option v-for="{ id, paramName, paramCode } in socialRelationList" :key="id" :label="paramName" :value="paramCode"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item :label="titleByTenant+'申请人：'" prop="applyRealName">
          <el-input v-model.trim="model.applyRealName" clearable></el-input>
        </el-form-item>
        <el-form-item label="解除申请人：" prop="removeRealName">
          <el-input v-model.trim="model.removeRealName" clearable></el-input>
        </el-form-item>
        <el-form-item :label="titleByTenant+'时间：'" prop="stopDate">
          <el-date-picker v-model="model.stopDate" type="daterange" range-separator="~" start-placeholder="开始日期" end-placeholder="结束日期">
          </el-date-picker>
        </el-form-item>
        <el-form-item :label="titleByTenant+'到期日：'" prop="stopDueDate">
          <el-date-picker v-model="model.stopDueDate" type="daterange" range-separator="~" start-placeholder="开始日期" end-placeholder="结束日期">
          </el-date-picker>
        </el-form-item>
        <el-form-item :label="titleByTenant+'解除状态：'" prop="stopStatus">
          <el-select v-model="model.stopStatus" placeholder="请选择" clearable>
            <el-option label="未解除" value="STOPPING"></el-option>
            <el-option label="已解除" value="REMOVED"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="到期天数：" prop="dueDays">
          <el-input-number v-model.trim="model.dueDaysStart" :min="1" @blur="checkDueDay(1)"  placeholder="正整数" :controls="false" class="ipt-number"></el-input-number>
            <span style="margin: 0 5px;">-</span>
          <el-input-number v-model.trim="model.dueDaysEnd" :min="1" @blur="checkDueDay(2)" placeholder="正整数" :controls="false" class="ipt-number"></el-input-number>
        </el-form-item>
      </template>
    </data-form>
    <data-box ref="data-box" @onPageChange="refreshData" rowKey="id" :data="dataSet" :page="pageService" :sort="sortService" :selectionList.sync="selectionList" :phoneStop='true'>
      <template slot="buttons">
        <el-button @click="batchRoleClick()" v-auth="302001">{{titleByTenant}}解除</el-button>
        <el-button @click="batchEditClick()" v-auth="302003">批量编辑</el-button>
      </template>
      <template slot="columns">
        <el-table-column prop="caseNumber" label="客户号" :min-width="$helper.getColumnWidth(2)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="uid" label="UID" :min-width="$helper.getColumnWidth(7)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="socialRelation" label="关系" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="customerName" label="客户姓名" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="contName" label="联系人姓名" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="contValue" :label="titleByTenant+'号码'" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="stopPhoneDueDate" :label="titleByTenant+'到期日'" :formatter="row => $filter.dateTimeFormat(row.stopPhoneDueDate, fmt = 'YYYY-MM-DD')" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="dueDays" label="到期天数" sortable='custom' :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="stopReason" :label="titleByTenant+'原因'" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="applyRealName" :label="titleByTenant+'申请人'" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="stopPhoneDate" :label="titleByTenant+'时间'" :formatter="row => $filter.dateTimeFormat(row.stopPhoneDate)" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column
          prop="stopStatus"
          :label="titleByTenant+'解除状态'"
          :formatter='formatterstopStatus'
          :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip
        >
        </el-table-column>
        <el-table-column prop="removeTime" label="解除时间" :formatter="row => $filter.dateTimeFormat(row.removeTime)" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="removeRealName" label="解除申请人" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column label="操作" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip>
          <template slot-scope="scope">
            <el-button
              type="text"
              @click="editStopManageDialog(scope.row)"
              v-auth="302002"
              :disabled="scope.row.stopStatus === 'REMOVED'"
              >编辑</el-button>
          </template>
        </el-table-column>
      </template>
    </data-box>

    <!--停催解除-->
    <el-dialog title="电话解除" @close="dialog.config = false" :visible.sync="dialog.config" :close-on-click-modal="false" :show-close="true" width="600px" @open="$nextTick(() => $refs['stop-collection-remove'].refresh(passData))">
      <stop-collection-remove :titleByTenant="titleByTenant" :urlid="302001" @submitAfter="handleClearSelection" ref="stop-collection-remove" :passData="passData" :show="show" :type="type" @close="dialog.config = false" @refreshData="refreshData"></stop-collection-remove>
    </el-dialog>
    <!--停催编辑-->
    <el-dialog
      title="编辑"
      :visible.sync="stopEditManageFlag"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      append-to-body
      @close="stopEditManageFlag = false"
      width="800px"
      @open="
        $nextTick(() =>
          $refs['stop-manage'].open(passData)
        )
      "
    >
      <edit-stop-manage
        :titleByTenant="titleByTenant"
        ref="stop-manage"
        @close="stopEditManageFlag = false"
        @refreshData="refreshData"
        kind='PHONE'
      ></edit-stop-manage>
    </el-dialog>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Layout, Dependencies, Auth } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { CaseOperatorPageService } from "~/services/domain-service/case-operator-page.service";
import StopCollectionRemove from "~/components/stop-collection-manage/stop-collection-remove.vue";
import { ConstantConfigService } from "~/services/management-service/constantconfig.service";
import { SortService } from "~/utils/sort.service";
import EditStopManage from "./components/edit-stop-manage.vue";
import { State } from "vuex-class";
import { Watch } from "vue-property-decorator";

// @Auth(2329)
@Layout("workspace")
@Component({
  components: { StopCollectionRemove, EditStopManage }
})
export default class PhoneStopManage extends Vue {
  @Dependencies(CaseOperatorPageService) private caseOperatorPageService: CaseOperatorPageService;
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(ConstantConfigService) private constantConfigService: ConstantConfigService;
  @Dependencies(SortService) private sortService: SortService;
  @State private userData

  private selectionList: any = [];
  private passData: any[] = []
  private show: any = true;
  private dialog: any = { config: false };
  private type: string = 'phone'
  // 数据列表
  private dataSet: any[] = [];
  private model: any = {
    caseNumber: '',
    customerName: "",
    uid: '',
    stopDate: [this.$common.defaultDate("start", 90, true),this.$common.defaultDate("end", true)],
    stopReason: '',
    applyRealName: '',
    removeRealName: "",
    stopDueDate: [],
    applyCategory: '1',
    stopStatus: "STOPPING",
    dueDaysStart: undefined,
    dueDaysEnd: undefined
  };
  private socialRelationList: any[] = []
  // 停催编辑弹窗
  private stopEditManageFlag: boolean = false;
  private titleByTenant: string = "停催"

  private created() {
    this.titleByTenant = this.userData.isMediationTenant ? "停调" : "停催"
  }

  // 租户切换
  @Watch('userData.selectTenant.tenantName') private updateTenantName() {
    if (!this.userData.selectTenant) return;
    this.resetData();
    this.pageService.reset();
    (this.$refs['data-box'] as any).clearSelection();
    this.initRequest();
    this.titleByTenant = this.userData.isMediationTenant ? "停调" : "停催"
  }

  /**
   * 获取策略列表
   */
  private refreshData() {
    if (this.model.dueDaysEnd) {
      if (!this.model.dueDaysStart) {
        this.$message.error('请先输入到期天数左侧数值！')
        return false
      } else if (this.model.dueDaysStart > this.model.dueDaysEnd) {
        this.$message.error('到期天数右侧数值需要大于等于左侧数值！')
        return false
      }
    }
    let params = { ...this.model }
    params.stopDateStart = this.$filter.dateRanageFormat(this.model.stopDate).start
    params.stopDateEnd = this.$filter.dateRanageFormat(this.model.stopDate).end
    params.stopDueDateStart = this.$filter.dateRanageFormat(this.model.stopDueDate).start
    params.stopDueDateEnd = this.$filter.dateRanageFormat(this.model.stopDueDate).end
    delete params.stopDate
    delete params.stopDueDate
    params = {
      ...params,
      caseNumber: params.caseNumber === "" ? [] : params.caseNumber.split('\n'),
      uid: params.uid === "" ? [] : params.uid.split('\n'),
    }
    this.caseOperatorPageService
      .queryStopSmsAndPhone(params, this.pageService, this.sortService)
      .subscribe(data => {
        if (Array.isArray(data)) {
          data.forEach(v => {
            const target = this.socialRelationList.find(f => f.paramCode === v.stopReason);
            v.stopReason = target ? target.paramName : v.stopReason;
          });
          this.dataSet = data;
        }
      });
  }

  private handleClearSelection() {
    const dataBox: any = this.$refs['data-box'];
    if (dataBox) dataBox.clearSelection();
  }

  /**
   * 停催解除
   */
  private batchRoleClick() {
    switch (this.selectionList.length) {
      case 0:
        this.$message.warning(`请选择需要解除${this.titleByTenant}的客户`);
        break;
      default:
        this.show = (this.selectionList.length > 1) ? false : true
        this.passData = this.selectionList
        this.dialog.config = true
        break;
    }
  }
  /**
   * 批量编辑
   */
  private batchEditClick() {
    switch (this.selectionList.length) {
      case 0:
        this.$message.warning("请选择需要编辑的客户");
        break;
      default:
        this.stopEditManageFlag = true
        this.passData = this.selectionList;
        break;
    }
  }

  private mounted() {
    this.initRequest();
  }

  private initRequest() {
    const parentParamCode = this.userData.isMediationTenant ? 'stopMediationReason' : 'stopUrgingReason';
    this.constantConfigService.queryConstant({ parentParamCode, paramStatus: 1 }).subscribe(res => {
      if (Array.isArray(res.content)) {
        this.socialRelationList = Array.isArray(res.content) ? res.content : [];
      }
      this.refreshData();
    })
  }

  private resetData() {
    this.model = {
      caseNumber: '',
      customerName: "",
      uid: '',
      stopDate: [this.$common.defaultDate("start", 90, true),this.$common.defaultDate("end", true)],
      stopReason: '',
      applyRealName: '',
      removeRealName: "",
      stopDueDate: [],
      applyCategory: '1',
      stopStatus: "STOPPING",
      dueDaysStart: undefined,
      dueDaysEnd: undefined
    }
  }

  private checkDueDay(status) {
    if (status === 1 ) {
      if (this.model.dueDaysEnd && this.model.dueDaysEnd < this.model.dueDaysStart) {
        this.$message.error('到期天数右侧数值需要大于等于左侧数值！')
        this.model.dueDaysStart = undefined
      }
    } else {
      if (!this.model.dueDaysStart) {
        if (this.model.dueDaysEnd) {
          this.$message.error('请先输入到期天数左侧数值！')
          this.model.dueDaysEnd = undefined
        }
      } else if (this.model.dueDaysEnd < this.model.dueDaysStart)  {
        this.$message.error('到期天数右侧数值需要大于等于左侧数值！')
        this.model.dueDaysEnd = undefined
      }
    }
  }
  private editStopManageDialog(row) {
    this.stopEditManageFlag = true
    this.passData = [row]
  }
  private formatterstopStatus(row) {
    return row.stopStatus === 'STOPPING' ? '未解除' : '已解除'
  }
}
</script>

<style lang="less"></style>
