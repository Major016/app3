<template>
  <section class="image-text">
    <div class="flex-box">
      <div class="left-intro">凭证:</div>
      <el-table :data="tableData" border style="width: 100%">
        <el-table-column prop="name" label="附件名称"> </el-table-column>
        <el-table-column fixed="right" label="操作" width="200">
          <template slot-scope="scope">
            <el-button
              v-if="canShow(scope.row)"
              @click="handleShowImage(scope.row)"
              type="text"
              size="small"
              >查看</el-button
            >
            <el-button
              v-if="canShowImg(scope.row)"
              @click="handleSimilarityQuery(scope.row)"
              type="text"
              size="small"
              >相似度查询</el-button
            >
            <el-button
              @click="downloadResource(scope.row)"
              type="text"
              size="small"
              >下载</el-button
            >
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 预览弹窗 -->
    <el-dialog
      title="查看凭证"
      :visible.sync="dialog.preview"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      append-to-body
      width="900px"
    >
      <div class="print-preview" style="text-align: center">
        <el-image :src="conTractContent"></el-image>
      </div>
    </el-dialog>
    <el-dialog
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      :show-close="false"
      :visible.sync="similarityDialog"
      append-to-body
      title="相似度查询"
      width="700px"
      destroy-on-close
    >
      <similarity-query
        v-if="similarityDialog"
        :uid="rowInfo.uid"
        scene="工单处理2"
        :base64Code="currBase64"
        @close="similarityDialog = false"
      />
    </el-dialog>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies } from "~/core/decorator";
import { CaseWorkorderPageService } from "~/services/domain-service/case-workorder-page.service";
import { Prop } from "vue-property-decorator";
import SimilarityQuery from "~/components/similarity-query/index.vue";

@Component({
  components: {
    SimilarityQuery,
  },
})
export default class ImageText extends Vue {
  @Dependencies(CaseWorkorderPageService)
  private caseWorkorderPageService: CaseWorkorderPageService;

  private tableData: any = null;
  private similarityDialog = false;
  private currBase64 = "";
  private dialog: any = {
    preview: false,
  };
  private conTractContent: any = "";

  @Prop({ type: Object, default: null }) private rowInfo;
  @Prop() private status;
  @Prop() private position;

  private handleShowImage(row) {
    this.dialog.preview = true;
    this.conTractContent = row.base64;
  }

  private downloadResource(row) {
    const a = document.createElement("a");
    const attrDownload = document.createAttribute("download");
    attrDownload.value = row.name;
    a.attributes.setNamedItem(attrDownload);
    a.href = row.base64;
    a.click();
  }

  private canShow(row) {
    const keyArr = [".jpg", ".jpeg", ".png", ".pdf"];
    return keyArr.includes(row.minetype);
  }
  private canShowImg(row) {
    const keyArr = [".jpg", ".jpeg", ".png"];
    if (this.position === "approvalWorkOrder") {
      return false;
    }
    return !!(keyArr.includes(row.minetype) && this.status);
  }

  private getData() {
    const params = {
      bpmNo: this.rowInfo.bpmNo,
      uid: this.rowInfo.uid,
    };
    this.caseWorkorderPageService
      .queryCertificateList(params)
      .subscribe((data) => {
        this.tableData = Array.isArray(data) ? data : [];
      });
  }

  private mounted() {
    this.getData();
  }

  private handleSimilarityQuery(row) {
    this.similarityDialog = true;
    this.currBase64 = row.base64;
  }
}
</script>
<style lang="less" scoped>
.flex-box {
  display: flex;
  padding-left: 100px;
}
.image-text .left-intro {
  width: 105px;
  text-align: left;
}
.image-text {
  max-height: 320px;
  overflow: auto;
}
</style>
