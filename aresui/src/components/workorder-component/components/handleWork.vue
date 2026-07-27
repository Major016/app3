<template>
  <section class="handle-work-form">
    <el-form
      :model="model"
      ref="model"
      :rules="rules"
      label-width="115px"
      label-position="left"
      align="left"
    >
      <el-row>
        <el-form-item
          label="处理结果："
          prop="handleType"
          v-if="data.status"
          :rules="{
            required: true,
            message: '请选择',
          }"
        >
          <el-radio-group v-model="model.handleType" :disabled="!data.status">
            <el-radio
              v-for="(item, index) of handleTypeOption"
              :label="item.value"
              :key="index"
            >
              {{ item.label }}
            </el-radio>
          </el-radio-group>
        </el-form-item>
      </el-row>

      <div v-if="row.orderType === 'COMPLAINT_DEAL' && (model && model.handleType != 'CANCEL_WORKER_ORDER') ">
        <el-row>
          <el-col :span="12">
            <el-form-item
              label="疑似黑产标记："
              prop="darkIndustryMark"
              :rules="{
                required: model.handleType === 'REPLY_APPLY',
                message: '请选择',
              }"
            >
              <el-select
                clearable
                placeholder="请选择"
                filterable
                :disabled="!data.status"
                v-model="model.darkIndustryMark"
              >
                <el-option
                  v-for="item in enums.SUSPECTED_DARK_INDUSTRY_LABEL"
                  :key="item.code"
                  :label="item.name"
                  :value="item.code"
                >
                </el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item
              label="处理方式："
              prop="dealType"
              :rules="{
                required: model.handleType === 'REPLY_APPLY',
                message: '请选择',
              }"
            >
              <el-select
                clearable
                placeholder="请选择"
                filterable
                :disabled="!data.status"
                v-model="model.dealType"
              >
                <el-option
                  v-for="item in enums.HANDLE_TYPE"
                  :key="item.code"
                  :label="item.name"
                  :value="item.code"
                >
                </el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item
              label="结案类型："
              prop="closureType"
              :rules="{
                required: model.handleType === 'REPLY_APPLY',
                message: '请选择',
              }"
            >
              <el-select
                clearable
                filterable
                placeholder="请选择"
                v-model="model.closureType"
                :disabled="!data.status"
              >
                <el-option
                  v-for="item in enums.CLOSURE_TYPE"
                  :key="item.code"
                  :label="item.name"
                  :value="item.code"
                >
                </el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item
              label="是否涉及9号文："
              prop="involvesDocument9"
              :rules="{
                required: model.handleType === 'REPLY_APPLY',
                message: '请选择',
              }"
            >
              <el-select
                clearable
                filterable
                placeholder="请选择"
                v-model="model.involvesDocument9"
                :disabled="!data.status"
              >
                <el-option label="否" :value="0"></el-option>
                <el-option label="是" :value="1"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item
              label="责任人："
              prop="liableStaffId"
              :rules="{
                required: model.handleType === 'REPLY_APPLY',
                message: '请选择',
              }"
            >
              <el-select
                clearable
                filterable
                placeholder="请选择"
                :disabled="!hasCreateQualityInspection || !data.status"
                v-model="model.liableStaffId"
              >
                <el-option
                  v-for="item in enums.LIABLE_STAFF_ID"
                  :key="item.code"
                  :label="item.name"
                  :value="item.code"
                >
                </el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item
              label="投诉归属日期："
              prop="complaintAttributionDate"
              :rules="{
                required: model.handleType === 'REPLY_APPLY',
                message: '请选择',
              }"
            >
              <el-date-picker
                :disabled="!data.status"
                format="yyyy-MM-dd"
                value-format="yyyy-MM-dd HH:mm:ss"
                v-model="model.complaintAttributionDate"
                placeholder="选择日期时间"
                clearable
                type="date"
              ></el-date-picker>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item
              label="催收阶段："
              prop="collectionStage"
              :rules="{
                required: model.handleType === 'REPLY_APPLY',
                message: '请选择',
              }"
            >
              <el-select
                clearable
                placeholder="请选择"
                :disabled="!data.status"
                v-model="model.collectionStage"
              >
                <el-option
                  v-for="item in collectionStageOption"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                >
                </el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="机构名称：" prop="deptName">
              <el-input
                :disabled="!data.status"
                v-model="model.deptName"
                placeholder="请输入"
              ></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-form-item label="上传附件：" prop="contactResult-xx">
            <el-upload
              ref="upload_case_import"
              name="files"
              :action="uploadUrl"
              :headers="headers"
              :multiple="true"
              :auto-upload="false"
              :before-upload="beforeUpload"
              accept=".zip,.jpg,.jpeg,.pdf"
              :on-success="onSucess"
              :on-error="onError"
              :on-remove="onRemove"
              :on-change="handleChange"
              :file-list="fileList"
              :disabled="!data.status"
              :show-file-list="false"
            >
              <el-button
                size="small"
                type="primary"
                icon="el-icon-upload2"
                :disabled="!data.status"
                >点击上传</el-button
              >
              <div slot="tip" class="el-upload__tip">
                注：支持文件格式：.zip,.jpg,.jpeg,.pdf
              </div>
            </el-upload>
            <div class="file-list" v-if="fileList.length > 0">
              <div
                v-for="(file, index) in fileList"
                :key="index"
                class="file-item"
              >
                <div class="file-row">
                  <div class="file-content">
                    <i class="el-icon-document icon-sty"></i>
                    <span class="file-name">{{ file.name }}</span>
                    <i
                      class="el-icon-close icon"
                      @click="onRemove(file, fileList)"
                    ></i>
                  </div>
                  <div
                    class="familiarity-query"
                    v-if="isImageFile(file.name)"
                    @click="handleSimilarityQuery(file)"
                  >
                    <a>相似度查询</a>
                  </div>
                </div>
              </div>
            </div>
          </el-form-item>
        </el-row>
      </div>

      <el-row v-if="row.orderType === 'COMPLAINT_FILE_UPLOAD' && (model &&model.handleType != 'CANCEL_WORKER_ORDER') ">
        <el-form-item
          label="材料上传："
          :rules="{
            required: model.handleType === 'REPLY_APPLY',
            message: '请选择',
          }"
          class="upload-form"
        >
          <el-upload
            ref="upload_case_import"
            name="files"
            :action="uploadUrl"
            :headers="headers"
            :multiple="true"
            :auto-upload="false"
            :before-upload="beforeUpload"
            accept=".zip,.jpg,.jpeg,.pdf"
            :on-success="onSucess"
            :on-error="onError"
            :on-remove="onRemove"
            :on-change="handleChange"
            :file-list="fileList"
            :disabled="!data.status"
            :show-file-list="false"
          >
            <el-button
              size="small"
              type="primary"
              icon="el-icon-upload2"
              :disabled="!data.status"
              >点击上传</el-button
            >
            <div slot="tip" class="el-upload__tip">
              注：支持文件格式：.zip,.jpg,.jpeg,.pdf
            </div>
          </el-upload>
          <div class="file-list" v-if="fileList.length > 0">
            <div
              v-for="(file, index) in fileList"
              :key="index"
              class="file-item"
            >
              <div class="file-row">
                <div class="file-content">
                  <i class="el-icon-document icon-sty"></i>
                  <span class="file-name">{{ file.name }}</span>
                  <i
                    class="el-icon-close icon"
                    @click="onRemove(file, fileList)"
                  ></i>
                </div>
                <div
                  class="familiarity-query"
                  v-if="isImageFile(file.name)"
                  @click="handleSimilarityQuery(file)"
                >
                  <a>相似度查询</a>
                </div>
              </div>
            </div>
          </div>
        </el-form-item>
      </el-row>

      <el-row v-if="row.orderType === 'COMPLAINT_APPEASEMENT'">
        <el-form-item
          label="沟通结果："
          prop="contactResult"
          v-if="data.status"
          :rules="{
            required: true,
            message: '请选择',
          }"
        >
          <el-select
            clearable
            :disabled="!data.status"
            placeholder="请选择"
            v-model="model.contactResult"
            @change="insert"
          >
            <el-option
              v-for="item in taskResultOption"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            >
            </el-option>
          </el-select>
        </el-form-item>
      </el-row>

      <el-row v-if="row.orderType === 'COLLECTION_TRANSFER'">
        <el-form-item
          label="联系号码："
          prop="contactPhone"
          :rules="{
            required: model.handleType === 'REPLY_APPLY',
            message: '请输入',
          }"
        >
          <el-input
            v-model="model.contactPhone"
            placeholder="请输入"
            :disabled="!data.status"
          ></el-input>
        </el-form-item>
      </el-row>

      <el-row>
        <el-form-item
          label="处理意见："
          prop="handleResult"
          :rules="{
            required:
              model.handleType === 'REPLY_APPLY' ||
              model.handleType === 'CANCEL_WORKER_ORDER',
            message: '请输入处理意见',
          }"
        >
          <el-input
            :disabled="!data.status"
            type="textarea"
            v-model="model.handleResult"
            show-word-limit
            placeholder="请输入"
            :maxlength="500"
          ></el-input>
        </el-form-item>
      </el-row>
    </el-form>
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
        scene="工单处理"
        @close="similarityDialog = false"
        :similarityList="similarityList"
      />
    </el-dialog>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import axios from "axios";
