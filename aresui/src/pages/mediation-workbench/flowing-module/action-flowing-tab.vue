<!-- 行动流水 -->
<template>
  <div class="tab-wrapper" ref="action-tab" data-area-id="335" :data-area-attach-value="caseNumber">
    <time-search :searchTime="refresh" @searchDate="getSearchDate" ref="time-search"  :traceValues="searchFormTraceValues"></time-search>
    <el-table :data="list" size="small" class="out-table" style="margin-top: 10px;">
      <el-table-column label="操作时间" prop="createdAt" align="center" width="200px"></el-table-column>
      <el-table-column label="行动码" prop="actionCodeParaphrase" align="center" width="150px"></el-table-column>
      <el-table-column label="操作人" prop="operatorRealName" align="center" width="150px"></el-table-column>
      <el-table-column label="备注" prop="remark" align="center" :show-overflow-tooltip="true"></el-table-column>
    </el-table>
    <el-pagination :current-page="pageIndex" layout="total, sizes, prev, pager, next, jumper" :page-size="pageSize" :page-sizes="pageSizeOpts" :total="total" @current-change="pageIndexChange" @size-change="pageSizeChange" size="small" style="margin: 10px 0; text-align: right;"></el-pagination>
  </div>
</template>

<script lang="ts">
import Vue from 'vue';
import Component from 'vue-class-component';
import TimeSearch from '~/components/common/time-search.vue';
import { Dependencies } from "~/core/decorator"
import { PageService } from "~/utils/page.service";
import { MedCaseFollowSpaceController } from "~/services/mediation-workbench/case-follow-space.service";
import {State} from "vuex-class";
import { Prop } from "vue-property-decorator";

@Component({
  components: {
    TimeSearch
  }
})
export default class ActionFlowingTab extends Vue {
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(MedCaseFollowSpaceController) private caseFollowSpaceController: MedCaseFollowSpaceController;
  @State private userData: any;

  @Prop({ default: '' }) private caseNumber;

  private list = [];

  private startTime = '';

  private endTime = '';

  private pageIndex: any = 1;

  private curPlayIdx:any = -1;

  private pageSize: any = 20;

  private pageSizeOpts: any[] = [20, 40, 60, 100, 200];

  private total: any = 0;

  private searchFormTraceValues = { search: 336, reset: 337 }

  private mounted() {
    (this.$refs['action-tab'] as any).oncopy=() => {
      if (this.userData.isOpenPaste) {
        return true;
      } else {
        this.$message.info('禁止复制！');
        return false;
      }
    };
    this.refresh();
  }

  private refresh(flag = false) {
    const timeSearch:any = this.$refs['time-search'];

    if (!flag) {
      this.pageIndex = 1;
      // this.pageSize = 20;
    }

    const params = {
      caseNumber: this.$route.params.id || this.caseNumber,
      createdAtMin: timeSearch.formInline.date ? timeSearch.formInline.date[0] : '',
      createdAtMax: timeSearch.formInline.date ? timeSearch.formInline.date[1] : '',
      page: this.pageIndex - 1,
      size: this.pageSize
    }
    this.caseFollowSpaceController.queryAction(params).subscribe(res => {
      this.list = res.content;
      this.total = +res.totalElements;
    })
  }

  private getSearchDate(date) {
    const passdata = { ...date }
    this.startTime = passdata.date ? passdata.date[0] : '';
    this.endTime = passdata.date ? passdata.date[1] : '';
  }

  private pageIndexChange(val) {
    this.pageIndex = val;
    this.refresh(true);
  }

  private pageSizeChange(val) {
    this.pageIndex = 1;
    this.pageSize = val;
    this.refresh(true);
  }
}
</script>

<style lang='less' scoped>

</style>
