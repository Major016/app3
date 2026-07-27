<!-- 批量导入 -->
<template>
  <div class="page">
    <el-form :model="model" ref="batch-import" label-width="100px" align="left">
      <el-form-item label="上传文件：" class="form-item">
        <div class="operation-content">
          <el-upload ref="upload" action="#" :limit="1" :accept="accept" :before-remove="beforeRemove" :http-request="httpRequest"
            :on-change="handleChange" :on-remove="handleRemove" :file-list="model.fileList" :auto-upload="false">
            <el-button slot="trigger" size="small" type="primary">选取文件</el-button>
            <!-- <el-button style="margin-left: 10px;" size="small" type="success" @click="submitUpload">上传到服务器</el-button> -->
          </el-upload>
          <el-button type="text" class="btn" size="small" @click="download">下载导入模板</el-button>
        </div>
        <div style="float: left; margin-right: 15px; margin-top: 7px;">
          <el-radio-group v-model="uploadType" @change="uploadTypeChange">
            <el-radio label="append">追加</el-radio>
            <el-radio label="cover">覆盖</el-radio>
          </el-radio-group>
        </div>
      </el-form-item>
    </el-form>
    <el-button v-show="showErrorBtn" type="text" style="margin-left: 25px; color: red;" @click="downloadErrorInfo">
      上传失败，点击下载错误信息</el-button>
    <div v-show="showMsg" class="msg">说明：请根据模版文件填写并上传，每次只能上传一个文件，且最大条数为20000条</div>
    <div class="dialog-footer">
      <el-button @click="close">取 消</el-button>
      <el-button @click="submitUpload">确 定</el-button>
    </div>
  </div>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies } from "~/core/decorator";
import { Emit, Prop } from "vue-property-decorator";
import { FileUploadService } from "~/services/file-service/file-upload.service";
import { UserService } from "~/services/management-service/user.service";
import { StorageService } from "~/utils/storage.service";
import { managementService } from "~/config/server";
import { NetService } from "~/utils/net.service";
import app from "~/config/app.config";
import axios from "axios";

@Component({
  components: {}
})
export default class BatchImport extends Vue {
  @Dependencies(FileUploadService) private fileUploadService: FileUploadService;
  @Dependencies(UserService) private userService: UserService;

  @Prop() private accept;
  @Prop() private uploadUrl;
  @Prop() private downloadUrl;
  @Prop() private showMsg;

  private model: any = {
    fileList: []
  };
  private uploadType = "append";
  private type = "append";

  private templateSelection: any = {
    fileList: []
  };
  private file: any = null;
  private showErrorBtn = false;
  private errData = "";

  @Emit("close") private close() {
    this.reset();
    this.uploadType = "append"
  };
  @Emit("success") private uploadSuccess() { };

  // 获取上传文件头部信息
  private get headers() {
    const token = StorageService.getItem("userToken", StorageService.session) || "";
    return {
      "X-UserToken": token,
      "Content-Type": "multipart/form-data"
    };
  }
  private get headersv1() {
    const token = StorageService.getItem("userToken", StorageService.session) || "";
    return {
      "X-UserToken": token,
      "Content-Type": "application/json"
    };
  }

  private download() {
    window.open(`${this.downloadUrl}`, '_self');
  }

  private downloadErrorInfo() {
    const exportTxtNew = NetService.generateRequestUrl(managementService.userController.exportTxtNew);
    // const url = [
    //   app.url.server,
    //   `${exportTxt}${exportTxt.indexOf('?') > -1 ? '&' : '?'}text=${this.errData}`
    // ].join("/");
    //const url = `${app.url.server}${exportTxtNew}${exportTxtNew.indexOf('?') > -1 ? '&' : '?'}text=${this.errData}`;
    axios({
      url: `${app.url.server}${exportTxtNew}`,
      method: 'POST',
      headers: this.headersv1,
      data: {"text":this.errData},
      responseType: 'blob'
    }).then(res => {
      const blob = new Blob([res?.data])
      const url = window.URL.createObjectURL(blob)
      const a = document.createElement('a')
      a.href = url;
      a.download = '错误信息.txt'
      a.click()
    })
    // 不调接口下载方式
    // const blob = new Blob([this.errData])
    //   const url = window.URL.createObjectURL(blob)
    //   const a = document.createElement('a')
    //   a.href = url;
    //   a.download = 'error.txt'
    //   a.click()
    // window.open(url, '_self');
  }
  private uploadTypeChange(val) {
    console.log(val)
  }

  private httpRequest(label, type) {
    if (this.model.fileList.length === 0) {
      this.$message.info("请选择文件")
      return
    }
    const formData = new FormData();
    formData.append('file', this.model.fileList[0].raw);
    formData.append('type', this.uploadType);

    axios({
      url: this.uploadUrl,
      method: 'post',
      data: formData,
      headers: this.headers
    }).then(res => {
      const data = res.data;
      if (data.msg === "succeed") {
        this.errData = "";
        this.showErrorBtn = false;
        this.close();
        this.uploadSuccess();
        this.$message.success("上传成功");
        this.uploadType = "append"
      } else {
        this.errData = data.data;
        this.showErrorBtn = true;
      }
    }).catch(err => {
      this.$notify.error(err.response?.data?.message);
    })
  };

  private beforeRemove(){
    this.showErrorBtn = false;
  }

  private submitUpload() {
    const upload: any = this.$refs.upload
    upload.submit();
  }

  private handleRemove(file, fileList) {
    this.model.fileList = fileList;
  }

  private handleChange(file, fileList) {
    this.model.fileList = fileList;
  }

  private reset() {
    this.model.fileList = [];
    this.file = null;
    this.showErrorBtn = false;
    this.errData = "";
  }
}
</script>

<style lang='less' scoped>
.operation-content {
  width: 100%;
  display: flex;
  align-items: center;
  position: relative;

  .btn {
    margin-left: 20px;
    position: absolute;
    left: 100px;
    top: 0;
  }
}

.dialog-footer {
  margin-top: 40px;
  text-align: center;
}

.msg {
  margin-top: 20px;
}
</style>