import Component from "vue-class-component";
import { Dependencies, Inject } from "~/core/decorator";
import { Prop, Watch } from "vue-property-decorator";
import app from "~/config/app.config";
import { NetService } from "~/utils/net.service";
import FileUpload from "~/components/common/file-upload.vue";
import { StorageService } from "~/utils/storage.service";
import { CaseWorkorderPageService } from "~/services/domain-service/case-workorder-page.service";
import SimilarityQuery from "~/components/similarity-query/index.vue";
import { commonService } from "~/config/server";
import { State } from "vuex-class";
import { CollectionWorkbenchService } from "~/services/collection-workbench/collection-workbench.service";

@Component({
  components: { FileUpload, SimilarityQuery },
})
export default class WorkorderForm extends Vue {
  @Dependencies(CollectionWorkbenchService)
  private collectionWorkbenchService: CollectionWorkbenchService;
  @Dependencies(CaseWorkorderPageService)
  private caseWorkorderPageService: CaseWorkorderPageService;
  @Inject(NetService)
  private netService: NetService;
  @Prop({ type: Object, default: {} }) private data;
  @State private controlResource;

  private row: any = {};
  private enums: any = {};
  private hasCreateQualityInspection = false; // 是否有创建质检单的权限
  private radioRefs: any[] = [];
  private similarityDialog = false;
  private similarityList: any = [];

