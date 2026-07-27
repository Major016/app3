<!-- 案件导入-文件上传校验 -->
<template>
  <div>
    <el-upload
      :headers="headers"
      :action="checkUrl"
      :before-upload="onBeforeUpload"
      :on-success="onSucess"
      :on-error="onError"
      :before-remove="onBeforeRemove"
      :multiple="false"
      :limit="1"
      :data="otherParams"
      :file-list="fileList"
      accept=".xls,.xlsx"
    >
      <el-button>{{ buttonName }}</el-button>
    </el-upload>
    <div v-show="errorBtn">
      <span
        @click="downloadErrorInfo"
        style="color: red; cursor: pointer"
        >校验失败，点击下载查看详情</span
      >
    </div>
  </div>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies, Layout } from "~/core/decorator";
import { Emit, Watch, Prop } from "vue-property-decorator";
import { CaseManager } from "~/services/division-service/bpo-import.service";
import { State } from "vuex-class";
import { UserService } from "~/services/management-service/user.service";

interface CaseImportModel {
  tenantCode?: string,
  outDate?: string,
  fileType?: string
}

@Layout("workspace")
@Component({
  components: {}
})
export default class CaseImport extends Vue {
  @Dependencies(CaseManager) private caseManager: CaseManager;
  @Dependencies(UserService) private userService: UserService;
  @State private userData: any;

  @Prop({ type: Object }) private headers;
  @Prop({ type: String }) private checkUrl;
  @Prop({ type: String }) private buttonName;
  @Prop({ type: Object }) private otherParams;

  private fileList: any = [];
  private errorBtn: boolean = false;
  private errorMsg: string = '';

  @Emit('passFile') private passFile(file, isCheckSuccess) {}
  @Emit('removeFile') private removeFile() {}

  /**
   * 校验文件后缀
   */
  private onBeforeUpload(file) {
    const { size, name } = file;
    if (!/\.(xls|xlsx)$/.test(name.toLowerCase())) {
      this.$message.warning('文件格式错误，请检查后重新上传');
      return false;
    }
    const max = 1024 * 1024 * 10;
    if (size > max) {
      this.$message.warning('文件大小超过10M，请重新上传');
      return false;
    }
  }

  /**
   * 校验完毕
   */
  private onSucess(res, file) {
    const { responseCode: code, responseMsg: msg, message  } = res;
    const { raw } = file;
    if (code === 200) {
      this.$message.success('校验成功');
      this.errorBtn = false;
      this.passFile(raw, true);
    } else if (message) {
      this.errorMsg = message;
      this.errorBtn = true;
      this.passFile(raw, false);
    } else {
      this.$notify.error(msg);
      this.errorBtn = false;
      this.passFile(raw, false);
    }
  }

  /**
   * 校验异常
   */
  private onError(err) {
    // nginx 413，文件大小超过nginx限制
    if (err.status === 413) {
      this.$notify.error('文件大小超过10M，请重新上传');
    }
    const error = JSON.parse(err.message);
    if (error.message) {
      this.$notify.error(error.message);
    }
  }

  /**
   * 下载错误信息
   */
  private downloadErrorInfo() {
    this.userService
      .exportErrorTxt({
        errorMsg: this.errorMsg,
      })
      .subscribe((res) => {
        this.$common.downloadFileByStream(res, "错误信息.txt");
      });
  }

  /**
   * 移除文件
   */
  private onBeforeRemove(file, fileList) {
    this.fileList = fileList;
    this.errorBtn = false;
    this.removeFile();
  }
}
</script>

<style lang='less' scoped>
</style>
