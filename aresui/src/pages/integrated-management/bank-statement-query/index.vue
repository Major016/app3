<template>
  <div class="bank-statement-query">
    <div class="notice-wrapper">
      <p>
        <i class="el-icon-warning-outline"></i>
        转账日期、挂账日期、销账日期至少必填其一；流水号、付方姓名、付方账号、摘要、客户uid至少必填其一
      </p>
    </div>
    <page-form
      ref="pageForm"
      @handleClickSearch="handleClickSearch"
      @handleResetForm="handleResetForm"
    />
    <page-table
      :tableList="tableList"
      :pageService="pageService"
      @handleTablePageChange="handleTablePageChange"
    />
  </div>
</template>
<script lang="ts">
import { Vue, Component, Ref } from "vue-property-decorator";
import { PageService } from "~/utils/page.service";
import { Layout, Dependencies } from "~/core/decorator";
import { OfflineRepaymentService } from "~/services/collection-workbench/offline-repayment.service";

@Layout("workspace")
@Component({
  components: {
    PageForm: () => import("./components/form.vue"),
    PageTable: () => import("./components/table.vue"),
  },
})
export default class BankStatementQuery extends Vue {
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(OfflineRepaymentService)
  private offlineRepaymentService: OfflineRepaymentService;

  @Ref("batchConfigModal") private batchConfigModal!: any;
  @Ref("pageForm") private pageForm!: any;

  private rowData = {};
  private tableList = [];
  private formValues = {};

  private getList() {
    const pages = {
      page: this.pageService.pageIndex,
      size: this.pageService.pageSize,
    };
    this.offlineRepaymentService
      .getChargeList({ ...this.formValues, ...pages })
      .then((res) => {
        const { content = [], totalElements = 0 } = res?.data || {};
        this.tableList = content;
        this.pageService.total = totalElements;
      });
  }

  private handleClickSearch(formValues) {
    this.pageService.pageIndex = 1;
    const {
      transDate,
      chargeUpDate,
      chargeOffDate,
      bankSerial,
      paymentName,
      paymentAccount,
      abstr,
      uid,
      matchRemark,
      transAmountMin,
      transAmountMax,
    } = formValues;

    const params: any = {
      bankSerial,
      paymentName,
      paymentAccount,
      abstr,
      uid,
      matchRemark,
      transAmountMin,
      transAmountMax,
    };
    if (transDate?.length > 0) {
      params.transDateStart = this.$filter.dateFormat(transDate[0] || "");
      params.transDateEnd = this.$filter.dateFormat(transDate[1] || "");
    }
    if (chargeUpDate?.length > 0) {
      params.chargeUpDateStart = this.$filter.dateFormat(chargeUpDate[0] || "");
      params.chargeUpDateEnd = this.$filter.dateFormat(chargeUpDate[1] || "");
    }
    if (chargeOffDate?.length > 0) {
      params.chargeOffDateStart = this.$filter.dateFormat(
        chargeOffDate[0] || ""
      );
      params.chargeOffDateEnd = this.$filter.dateFormat(chargeOffDate[1] || "");
    }

    for (const item in params) {
      if (params[item] === "" || !params[item]) {
        params[item] = undefined;
      }
    }
    this.formValues = { ...params };
    // console.info(this.formValues, "this.formValues");
    this.getList();
  }

  private handleTablePageChange(pages) {
    this.pageService = { ...pages };
    this.getList();
  }

  private handleResetForm() {
    this.tableList = [];
  }
}
</script>

<style lang="less" scoped>
.notice-wrapper {
  margin: 10px;
  color: #f56c6c;
  font-size: 13px;
  .el-icon-warning-outline {
    font-size: 13px;
    color:#20a0ff;
    display: inline-block;
  }
}
</style>
