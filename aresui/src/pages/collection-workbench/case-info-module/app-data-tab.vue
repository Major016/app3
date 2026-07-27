<!-- APP端数据 -->
<template>
  <div class="tab-wrapper" ref="app-tab">
    <el-table :data="appData" height="250" size="small" class="out-table">
      <el-table-column label="时间" prop="rcdTim" align="center" :show-overflow-tooltip="true"></el-table-column>
      <el-table-column label="地址一致性" prop="lbsAdr1m" align="center" :show-overflow-tooltip="true"></el-table-column>
      <el-table-column label="起始时间" prop="fstTim" align="center" :show-overflow-tooltip="true"></el-table-column>
      <el-table-column label="结束时间" prop="endTim" align="center" :show-overflow-tooltip="true"></el-table-column>
      <el-table-column label="登录地址" prop="botAppLbs" align="center" :show-overflow-tooltip="true"></el-table-column>
      <el-table-column label="近一个月登录总次数" prop="cntLbs" align="center" :show-overflow-tooltip="true"></el-table-column>
      <el-table-column label="统计次数" prop="cntLad1m" align="center" :show-overflow-tooltip="true"></el-table-column>
      <el-table-column label="是否触发借款页面" prop="isLndPge" align="center" :show-overflow-tooltip="true"></el-table-column>
      <el-table-column label="是否触发还款页面" prop="isRepPge" align="center" :show-overflow-tooltip="true"></el-table-column>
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

@Component({
  components: {}
})
export default class AppDateTab extends Vue {
  @State(state => state.softphone)
  private softphone;
  private appData = [];
  private page: any = 1;
  private size: any = 10;
  private total: any = 0;
  private pageSizeOpts: any[] = [10, 20, 30, 50];

  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(CaseInfoSpaceService) private caseInfoSpaceService: CaseInfoSpaceService;
  @State private userData: any;

  @Prop() private readInfo;

  private created() {
    this.refresh();
  }

  private mounted() {
    (this.$refs['app-tab'] as any).oncopy=() => {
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
      caseNumber: this.$route.params.id || this.readInfo.caseNumber,
      page: this.page - 1,
      size: this.size
    }
    this.caseInfoSpaceService.queryApp(params).subscribe(res => {
      this.appData = res.content;
      this.total = +res.totalElements;
    })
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
/deep/.el-table--scrollable-x .el-table__body-wrapper {
  overflow-y: auto;
}
</style>
