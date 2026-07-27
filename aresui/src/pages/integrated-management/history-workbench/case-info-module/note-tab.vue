<!-- 注记 -->
<template>
  <div class="tab-wrapper" ref="note-tab">
    <el-table :data="notList" height="250" size="small" class="out-table">
      <el-table-column label="注记时间" prop="operatorDate" align="center" width="200px"></el-table-column>
      <el-table-column label="注记内容" prop="remark" align="center" :show-overflow-tooltip="true"></el-table-column>
      <el-table-column label="操作人" prop="nickName" align="center" width="200px"></el-table-column>
    </el-table>
    <el-pagination :current-page="page" layout="total, sizes, prev, pager, next, jumper" :page-size="size" :page-sizes="pageSizeOpts" :total="total" @current-change="pageIndexChange" @size-change="pageSizeChange" size="small" style="margin: 10px 0; text-align: right;"></el-pagination>
  </div>
</template>

<script lang="ts">
import Vue from 'vue';
import Component from 'vue-class-component';
import { Dependencies } from "~/core/decorator"
import { PageService } from "~/utils/page.service";
import { CaseInfoSpaceService } from "~/services/collection-workbench/case-info-space.service";
import { State } from "vuex-class";
import { Prop } from "vue-property-decorator";
import { HistoryWorkbenchService } from '~/services/collection-workbench/history-workbench.service'

@Component({
  components: {}
})
export default class HistoryNoteTab extends Vue {
  @State(state => state.softphone)
  private softphone;
  private notList = [];
  private page: any = 1;
  private size: any = 10;
  private total: any = 0;
  private pageSizeOpts: any[] = [10, 20, 30, 50];

  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(CaseInfoSpaceService) private caseInfoSpaceService: CaseInfoSpaceService;
  @Dependencies(HistoryWorkbenchService) private historyWorkbenchService: HistoryWorkbenchService
  @State private userData: any;

  private created() {
    this.refresh();
  }

  private mounted() {
    (this.$refs['note-tab'] as any).oncopy=() => {
      if (this.userData.isOpenPaste) {
        return true;
      } else {
        this.$message.info('禁止复制！');
        return false;
      }
    };
  }

  private refresh() {
    const params = {
      custId: this.$route.params.id,
      uid: this.$route.query.uid,
      pageNum: this.page - 1,
      pageSize: this.size
    }
    console.log(this.$route.params, 'this.$route.params')
    this.historyWorkbenchService
            .queryCustMarkDetail({...params})
            .subscribe(data => {
                this.notList = data?.infoList;
                this.total = data?.recordTotalCount;
            });
  }

  private pageIndexChange(val) {
    this.page = val;
    this.refresh();
  }

  private pageSizeChange(val) {
    this.size = val;
    this.refresh();
  }
}
</script>

<style lang='less' scoped>
.paginn {
  margin-top: 20px;
  text-align: right;
}
/deep/.el-table--scrollable-x .el-table__body-wrapper {
  overflow-y: auto;
}
</style>
