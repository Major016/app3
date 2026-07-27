<!-- 电子律师函 -->
<template>
  <div class="tab-wrapper" ref="lawyer-tab" data-area-id="261" :data-area-attach-value="getCaseNumber">
    <el-table :data="letterList" height="250" size="small" class="out-table">
      <el-table-column
        label="电子律师函流水号"
        prop="lawyerLetterSerial"
        align="center"
        :show-overflow-tooltip="true"
      ></el-table-column>
      <el-table-column
        label="电子律师函发送短信时间"
        prop="sendMsgTime"
        align="center"
        :show-overflow-tooltip="true"
      ></el-table-column>
      <el-table-column
        label="首次查阅时间"
        prop="openLawyerLetterFirstTime"
        align="center"
        :show-overflow-tooltip="true"
      ></el-table-column>
      <el-table-column
        label="操作"
        align="center"
        :show-overflow-tooltip="true"
      >
        <template slot-scope="scope">
          <el-button v-if="!scope.row.showmodal" @click="changeModal(scope.row.lawyerLetterDownloadUrl)" type="text" data-btn-id="262" :data-btn-attach-value="scope.row.lawyerLetterSerial">查看模版</el-button>
          <a v-else :href="scope.row.lawyerLetterDownloadUrl" data-btn-id="263" :data-btn-attach-value="scope.row.lawyerLetterDownloadUrl">{{scope.row.lawyerLetterSerial}}</a>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      :current-page="page"
      layout="total, sizes, prev, pager, next, jumper"
      :page-size="size"
      :page-sizes="pageSizeOpts"
      :total="total"
      @current-change="pageIndexChange"
      @size-change="pageSizeChange"
      size="small"
      style="margin: 10px 0; text-align: right"
    ></el-pagination>
    <el-dialog
      show-close
      title=""
      :visible.sync="visible"
      append-to-body
      width="870px"
    >
      <el-image style="width: 100%" :src="imgUrl" />
    </el-dialog>
  </div>
</template>

      <script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { CaseInfoSpaceService } from "~/services/collection-workbench/case-info-space.service";
import { State } from "vuex-class";
import { Prop } from "vue-property-decorator";

@Component({
  components: {},
})
export default class LawterLetterTab extends Vue {
  @Prop() private readInfo;

  private imgUrl = require("~/assets/images/common/lawyers_letter.jpg");
  private visible: any = false;
  private pdfsrc: any = "";
  private letterList: any = [];
  private page: any = 1;
  private size: any = 10;
  private total: any = 0;
  private pageSizeOpts: any[] = [10, 20, 30, 50];

  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(CaseInfoSpaceService) private caseInfoSpaceService: CaseInfoSpaceService;
  @State private userData: any;

  private get getCaseNumber() {
    return this.$route.params.id || this.readInfo.caseNumber
  }

  private created() {
    this.refresh();
  }

  private mounted() {
    (this.$refs["lawyer-tab"] as any).oncopy = () => {
      if (this.userData.isOpenPaste) {
        return true;
      } else {
        this.$message.info("禁止复制！");
        return false;
      }
    };
  }

  private refresh() {
    const params = {
      caseNumber: this.$route.params.id || this.readInfo.caseNumber,
      page: this.page - 1,
      size: this.size,
    };
    this.caseInfoSpaceService.lawyerLetterList(params).subscribe((res) => {
      if (Array.isArray(res.content)) {
        res.content.map((item) => {
          item.showmodal = false;
        });
      }
      this.letterList = Array.isArray(res.content) ? res.content : [];
      this.total = +res.totalElements;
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

  private changeModal(url) {
    this.visible = true;
    this.pdfsrc = url;
  }
}
</script>

      <style lang='less' scoped>
/deep/.el-table--scrollable-x .el-table__body-wrapper {
  overflow-y: auto;
}
</style>
