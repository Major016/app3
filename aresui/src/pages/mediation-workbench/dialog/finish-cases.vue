<!-- 调解结案 -->
<template>
  <section class="component" v-loading="loading">
    <el-form :model="telModel" :rules="rules" label-width="120px" ref="form">
      <el-row>
        <el-col :span="12">
          <el-form-item label="申请人：">{{ caseInfo.applyName }}</el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="客户姓名：">{{ caseInfo.customerName }}</el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="12">
          <el-form-item label="调解案件号：">{{ caseInfo.medNo }}</el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="申请调解总金额：">{{ caseInfo.medMoney }}</el-form-item>
        </el-col>
      </el-row>
      <el-form-item label="调解结果：" prop="medStatus">
        <el-radio-group v-model="telModel.medStatus">
          <el-radio label="SUCCESS">调解成功</el-radio>
          <el-radio label="FAIL">调解失败</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="结案说明：" prop="resolvedMsg">
        <el-input type="textarea" v-model.trim="telModel.resolvedMsg" :rows="5" :maxlength="300" show-word-limit></el-input>
      </el-form-item>
      <el-form-item label="上传附件：" prop="fileId">
        <el-upload
          ref="upload"
          :limit="1"
          :on-remove="handleRemove"
          :on-change="handleChange"
          :on-progress="handleProgress"
          :on-success="handleSuccess"
          :on-error="handleError"
          class="upload-demo"
          :headers="headers"
          :data="{ category: 'MED_CLOSE' }"
          :action="uploadUrl"
          :file-list="fileList"
          :before-upload="beforeUpload"
        >
          <el-button
            :loading="loading"
            :disabled="telModel.fileId !== ''"
            size="small"
            type="primary"
            >点击上传</el-button
          >
          <div slot="tip" class="el-upload__tip">
            <!-- 只能上传jpg/jpeg/png文件，且不超过20MB -->
          </div>
        </el-upload>
      </el-form-item>
      <div style="margin-left: 50px;">
        <i class="icon el-icon-info"></i> 确认发起结案申请吗？</div>
    </el-form>
    <div class="confirm-button">
      <el-button class="bgf" @click="close" data-btn-id="380">取消</el-button>
      <el-button @click="save" data-btn-id="379">保存</el-button>
    </div>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies } from "~/core/decorator";
import { MedCaseInfoSpaceService } from "~/services/mediation-workbench/case-info-space.service";
import { MedCaseFollowSpaceController } from "~/services/mediation-workbench/case-follow-space.service";
import { ConstantConfigService } from "~/services/management-service/constantconfig.service";
import { namespace } from "vuex-class";
import { Prop, Watch } from "vue-property-decorator";
import { StorageService } from "~/utils/storage.service";
import app from "~/config/app.config";
import { NetService } from "~/utils/net.service";
import { commonService } from "~/config/server";
import { RoleService } from "~/services/management-service/role.service";

const MediationWorkbenchStore = namespace("mediation-workbench");
const SoftphoneMutations = namespace("softphone");

const validHomePhone = (rule, value, callback) => {
  if (/^\d{0,12}$/.test(value)) {
    callback();
  } else {
    callback(new Error("请输入正确的固话"));
  }
};

@Component({
  components: {},
})
export default class MedCloseCase extends Vue {
  @Dependencies(MedCaseInfoSpaceService)
  private medCaseInfoSpaceService: MedCaseInfoSpaceService;
  @Dependencies(MedCaseFollowSpaceController)
  private caseFollowSpaceController: MedCaseFollowSpaceController;
  @Dependencies(ConstantConfigService)
  private constantConfigService: ConstantConfigService;
  @Dependencies(RoleService) private roleService: RoleService;

  @MediationWorkbenchStore.State private caseInfo;

  @SoftphoneMutations.State private incomingInfo;

  // @Prop({ type: Number }) private caseInfo;
  private loading = false;

  private rules: any = {
    medStatus: { required: true, message: "请选择调解结果" },
    resolvedMsg: { required: true, message: "请输入结案说明" }
  };
  private acceptType = [".jpg", ".jpeg", ".png"];

  private telModel: any = {
    contName: "",
    contactRelation: "",
    socialRelation: "",
    contValue: "",
    contactRelationCode: "",
    socialRelationCode: "",
    applyReason: "",
    fileId: "",
    medStatus: "",
    resolvedMsg: "",
  };

  private mobSourceOps = [];

  private fileList = [];

  private socialRelationList = [];
  private isLoadCurTel = false;
  private form: any = {
    // caseNumber: "",
    contName: "",
    telephone: "",
    followContent: "",
    mobSource: "",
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
        commonService.uploadFileController.commonUploadFile
      ),
    ].join("/");
  }

  private created() {
    // this.getConstant();
  }

  private beforeUpload(file) {
    const fileName = file.name.substring(file.name.lastIndexOf("."));
    const lowerFileName = fileName.toLowerCase?.();
    if (!this.acceptType.includes(lowerFileName)) {
      this.$message.error("文件类型错误，请重新上传");
      return false;
    }
    const isLt20M = file.size / 1024 / 1024 < 20;
    if (!isLt20M) {
      this.$message.error("上传文件大小不能超过 20MB!");
      return false;
    }
  }

  private handleProgress() {
    this.loading = true;
  }

  private handleSuccess() {
    this.loading = false;
  }

  private handleError() {
    this.loading = false;
  }

  private handleChange(file) {
    console.log("filefilefilefile", file);
    if (file.status === "success" && file.response.fileId) {
      this.telModel.fileId = file.response.fileId;
    }
  }

  private handleRemove(file, fileList) {
    if (fileList.length === 0) {
      this.telModel.fileId = "";
    }
  }

  private save() {
    const form: any = this.$refs.form;
    form.validate((valid) => {
      if (valid) {
        console.log('debug this.medCaseInfoSpaceService', this.medCaseInfoSpaceService)
        this.medCaseInfoSpaceService.medCaseClose({
            medNo: this.caseInfo.medNo,
            ...this.telModel,
          })
          .subscribe((res) => {
            if (res.result === "200") {
              this.$emit("close");
              this.$message.success(res.msg);
            }
          });
      }
    });
  }

  private loadCurrentTel() {
    if (this.rules.contValue.length > 1) {
      this.rules.contValue.pop();
    }
    this.isLoadCurTel = true;
    this.telModel.contValue = this.form.telephone;
  }

  private close() {
    this.reset();
    this.$emit("close");
  }

  private reset() {
    this.rules.contValue = [
      { required: true, message: "请输入电话号码", trigger: "blur" },
      { validator: this.$validator.phoneNumber, trigger: "blur" },
    ];
    this.isLoadCurTel = false;
    const form: any = this.$refs.form;
    form.resetFields();
  }
}
</script>

<style lang='less' scoped>
.tag-wrapper {
  overflow-x: auto;
}
.tel-code {
  margin: 0 10px;
  cursor: pointer;
  &:first-child {
    margin-left: 0;
  }
  &:last-child {
    margin-right: 0;
  }
}
.search-ipt {
  margin-top: 20px;
}
.fixed-btn {
  margin-left: 10px;
}
</style>
