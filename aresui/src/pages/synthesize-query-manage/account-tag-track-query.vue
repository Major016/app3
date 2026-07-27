<template>
  <!-- 数禾 - 客户标签页面 -->
  <section class="page account-tag-track-query">
    <data-form :model="model" :page="pageService" @onSearch="refreshData">
      <template slot="inputs">
        <el-form-item label="账户号" prop="caseNumber">
          <el-input v-model.trim="model.caseNumber" :maxlength="20"></el-input>
        </el-form-item>
        <el-form-item label="客户姓名" prop="personalName">
          <el-input
            v-model.trim="model.personalName"
            :maxlength="20"
          ></el-input>
        </el-form-item>
        <el-form-item label="手机号" prop="phoneNo">
          <el-input v-model.trim="model.phoneNo" :maxlength="20"></el-input>
        </el-form-item>
        <el-form-item label="身份证号" prop="idCard">
          <el-input v-model.trim="model.idCard" :maxlength="20"></el-input>
        </el-form-item>
        <el-form-item label="本次AT" prop="currentAt">
          <el-input v-model.trim="model.currentAt" :maxlength="20"></el-input>
        </el-form-item>
        <el-form-item label="前一次AT" prop="lastAt">
          <el-input v-model.trim="model.lastAt" :maxlength="20"></el-input>
        </el-form-item>
        <el-form-item label="更新时间" prop="updateTime">
          <el-date-picker v-model="model.updateTime" type="daterange">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="申请经办代号" prop="agentCode">
          <el-input v-model.trim="model.agentCode" :maxlength="20"></el-input>
        </el-form-item>
      </template>
    </data-form>
    <data-box :data="dataSet" :page="pageService" @onPageChange="refreshData">
      <template slot="columns">
        <el-table-column prop="caseNumber" label="账户号" :min-width="$helper.getColumnWidth(6)">
          <template slot-scope="scope">
            <el-button type="text" @click="openExecutionPage(scope.row)">{{scope.row.caseNumber}}</el-button>
          </template>
        </el-table-column>
        <el-table-column
          prop="personalName"
          label="客户姓名"
          show-overflow-tooltip
          :min-width="$helper.getColumnWidth(3)"
        >
        </el-table-column>
        <el-table-column
          label="手机号"
          show-overflow-tooltip
          prop="phoneNo"
          :min-width="$helper.getColumnWidth(3)"
        >
        </el-table-column>
        <el-table-column
          label="身份证号"
          prop="idCard"
          show-overflow-tooltip
          :min-width="$helper.getColumnWidth(3)"
        >
        </el-table-column>
        <el-table-column
          label="更新时间"
          prop="updateTime"
          show-overflow-tooltip
          :min-width="$helper.getColumnWidth(6)"
          :formatter="row => $filter.dateTimeFormat(row.updateTime)"
        >
        </el-table-column>
        <el-table-column
          prop="agentCode"
          label="申请经办代号"
          show-overflow-tooltip
          :min-width="$helper.getColumnWidth(3)"
        >
        </el-table-column>
        <el-table-column
          prop="lastAt"
          label="前一次AT"
          show-overflow-tooltip
          :min-width="$helper.getColumnWidth(3)"
        >
        </el-table-column>
        <el-table-column
          prop="currentAt"
          label="本次AT"
          show-overflow-tooltip
          :min-width="$helper.getColumnWidth(3)"
        >
        </el-table-column>
        <el-table-column
          prop="lastMaxAt"
          label="前一次MAX标签"
          show-overflow-tooltip
          :min-width="$helper.getColumnWidth(3)"
        >
        </el-table-column>
        <el-table-column
          prop="currentMaxAt"
          label="本次MAX标签"
          show-overflow-tooltip
          :min-width="$helper.getColumnWidth(3)"
        >
        </el-table-column>
      </template>
    </data-box>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies, Layout } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { SortService } from "~/utils/sort.service";
import { CustomerGroupManageService } from "~/services/domain-service/customer-group-manage.service";
import { MENU_CHANNEL } from "../../config/enum.config"

@Layout("workspace")
@Component({
  components: {}
})
export default class AccountTagTrackQuery extends Vue {
  @Dependencies(PageService)
  private pageService: PageService;
  @Dependencies(SortService)
  private sortService: SortService;
  @Dependencies(CustomerGroupManageService)
  private customerGroupManageService: CustomerGroupManageService;

  private dataSet: any[] = [];

  private model: any = {
    caseNumber: "",
    personalName: "",
    phoneNo: "",
    idCard: "",
    updateTime: [],
    currentAt: "",
    lastAt: "",
    agentCode: ""
  };

  private mounted() {
    this.refreshData();
  }

  private refreshData() {
    this.customerGroupManageService
      .findAllTagLogs(this.paramsHandler(), this.pageService)
      .subscribe(data => {
        this.dataSet = Array.isArray(data) ? data : [];
      });
  }

  /**
   * 进入查看执行页
   */
  private openExecutionPage(row) {
    this.$router.openCaseDetail(row.id, {
      menuChannel: MENU_CHANNEL.Query_case_query,
      hiddenCaseList: true,
      hiddenAction: true
    })
  }

  private paramsHandler() {
    const params = { ...this.model, tagLevel: "AT" };
    params.minUpdateTime = this.$filter.dateRanageFormat(
      this.model.updateTime
    ).start;
    params.maxUpdateTime = this.$filter.dateRanageFormat(
      this.model.updateTime
    ).end;

    delete params.updateTime;
    return params;
  }
}
</script>

<style lang="less" scoped></style>
