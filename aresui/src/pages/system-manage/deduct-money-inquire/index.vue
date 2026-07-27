<template>
  <div class="deduct-money-inquire">
    <deduct-money-form
      ref="deductMoneyForm"
      :wayOptions="deductMoneyWayOp"
      @handleClickSearch="handleClickSearch"
      @handleTagRemove="handleTagRemove"
      @handleClickFormRuleConfig="handleClickFormRuleConfig"
    />
    <deduct-money-table
      ref="deductMoneyTable"
      :tableList="tableList"
      :pageService="pageService"
      :deductWayOptions="deductMoneyWayOp"
      @handleClickDetail="handleClickDetail"
      @handlePageChange="handlePageChange"
    />
    <batch-config-modal
      ref="batchConfigModal"
      @handleBatchConfigConfirm="handleBatchConfigConfirm"
    />
    <deduct-money-order-modal
      ref="deductMoneyOrderModal"
      :deductStatusOp="deductStatusOp"
      :tableModalList="modalDetailList"
    />
  </div>
</template>
<script lang="ts">
import { State } from "vuex-class";
import { Vue, Component, Ref, Watch } from "vue-property-decorator";
import { Layout, Dependencies } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { DeductMoneyInquireService } from "~/services/management-service/deduct-money-inquire-service";

export interface TabelItem {
  deductDate: string;
  caseNumber: string;
  customerName: string;
  deductExpectedAmount: string;
  deductSuccessAmount: string;
  deductWay: string;
  operatorRealName: string;
  details: ModalTableItem[];
}

interface ModalTableItem {
  deductNo: string;
  loanNo: string;
  assetBank: string;
  cardNo: string;
  bank: string;
  channel: string;
  deductExpectedAmount: string;
  deductSuccessAmount: string;
  bookedTime: string;
  deductTime: string;
  deductStatus: string;
}

export interface Options {
  code: string;
  name: string;
}

@Layout("workspace")
@Component({
  components: {
    DeductMoneyForm: () => import("./components/deduct-money-form.vue"),
    DeductMoneyTable: () => import("./components/deduct-money-table.vue"),
    BatchConfigModal: () => import("./components/batch-config-modal.vue"),
    DeductMoneyOrderModal: () =>
      import("./components/deduct-money-order-modal.vue"),
  },
})
export default class DeductMoneyInquire extends Vue {
  @State private userData;

  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(DeductMoneyInquireService)
  private deductMoneyInquireService: DeductMoneyInquireService;

  @Ref("deductMoneyForm") private deductMoneyForm!: any;
  @Ref("batchConfigModal") private batchConfigModal!: any;
  @Ref("deductMoneyOrderModal") private deductMoneyOrderModal!: any;

  private tableList: TabelItem[] = [];

  private modalDetailList: ModalTableItem[] = [];

  private deductStatusOp: Options[] = [];

  private deductMoneyWayOp: Options[] = [];

  private formParams: any = {
    deductDateStart: this.$common.defaultDate("start", 30),
    deductDateEnd: this.$common.defaultDate("end"),
  };

  private requestList() {
    const pages = {
      page: this.pageService.pageIndex,
      size: this.pageService.pageSize,
    };
    if(!this.formParams.deductDateStart && !this.formParams.deductDateEnd) {
      return this.$message.warning("扣款日期必填！");
    }

    this.deductMoneyInquireService
      .recordList({
        ...this.formParams,
        ...pages,
      })
      .subscribe((res) => {
        const data = Array.isArray(res?.data?.content) ? res.data.content : [];
        const total = res?.data?.totalElements !== undefined ? res.data.totalElements : 0;
        this.tableList = data;
        this.pageService.total = total;
      });
  }

  private deductWayOptions() {
    this.deductMoneyInquireService.deductWay({}).subscribe((res) => {
      this.deductMoneyWayOp = res.data;
    });
  }

  private deductStatus() {
    this.deductMoneyInquireService.deductStatus({}).subscribe((res) => {
      this.deductStatusOp = res.data;
    });
  }

  // 租户切换
  @Watch("userData.selectTenant.tenantName") private updateTenantName() {
    if (!this.userData.selectTenant) return;
    this.formParams.operatorRealNames = [this.userData?.realName];
  }

  private mounted() {
    this.formParams.operatorRealNames = [this.userData?.realName];
    this.requestList();
    this.deductWayOptions();
    this.deductStatus();
  }

  private handleClickSearch(formValues) {
    const {
      caseNumbers,
      caseNumbersList,
      customerName,
      deductNo,
      status,
      operatorRealNames,
      operatorRealNamesList,
      deductWay,
      date,
    } = formValues;

    const deductDateStart = this.$filter.dateTimeFormat(
      date?.length ? date[0] : ""
    );
    const deductDateEnd = this.$filter.dateTimeFormat(
      date?.length ? date[1] : ""
    );

    const Params = {
      caseNumbers: caseNumbers
        ? [caseNumbers]
        : caseNumbersList.length
        ? [...caseNumbersList]
        : undefined,
      customerName: customerName ? customerName : undefined,
      deductNo: deductNo ? deductNo : undefined,
      status: status ? status : undefined,
      operatorRealNames: operatorRealNames
        ? [operatorRealNames]
        : operatorRealNamesList.length
        ? [...operatorRealNamesList]
        : undefined,
      deductWay: deductWay ? deductWay : undefined,
      deductDateStart: deductDateStart ? deductDateStart : undefined,
      deductDateEnd: deductDateEnd ? deductDateEnd : undefined,
    };
    this.formParams = { ...Params };
    this.pageService.pageIndex = 1;
    this.requestList();
  }

  private handleTagRemove(type) {
    if (type === "caseNumbers") {
      this.deductMoneyForm.formValues.caseNumbersList = [];
      this.deductMoneyForm.formValues.caseNumbersSel = [];
    } else {
      this.deductMoneyForm.formValues.operatorRealNamesList = [];
      this.deductMoneyForm.formValues.operatorRealNamesSel = [];
    }
  }

  private handleClickFormRuleConfig(type) {
    this.batchConfigModal.batchConfigVisible = true;
    if (type === "caseNumbers") {
      this.batchConfigModal.fitleValue.type = "caseNumbersSel";
      this.batchConfigModal.fitleValue.title = "规则代码";
      this.batchConfigModal.fitleValue.code = "caseNumbersList";
    } else {
      this.batchConfigModal.fitleValue.type = "operatorRealNamesSel";
      this.batchConfigModal.fitleValue.title = "扣款发起人姓名";
      this.batchConfigModal.fitleValue.code = "operatorRealNamesList";
    }
  }

  private handleBatchConfigConfirm(list) {
    this.batchConfigModal.batchConfigVisible = false;
    this.deductMoneyForm.formValues[this.batchConfigModal.fitleValue.type] = [
      "批量数据",
    ];
    this.deductMoneyForm.formValues[this.batchConfigModal.fitleValue.code] =
      list;
    this.deductMoneyForm.formValues[
      this.batchConfigModal.fitleValue.code.replace("List", "")
    ] = "";
    this.batchConfigModal.fitleValue.value = "";
  }

  private handleClickDetail(row) {
    this.modalDetailList = row.details;
    this.deductMoneyOrderModal.deductMoneyVisible = true;
  }

  private handlePageChange(pages) {
    this.pageService.pageSize = pages.pageSize;
    this.requestList();
  }
}
</script>
  
<style lang="less" scoped>
</style>