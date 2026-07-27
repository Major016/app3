<template>
  <!-- 电话/短信/客户停催 -->
  <section class="component customer-stop-manage">
    <el-form
      :model="stopModel"
      :rules="rules"
      ref="form"
      label-width="90px"
      class="tableInput"
    >
      <el-row>
        <el-col :span="12">
          <el-form-item label="客户姓名:" prop="customerName"
            >{{ stopModel.customerName }}
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="客户号:" prop="caseNumber"
            >{{ stopModel.caseNumber }}
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="停催原因:" prop="applyReason">
            <el-select v-model="stopModel.applyReason">
              <el-option
                v-for="{ id, paramName, paramCode } in socialRelationList"
                :key="id"
                :label="paramName"
                :value="paramCode"
              ></el-option>
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="停催天数:" prop="stopCollectionDays">
            <el-input
              :disabled="stopModel.forever"
              v-model.trim="stopModel.stopCollectionDays"
              @input="stopCollectionDaysChange"
            ></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12" v-auth="this.stopAuth">
          <el-form-item label="是否永久停催:" prop="forever">
            <el-checkbox v-model="stopModel.forever"></el-checkbox>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-form-item label="备注:" label-width="85px" prop="remark">
          <el-col class="widthOne">
            <el-input
              type="textarea"
              v-model="stopModel.remark"
              :rows="3"
              :maxlength="100"
              show-word-limit
            ></el-input>
          </el-col>
        </el-form-item>
      </el-row>
      <el-row v-if="operType">
        <el-form-item label="上传附件：" prop="fileIdEn" class="upload-form">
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
            :data="{ category: 'APPLY_PAUSE_CASE' }"
            :action="uploadUrl"
            :file-list="fileList"
            :before-upload="beforeUpload"
          >
            <el-button
              :loading="loading"
              :disabled="stopModel.fileIdEn !== ''"
              size="small"
              type="primary"
              >点击上传</el-button
            >
            <div slot="tip" class="el-upload__tip">
              只能上传jpg/jpeg/png文件，且不超过20MB
            </div>
          </el-upload>
          <div
            class="familiarity-query"
            v-if="stopModel.fileIdEn !== ''"
            @click="handleSimilarityQuery"
          >
            <a>相似度查询</a>
          </div>
        </el-form-item>
      </el-row>
    </el-form>
    <div class="operate-buttons">
      <el-button @click="close" :data-btn-id="traceValues.cancel"
        >取消</el-button
      >
      <el-button @click="commit" :data-btn-id="traceValues.submit" :disabled="loading"
        >提交</el-button
      >
    </div>
    <el-dialog
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      :show-close="false"
      :visible.sync="similarityDialog"
      append-to-body
      title="相似度查询"
      width="700px"
      destroy-on-close
    >
      <similarity-query
       v-if="similarityDialog"
        :uid="uid"
        scene="停催申请"
        :uploadId="stopModel.fileIdEn"
        @close="similarityDialog = false"
      />
    </el-dialog>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies } from "~/core/decorator";
import { Emit, Prop, Watch } from "vue-property-decorator";
import { CaseOperatorPageService } from "~/services/domain-service/case-operator-page.service";
import { ConstantConfigService } from "~/services/management-service/constantconfig.service";
import { StorageService } from "~/utils/storage.service";
import { NetService } from "~/utils/net.service";
import { Message } from "element-ui";
import { commonService } from "~/config/server";
import app from "~/config/app.config";
import SimilarityQuery from "~/components/similarity-query/index.vue";

@Component({
  components: {
    SimilarityQuery,
  },
})
export default class SmsPhoneCustomerStopManage extends Vue {
  @Dependencies(CaseOperatorPageService)
  private caseOperatorPageService: CaseOperatorPageService;
  @Dependencies(ConstantConfigService)
  private constantConfigService: ConstantConfigService;
  private socialRelationList: any = [];
  @Prop() private stopAuth;
  @Prop({ type: Number, required: true }) private urlid;
  @Prop({ type: Object, default: () => ({}) }) private traceValues: any;
  @Prop() private operType;
  @Prop() private uid;
  private loading = false;
  private fileList = [];
  private acceptType = [".jpg", ".jpeg", ".png"];

  private stopModel: any = {
    caseNumber: "",
    customerName: "",
    applyReason: "",
    stopCollectionDays: "",
    applyCategory: "",
    remark: "",
    contactId: "",
    forever: false,
    fileIdEn: "",
  };
  private similarityDialog = false;
  private rules: any = {
    stopCollectionDays: [
      { required: true, message: "请输入停催天数", trigger: "blur" },
      { pattern: this.$validator.regex.isNumber, message: "请输入正整数" },
    ],
    applyReason: [
      { required: true, message: "请选择停催原因", trigger: "change" },
    ],
    remark: [{ required: true, message: "请填写备注", trigger: "blur" }],
  };

