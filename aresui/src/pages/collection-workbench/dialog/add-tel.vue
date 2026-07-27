<!-- 电话总结 -->
<template>
  <section class="component" v-loading="loading">
    <el-form
      :model="telModel"
      :rules="rules"
      label-width="100px"
      ref="form"
      size="small"
    >
      <el-row :gutter="10">
        <el-col :span="12">
          <el-form-item label="姓名：" prop="contName">
            <el-input
              placeholder="请输入姓名"
              v-model="telModel.contName"
              style="width: 180px"
            ></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="号码关系：" prop="contactRelation">
            <el-select
              v-model="telModel.contactRelation"
              placeholder="请选择号码关系"
            >
              <el-option
                v-for="item in contactRelationList"
                :key="item.id"
                :label="item.paramName"
                :value="item.paramName"
              ></el-option>
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="10">
        <el-col :span="12">
          <el-form-item label="社会关系：" prop="socialRelation">
            <el-select
              v-model="telModel.socialRelation"
              placeholder="请选择社会关系"
            >
              <el-option
                v-for="item in socialRelationList"
                :key="item.id"
                :label="item.paramName"
                :value="item.paramName"
              ></el-option>
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="电话类型：" prop="phoneType">
            <el-select
              v-model="telModel.phoneType"
              placeholder="请选择电话类型"
            >
              <el-option label="手机" value="MOBILE"></el-option>
              <el-option label="固话" value="HOME_PHONE"></el-option>
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="10">
        <el-col :span="12">
          <el-form-item label="电话号码：" prop="contValue">
            <el-input
              placeholder="请输入电话号码"
              v-show="isLoadCurTel"
              v-model="form.telephone"
              readonly
            ></el-input>
            <el-input
              placeholder="请输入电话号码"
              v-show="!isLoadCurTel"
              v-model="telModel.contValue"
              style="width: 180px"
            ></el-input>
            <el-button
              @click="loadCurrentTel"
              v-if="$route.query.callType == 1 || $route.query.callType == 9"
              type="text"
              class="fixed-btn"
              >加载当前电话</el-button
            >
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="号码来源：" prop="mobSource">
            <el-select
              v-model="telModel.mobSource"
              placeholder="请选择号码来源"
            >
              <el-option
                v-for="item in mobSourceOps"
                :key="item.id"
                :label="item.paramName"
                :value="item.paramName"
              ></el-option>
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="10">
        <el-col :span="12">
          <el-form-item label="申请原因：" prop="applyReason">
            <el-input
              style="width: 180px"
              type="textarea"
              :rows="2"
              placeholder="请输入申请原因"
              v-model="telModel.applyReason"
              maxlength="50"
              show-word-limit
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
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
              :data="{ category: 'ADD_PERSONAL' }"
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
                只能上传jpg/jpeg/png文件，且不超过20MB
              </div>
            </el-upload>
          </el-form-item>
        </el-col>
      </el-row>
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
import { CaseInfoSpaceService } from "~/services/collection-workbench/case-info-space.service";
import { CaseFollowSpaceController } from "~/services/collection-workbench/case-follow-space.service";
import { ConstantConfigService } from "~/services/management-service/constantconfig.service";
import { namespace } from "vuex-class";
import { Watch } from "vue-property-decorator";
import { StorageService } from "~/utils/storage.service";
import app from "~/config/app.config";
import { NetService } from "~/utils/net.service";
import { commonService } from "~/config/server";
import { RoleService } from "~/services/management-service/role.service";

const CollectionWorkbenchStore = namespace("collection-workbench");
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
export default class AddSummary extends Vue {
  @Dependencies(CaseInfoSpaceService)
  private caseInfoSpaceService: CaseInfoSpaceService;
  @Dependencies(CaseFollowSpaceController)
  private caseFollowSpaceController: CaseFollowSpaceController;
  @Dependencies(ConstantConfigService)
  private constantConfigService: ConstantConfigService;
  @Dependencies(RoleService) private roleService: RoleService;

