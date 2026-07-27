<template>
  <el-dialog
    width="700px"
    title="补充材料上传"
    :visible.sync="uploadVisiable"
    :close-on-click-modal="false"
    :close-on-press-escape="false"
    @close="uploadVisiable = false"
    data-area-id="317"
    :data-area-attach-value="rowItem.id"
    :before-close="onBeforeClose"
  >
    <section class="component">
      <el-form
        ref="formRef"
        label-width="80px"
        :model="ruleForm"
        :rules="rules"
      >
        <el-form-item label="文件:" prop="file">
          <el-upload
            class="replenish-upload-modal"
            :headers="headers"
            :action="uploadUrl"
            :data="{ businessNo }"
            ref="upload"
            :on-progress="handleProgress"
            :on-success="handleSuccess"
            :on-error="handleError"
            :on-change="handleBeforeUpload"
            multiple
            :limit="100"
            :file-list="fileList"
            :auto-upload="false"
          >
            <el-button size="small" type="primary" :loading="loading" data-btn-id="318">
              选取文件
            </el-button>
          </el-upload>
          <CommonUpload :fileList="fileList" @handleDelete="handleDelete" />
        </el-form-item>
      </el-form>
      <div class="confirm-button">
        <el-button
          class="bgf"
          :loading="loading"
          @click="uploadVisiable = false"
          data-btn-id="320"
        >
          取 消
        </el-button>
        <el-button @click="handleSubmitForm" :loading="loading" data-btn-id="319">
          确 定
        </el-button>
      </div>
    </section>
  </el-dialog>
</template>
<script lang="ts">
import { Vue, Component, Prop, Watch } from "vue-property-decorator";
import { StorageService } from "~/utils/storage.service";
import app from "~/config/app.config";
import { StrengthenNotary } from "~/services/collection-workbench/strengthen-notary-service";
import { Dependencies } from "~/core/decorator";
import { NetService } from "~/utils/net.service";
import { commonService } from "~/config/server";

@Component({
  components: {
    CommonUpload: () => import("./components/upload-list.vue"),
  },
})
export default class UploadModal extends Vue {
  @Dependencies(StrengthenNotary) private strengthenNotary: StrengthenNotary;

  @Prop({ type: String, default: "" }) private businessNo;
  @Prop({ type: Object, default: () => {} }) private rowItem;

  private uploadVisiable = false;

  private fileList: any = [];

  private loading = false;

  private isButton = true;

  private ruleForm = {
    file: "",
  };

  private rules = {
    file: [{ required: true, message: "请选择文件", trigger: "change" }],
  };

  // 获取上传文件头部信息
  private get headers() {
    const token =
      StorageService.getItem("userToken", StorageService.session) || "";
    return {
      "X-UserToken": token,
    };
  }

  private get uploadUrl() {
    return [
      app.url.server,
      NetService.generateRequestUrl(
        commonService.uploadFileController.replenishFileInfo
      ),
    ].join("/");
  }

  @Watch("uploadVisiable") private changeVisiable(newVal) {
    if (!newVal) {
      this.fileList = [];
      this.loading = false;
      this.ruleForm.file = "";
      (this.$refs["upload"] as HTMLFormElement).clearFiles();
      (this.$refs["formRef"] as HTMLFormElement).resetFields();
    }
  }

  @Watch("fileList") private changeFileList(newVal) {
    if (!newVal.length) {
      (this.$refs["formRef"] as HTMLFormElement).resetFields();
    } else {
      (this.$refs["formRef"] as HTMLFormElement).clearValidate("file");
    }
  }

  private async handleSubmitForm() {
    try {
      const valid = await (this.$refs["formRef"] as HTMLFormElement).validate();
      if (valid) {
        (this.$refs["upload"] as HTMLFormElement).submit();
      }
    } catch (error) {
      console.log(error);
    }
  }

  private handleDelete(file) {
    this.fileList = this.fileList.filter((item) => item.uid !== file.uid);
  }

  private handleProgress(event, file, fileList) {
    this.loading = true;
  }

  private handleBeforeUpload(file) {
    const isLt50M = file.size / 1024 / 1024 < 50;
    if (!isLt50M) {
      this.$message.error("上传文件大小不能超过 50MB!");
      return false;
    }

    if (file.status === "ready") {
      this.ruleForm.file = file;
      this.fileList.push({ ...file });

      const obj = {};
      this.fileList = this.fileList.reduce((a, b) => {
        if (!obj[b.name] && b.status === "ready") {
          obj[b.name] = true && a.push(b);
        }
        return a;
      }, []);
    }
  }

  private handleSuccess(response, file, fileList) {
    this.loading = false;
    this.fileList = fileList;
  }

  private handleError(error, file, fileList) {
    this.loading = false;
    const err = JSON.parse(error.message);
    if (err.message) {
      this.$notify.error(err.message);
    }
    if (file.status === "fail") {
      this.fileList = this.fileList.filter((item) => item.uid !== file.uid);
      this.fileList.push({ ...file });
    }
  }

  private onBeforeClose(done) {
    done();
    window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 317, xBtnId: 321, xAreaAttachValue: this.rowItem.id });
  }
}
</script>

<style lang="less">
.replenish-upload-modal {
  .el-upload-list.el-upload-list--text {
    display: none;
  }
}
</style>
