<!-- 导入手机账号 -->
<template>
  <div>
    <el-form :model="model" label-position="right" ref="allocation-form" label-width="120px" class="allocation-form">
      <el-form-item label="下载模板：">
        <el-button @click="downloadTemplate" type="text" style="position: relative; top: -5px;">手机账号模板下载</el-button>
      </el-form-item>
      <el-form-item label="上传分配案件:" prop="uploadCase">
        <el-upload :headers="headers" class="upload-demo" drag :action="uploadUrl" ref="newupload"
          :on-success="onSucess" :on-error="onError" :before-remove="onBeforeRemove" :multiple="false" :limit="1">
          <i class="el-icon-upload"></i>
          <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
          <div class="el-upload__tip" slot="tip">请注意：请根据模板文件填写并上传，每次只能上传一个文件，且最大条数为300;</div>
        </el-upload>
        <div v-show="errorBtn" style="margin-top: 10px;">上传失败，<span @click="downloadErrorInfo"
            style="color: red; cursor: pointer;">下载错误原因</span></div>
      </el-form-item>
    </el-form>
    <div class="operate-buttons">
      <el-button :disabled="!file" @click="saveConfig(selectionList)">保存</el-button>
      <el-button @click="close()" class="bgf">取消</el-button>
    </div>
  </div>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Prop, Emit } from "vue-property-decorator";
import { Dependencies } from "~/core/decorator";
import { DepartmentService } from "~/services/management-service/department.service";
import { RulesCodeConfigService } from "~/services/division-service/rules-code-config.service";
import { TelCaseManageService } from "~/services/domain-service/tel-case-manage.service";
import { NetService } from "~/utils/net.service";
import { domainService } from "~/config/server";
import { PhoneAccountService } from "~/services/domain-service/phone-account-service";
import { StorageService } from "~/utils/storage.service";
import app from "~/config/app.config";
import { PageService } from "~/utils/page.service";
import { QueueService } from "~/services/domain-service/queue-manage.service";
import CollectionResource from "~/components/queue-manage/collection-resource.vue";
import axios from "axios";

@Component({
  components: {
    CollectionResource
  }
})
export default class PhoneAccountUpload extends Vue {
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(DepartmentService) private departmentService: DepartmentService;
  @Dependencies(RulesCodeConfigService) private rulesCodeConfigService: RulesCodeConfigService;
  @Dependencies(TelCaseManageService) private telCaseManageService: TelCaseManageService;
  @Dependencies(QueueService) private queueService: QueueService;
  @Dependencies(PhoneAccountService) private PhoneAccountService: PhoneAccountService;

  @Prop() private model: any;
  @Prop() private type: any;
  @Prop() private caseNumbers: any;
  @Prop() private refreshData: any;

  private selectionList: any = [];
  private file: any = null;
  private errorBtn = false;
  private errorMsg = "";

  // 获取上传文件头部信息
  private get headers() {
    const token = StorageService.getItem("userToken", StorageService.session) || "";
    return {
      "X-UserToken": token
    };
  }

  /**
   * 上传路径
   */
  private get uploadUrl() {
    const url = `${app.url.server}/${NetService.generateRequestUrl(domainService.phoneAccountController.checkFile)}`;
    return url.replace(/\/\//g, '/');
  }

  /**
   * 下载路径
   */
  private get downloadUrl() {
    return [
      app.url.server,
      NetService.generateRequestUrl(domainService.phoneAccountController.getMobileAccountTemplateFile, window.encodeURI('工作手机导入模板.xlsx'))
    ].join("/");
  }

  @Emit("close") private close() {
    this.reset();
  }

  /**
   * 清空表单验证
   */
  private reset() {
    const form: any = this.$refs['allocation-form'];
    form.resetFields();
  }

  /**
   * 下载模板
   */
  private downloadTemplate() {
    window.open(`${this.downloadUrl}`, '_self');
  }

  /**
   * 下载错误信息
   */
  private downloadErrorInfo() {
    // this.userService.exportErrorTxt({
    //   errorMsg: this.errorMsg.split(",")
    // }).subscribe(res => {
    //   this.$common.downloadFileByStream(res, '错误信息.txt');
    // })
  }

  /**
   * 上传失败
   */
  private onError(err) {
    if (err.message) {
      try {
        const msg = JSON.parse(err.message);
        this.$notify.error(msg.message);
      } catch (e) {
        this.$notify.error('批量导入失败');
      }
    }
  }

  /**
   * 文件上传成功
   */
  private onSucess(res, file) {
    if (res.errorMsg) {
      this.errorMsg = res.errorMsg;
      this.errorBtn = true;
      return
    } else {
      this.errorBtn = false;
    }
    this.file = file;
  }

  /**
   * 移除文件
   */
  private onBeforeRemove(file, fileList) {
    this.file = null;
  }

  // 导入文件
  private saveConfig() {
    if (this.type === 'uploadAllocation' && !this.file) {
      this.$message.error("请上传分配案件");
      return
    }
    const token = StorageService.getItem("userToken", StorageService.session) || "";
    const formData = new FormData();
    formData.append('file', this.file.raw);
    axios({
      url: `${app.url.server}api/mobileAccount/import`,
      method: 'post',
      data: formData,
      headers: {
        "X-UserToken": token,
        "Content-Type": "multipart/form-data"
      }
    }).then(res => {
      this.refreshData();
      this.$message.success("上传成功！");
      this.close();
    }).catch(err => {
      this.$message.error(err?.response?.data?.message || '上传失败！')
    })
  }

}
</script>

<style lang="less" scoped></style>

<style>
.form-item-alloction .el-select div {
  width: 100% !important;
}
</style>
