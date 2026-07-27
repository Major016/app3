<template>
  <!--案件流水查询-->
  <section class="page outsource-commission">
    <data-form :model="model" @onSearch="refreshData" autoSearch :page="pageService">
      <template slot="inputs">
        <el-form-item label="客户号：" prop="caseNumber">
          <el-input v-model.trim="model.caseNumber" clearable></el-input>
        </el-form-item>
        <el-form-item label="UID：" prop="uid">
          <el-input v-model.trim="model.uid" clearable></el-input>
        </el-form-item>
        <el-form-item label="属性：" prop="turnProperty">
          <el-select v-model="model.turnProperty" placeholder="请选择" clearable>
            <el-option v-for="{ index, name, code } in $dict.getDictData( 'TurnProperty' )" :key="index" :label="name" :value="code"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="操作时间：" prop="createdAt">
          <el-date-picker type="daterange" :editable="false" value-format="yyyy-MM-dd" v-model="model.createdAt" placeholder="选择日期时间" clearable>
          </el-date-picker>
        </el-form-item>
      </template>
    </data-form>
    <data-box @onPageChange="refreshData" :data="dataSet" :page="pageService" rowKey="id">
      <template slot="columns">
        <el-table-column prop="caseNumber" label="客户号" :min-width="$helper.getColumnWidth(2)" show-overflow-tooltip> </el-table-column>
        <el-table-column prop="uid" label="UID" :min-width="$helper.getColumnWidth(7)" show-overflow-tooltip> </el-table-column>
        <el-table-column prop="personalName" label="客户姓名" :min-width="$helper.getColumnWidth(2)" show-overflow-tooltip> </el-table-column>
        <el-table-column prop="turnGoal" label="类型" :min-width="$helper.getColumnWidth(2)" :formatter="(row) => $filter.dictConvert(row.turnGoal,'TurnGoal')" show-overflow-tooltip> </el-table-column>
        <el-table-column prop="turnType" label="动作" :min-width="$helper.getColumnWidth(2)" :formatter="(row) => $filter.dictConvert(row.turnType,'TurnType')" show-overflow-tooltip> </el-table-column>
        <el-table-column prop="ruleCode" label="当前规则码" :min-width="$helper.getColumnWidth(2.3)" show-overflow-tooltip> </el-table-column>
        <el-table-column prop="deptName" label="机构" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="turnProperty" label="属性" :min-width="$helper.getColumnWidth(3)" :formatter="(row) => $filter.dictConvert(row.turnProperty,'TurnProperty')" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="currentCollectorName" label="催收员" :min-width="$helper.getColumnWidth(2)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="leaveDueDate" label="留存到期日" :formatter="row => $filter.dateTimeFormat(row.leaveDueDate)" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="caseTurnTime" label="操作时间" :formatter="row => $filter.dateTimeFormat(row.caseTurnTime)" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="operatorRealName" label="操作人" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
        </el-table-column>
      </template>
    </data-box>

  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Layout, Dependencies, Auth } from "~/core/decorator";
import { CaseTurnRecordService } from "~/services/domain-service/case-turn-record.service"
import { PageService } from "~/utils/page.service";
import { State } from "vuex-class";
import { Watch } from "vue-property-decorator";

// @Auth(2329)
@Layout("workspace")
@Component({
  components: {}
})
export default class CaseFlowInquiry extends Vue {
  @Dependencies(CaseTurnRecordService) private CaseTurnRecordService: CaseTurnRecordService
  @Dependencies(PageService) private pageService: PageService;
  @State private userData
  // 数据列表
  private dataSet: any[] = [];
  // 当前行数据
  private rowData: any = null;
  private modifyData: any = {};
  private model: any = {
    caseNumber: "",
    turnProperty: "",
    uid: "",
    createdAt: [this.$common.defaultDate("start", 90, true),this.$common.defaultDate("end", true)]
  };

  // 租户切换
  @Watch('userData.selectTenant.tenantName') private updateTenantName(newVal, oldVal) {
    if (!this.userData.selectTenant) return;
    this.resetData();
    this.pageService.reset();
    this.dataSet = [];
  }

  /**
   * 获取策略列表
   */
  private refreshData() {
    const params = { ...this.model }
    params.createdAtStart = this.$filter.dateRanageFormat(this.model.createdAt).start
    params.createdAtEnd = this.$filter.dateRanageFormat(this.model.createdAt).end
    delete params.createdAt
    this.CaseTurnRecordService
      .queryCaseTurnRecord(params, this.pageService)
      .subscribe(data => {
        this.dataSet = Array.isArray(data) ? data : [];
      });
  }

  private mounted() {
    // this.refreshData();
  }

  private resetData() {
    this.model = {
      caseNumber: "",
      turnProperty: "",
      uid: "",
      createdAt: [this.$common.defaultDate("start", 90, true),this.$common.defaultDate("end", true)]
    };
  }
}
</script>

<style lang="less"></style>