  @CollectionWorkbenchStore.State private caseInfo;

  @SoftphoneMutations.State private incomingInfo;

  private loading = false;

  private acceptType = [".jpg", ".jpeg", ".png"];

  private telModel: any = {
    contName: "",
    contactRelation: "",
    socialRelation: "",
    phoneType: "MOBILE",
    contValue: "",
    contactRelationCode: "",
    socialRelationCode: "",
    applyReason: "",
    fileId: "",
  };

  private mobSourceOps = [];

  private fileList = [];

  private rules = {
    contName: [{ required: true, message: "请输入姓名", trigger: "blur" }],
    contactRelation: [
      { required: true, message: "请选择号码类型", trigger: "change" },
    ],
    socialRelation: [
      { required: true, message: "请选择社会关系", trigger: "change" },
    ],
    phoneType: [
      { required: true, message: "请选择号码类型", trigger: "change" },
    ],
    contValue: [
      { required: true, message: "请输入电话号码", trigger: "blur" },
      { validator: this.$validator.phoneNumber, trigger: "blur" },
    ],
    mobSource: [
      { required: true, message: "请选择号码来源", trigger: "change" },
    ],
    applyReason: [
      { required: true, message: "请输入申请原因", trigger: "change" },
    ],
  };
  private socialRelationList = [];
  private contactRelationList = [];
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
        commonService.uploadFileController.uploadFileStandard
      ),
    ].join("/");
  }

  @Watch("telModel.phoneType") private changePhoneType(val) {
    if (val === "MOBILE") {
      if (this.rules.contValue.length > 1) {
        this.rules.contValue.pop();
      }
      this.rules.contValue.push({
        validator: this.$validator.phoneNumber,
        trigger: "blur",
      });
    } else if (val === "HOME_PHONE") {
      if (this.rules.contValue.length > 1) {
        this.rules.contValue.pop();
      }
      this.rules.contValue.push({ validator: validHomePhone, trigger: "blur" });
    }
  }

  private created() {
    // this.telModel.caseNumber = this.incomingInfo.caseNumber;
    this.form.caseNumber = this.incomingInfo.caseNumber;
    this.form.contName = this.incomingInfo.name;
    this.form.telephone = this.incomingInfo.ani;
    // this.hasName = !!this.form.contName;
    // this.hasCaseNumber = !!this.form.caseNumber;
    this.getConstant();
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

  private getConstant() {
    this.constantConfigService
      .queryConstant({ parentParamCode: "socialRelation", paramStatus: 1 })
      .subscribe((res) => {
        this.socialRelationList = Array.isArray(res.content) ? res.content : [];
      });
    this.constantConfigService
      .queryConstant({ parentParamCode: "contactRelation", paramStatus: 1 })
      .subscribe((res) => {
        this.contactRelationList = Array.isArray(res.content)
          ? res.content
          : [];
      });
    this.constantConfigService
      .queryConstant({ parentParamCode: "numberSource" })
      .subscribe((res) => {
        this.mobSourceOps = Array.isArray(res.content) ? res.content : [];
      });
  }

  private save() {
    const form: any = this.$refs.form;
    form.validate((valid) => {
      if (valid) {
        const relationV: any = this.contactRelationList.filter((item: any) => {
          return item && item.paramName === this.telModel.contactRelation;
        });
        const socialV: any = this.socialRelationList.filter((item: any) => {
          return item && item.paramName === this.telModel.socialRelation;
        });
        this.telModel.contactRelationCode = relationV[0]?.paramValue;
        this.telModel.socialRelationCode = socialV[0]?.paramValue;
        this.caseInfoSpaceService
          .addPersonalContact({
            caseNumber: this.$route.params.id,
            callType: this.$route.query.callType || 0,
            ...this.telModel,
          })
          .subscribe((res) => {
            if (res.result === "200") {
              this.$emit("close");
              this.$emit("addSuccess");
              this.$message.success(res.description);
            } else if (res.result === "202") {
              this.$message.error(res.description);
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
