<!-- 历史委外 -->
<template>
  <div class="tab-wrapper" v-loading="loading" ref="AI-tab">
    <time-search :formModelOption="formModelOption" timeName="委外开始时间" :searchTime="refresh" @searchDate="getSearchDate" ref="time-search"></time-search>
    <el-table :data="flowList" size="small" class="out-table" style="margin-top: 10px;">
      <el-table-column prop="batchCode" label="批次号" align="center"></el-table-column>
      <el-table-column prop="status" label="委外状态" align="center"></el-table-column>
      <el-table-column prop="overduePeriod" label="委外时逾期天数" align="center" show-overflow-tooltip width="200"></el-table-column>
      <el-table-column prop="allActualAmount" label="委外时贷款总额" align="center" show-overflow-tooltip></el-table-column>
      <el-table-column prop="unitName" label="外包公司" align="center" show-overflow-tooltip></el-table-column>
      <el-table-column prop="confirmOutDate" label="委外开始日期" align="center" show-overflow-tooltip></el-table-column>
      <el-table-column prop="endDate" label="计划收回日期" align="center" show-overflow-tooltip></el-table-column>
      <el-table-column prop="settleDate" label="实际收回日期" align="center" show-overflow-tooltip></el-table-column>
      <el-table-column prop="batchCount" label="批次手别" align="center"></el-table-column>
      <el-table-column prop="manualFlag" label="人工标识" align="center" show-overflow-tooltip></el-table-column>
    </el-table>
    <el-pagination :current-page="pageIndex" layout="total, sizes, prev, pager, next, jumper" :page-size="pageSize" :page-sizes="pageSizeOpts" :total="total" @current-change="pageIndexChange" @size-change="pageSizeChange" size="small" style="margin: 10px 0; text-align: right;"></el-pagination>
  </div>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { CaseFollowSpaceController } from "~/services/collection-workbench/case-follow-space.service";
import { HistoryWorkbenchService } from '~/services/collection-workbench/history-workbench.service'
import { namespace, State } from "vuex-class";
import TimeSearch from "~/components/common/time-search.vue";
import axios from "axios";

const SoftphoneMutations = namespace("softphone");
const CollectionWorkbenchStore = namespace('collection-workbench');

@Component({
  components: {
    TimeSearch,
  }
})
export default class HistoryOutresource extends Vue {
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(CaseFollowSpaceController)
  private caseFollowSpaceController: CaseFollowSpaceController;
  @Dependencies(HistoryWorkbenchService) private historyWorkbenchService: HistoryWorkbenchService

  @State private telCodeList;
  @State private userData;

  @CollectionWorkbenchStore.State private caseInfo;

  private flowList = [];

  private startTime = "";

  private endTime = "";

  private formModelOption: any = {
  };

  private pageIndex: any = 1;


  private pageSize: any = 10;

  private pageSizeOpts: any[] = [10, 20, 30, 50, 100, 200];

  private total: any = 0;
  private loading = false

  private mounted() {
    (this.$refs['AI-tab'] as any).oncopy=() => {
      if (this.userData.isOpenPaste) {
        return true;
      } else {
        this.$message.info('禁止复制！');
        return false;
      }
    };
    this.refresh();
  }

  private getSearchDate(date) {
    const passdata = { ...date };
    this.startTime = passdata.date ? passdata.date[0] : "";
    this.endTime = passdata.date ? passdata.date[1] : "";
  }

  private refresh(index?) {
    if (!index) {
      this.pageIndex = 1;
      this.pageSize = 10;
    }
    
    const timeSearch: any = this.$refs["time-search"];
    const params = {
      startDate: timeSearch.formInline.date
        ? timeSearch.formInline.date[0]
        : "",
      endDate: timeSearch.formInline.date ? timeSearch.formInline.date[1] : "",
      custId: this.$route.params.id,
      uid: this.$route.query.uid,
      pageNum: this.pageIndex - 1,
      pageSize: this.pageSize
    };
    if (params.endDate && new Date(params.endDate).getTime() - new Date(params.startDate).getTime() > 31536000000) {
      this.$message('时间跨度不能超过1年！');
      return;
    }
    if (!params.endDate) {
      params.endDate = this.$common.getDateString().replace(/\//g, '-') + ' 23:59:59'
      params.startDate = new Date(new Date(params.endDate).getTime() - 31536000000).toLocaleDateString().replace(/\//g, '-') + ' 00:00:00'
    }
    this.loading = true
    this.historyWorkbenchService
            .queryOutHistoryCustDetail(params)
            .subscribe(data => {
                this.flowList = data.infoList;
                this.total = data.recordTotalCount;
                this.loading = false
            });
  }

  private pageIndexChange(val) {
    this.pageIndex = val;
    this.refresh(1);
  }

  private pageSizeChange(val) {
    this.pageSize = val;
    this.refresh(1);
  }

}
</script>

<style lang="less" scoped>
</style>
