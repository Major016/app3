<!-- 资源批量配置 -->
<template>
  <div>
    <el-form :model="model" label-position="right" ref="allocation-form" label-width="120px" class="allocation-form">
      <el-form-item label="下载模板：">
        <el-button @click="downloadTemplate" type="text" style="position: relative; top: -5px;">下载文件模版</el-button>
      </el-form-item>
      <el-form-item label="选择文件:" prop="uploadCase">
        <el-upload accept=".xlsx,.xls,.csv" :headers="headers" class="upload-demo" drag :action="uploadUrl" ref="newupload" :data="getData"
          :on-success="onSucess" :on-error="onError" :before-remove="onBeforeRemove" :multiple="false" :limit="1">
          <i class="el-icon-upload"></i>
          <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
        </el-upload>
        <div v-show="errorBtn" style="margin-top: 10px;">上传失败，<span @click="downloadErrorInfo" style="color: red; cursor: pointer;">下载错误原因</span></div>
      </el-form-item>
      <el-form-item label="类型:">
        <el-radio-group v-model="uploadType" @change="uploadTypeChange">
          <el-radio label="addition">追加</el-radio>
          <el-radio label="cover">覆盖</el-radio>
          <el-radio label="delete">移除</el-radio>
        </el-radio-group>
      </el-form-item>
    </el-form>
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
export default class RulesCodeUpload extends Vue {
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
  private uploadType = "addition";

  // 获取上传文件头部信息
  private get headers() {
    const token = StorageService.getItem("userToken", StorageService.session) || "";
    return {
      "X-UserToken": token
    };
  }

  private uploadTypeChange(val) {
    console.log(val)
  }

  private get getData() {
    return {
      type: this.uploadType
    }
  }

  /**
   * 上传路径
   */
  private get uploadUrl() {
    return [
      app.url.server,
      NetService.generateRequestUrl(domainService.phoneAccountController.checkResource)
    ].join("/");
  }

  /**
   * 下载路径
   */
  private get downloadUrl() {
    return [
      app.url.server,
      NetService.generateRequestUrl(domainService.phoneAccountController.getMobileAccountTemplateFile, window.encodeURI('规则码批量配置模板.xlsx'))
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
      const token = StorageService.getItem("userToken", StorageService.session) || "";
      const formData = new FormData();
      formData.append('file', file.raw);
      formData.append('type', this.uploadType);
      axios({
        url: `${app.url.server}api/caseQueueController/importResource`,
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
      });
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

}
</script>

<style lang="less" scoped>
</style>

<style>
.form-item-alloction .el-select div {
  width: 100% !important;
}
</style>
