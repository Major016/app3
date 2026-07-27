<template>
  <div class="extension-query">
    <page-form
      ref="pageForm"
      :statusOptions="statusOptions"
      @handleClickSearch="handleClickSearch"
      @handleTagRemove="handleTagRemove"
      @handleClickFormRuleConfig="handleClickFormRuleConfig"
    />
    <page-table
      :tableList="tableList"
      :pageService="pageService"
      :statusOptions="statusOptions"
      @handleTablePageChange="handleTablePageChange"
      @handleClickDetail="handleClickDetail"
      @exceptionHandling="exceptionHandling"
    />
    <batch-config-modal
      ref="batchConfigModal"
      @handleBatchConfigConfirm="handleBatchConfigConfirm"
    />
    <modal-detail ref="modal-detail" />
    <exception-handling-modal
      ref="exception-handling-modal"
      :rowData="rowData"
      @getList="getList"
    />
  </div>
</template>
<script lang="ts">
import { Vue, Component, Ref } from "vue-property-decorator";
import { PageService } from "~/utils/page.service";
import { Layout, Dependencies } from "~/core/decorator";
import { IntegratedManagement } from "~/services/integrated-management/extension-query";

@Layout("workspace")
@Component({
  components: {
    PageForm: () => import("./components/form.vue"),
    PageTable: () => import("./components/table.vue"),
    BatchConfigModal: () => import("./components/batch-config-modal.vue"),
    ModalDetail: () => import("./components/modal-detail.vue"),
    ExceptionHandlingModal: () =>
      import("./components/exception-handling-modal.vue"),
  },
})
export default class ExtensionQuery extends Vue {
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(IntegratedManagement)
  private integratedManagement: IntegratedManagement;

  @Ref("batchConfigModal") private batchConfigModal!: any;
  @Ref("pageForm") private pageForm!: any;

  private statusOptions = [
    {
      label: "审批中",
      value: "INIT,ARES_APPLY,ARES_APPLY_SUCCESS,BPM",
    },
    {
      label: "协议签署中",
      value: "SMS_PUSH",
    },
    {
      label: "赋强公证签署中",
      value: "NOTARY_APPLY",
    },
    {
      label: "赋强公证异常",
      value: "NOTARY_EXCEPTION",
    },
    {
      label: "处理中",
      value: "CONTRACT_SIGN,NOTARY_SUCCESS,NEGOTIATE_APPLY,BPM_SUCCESS",
    },
    {
      label: "成功",
      value: "NEGOTIATE_SUCCESS",
    },
    {
      label: "失败",
      value: "ARES_APPLY_FAIL,NEGOTIATE_FAIL,BPM_FAIL,OVERTIME",
    },
    {
      label: "撤销",
      value: "REVOKE"
    }
  ];

  private rowData = {};

  private tableList = [];

  private formValues = {};

  private created() {
    this.getList();
  }

  private getList() {
    const pages = {
      page: this.pageService.pageIndex,
      size: this.pageService.pageSize,
    };
    this.integratedManagement
      .negotiateRepaymentQuery({ ...this.formValues, ...pages })
      .subscribe((res) => {
        if (res !== 422 && res !== 500) {
          this.tableList = res.content;
          this.pageService.total = res.totalElements;
        }
      });
  }

  private handleClickFormRuleConfig(type) {
    if (type === "caseNumbers") {
      this.batchConfigModal.fitleValue.type = "caseNumbersSel";
      this.batchConfigModal.fitleValue.title = "客户号";
      this.batchConfigModal.fitleValue.code = "caseNumbersList";
    } else {
      this.batchConfigModal.fitleValue.type = "applyNamesSel";
      this.batchConfigModal.fitleValue.title = "协商还款发起人";
      this.batchConfigModal.fitleValue.code = "applyNamesList";
    }
    this.batchConfigModal.batchConfigVisible = true;
  }

  private handleTagRemove(type) {
    if (type === "caseNumbers") {
      this.pageForm.formValues.caseNumbersSel = [];
      this.pageForm.formValues.caseNumbersList = [];
    } else {
      this.pageForm.formValues.applyNamesSel = [];
      this.pageForm.formValues.applyNamesList = [];
    }
  }

  private handleBatchConfigConfirm(list) {
    this.batchConfigModal.batchConfigVisible = false;
    this.pageForm.formValues[this.batchConfigModal.fitleValue.type] = [
      "批量数据",
    ];
    this.pageForm.formValues[this.batchConfigModal.fitleValue.code] = list;
    this.pageForm.formValues[
      this.batchConfigModal.fitleValue.code.replace("List", "")
    ] = "";
    this.batchConfigModal.fitleValue.value = "";
  }

  private handleClickSearch(formValues) {
    this.pageService.pageIndex = 1;
    const {
      date,
      caseNumbers,
      name,
      orderNo,
      bpmNo,
      status,
      applyNames,
      applyNamesList,
      caseNumbersList,
    } = formValues;

    const applyStartTime = this.$filter.dateFormat(
      date?.length ? date[0] : ""
    );
    const applyEndTime = this.$filter.dateFormat(
      date?.length ? date[1] : ""
    );

    const params = {
      name,
      orderNo,
      bpmNo,
      status,
      applyStartTime: applyStartTime ? applyStartTime + " 00:00:00" : undefined,
      applyEndTime: applyEndTime ? applyEndTime + " 23:59:59" : undefined,
      applyNames: applyNames
        ? [applyNames]
        : applyNamesList.length
        ? [...applyNamesList]
        : undefined,
      caseNumbers: caseNumbers
        ? [caseNumbers]
        : caseNumbersList.length
        ? [...caseNumbersList]
        : undefined,
    };
    for (const item in params) {
      if (params[item] === "" || !params[item]) {
        params[item] = undefined;
      }
    }
    this.formValues = { ...params };
    this.getList();
  }

  private handleTablePageChange(pages) {
    this.pageService = { ...pages };
    this.getList();
  }

  private handleClickDetail(row) {
    this.integratedManagement
      .negotiateRepaymentDetail({ negotiateNo: row.negotiateNo })
      .subscribe((res) => {
        if (res !== 422 && res !== 500) {
          (this.$refs["modal-detail"] as any).tableData = res.repaymentPlans;
          (this.$refs["modal-detail"] as any).modalVisible = true;
        }
      });
  }

  private exceptionHandling(row) {
    switch (row.status) {
      case "SMS_PUSH":
        this.$confirm("确认再次给客户发送“协商还款协议签署”短信?", "发送短信", {
          confirmButtonText: "发送",
          cancelButtonText: "取消",
          type: "warning",
        })
          .then(() => {
            this.integratedManagement
              .repaymentSmsSend({ negotiateNo: row.negotiateNo })
              .subscribe((res) => {
                if (res !== 422 && res !== 500) {
                  this.$message.success("操作成功");
                  this.getList();
                }
              });
          })
          .catch((err) => {
            console.log("errr", err);
          });
        break;

      case "NOTARY_EXCEPTION":
        (this.$refs["exception-handling-modal"] as any).form.textarea =
          row.failReason;
        (this.$refs["exception-handling-modal"] as any).rowData = { ...row };
        (this.$refs["exception-handling-modal"] as any).modalVisible = true;

        break;

      default:
        break;
    }
  }
}
</script>
  
<style lang="less" scoped>
</style>