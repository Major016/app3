<template>
  <!--客户标签轨迹查询-->
  <section class="page outsource-commission">
    <data-form :model="model" @onSearch="refreshData" autoSearch :page="pageService">
      <template slot="inputs">
        <el-form-item label="客户号：" prop="caseNumber">
          <el-input v-model.trim="model.caseNumber" clearable></el-input>
        </el-form-item>
        <el-form-item label="客户姓名：" prop="customerName">
          <el-input v-model.trim="model.customerName" clearable></el-input>
        </el-form-item>
        <el-form-item label="本次标签：" prop="currentAt">
          <el-input v-model.trim="model.currentAt" clearable></el-input>
        </el-form-item>
        <el-form-item label="前一次标签：" prop="lastAt">
          <el-input v-model.trim="model.lastAt" clearable></el-input>
        </el-form-item>
        <el-form-item label="更新时间：" prop="updateTime">
          <el-date-picker v-model.trim="model.updateTime" type="daterange" range-separator="-" value-format="yyyy-MM-dd"></el-date-picker>
        </el-form-item>
        <el-form-item label="申请人：" prop="agentName">
          <el-input v-model.trim="model.agentName" clearable></el-input>
        </el-form-item>
      </template>
    </data-form>
    <data-box @onPageChange="refreshData" :data="dataSet" :page="pageService" :hiddenIndex='true' rowKey="id">
      <template slot="columns">
        <el-table-column prop="caseNumber" label="客户号" :min-width="$helper.getColumnWidth(2)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="customerName" label="客户姓名" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
        </el-table-column>
        <!--  :formatter="(row) => $filter.dictConvert(row.commonState,'CommonState')" -->
        <el-table-column prop="lastAt" label="前一次标签" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="currentAt" label="本次标签" :min-width="$helper.getColumnWidth(2)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="lastMaxAt" label="前一次Max标签" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="currentMaxAt" label="本次Max标签" :min-width="$helper.getColumnWidth(2)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="agentName" label="申请人" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="updatedAt" label="更新时间" :formatter="row => $filter.dateTimeFormat(row.updatedAt)" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip>
        </el-table-column>
      </template>
    </data-box>

  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Layout, Dependencies, Auth } from "~/core/decorator";
import { CustomerGroupManageService } from "~/services/domain-service/customer-group-manage.service";
import { PageService } from "~/utils/page.service";
import { State } from "vuex-class";
import { Watch } from "vue-property-decorator";

// @Auth(2329)
@Layout("workspace")
@Component({
  components: {}
})

export default class CustomerLabelTrackQuery extends Vue {
  @Dependencies(CustomerGroupManageService) private customerGroupManageService: CustomerGroupManageService;
  @Dependencies(PageService) private pageService: PageService;
  // 数据列表
  private dataSet: any[] = [];
  // 当前行数据
  private rowData: any = null;
  private modifyData: any = {};
  private model: any = {
    caseNumber: "",
    customerName: "",
    lastAt: "",
    currentAt: "",
    updateTime: [this.$common.defaultDate("start", 90, true),this.$common.defaultDate("end", true)],
    agentName: '',
  };
  @State private userData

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
    this.customerGroupManageService
      .findAllTagLogs(this.paramsHandler(), this.pageService)
      .subscribe(data => {
        this.dataSet = Array.isArray(data) ? data : [];
      });
  }
  private paramsHandler() {
    const params = { ...this.model };
    params.minUpdateTime = this.$filter.dateRanageFormat(
      this.model.updateTime
    ).start;
    params.maxUpdateTime = this.$filter.dateRanageFormat(
      this.model.updateTime
    ).end;
    delete params.updateTime;
    return params;
  }

  private mounted() {
    this.refreshData();
  }

  private resetData() {
    this.model = {
      caseNumber: "",
      customerName: "",
      lastAt: "",
      currentAt: "",
      updateTime: [this.$common.defaultDate("start", 90, true),this.$common.defaultDate("end", true)],
      agentName: '',
    };
  }
}
</script>

<style lang="less"></style>
