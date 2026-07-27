<template>
  <div>
    <el-dialog
      width="900px"
      title="公证文件查阅"
      append-to-body
      :visible.sync="fileLookVisiable"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      @close="fileLookVisiable = false"
      data-area-id="323"
      :data-area-attach-value="rowItem.id"
      :before-close="onBeforeClose"
    >
      <section class="component">
        <el-form label-width="90px">
          <el-row :gutter="24">
            <el-col :span="10">
              <el-form-item label="订单:"> {{ rowItem.orderNo }} </el-form-item>
            </el-col>
            <el-col :span="10">
              <el-form-item label="公证业务编号:">
                {{ rowItem.applyBusId }}
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item label="文件列表:">
            <data-box
              :data="fileLookList"
              :page="pageService"
              :height="300"
              :hiddenIndex="true"
            >
              <template slot="columns">
                <el-table-column
                  prop="fileName"
                  label="文件名称"
                  show-overflow-tooltip
                />
                <el-table-column prop="fileType" label="文件类型">
                  <template slot-scope="{ row }">
                    {{
                      $filter.dictConvert(row.fileType, "NotaryFileTypeEnum")
                    }}
                  </template>
                </el-table-column>
                <el-table-column prop="stage" label="阶段">
                  <template slot-scope="{ row }">
                    {{ $filter.dictConvert(row.stage, "NotaryStageEnum") }}
                  </template>
                </el-table-column>
                <el-table-column prop="createdAt" label="上传时间" />
                <el-table-column label="操作">
                  <template slot-scope="scope">
                    <el-button
                      v-auth="authControlMethod.lookDetail"
                      type="text"
                      @click="handleClickLookPicture(scope.row)"
                      data-btn-id="326"
                      :data-btn-attach-value="scope.row.id"
                    >
                      点击查看
                    </el-button>
                  </template>
                </el-table-column>
              </template>
            </data-box>
          </el-form-item>
        </el-form>

        <div class="confirm-button">
          <el-button
            class="bgf"
            @click="fileLookVisiable = false"
            data-btn-id="324"
          >
            关 闭
          </el-button>
        </div>
      </section>
      <el-image
        ref="PreviewImageModal"
        class="hideImgDiv"
        :src="''"
        :preview-src-list="previewImg === '' ? ['#'] : [previewImg]"
      />
    </el-dialog>

    <el-dialog
      v-if="pdfVisiable"
      class="pdfViewModal"
      title=""
      append-to-body
      :visible.sync="pdfVisiable"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      @close="pdfVisiable = false"
    >
      <div style="width: 100%" v-loading="!pageCount">
        <PdfView
          v-for="i in pageCount"
          :key="i"
          :page="i"
          :src="previewPdf"
        ></PdfView>
      </div>
    </el-dialog>
  </div>
</template>

<script lang="ts">
import { Vue, Component, Prop, Ref, Watch } from "vue-property-decorator";
import { Dependencies } from "~/core/decorator";
import { StrengthenNotary } from "~/services/collection-workbench/strengthen-notary-service";
import watermark from "~/pages/collection-workbench/case-info-module/user-inform-tab/components/watermark";
import { State } from "vuex-class";
import PdfView from "vue-pdf";
import { authControl } from "../authControl";
import app from "~/config/app.config";
import { StorageService } from "~/utils/storage.service";

@Component({ components: { PdfView } })
export default class RembursementModal extends Vue {
  @Dependencies(StrengthenNotary) private strengthenNotary: StrengthenNotary;

  @State private userData;

  @Prop({ type: Array, default: () => [] }) private fileLookList;
  @Prop({ type: Object, default: () => {} }) private pageService;
  @Prop({ type: Object, default: () => {} }) private rowItem;

  @Ref("PreviewImageModal") private previewImageModal!: any;

  private fileLookVisiable = false;

  private previewImg = "";

  private previewPdf: any = null;

  private pageCount = 0;

  private pdfVisiable = false;

  private get authControlMethod() {
    return authControl(this.$route.query.from);
  }

  @Watch("pdfVisiable") private pdfVisiableChange(newVal, lodVal) {
    if (!newVal) {
      this.previewPdf = "";
      this.pageCount = 0;
    }
  }

  @Watch("fileLookVisiable") private changeVisiable(newVal, lodVal) {
    if (newVal) {
      document.oncontextmenu = () => {
        return false;
      };
    } else {
      document.oncontextmenu = () => {
        return true;
      };
    }
  }

  private timeFormate() {
    const date = new Date();
    const Y: any = date.getFullYear();
    const M =
      date.getMonth() + 1 < 10
        ? "0" + (date.getMonth() + 1)
        : date.getMonth() + 1;
    const D = date.getDate() < 10 ? "0" + date.getDate() : date.getDate();
    return Y + M + D;
  }

  private handleClickLookPicture(row) {
    if (row.type === "pdf") {
      const Pdfsrc = {
        cMapPacked: true,
        cMapUrl: `https://unpkg.com/pdfjs-dist@2.6.347/cmaps/`,
        standardFontDataUrl: `https://unpkg.com/pdfjs-dist@2.6.347/standard_fonts/`,
        url: `${app.url.server}/api/notary/manage/queryFileInfo?id=${row.id}`,
        httpHeaders: {
          "X-UserToken": StorageService.getItem(
            "userToken",
            StorageService.session
          ),
        },
      };
      this.previewPdf = PdfView.createLoadingTask({
        ...Pdfsrc,
      }); //解决中文乱码问题
      this.previewPdf.promise.then((pdf) => {
        this.pageCount = pdf.numPages;
        this.pdfVisiable = true;
      });
    }

    this.strengthenNotary.queryFileInfo({ id: row.id }).subscribe((res) => {
      if (res !== 500 && res !== 422) {
        if (row.type !== "pdf") {
          console.log("el-image", this.previewImageModal);
          const myBlob = new window.Blob([res], { type: `image/${row.type}` });
          const qrUrl = window.URL.createObjectURL(myBlob);
          this.previewImg = qrUrl;
          this.previewImageModal.clickHandler();
        }

        watermark.set(
          `${
            this.userData.realName + this.userData.handCode
          }-${this.timeFormate()}`,
          { color: "red" }
        );
      }
    });
  }

  private onBeforeClose(done) {
    done();
    window.$$TraceSdk?.trace?.({
      label: "关闭icon",
      xAreaId: 323,
      xBtnId: 325,
      xAreaAttachValue: this.rowItem.id,
    });
  }
}
</script>

<style lang="less">
.el-image-viewer__btn.el-image-viewer__close {
  z-index: 2021;
}
.el-image__error {
  display: none;
}
.pdfViewModal {
  .el-dialog {
    margin-top: 0 !important;
  }
  .el-dialog__headerbtn {
    font-size: 22px;
  }
  .el-dialog__body {
    height: 1000px;
    padding: 20px 0 0 0;
  }
}
</style>
