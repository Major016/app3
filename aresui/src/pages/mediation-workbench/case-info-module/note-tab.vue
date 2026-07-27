<!-- 注记 -->
<template>
  <div class="tab-wrapper" ref="note-tab">
    <el-table :data="notList" height="250" size="small" class="out-table">
      <el-table-column label="注记时间" prop="createdAt" align="center" width="200px"></el-table-column>
      <el-table-column label="注记内容" prop="contents" align="center" :show-overflow-tooltip="true"></el-table-column>
      <el-table-column label="操作人" prop="operatorRealName" align="center" width="200px"></el-table-column>
    </el-table>
    <el-pagination :current-page="page" layout="total, sizes, prev, pager, next, jumper" :page-size="size" :page-sizes="pageSizeOpts" :total="total" @current-change="pageIndexChange" @size-change="pageSizeChange" size="small" style="margin: 10px 0; text-align: right;"></el-pagination>
  </div>
</template>

<script lang="ts">
import Vue from 'vue';
import Component from 'vue-class-component';
import { Dependencies } from "~/core/decorator"
import { PageService } from "~/utils/page.service";
import { MedCaseInfoSpaceService } from "~/services/mediation-workbench/case-info-space.service";
import { State } from "vuex-class";
import { Prop } from "vue-property-decorator";

@Component({
  components: {}
})
export default class NoteTab extends Vue {
  @State(state => state.softphone)
  private softphone;
  private notList = [];
  private page: any = 1;
  private size: any = 10;
  private total: any = 0;
  private pageSizeOpts: any[] = [10, 20, 30, 50];

  @Prop() private readInfo;

  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(MedCaseInfoSpaceService) private medCaseInfoSpaceService: MedCaseInfoSpaceService;
  @State private userData: any;

  /**
   * 初始化
   */
  private created() {
    this.refresh();
  }

  /**
   * 初始化
   */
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

  /**
   * 刷新
   */
  private refresh() {
    const params = {
      caseNumber: this.$route.params.id || this.readInfo.caseNumber,
      page: this.page - 1,
      size: this.size
    }
    this.medCaseInfoSpaceService.caseRemark(params).subscribe(res => {
      this.notList = res.content;
      this.total = +res.totalElements;
    })
  }

  /**
   * 页码改变
   * @param val 值
   */
  private pageIndexChange(val) {
    this.page = val;
    this.refresh();
  }

  /**
   * 页码改变
   * @param val 值
   */
  private pageSizeChange(val) {
    this.page = 1;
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
</style>
