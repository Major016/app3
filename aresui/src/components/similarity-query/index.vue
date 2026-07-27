<!-- 相似度查询-->
<template>
  <section class="component" v-loading.fullscreen.lock="fullscreenLoading">
    <data-box :data="list" class="box-table"  >
      <template slot="columns">
        <el-table-column
          label="uid"
          prop="uid"
          :show-overflow-tooltip="true"
        ></el-table-column>
        <el-table-column
          label="相似度"
          prop="similarity"
          :show-overflow-tooltip="true"
        ></el-table-column>
        <el-table-column label="操作" width="100px">
          <template slot-scope="scope">
            <el-button
              type="text"
              :data-btn-attach-value="scope.row.sessionId"
              @click="handleViewImg(scope.row)"
              >查看图片</el-button
            >
          </template>
        </el-table-column>
      </template>
    </data-box>
    <div class="confirm-button">
      <el-button @click="emitClose" data-btn-id="550">关闭</el-button>
    </div>
    <el-image
      v-if="previewImg"
      ref="PreviewImageModal"
      class="hideImgDiv"
      :src="''"
      :preview-src-list="[previewImg]"
    />
  </section>
</template>

<script lang="ts">
import { Vue, Component, Prop, Emit, Ref } from "vue-property-decorator";
import { Dependencies,Inject } from "~/core/decorator";
import DataBox from "~/components/common/data-box.vue";
import { State } from "vuex-class";
import { CollectionWorkbenchService } from "~/services/collection-workbench/collection-workbench.service";

@Component({
  components: {
    DataBox,
  },
})
export default class ScreenRecord extends Vue {
  @Dependencies(CollectionWorkbenchService)
  private collectionWorkbenchService: CollectionWorkbenchService;
  @Prop() private uploadId: any;
  @Prop() private uid: any;
  @Prop() private scene: any;
  @Prop() private base64Code: any;
  @Prop() private imageType: any;
  @Prop() private caseNumber: any;
  @Prop() private similarityList: any;
  @State private userData;
  private list: any = [];
  private previewImg = "";
  private fullscreenLoading = false;
  @Ref("PreviewImageModal") private previewImageModal!: any;

  @Emit("close")
  private emitClose() {
    console.log("---");
  }

  private created() {
    this.refreshData();
  }

  private refreshData() {
    if (!["工单处理", "减免申请"].includes(this.scene)) {
      let scene = this.scene;
      if (scene === "工单处理2") {
        scene = "工单处理";
      }
      const params = {
        uploadId: this.uploadId,
        uid: this.uid,
        base64Code: this.base64Code,
        scene,
        imageType: this.imageType,
        caseNumber: this.caseNumber,
      };
      this.fullscreenLoading = true;
      this.collectionWorkbenchService
        .similarityList(params)
        .subscribe((res) => {
           this.fullscreenLoading = false;
          if (typeof res === "number") {
            return;
          }
          this.list = res || [];
        });
    } else {
      this.list = this.similarityList;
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

  private addWatermark(base64Image: string): Promise<string> {
    return new Promise((resolve, reject) => {
      const img = new Image();
      img.crossOrigin = "Anonymous"; // 确保跨域图片可以加载
      img.src = base64Image;
      img.onload = () => {
        const canvas = document.createElement("canvas");
        const ctx = canvas.getContext("2d");

        if (!ctx) return reject(new Error("Failed to get canvas context"));

        canvas.width = img.width;
        canvas.height = img.height;

        // 绘制图片
        ctx.drawImage(img, 0, 0);

        // 添加斜体水印
        ctx.font = "bold 24px Microsoft JhengHei";
        ctx.fillStyle = "#ff1414ad";
        ctx.textAlign = "left";
        ctx.textBaseline = "middle";

        const watermarkText = `${
          this.userData.realName + this.userData.handCode
        }-${this.timeFormate()}`;
        const textWidth = ctx.measureText(watermarkText).width;
        const textHeight = 70; // 假设字体高度为30px（根据实际字体大小调整）
        const angle = (-20 * Math.PI) / 180; // 逆时针旋转20度
        const horizontalSpacing = 90;
        const verticalSpacing = 90;

        // 计算水印的起始位置
        const startX = -canvas.width;
        const startY = -canvas.height;
        const endX = canvas.width * 2;
        const endY = canvas.height * 2;

        // 铺满水印
        for (let y = startY; y < endY; y += textHeight + verticalSpacing) {
          for (let x = startX; x < endX; x += textWidth + horizontalSpacing) {
            ctx.save();
            ctx.translate(x + textWidth / 2, y + textHeight / 2);
            ctx.rotate(angle);
            ctx.fillText(watermarkText, -textWidth / 2, -textHeight / 2);
            ctx.restore();
          }
        }

        // 将 Canvas 内容转换回 Base64
        resolve(canvas.toDataURL("image/png"));
      };
      img.onerror = (error) => {
        reject(new Error("Failed to load image"));
      };
    });
  }

  private handleViewImg(row) {
    this.fullscreenLoading = true;
    this.collectionWorkbenchService
      .getFileBySimilarityId({ similarityId: row.id })
      .subscribe((res) => {
         this.fullscreenLoading = false;
        if (typeof res === "number") return;
        const base64Image = res;
        this.addWatermark(base64Image).then((watermarkedImage) => {
          this.previewImg = watermarkedImage;
          // 手动触发图片预览
          this.$nextTick(() => {
            this.previewImageModal.clickHandler();
          });
        });
      });
  }
}
</script>

<style lang='less' scoped>
.paginn {
  margin-top: 20px;
  margin-right: 5px;
  text-align: right;
}
.hideImgDiv {
  visibility: hidden;
}
</style>
