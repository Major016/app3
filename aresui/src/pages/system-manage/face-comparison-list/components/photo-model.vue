<template>
  <!--查看照片-->
  <section class="component">
    <el-tabs v-model="tabName" @tab-click="handleTabClick">
      <el-tab-pane label="活体照片" name="RETURN">
        <el-image
          ref="PreviewImageModal"
          class="hideImgDiv"
          :src="returnPreviewImg"
          :preview-src-list="[returnPreviewImg]"
        />
      </el-tab-pane>
      <el-tab-pane label="比对源照片" name="COMPARISON">
        <span v-if="rowData.comparisonType === 'HAS_SOURCE'">暂无数据</span>
        <el-image
          ref="PreviewImageModal"
          class="hideImgDiv"
          :src="hasSourcepreviewImg"
          :preview-src-list="[hasSourcepreviewImg]"
          v-else
        />
      </el-tab-pane>
    </el-tabs>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies } from "~/core/decorator";
import { State } from "vuex-class";
import { FaceService } from "~/services/management-service/face.service";
import { Emit, Prop, Ref } from "vue-property-decorator";

@Component({
  components: {},
})
export default class PhoneModel extends Vue {
  @Dependencies(FaceService)
  private faceService: FaceService;

  @Ref("PreviewImageModal") private previewImageModal!: any;

  @State private userData;

  @Prop({ type: Object })
  private rowData: any;

  private tabName = "RETURN";
  private returnPreviewImg = "";
  private hasSourcepreviewImg = "";

  @Emit("close")
  public close() {}

  private handleTabClick(val) {
    this.tabName = val.name;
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

  private viewPhone() {
    this.returnPreviewImg = "";
    this.hasSourcepreviewImg = "";
    this.faceService
      .getRecordPhoto({
        photoTypes: ["RETURN", "COMPARISON"],
        id: this.rowData?.id,
      })
      .subscribe((res) => {
        if (res !== 400 && res !== 422 && res !== 500) {
          const photos = res?.photos || [];
          const returnList = photos.filter(
            (item) => item.photoType === "RETURN"
          );
          if (returnList?.length > 0) {
            const base64Image =
              "data:image/png;base64," + returnList[0].fileBase64;
            this.addWatermark(base64Image).then((watermarkedImage) => {
              this.returnPreviewImg = watermarkedImage;
            });
          }

           const compasionList = photos.filter(
            (item) => item?.photoType === "COMPARISON"
          );
          if (compasionList?.length > 0) {
            const base64Image =
              "data:image/png;base64," + compasionList[0].fileBase64;
            this.addWatermark(base64Image).then((watermarkedImage) => {
              this.hasSourcepreviewImg = watermarkedImage;
            });
          }
        }
      });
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

  private mounted() {
    this.viewPhone();
  }
}
</script>


