<template>
  <!--云手机导入excel-->
  <section class="component">
    <el-form :model="importModel" :rules="rules" ref="form" label-width="110px">
      <el-form-item label="选择填充方式：" align="left" prop="type">
        <el-radio-group size="small" v-model="importModel.type" @change="changeSelecType">
          <el-radio label="add">导入分配</el-radio>
          <el-radio label="remove">导入移除</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="上传文件：" prop="fileIds">
        <el-col :span="9">
          <el-upload ref="upload_case_import" :action="uploadUrl" :headers="headers" :AllowExtension="['xlsx']"
            accept=".xlsx" :multiple="false" :data="uploadData" :on-success="onSucess" :on-error="onError"
            :on-remove="onRemove" :on-change="handleChange" :file-list="fileList" :auto-upload="false">
            <!--   :limit="1" -->
            <el-button size="small" type="primary" icon="el-icon-upload2">点击上传</el-button>
          </el-upload>
        </el-col>
        <el-col :span="15">
          <el-button @click="downloadTemplate" type="text" class="downTemp">下载模板</el-button>
        </el-col>
      </el-form-item>
    </el-form>
    <div class="operate-buttons">
      <el-button @click="close">取消</el-button>
      <el-button @click="commit">确定</el-button>
    </div>
    <el-dialog title="导入提示" v-if="errorVisible" :visible.sync="errorVisible" :append-to-body="true" width="500px">
      <div style="margin-left: 30px">
        <i class="el-icon-error" style="color: red"></i>
        <div style="margin-left: 20px; display: inline-block">
          解析失败，
          <el-button @click="downTxt" type="text">下载错误信息</el-button>。
        </div>
      </div>
    </el-dialog>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies } from "~/core/decorator";
import { State, Getter } from "vuex-class";
import app from "~/config/app.config";
import { NetService } from "~/utils/net.service";
import { domainService } from "~/config/server";
import { StorageService } from "~/utils/storage.service";
import { CloudPhoneAccountService } from "~/services/domain-service/cloud-phone-account-service";
import { Emit, Prop } from "vue-property-decorator";
import ImportNoticeModal from "./import-notice-modal.vue";

@Component({
  components: {},
})
export default class ImportExcelModal extends Vue {
  @Dependencies(CloudPhoneAccountService)
  private CloudPhoneAccountService: CloudPhoneAccountService;

  private fileList: any[] = [];
  private errorVisible = false;
  private errorMsg = [];

  private importModel: any = {
    type: "add",
    fileIds: [],
  };

  private rules: any = {
    type: [{ required: true, message: "请选择填充方式", trigger: "change" }],
    fileIds: [{ required: true, message: "请导入", trigger: "change" }],
  };

  private get uploadData() {
    return {
      type: this.importModel.type,
    };
  }

  @Emit("refreshList")
  public refreshList() { }

  @Emit("close")
  public close() { }

  @Emit("refresh")
  public refresh() { }

  private mounted() { }

  private changeSelecType() {
    this.fileList = [];
    this.errorMsg = [];
  }

  private downTxt() {
    if (this.errorMsg) {
      const newArr =
        this.errorMsg &&
        this.errorMsg.map((item) => {
          return `${item}\n`;
        });
      const blob = new Blob(newArr, { type: "text/plain" });
      const url = window.URL.createObjectURL(blob);
      const a = document.createElement("a");
      a.href = url;
      a.download = "错误信息.txt";
      document.body.appendChild(a);
      a.click();
      document.body.removeChild(a);
      window.URL.revokeObjectURL(url);
    }
  }

  private handleChange(file, fileList) {
    if (file?.status === "fail") {
      this.fileList = [];
      return;
    } else if (file.response) {
      if (file.response.status === "checkError") {
        this.fileList = [];
        return;
      }
    }
    this.fileList = [file];
  }

  /**
   * 文件上传成功
   */
  private onSucess(res, file) {
    console.log(res, file);
    if (res.status === "checkError") {
      this.errorMsg = res.message;
      this.errorVisible = true;
      this.fileList = [];
      return;
    } else {
      this.errorVisible = false;
      this.refresh();
      this.close();
      this.$message.success(
        this.importModel.type === "add" ? "批量导入成功" : "批量移除成功"
      );
    }
  }

  /**
   * 上传失败
   */
  private onError(err) {
    console.log(err, "err");
    if (err.message) {
      try {
        const msg = JSON.parse(err.message);
        this.$message.error(msg.message);
      } catch (e) {
        this.$message.error("批量导入失败");
      }
    }
  }

  /**
   * 移除文件
   */
  private onRemove(file, fileList) {
    this.fileList = [];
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
    const url = `${app.url.server}/${NetService.generateRequestUrl(
      domainService.cloudPhoneAccountController.importFile
    )}`;
    return url.replace(/\/\//g, "/");
  }

  /**
   * 下载路径
   */
  private get downloadUrlAdd() {
    return [
      app.url.server,
      NetService.generateRequestUrl(
        domainService.phoneAccountController.getMobileAccountTemplateFile,
        window.encodeURI("云手机导入模板.xlsx")
      ),
    ].join("/");
  }

  /**
   * 下载路径
   */
  private get downloadUrlRemove() {
    return [
      app.url.server,
      NetService.generateRequestUrl(
        domainService.phoneAccountController.getMobileAccountTemplateFile,
        window.encodeURI("云手机移除模板.xlsx")
      ),
    ].join("/");
  }

  /**
   * 下载模板
   */
  private downloadTemplate() {
    const type = this.importModel.type;
    if (type === "add") {
      window.open(`${this.downloadUrlAdd}`, "_self");
    } else if (type === "remove") {
      window.open(`${this.downloadUrlRemove}`, "_self");
    }
  }

  /**
   * 上传
   */
  private commit() {
    console.log("this.fileList", this.fileList);
    if (this.fileList.length === 0) {
      this.$message.error("请上传文件");
      return;
    }
    (this.$refs.upload_case_import as any).submit();
  }
}
</script>

<style lang="less" scoped>
.operate-buttons {
  margin-top: 50px;
  text-align: right;
}

.downTemp {
  line-height: 0px;
}
</style>
