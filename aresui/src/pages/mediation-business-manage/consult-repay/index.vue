<template>
  <section class="page consult-repay-manage">
    <consult-repay-form
      ref="consultRepayForm"
      @handleClickSearch="handleClickSearch"
      @handleTagRemove="handleTagRemove"
      @handleClickFormBatch="handleClickFormBatch"
    />

    <consult-repay-table
      :pageService="pageService"
      :tableList="configList"
      @handleClickEdit="handleClickEdit"
      @handlePageChange="handlePageChange"
      @handleClickView="handleClickView"
    />

    <batch-config-modal
      ref="batchConfigModal"
      @handleBatchConfigConfirm="handleBatchConfigConfirm"
    />

    <add-config-modal
      :modalTitle="modalTitle"
      ref="addConfigModal"
      :addConfigDetail="addConfigDetail"
      @handleModalConfirm="handleModalConfirm"
    />
  </section>
</template>

<script lang="ts">
import { State } from "vuex-class";
import { Vue, Component, Ref, Watch } from "vue-property-decorator";
import { Layout, Dependencies } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { ConsultRepayService } from "~/services/mediation-workbench/consult-repay.service";

@Layout("workspace")
@Component({
  components: {
    ConsultRepayForm: () => import("./components/consult-repay-form.vue"),
    AddConfigModal: () => import("./components/add-config-modal.vue"),
    BatchConfigModal: () => import("./components/batch-config-modal.vue"),
    ConsultRepayTable: () => import("./components/consult-repay-table.vue"),
  },
})
export default class ConsultRepay extends Vue {
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(ConsultRepayService)
  private consultRepayService: ConsultRepayService;

  @State private userData;

  @Ref("addConfigModal") private addConfigModal!: any;
  @Ref("consultRepayForm") private consultRepayFormRef!: any;
  @Ref("batchConfigModal") private batchConfigModalRef!: any;

  private modalTitle = "add";
  private configList = [];
  private addConfigDetail = {};
  private Values: any = {};

  // 租户切换
  @Watch("userData.selectTenant.tenantName") private updateTenantName() {
    if (!this.userData.selectTenant) return;
    this?.consultRepayFormRef?.handleResetForm();
    this?.pageService?.reset();
    this?.handleClickSearch({});
  }

  private requestList() {
    const pages = {
      page: this.pageService.pageIndex,
      size: this.pageService.pageSize,
    };
    const {
      caseNumber,
      caseNumberList,
      customerName,
      channelCustNo,
      channelCustNoList,
      caseStatus,
      applyName,
      repayStatus,
      consultDate,
      createdAt,
    } = this.Values;

    const reqData: any = {
      caseNumbers: caseNumber
        ? [caseNumber]
        : caseNumberList?.length
        ? [...caseNumberList]
        : undefined,
      channelCustNos: channelCustNo
        ? [channelCustNo]
        : channelCustNoList?.length
        ? [...channelCustNoList]
        : undefined,
      customerName,
      applyName,
      repayStatus,
      caseStatus,
      ...pages,
    };
    if (createdAt?.length > 0) {
      reqData.createdAtBegin = this.$filter.dateRanageFormat(createdAt).start;
      reqData.createdAtEnd = this.$filter.dateRanageFormat(createdAt).end;
    }
    if (consultDate?.length > 0) {
      reqData.consultDateBegin =
        this.$filter.dateRanageFormat(consultDate).start;
      reqData.consultDateEnd = this.$filter.dateRanageFormat(consultDate).end;
    }
    delete reqData.createdAt;
    delete reqData.consultDate;
    this.consultRepayService.queryRepaymentList(reqData).subscribe((res) => {
      if (typeof res !== "number") {
        this.configList = res.data?.content;
        this.pageService.total = res.data?.totalElements;
      }
    });
  }

  private requestDetail(id) {
    this.consultRepayService.queryRepaymentDetail({ id }).subscribe((res) => {
      if (typeof res !== "number") {
        this.addConfigDetail = res?.data;
        this.addConfigModal.addConfigVisible = true;
      }
    });
  }

  private requestEdit(modalValues) {
    this.consultRepayService.updateRepayment(modalValues).subscribe((res) => {
      if (typeof res !== "number") {
        this.addConfigModal.addConfigVisible = false;
        this.requestList();
      }
    });
  }

  private created() {
    this.requestList();
  }

  private handleClickSearch(formValues = {}) {
    this.Values = { ...formValues };
    this.pageService.pageIndex = 1;
    this.requestList();
  }

  private handlePageChange(pages) {
    this.pageService = { ...pages };
    this.requestList();
  }

  private handleTagRemove(type) {
    if (type === "caseNumber") {
      this.consultRepayFormRef.formValues.caseNumberList = [];
      this.consultRepayFormRef.formValues.caseNumberSel = [];
    } else if (type === "channelCustNo") {
      this.consultRepayFormRef.formValues.channelCustNoList = [];
      this.consultRepayFormRef.formValues.channelCustNoSel = [];
    }
  }

  private handleBatchConfigConfirm(list) {
    this.batchConfigModalRef.batchConfigVisible = false;
    this.consultRepayFormRef.formValues[
      this.batchConfigModalRef.fitleValue.type
    ] = ["批量数据"];
    this.consultRepayFormRef.formValues[
      this.batchConfigModalRef.fitleValue.code
    ] = list;
    this.consultRepayFormRef.formValues[
      this.batchConfigModalRef.fitleValue.code.replace("List", "")
    ] = "";
    this.batchConfigModalRef.fitleValue.value = "";
  }

  private handleClickFormBatch(type) {
    this.batchConfigModalRef.batchConfigVisible = true;
    if (type === "caseNumber") {
      this.batchConfigModalRef.fitleValue.type = "caseNumberSel";
      this.batchConfigModalRef.fitleValue.title = "客户号";
      this.batchConfigModalRef.fitleValue.code = "caseNumberList";
    } else if (type === "channelCustNo") {
      this.batchConfigModalRef.fitleValue.type = "channelCustNoSel";
      this.batchConfigModalRef.fitleValue.title = "渠道客户标识";
      this.batchConfigModalRef.fitleValue.code = "channelCustNoList";
    }
  }
  private handleClickEdit(row) {
    this.modalTitle = "edit";
    this.requestDetail(row.id);
  }

  private handleClickView(row) {
    this.modalTitle = "view";
    this.requestDetail(row.id);
  }

  private handleModalConfirm(modalValues) {
    console.info(this.modalTitle);
    if (this.modalTitle === "edit") {
      this.requestEdit(modalValues);
    }
  }
}
</script>

<style lang="less" scoped>
</style>
