<template>
  <section class="component case-excel-import-new">
    <el-form ref="form" :model="importModel" label-width="150px" :rules="rules">
      <el-upload
        class="upload-demo"
        ref="upload"
        :action="uploadUrl"
        :headers="headers"
        :limit="1"
        :accept="'.xlsx'"
        :file-list.sync="fileList"
        :auto-upload="false"
        :on-success="onSuccess"
        :on-error="onError"
      >
        <el-button slot="trigger" size="small" type="primary"
          >选取文件</el-button
        >
      </el-upload>
    </el-form>
    <div class="operate-buttons">
      <el-button @click="emitClose">取消</el-button>
      <el-button @click="submit">上传</el-button>
    </div>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import { Dependencies } from "~/core/decorator";
import { State, Getter, Action, namespace } from "vuex-class";
import { Emit, Component, Prop, Watch } from "vue-property-decorator";
import FileUpload from "~/components/common/file-upload.vue";
import { CustomerGroupManageService } from "~/services/domain-service/customer-group-manage.service";
import { PageService } from "~/utils/page.service";
import { ListRemovedService } from "~/services/domain-service/list-removed.service";
import { importMenuType } from "~/config/enum.config";
import app from "~/config/app.config";
import { NetService } from "~/utils/net.service";
import { domainService } from "~/config/server";
import { StorageService } from "~/utils/storage.service";

@Component({
  name: "case-excel-import",
  components: {
    FileUpload,
  },
})
export default class CaseExcelImportNew extends Vue {
  @State private principalList: any;
  @Dependencies(CustomerGroupManageService)
  private customerGroupManageService: CustomerGroupManageService;
  @Dependencies(ListRemovedService)
  private listRemovedService: ListRemovedService;

  @Prop() private submitType;
  private importModel: any = {};
  private rules: any = {};
  private fileList: any = [];
  @Emit("close")
  private emitClose() {
    this.reset();
    const dataform: any = this.$refs["form"];
    dataform.resetFields();
  }

  @Emit("success")
  private emitSuccess() {
    this.emitClose();
  }

  private reset() {
    const upload = this.$refs["upload"] as any;
    upload.clearFiles();
    this.fileList = [];
  }
  private submit() {
    (this.$refs as any).upload.submit();
    const dataForm: any = this.$refs["form"];
  }

  // 获取上传文件头部信息
  private get headers() {
    const token =
      StorageService.getItem("userToken", StorageService.session) || "";
    return {
      "X-UserToken": token,
    };
  }

  /**
   * 上传路径
   */
  private get uploadUrl() {
    return [
      app.url.server,
      NetService.generateRequestUrl(
        domainService.customerGroupManageController.caseTagBatchAdjust
      ),
    ].join("/");
  }

  private onSuccess(response, file, fileList) {
    if (response.isSuccess === "YES") {
      this.$message.success("上传成功");
      this.emitSuccess();
    } else {
      this.$message.error("上传数据异常");
      this.customerGroupManageService
        .exportErrorTxt({ errorMsg: response.errorMsg })
        .subscribe((data) => {
          this.$common.downloadFileByStream(data, "错误信息.txt");
        });
    }
  }

  private onError(err) {
    const msg = JSON.parse(err.message);
    this.$notify.error({
      title: "",
      message: msg.message,
    });
  }
}
</script>
<style lang="less" scoped>
/deep/.upload-demo {
  text-align: center !important;
}
</style>
