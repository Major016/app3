<template>
  <!--短信流水查询-->
  <section class="page outsource-commission">
    <data-form :model="model" @onSearch="refreshData" autoSearch :page="pageService">
      <template slot="inputs">
        <el-form-item label="客户号：" prop="caseNumber">
          <el-input v-model.trim="model.caseNumber" clearable></el-input>
        </el-form-item>
        <el-form-item label="UID：" prop="uid">
          <el-input v-model.trim="model.uid" clearable></el-input>
        </el-form-item>
        <el-form-item label="短信码：" prop="templateCode">
          <el-input v-model.trim="model.templateCode" clearable></el-input>
        </el-form-item>
        <el-form-item label="操作时间：" prop="time">
          <el-date-picker type="daterange" :editable="false" value-format="yyyy-MM-dd" v-model="model.time" placeholder="选择日期时间" clearable>
          </el-date-picker>
        </el-form-item>
      </template>
    </data-form>
    <data-box @onPageChange="refreshData" :data="dataSet" :page="pageService" rowKey="id">
      <template slot="columns">
        <el-table-column prop="caseNumber" label="客户号" :min-width="$helper.getColumnWidth(2)" show-overflow-tooltip> </el-table-column>
        <el-table-column prop="uid" label="UID" :min-width="$helper.getColumnWidth(7)" show-overflow-tooltip> </el-table-column>
        <el-table-column prop="customerName" label="客户姓名" :min-width="$helper.getColumnWidth(2)" show-overflow-tooltip> </el-table-column>
        <el-table-column prop="relationName" label="联系人姓名" :min-width="$helper.getColumnWidth(2)" show-overflow-tooltip> </el-table-column>
        <el-table-column prop="customerRelationship" label="社会关系" :min-width="$helper.getColumnWidth(2)" show-overflow-tooltip> </el-table-column>
        <el-table-column prop="phone" label="电话号码" :min-width="$helper.getColumnWidth(2)" show-overflow-tooltip> </el-table-column>
        <el-table-column prop="templateCode" label="短信码" :min-width="$helper.getColumnWidth(2)" show-overflow-tooltip> </el-table-column>
        <el-table-column prop="templateName" label="短信模板标题" :min-width="$helper.getColumnWidth(2.5)" show-overflow-tooltip> </el-table-column>
        <el-table-column prop="smsContent" label="发送内容" :min-width="$helper.getColumnWidth(2)" show-overflow-tooltip> </el-table-column>
        <el-table-column prop="smsStatus" label="状态" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip> </el-table-column>
        <el-table-column prop="operatorRealName" label="操作人" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip> </el-table-column>
        <el-table-column prop="createdAt" label="操作时间" :formatter="row => $filter.dateTimeFormat(row.createdAt)" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip>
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
export default class SmsFlowInquiry extends Vue {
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
    templateCode: "",
    uid: "",
    time: [this.$common.defaultDate("start", 90, true),this.$common.defaultDate("end", true)]
  };

  // 租户切换
  @Watch('userData.selectTenant.tenantName') private updateTenantName(newVal, oldVal) {
    if (!this.userData.selectTenant) return;
    this.resetData();
    this.pageService.reset();
    this.refreshData();
  }

  /**
   * 获取策略列表
   */
  private refreshData() {
    const params = { ...this.model }
    params.startTime = this.$filter.dateRanageFormat(this.model.time).start
    params.endTime = this.$filter.dateRanageFormat(this.model.time).end
    delete params.time
    this.CaseTurnRecordService
      .smsRecordQuery(params, this.pageService)
      .subscribe(data => {
        this.dataSet = Array.isArray(data) ? data : [];

      });
  }

  private mounted() {
    this.refreshData();
  }
  
  private resetData() {
    this.model = {
      caseNumber: "",
      templateCode: "",
      uid: "",
      time: [this.$common.defaultDate("start", 90, true),this.$common.defaultDate("end", true)]
    };
  }
}
</script>

<style lang="less"></style>