  private model: any = {
    handleType: "HANDLE_ORDER",
    darkIndustryMark: "",
    dealType: "",
    closureType: "",
    liableStaffId: "",
    complaintAttributionDate: null,
    collectionStage: "",
    deptName: "",
    contactResult: "",
    contactPhone: null,
    handleResult: "",
    involvesDocument9: "",
  };

  private fileList: any = [];
  private rules: any = {
    contactPhone: [
      { required: true, message: "请输入联系号码" },
      {
        pattern: /^.{0,20}$/,
        message: "请输入20个字以内的内容！",
        trigger: "change",
      },
    ],
  };

  private taskResultOption = [
    {
      label: "联系到客户",
      value: "联系到客户",
    },
    {
      label: "未联系上",
      value: "未联系上",
    },
    {
      label: "咨询",
      value: "咨询",
    },
    {
      label: "已停催",
      value: "已停催",
    },
    {
      label: "敏感信息已备注",
      value: "敏感信息已备注",
    },
    {
      label: "安抚成功",
      value: "安抚成功",
    },
    {
      label: "安抚失败",
      value: "安抚失败",
    },
  ];
  private collectionStageOption = [
    {
      label: "内催",
      value: "内催",
    },
    {
      label: "委外",
      value: "委外",
    },
    {
      label: "法诉",
      value: "法诉",
    },
    {
      label: "出让",
      value: "出让",
    },
    {
      label: "AI",
      value: "AI",
    },
    {
      label: "其他",
      value: "其他",
    },
  ];

  private get handleTypeOption() {
    const commonOptions = [
      {
        label: "处理中",
        value: "HANDLE_ORDER",
      },
      {
        label: "处理完成",
        value: "REPLY_APPLY",
      }
    ];

    // 投诉材料上传和投诉处理隐藏"作废"选项
    if (this.row?.orderType === 'COMPLAINT_FILE_UPLOAD' || this.row?.orderType === 'COMPLAINT_DEAL') {
      return commonOptions;
    }

    // 其他类型包含"作废"选项
    return [
      ...commonOptions,
      {
        label: "作废",
        value: "CANCEL_WORKER_ORDER",
      }
    ];
  }

  @Watch("row", { immediate: true })
  private init(val) {
    if (val) {
      this.model = { ...val, handleType: "HANDLE_ORDER" };
    }
  }

  /**
   * 文件上传成功
   */
  private onSucess(res, file) {
    console.log(file, "file");
  }