  /**
   * 上传路径
   */
  private get uploadUrl() {
    // 确保路径拼接正确
    return `${app.url.server}${NetService.generateRequestUrl(
      commonService.uploadFileController.commonUploadFile
    )}`;
  }

  // 获取上传文件头部信息
  private get headers() {
    const token =
      StorageService.getItem("userToken", StorageService.session) || "";
    return {
      "X-UserToken": token,
      // "Content-Type": "multipart/form-data", // 添加此请求头
    };
  }

  @Watch("stopModel.applyReason")
  private auto(val) {
    const res = this.socialRelationList.find((v) => v.paramCode === val);
    if (res) {
      this.stopModel.stopCollectionDays = res.paramValue;
    }
  }

  private rest(row, type?, list?) {
    const form = this.$refs["form"] as any;
    form.resetFields();
    const contId = list ? list.map((v) => v.id) : null;
    this.stopModel = {
      contactId: contId === null ? "" : contId.join(","),
      caseNumber: row.caseNumber,
      customerName: row.customerName,
      applyReason: "",
      stopCollectionDays: "",
      applyCategory: type || "编辑",
      remark: "",
      forever: false,
      fileIdEn: "",
    };
    if (type === "STOP_CASE") delete this.stopModel.contactId;
  }

  private commit() {
    const Form: any = this.$refs["form"];
    Form.validate((valid) => {
      if (!valid) return;
      delete this.stopModel.customerName;
      this.caseOperatorPageService
        .casePauseActive({ ...this.stopModel, urlid: this.urlid })
        .subscribe((data) => {
          if (data.result === "200") {
            Message.success(data.description);
            this.refreshList();
            this.close();
          } else {
            if (data.description) {
              Message.error(data.description);
            }
          }
        });
    });
  }
  private validatePass(rule: any, value: any, callback: any) {
    if (typeof Number(value) === "number" && String(Number(value)) !== "NaN") {
      value < 6 || value > 60
        ? callback(new Error("仅允许输入6~60的整数"))
        : callback();
    } else {
      callback(new Error("必须是数字！"));
    }
  }
  @Emit("close")
  private close() {}
  @Emit("refreshList")
  private refreshList() {}
  private mounted() {
    this.constantConfigService
      .queryConstant({ parentParamCode: "stopUrgingReason", paramStatus: 1 })
      .subscribe((res) => {
        this.socialRelationList = Array.isArray(res.content) ? res.content : [];
      });
  }
  private stopCollectionDaysChange() {
    if (this.stopModel.stopCollectionDays > 365) {
      this.stopModel.stopCollectionDays = 365;
    }
    if (this.stopModel.stopCollectionDays < 1) {
      this.stopModel.stopCollectionDays = "";
      this.$message.warning("停催天数不得小于1天");
    }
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

  private handleError(e) {
    console.info(e, "e", e.code);
    this.loading = false;
    if (e instanceof Error) {
      const error = JSON.parse(e.message || "{}");
      this.$message.error(error.message || "上传失败");
      console.info(e, e.message);
      return;
    }

    // 2. 如果是网络请求错误
    if (e.response) {
      const { status, data } = e.response;
      const message = data?.message || `服务器错误 (${status})`;
      this.$message.error(message);
      return;
    }

    // 3. 如果是字符串形式的 JSON
    if (typeof e === "string") {
      try {
        const parsed = JSON.parse(e);
        this.$message.error(parsed.message || parsed.error || "上传失败");
        return;
      } catch {
        // 不是 JSON，继续处理
      }
    }

    // 4. 其他类型错误
    this.$message.error(e.message || e.toString() || "未知错误");
  }

  private handleRemove(file, fileList) {
    if (fileList.length === 0) {
      this.stopModel.fileIdEn = "";
    }
  }

  private handleSimilarityQuery() {
    this.similarityDialog = true;
  }

  private handleChange(file) {
    if (file.status === "success" && file.response.fileIdEn) {
      this.stopModel.fileIdEn = file.response.fileIdEn;
    }
  }
}
</script>

<style lang='less'>
.customer-stop-manage {
  .el-upload-list {
    width: 40%;
  }
  .el-upload-list__item-name {
    max-width: 100%;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
    display: block;
  }
  .el-upload__tip {
    position: absolute;
    left: 122px;
    top: -6px;
  }
  .upload-form {
    position: relative;
  }
  .familiarity-query {
    position: absolute;
    left: 186px;
    top: 38px;
  }
}
</style>
