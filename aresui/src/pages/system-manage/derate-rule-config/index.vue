<template>
  <div class="derate-rule-config">
    <derate-rule-form
      ref="derateRuleForm"
      @handleClickSearch="handleClickSearch"
      @handleTagRemove="handleTagRemove"
      @handleClickFormRuleConfig="handleClickFormRuleConfig"
    />

    <derate-rule-table
      :pageService="pageService"
      :tableList="ruleConfigList"
      @handleClickAddList="handleClickModalAdd"
      @handleClickEdit="handleClickEdit"
      @handleClickDel="handleClickDel"
      @handlePageChange="handlePageChange"
      @handleClickUpload="handleClickUpload"
    />

    <derate-rule-modal
      :modalTitle="modalTitle"
      ref="derateRuleModal"
      :gradeList="gradeList"
      :derateRuleConfigDetail="derateRuleConfigDetail"
      @handleModalConfirm="handleModalConfirm"
    />

    <batch-config-modal
      ref="batchConfigModal"
      @handleBatchConfigConfirm="handleBatchConfigConfirm"
    />
    <derate-upload-modal
      ref="derateUploadModal"
      @handleUploadConfirm="handleUploadConfirm"
      @handleClickDownload="handleClickDownload"
    />
  </div>
</template>

<script lang="ts">
import { Vue, Component, Ref } from "vue-property-decorator";
import { Layout, Dependencies } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { RuleConfigService } from "~/services/management-service/derate-rule-config.service";
import { FormValues } from "./components/derate-rule-form.vue";
import { GradeItem, RuleConfigItem } from "./components/derate-rule-modal.vue";
import { NetService } from "~/utils/net.service";
import { managementService } from "~/config/server";
import { StorageService } from "~/utils/storage.service";
import app from "~/config/app.config";
import axios from "axios";

interface Params {
  codes?: string[];
  names?: string[];
  status?: number;
}

@Layout("workspace")
@Component({
  components: {
    DerateRuleForm: () => import("./components/derate-rule-form.vue"),
    BatchConfigModal: () => import("./components/batch-config-modal.vue"),
    DerateRuleModal: () => import("./components/derate-rule-modal.vue"),
    DerateRuleTable: () => import("./components/derate-rule-table.vue"),
    DerateUploadModal: () => import("./components/derate-upload-modal.vue"),
  },
})
export default class DerateRuleConfig extends Vue {
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(RuleConfigService) private ruleConfigService: RuleConfigService;

  @Ref("batchConfigModal") private batchConfigModal!: any;
  @Ref("derateRuleModal") private derateRuleModal!: any;
  @Ref("derateRuleForm") private derateRuleForm!: any;
  @Ref("derateUploadModal") private derateUploadModal!: any;

  private modalTitle = "add";

  private ruleConfigList = [];

  private Values: Params = {};

  private gradeList: GradeItem[] = [];

  private derateRuleConfigDetail: RuleConfigItem = {};

  private get downloadUrl() {
    return [
      app.url.server,
      NetService.generateRequestUrl(
        managementService.derateRuleConfigController.getFile,
        window.encodeURI("减免账户月度数据.xlsx")
      ),
    ].join("/");
  }

  private get headers() {
    const token =
      StorageService.getItem("userToken", StorageService.session) || "";
    return {
      "X-UserToken": token,
      "Content-Type": "multipart/form-data",
    };
  }