  private get uploadUrl() {
    const url = `${app.url.server}/${NetService.generateRequestUrl(
      commonService.uploadFileController.multipleCommonUploadFile
    )}`;
    return url.replace(/\/\//g, "/");
  }

  /**
   * 上传失败
   */
  private onError(err) {
    if (err.message) {
      try {
        const msg = JSON.parse(err.message);
        this.$message.error(msg.message);
      } catch (e) {
        this.$message.error("批量导入失败");
      }
    }
  }

  private handleChange(file, fileList) {
    console.log(file, fileList, "file");
    if (file?.status === "fail") {
      return;
    } else if (file.response) {
      if (file.response.status === "checkError") {
        this.fileList = [];
        return;
      }
    }
    this.fileList = fileList;
  }

  private beforeUpload(file) {
    const fileName = file.name.substring(file.name.lastIndexOf("."));
    const lowerFileName = fileName.toLowerCase?.();
    console.log(lowerFileName, "lowerFileName");
    if (![".jpeg", ".jpg", ".pdf", ".zip"].includes(lowerFileName)) {
      this.$message.error("文件类型只支持jpeg/jpg/pdf/zip，请重新上传");
      return false;
    }
  }

  /**
   * 移除文件
   */
  private onRemove(file, fileList) {
    const list = fileList.filter((x) => x.uid !== file.uid);
    this.fileList = list;
  }

  // 获取上传文件头部信息
  private get headers() {
    const token =
      StorageService.getItem("userToken", StorageService.session) || "";
    return {
      "X-UserToken": token,
    };
  }

  private mounted() {
    this.hasCreateQualityInspection =
      (this.controlResource || []).findIndex((x) => x.id === 1111) > -1;
    this.row = this?.data?.row || {};
    // 投诉处理的才需要这些枚举
    if (this.row.orderType === "COMPLAINT_DEAL") {
      this.caseWorkorderPageService
        .getOrderEnums({
          codes: [
            "LIABLE_STAFF_ID",
            "SUSPECTED_DARK_INDUSTRY_LABEL",
            "HANDLE_TYPE",
            "CLOSURE_TYPE",
          ],
        })
        .subscribe((data) => {
          if (data && ![422, 500].includes(data)) {
            if (data.enums) {
              this.enums = data.enums || {};
            }
          }
        });
    }
  }

  private insert(content) {
    this.$set(this.model, "handleResult", `${content || ""}:`);
  }

  private setContactPhone(phone) {
    this.$set(this.model, "contactPhone", phone);
  }

  private handleSimilarityQuery(file) {
    // 创建FormData对象
    const formData = new FormData();
    formData.append("file", file.raw); // 添加文件
    formData.append("scene", "工单处理"); // 添加场景信息
    formData.append("uid", this.model.uid || ""); // 添加工单UID
    const token =
      StorageService.getItem("userToken", StorageService.session) || "";
    this.netService.setGlobalLoading({ start: true });
    axios({
      url: "/ares/api/aiModel/view/similarity/file",
      method: "post",
      data: formData,
      headers: {
        "Content-Type": "multipart/form-data",
        "X-UserToken": token,
      },
    })
      .then((res) => {
        this.netService.setGlobalLoading({ start: false });
        if (typeof res === "number") return;
        this.similarityList = res.data || [];
        this.similarityDialog = true;
      })
      .catch((error) => {
        this.netService.setGlobalLoading({ start: false });
        if (error.response) {
          const responseData = error.response.data;
          const errorMessage: any =
            responseData.message ||
            responseData.error ||
            responseData.msg ||
            error.response.statusText ||
            "接口异常";
          this.$message.error(`${errorMessage}`);
        } else {
          this.$message.error("接口异常");
        }
      });
  }
  private isImageFile(fileName: string): boolean {
    if (!fileName) return false;
    // 获取文件后缀并转为小写
    const extension = fileName.split(".").pop()?.toLowerCase() || "";
    // 检查是否为图片文件
    return ["jpg", "jpeg"].includes(extension);
  }

  private checkFrom() {
    const form: any = this.$refs.model;
    if (!form) return false;
    let res: any = false;
    if (
      this.row.orderType === "COMPLAINT_FILE_UPLOAD" &&
      this.model.handleType === "REPLY_APPLY"
    ) {
      if (this.fileList.length <= 0) {
        this.$message.error("请先上传文件");
        return false;
      }
    }
    form.validate((valid) => {
      if (valid) {
        res = {
          ...this.model,
          reqFileList: this.fileList,
        };
      }
    });
    return res;
  }
}
</script>
<style lang="less" scoped>
.handle-work-form {
  padding-left: 100px;
  .file-list {
    margin-top: 10px;
    .file-item {
      width: 50%;

      .file-row {
        display: flex;
        align-items: center;
        border-radius: 4px;
      }

      .file-content {
        display: flex;
        align-items: center;
        flex: 1;
        overflow: hidden;
        &:hover {
          background: #f5f7fa;
        }

        .file-name {
          flex: 1;
          overflow: hidden;
          text-overflow: ellipsis;
          white-space: nowrap;
          margin: 0 8px;
          color: #3582fb;
        }

        .el-icon-close {
          cursor: pointer;
          opacity: 0;
          transition: opacity 0.3s;
          color: #909399;

          &:hover {
            color: #f56c6c;
          }
        }

        &:hover .el-icon-close {
          opacity: 1;
        }
      }

      .familiarity-query {
        margin-left: 12px;
        white-space: nowrap;

        a {
          color: #409eff;
          cursor: pointer;
        }
      }
    }
  }
}
</style>
