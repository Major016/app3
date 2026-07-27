<!-- 流转流水 -->
<template>
  <div class="tab-wrapper" ref="transfer-tab" data-area-id="339" :data-area-attach-value="caseNumber">
    <div style="float: left; margin-right: 15px; margin-top: 7px;">
      <label>分配属性：</label>
      <el-checkbox-group v-model="turnProperty" :min="1" style="float: right;">
        <el-checkbox label="MAJOR">调解</el-checkbox>
        <el-checkbox label="ASSIST">助理调解</el-checkbox>
      </el-checkbox-group>
    </div>
    <time-search :searchTime="refresh" @searchDate="getSearchDate" @checkboxReset="reset" ref="time-search" :traceValues="searchFormTraceValues"></time-search>
    <el-table :data="list" size="small" class="out-table" style="margin-top: 10px;">
      <el-table-column label="操作时间" prop="createdAt" align="center" width="200px"></el-table-column>
      <el-table-column label="类型" prop="turnGoal" :formatter="(row) => $filter.dictConvert(row.turnGoal, 'TurnGoal')" align="center"></el-table-column>
      <el-table-column label="动作" prop="turnType" :formatter="(row) => $filter.dictConvert(row.turnType, 'TurnType')" align="center"></el-table-column>
      <el-table-column label="队列" prop="queueName" align="center"></el-table-column>
      <el-table-column label="机构" prop="deptName" align="center"></el-table-column>
      <el-table-column label="属性" prop="turnProperty" align="center">
        <template slot-scope="scope">
          <span>{{scope.row.turnProperty === "MAJOR" ? "调解" : scope.row.turnProperty === "ASSIST" ? "助理调解" : ""}}</span>
        </template>
      </el-table-column>
      <el-table-column label="调解员" prop="currentCollectorName" align="center"></el-table-column>
      <el-table-column label="留存到期日" prop="leaveDueDate" align="center"></el-table-column>
      <el-table-column label="操作人" prop="operatorRealName" align="center"></el-table-column>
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
export default class TransferFlowingTb extends Vue {
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(MedCaseFollowSpaceController) private caseFollowSpaceController: MedCaseFollowSpaceController;
  @State private userData: any;
  private list = [];
  @Prop({ default: '' }) private caseNumber;

  private startTime = '';
  private endTime = '';
  private turnProperty = ['MAJOR', 'ASSIST'];
  private pageIndex: any = 1;
  private curPlayIdx:any = -1;
  private pageSize: any = 20;
  private pageSizeOpts: any[] = [20, 40, 60, 100, 200];
  private total: any = 0;
  private searchFormTraceValues = { search: 340, reset: 341 }

  private mounted() {
    (this.$refs['transfer-tab'] as any).oncopy=() => {
      if (this.userData.isOpenPaste) {
        return true;
      } else {
        this.$message.info('禁止复制！');
        return false;
      }
    };
    this.refresh();
  }

  private reset () {
    this.turnProperty = ['MAJOR', 'ASSIST'];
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
      turnProperty: this.turnProperty.length === 1 ? this.turnProperty[0] : '',
      page: this.pageIndex - 1,
      size: this.pageSize
    }
    this.caseFollowSpaceController.getCaseTurnHistory(params).subscribe(res => {
      this.list = res.content;
      this.total = +res.totalElements;
    })
  }

  private getSearchDate(leaveDueDate) {
    const passdata = { ...leaveDueDate }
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