  private get uploadUrl() {
    const url = `${app.url.server}/${NetService.generateRequestUrl(
      managementService.derateRuleConfigController.uploadFile
    )}`;
    return url.replace(/\/\//g, "/");
  }

  private requestList() {
    const pages = {
      page: this.pageService.pageIndex ? this.pageService.pageIndex - 1 : 0,
      size: this.pageService.pageSize,
    };
    this.ruleConfigService
      .getRuleConfigList({ ...this.Values, ...pages })
      .subscribe((res) => {
        this.ruleConfigList = res.content;
        this.pageService.total = res.totalElements;
      });
  }

  private requestAdd(data) {
    this.ruleConfigService.ruleConfigAdd(data).subscribe((res) => {
      if (res !== 422) {
        this.derateRuleModal.derateRuleVisible = false;
        this.requestList();
        this.derateRuleModal.tableModalFormRef.resetFields();
      }
    });
  }

  private requestDel(id) {
    this.ruleConfigService.ruleConfigDel(id).subscribe((res) => {
      this.requestList();
    });
  }

  private requestDetail(detailId) {
    this.ruleConfigService.ruleConfigDetail(detailId).subscribe((res) => {
      this.derateRuleConfigDetail = res;
      this.derateRuleModal.derateRuleVisible = true;
    });
  }

  private requestEdit(row, id) {
    delete row.id;
    this.ruleConfigService.ruleConfigEdit(row, id).subscribe((res) => {
      this.derateRuleModal.derateRuleVisible = false;
      this.requestList();
    });
  }

  private created() {
    this.requestList();
  }

  private handleClickUpload() {
    this.derateUploadModal.batchUploadVisible = true;
  }

  private handleUploadConfirm(formData) {
    axios({
      url: this.uploadUrl,
      method: "post",
      data: formData,
      headers: this.headers,
    })
      .then((res) => {
        if (res.data.isSuccess === "NO") {
          this.$message.error(res.data.errorMsg);
        } else {
          this.$message.success("上传成功");
          this.derateUploadModal.batchUploadVisible = false;
        }
      })
      .catch((err) => {
        this.$notify.error(err.response.data.message);
      });
  }

  private handleClickDownload() {
    window.open(`${this.downloadUrl}`, "_self");
  }

  private planTypetValue(key) {
    switch (key) {
      default:
      case 0:
      case 1:
        return 1;
      case 2:
      case 3:
        return 2;
      case 4:
      case 5:
        return 3;
    }
  }

  private interestExpenseTypeValue(key) {
    switch (key) {
      default:
      case 0:
      case 1:
        if (key === 0) {
          return 1;
        } else {
          return 4;
        }
      case 2:
      case 3:
        if (key === 2) {
          return 2;
        } else {
          return 4;
        }
      case 4:
      case 5:
        if (key === 4) {
          return 3;
        } else {
          return 4;
        }
    }
  }

  private requestServiceGradDate() {
    const params = "CustomerLevel";
    this.ruleConfigService.getServiceGrade(params).subscribe((res) => {
      if (res.content.length) {
        const arr: GradeItem[] = [];
        res.content.map((item) => {
          for (let i = 0; i < 6; i++) {
            arr.unshift({
              customerLevel: item.paramValue,
              planType: this.planTypetValue(i),
              interestExpenseType: this.interestExpenseTypeValue(i),
              reductionProportion: "",
            });
          }
        });
        this.gradeList = arr;
        this.derateRuleModal.derateRuleVisible = true;
      }
    });
  }

  private handleClickSearch(formValues: FormValues) {
    const { ruleCode, ruleCodeList, ruleName, ruleNameList, status } =
      formValues;

    const Params = {
      codes: ruleCode
        ? [ruleCode]
        : ruleCodeList.length
        ? [...ruleCodeList]
        : undefined,
      names: ruleName
        ? [ruleName]
        : ruleNameList.length
        ? [...ruleNameList]
        : undefined,
      status,
    };
    this.Values = { ...Params };
    this.pageService.pageIndex = 0;
    this.requestList();
  }

  private handlePageChange(pages) {
    this.pageService = { ...pages };
    this.requestList();
  }

  private handleClickModalAdd() {
    this.modalTitle = "add";
    this.requestServiceGradDate();
  }

  private handleClickDel(row) {
    this.handleClickDelMessage(row);
  }

  private handleClickEdit(row) {
    this.modalTitle = "edit";
    this.requestDetail(row.id);
  }

  private handleModalConfirm(modalValues) {
    if (this.modalTitle === "add") {
      this.requestAdd(modalValues);
    } else {
      this.requestEdit(modalValues, modalValues.id);
    }
  }

  private handleTagRemove(type) {
    if (type === "ruleCode") {
      this.derateRuleForm.formValues.ruleCodeList = [];
      this.derateRuleForm.formValues.ruleCodeSel = [];
    } else if (type === "ruleName") {
      this.derateRuleForm.formValues.ruleNameList = [];
      this.derateRuleForm.formValues.ruleNameSel = [];
    }
  }

  private handleClickFormRuleConfig(type) {
    this.batchConfigModal.batchConfigVisible = true;
    if (type === "ruleCode") {
      this.batchConfigModal.fitleValue.type = "ruleCodeSel";
      this.batchConfigModal.fitleValue.title = "规则代码";
      this.batchConfigModal.fitleValue.code = "ruleCodeList";
    } else if (type === "ruleName") {
      this.batchConfigModal.fitleValue.type = "ruleNameSel";
      this.batchConfigModal.fitleValue.title = "规则名称";
      this.batchConfigModal.fitleValue.code = "ruleNameList";
    }
  }

  private handleBatchConfigConfirm(list) {
    this.batchConfigModal.batchConfigVisible = false;
    this.derateRuleForm.formValues[this.batchConfigModal.fitleValue.type] = [
      "批量数据",
    ];
    this.derateRuleForm.formValues[this.batchConfigModal.fitleValue.code] =
      list;
    this.derateRuleForm.formValues[
      this.batchConfigModal.fitleValue.code.replace("List", "")
    ] = "";
    this.batchConfigModal.fitleValue.value = "";
  }

  private handleClickDelMessage(row) {
    this.$confirm(`请确定是否要删除（${row.name}）, 是否继续?`, "提示", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    })
      .then(() => {
        this.requestDel(row.id);
      })
      .catch(() => {
        this.$message({
          type: "info",
          message: "已取消删除",
        });
      });
  }
}
</script>
  
<style lang="less" scoped>
</style>