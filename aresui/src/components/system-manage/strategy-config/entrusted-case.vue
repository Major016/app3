<template>
  <!--选择受托方-->
  <section class="component entrusted-case">
    <data-box :data="dataSet" :selectionList.sync="selectionList" :page="pageService">
      <template slot="columns">
        <!--数据列区域-->
        <el-table-column prop="outsName" label="受托方" :min-width="$helper.getColumnWidth(3)"></el-table-column>
        <el-table-column prop="caseNum" label="案件数量" :min-width="$helper.getColumnWidth(4)"></el-table-column>
        <el-table-column prop="settleNum" label="结清数量" :min-width="$helper.getColumnWidth(4)"></el-table-column>
        <el-table-column prop="successRate" label="历史催收成功率" :min-width="$helper.getColumnWidth(5)" :formatter="row => $filter.toPercent(row.successRate)">
        </el-table-column>
        <el-table-column prop="settleAmount" label="结清总金额(万)" :min-width="$helper.getColumnWidth(4)"></el-table-column>
      </template>
    </data-box>
    <div class="operate-buttons">
      <el-button @click="emitClose">取 消</el-button>
      <el-button @click="confirm" :disabled="selectionList.length === 0">确定</el-button>
    </div>
  </section>
</template>
<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import DataBox from "~/components/common/data-box.vue";
import { Emit, Prop } from "vue-property-decorator";
import { PageService } from "~/utils/page.service";
import { Dependencies } from "~/core/decorator";
import { OutsourceStayService } from "~/services/domain-service/outsource-stay-manage.service";


@Component({
  components: {
  }
})
export default class EntrustedCase extends Vue {
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(OutsourceStayService)
  private outsourceStayService: OutsourceStayService;
  private selectionList: any[] = []; //选中的数据
  private dataSet: any[] = []; //受托方列表数据

  private dialog = {
    caseDistribution: false
  }

  /**
   * 是否全部数据
   */
  @Prop({ required: true })
  private isLawsuit: boolean;

  @Emit("close")
  private emitClose() {
    this.selectionList = [];
    this.refresh();
  }


  @Emit('success')
  private emitSuccess(val) { }

  private refresh() {
    // 默认加载列表
    this.outsourceStayService
      .searchOutsourcePreview(this.isLawsuit, this.pageService)
      .subscribe(data => {
        this.dataSet = data;
      });
  }

  // private mounted() {
  //   this.refresh();
  // }

  private get commissionIds() {
    return this.selectionList.map(v => v.outsourceId)
  }

  private onClose() {
    this.dialog.caseDistribution = false
    this.emitClose()
  }
  private confirm(){
    if(this.selectionList.length===0){
      this.$message("请选择受托方")
      return
    }
    this.emitSuccess(this.selectionList)

  }

}
</script>
<style lang="less" scoped>
</style>
