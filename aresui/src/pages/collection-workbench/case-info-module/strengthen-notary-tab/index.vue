<template>
  <div class="strengthenNotaryTab" data-area-id="294" :data-area-attach-value="caseNumber">
    <strengthen-notary-form @handleClickSearch="handleClickSearch" :traceValues="searchFormTraceValues" />
    <strengthen-notary-table
      :pageService="pageService"
      :tableList="tableList"
      @handlePageChange="handlePageChange"
      @handleClickApply="handleClickApply"
      @handleClickDetail="handleClickDetail"
      @handleClickUpload="handleClickUpload"
      @handleClickProgress="handleClickProgress"
      @handleClickRembursement="handleClickRembursement"
      @handleClickFileLook="handleClickFileLook"
      @handleExpandChange="handleExpandChange"
    />
    <apply-modal
      ref="applyModal"
      :caseNumber="caseNumber"
      :uid="uid"
      :queryOrderInfoList="queryOrderInfoList"
      @getList="getList"
      @handleModalSubmitForm="handleModalSubmitForm"
    />
    <apply-detail-modal
      ref="applyDetailModal"
      :modalDetail="modalDetail"
      :isModalDetail="isModalDetail"
      :rowItem="rowItem"
      @handleDetailSubmitForm="handleDetailSubmitForm"
    />
    <upload-modal ref="uploadModal" :businessNo="businessNo" :rowItem="rowItem" />
    <progress-modal
      ref="progressModal"
      :rowItem="rowItem"
      :progressList="progressList"
      :businessNo="businessNo"
    />
    <rembursement-modal
      ref="rembursementModal"
      :rowItem="rowItem"
      :pageService="pageService"
      :rembursementList="rembursementList"
      @handleChangepPages="handleChangepPages"
    />
    <file-look-modal
      ref="fileLookModal"
      :rowItem="rowItem"
      :fileLookList="fileLookList"
    />
  </div>
</template>

<script lang="ts">
import BigNumber from "bignumber.js";
import { Vue, Component, Ref, Prop } from "vue-property-decorator";
import { PageService } from "~/utils/page.service";
import { Dependencies } from "~/core/decorator";
import { StrengthenNotary } from "~/services/collection-workbench/strengthen-notary-service";

interface ItemColumns {
  id: number;
  orderNo: string;
  applyBusId: string;
  executeBusId: string;
  applyAt: string;
  executeAt: string;
  status: string;
  remark: string;
  unpaidPrincipal: string;
  interest: string;
  fee: string;
  lateFee: string;
  otherFee: string;
  unpaidAmount: string;
}

@Component({
  components: {
    StrengthenNotaryForm: () =>
      import("./components/strengthen-notary-form.vue"),
    StrengthenNotaryTable: () =>
      import("./components/strengthen-notary-table.vue"),
    ApplyModal: () => import("./components/apply-modal.vue"),
    ApplyDetailModal: () => import("./components/apply-detail-modal.vue"),
    UploadModal: () => import("./components/upload-modal/index.vue"),
    ProgressModal: () => import("./components/progress-modal.vue"),
    RembursementModal: () => import("./components/rembursement-modal.vue"),
    FileLookModal: () => import("./components/file-look-modal.vue"),
  },
})
export default class StrengthenNotaryTab extends Vue {
  @Dependencies(StrengthenNotary) private strengthenNotary: StrengthenNotary;
  @Dependencies(PageService) private pageService: PageService;

  @Prop({ type: String, default: "" }) private uid;
  @Prop({ type: Object, default: {} }) private readInfo;

  @Ref("applyModal") private applyModal;
  @Ref("applyDetailModal") private applyDetailModal;
  @Ref("uploadModal") private uploadModal;
  @Ref("progressModal") private progressModal;
  @Ref("rembursementModal") private rembursementModal;
  @Ref("fileLookModal") private fileLookModal;

  private formValues = {};

  private progressList = [];

  private rembursementList: any = [];

  private tableList: ItemColumns[] = [];

  private fileLookList = [];

  private businessNo = "";

  private rowItem: any = {};

  private modalDetail = {};

  private isModalDetail = "";

  private queryOrderInfoList: any = [];

  private searchFormTraceValues = { search: 295, reset: 296 }

  private get caseNumber() {
    return this.$route.params.id || this.readInfo.caseNumber;
  }

  private getList() {
    this.strengthenNotary
      .queryNotaryList({
        ...this.formValues,
        caseNumber: this.caseNumber,
        page: this.pageService.pageIndex,
        size: this.pageService.pageSize,
      })
      .subscribe((res) => {
        if (Array.isArray(res.content)) {
          this.tableList = res.content;
          this.pageService.total = res.totalElements;
        }
      });
  }

  private created() {
    this.getList();
  }

  private queryOrderInfoByCaseNumber() {
    this.strengthenNotary
      .queryOrderInfoByCaseNumber({
        caseNumber: this.caseNumber,
      })
      .subscribe((res) => {
        if (Array.isArray(res)) {
          const list = res.map((item) => {
            const interest = new BigNumber(item.interest);
            const fee = new BigNumber(item.fee);
            const lateFee = new BigNumber(item.lateFee);
            const warrentyFee = new BigNumber(item.warrentyFee);
            const prepaymentFee = new BigNumber(item.prepaymentFee);
            const sumFee = interest
              .plus(fee)
              .plus(lateFee)
              .plus(warrentyFee)
              .plus(prepaymentFee);

            return {
              ...item,
              sumFee: Number(Number(sumFee).toFixed(2)),
            };
          });
          this.queryOrderInfoList = list;
          this.applyModal.modalVisiable = true;
        }
      });
  }

  private handlePageChange(pages) {
    this.pageService = { ...pages };
    this.getList();
  }

  private handleExpandChange(list, id) {
    const itemList: any = this.tableList.find((item) => item.id === id);
    this.$set(itemList, "childTableList", list);
  }

  private handleClickSearch(values) {
    const { orderNo, busId } = values;

    const applyStartAt = this.$filter.dateFormat(
      values.date?.length ? values.date[0] : ""
    );
    const applyEndAt = this.$filter.dateFormat(
      values.date?.length ? values.date[1] : ""
    );
    const executeStartAt = this.$filter.dateFormat(
      values.date1?.length ? values.date1[0] : ""
    );
    const executeEndAt = this.$filter.dateFormat(
      values.date1?.length ? values.date1[1] : ""
    );

    const params = {
      orderNo: orderNo ? orderNo : undefined,
      busId: busId ? busId : undefined,
      applyStartAt: applyStartAt ? applyStartAt + " 00:00:00" : undefined,
      applyEndAt: applyEndAt ? applyEndAt + " 23:59:59" : undefined,
      executeStartAt: executeStartAt ? executeStartAt + " 00:00:00" : undefined,
      executeEndAt: executeEndAt ? executeEndAt + " 23:59:59" : undefined,
    };
    this.formValues = { ...params };
    this.pageService.pageIndex = 1;
    this.getList();
  }

  private handleClickApply() {
    this.queryOrderInfoByCaseNumber();
  }

  private handleClickDetail(row, type) {
    this.rowItem = { ...row };
    this.isModalDetail = type;
    if (type === "") {
      this.strengthenNotary
        .queryOverdueAmount({
          businessNo: row.businessNo,
          orderNo: row.orderNo,
          isExecute: "isExecute",
        })
        .subscribe((res) => {
          if (res !== 422 && res !== 500) {
            this.modalDetail = { ...res, businessNo: row.businessNo };
            this.applyDetailModal.modalVisiable = true;
          }
        });
    } else if (type === "detail") {
      this.strengthenNotary
        .queryOverdueAmount({
          businessNo: row.businessNo,
          orderNo: row.orderNo,
        })
        .subscribe((res) => {
          if (res !== 422 && res !== 500) {
            this.modalDetail = { ...res, businessNo: row.businessNo };
            this.applyDetailModal.modalVisiable = true;
          }
        });
    }
  }

  private handleDetailSubmitForm() {
    this.getList();
  }

  private handleClickUpload(row) {
    this.rowItem = { ...row };
    const arr = [
      "TO_BE_VERIFIED",
      "EXECUTE_THE_PENDING_TESTIMONY",
      "AWAIT_CHECK_OBJECTION",
      "EXECUTION_HAS_BEEN_CERTIFIED",
    ];
    if (!arr.includes(row.status)) {
      return this.$message.error("该笔业务当前状态不支持材料的补充！");
    }
    this.businessNo = row.businessNo;
    this.uploadModal.uploadVisiable = true;
  }

  private handleClickProgress(row) {
    this.rowItem = { ...row };
    this.businessNo = row.businessNo;
    this.strengthenNotary
      .queryNotaryStatus({ businessNo: row.businessNo })
      .subscribe((res) => {
        if (Array.isArray(res.data)) {
          this.progressModal.progressVisiable = true;
          this.progressList = res.data;
        }
      });
  }

  private queryRepayInfoList() {
    this.strengthenNotary
      .queryRepayInfoList({
        businessNo: this.rowItem.businessNo,
        page: this.pageService.pageIndex,
        size: this.pageService.pageSize,
      })
      .subscribe((res) => {
        this.rembursementModal.rembursementVisiable = true;

        if (Array.isArray(res.content)) {
          this.rembursementList = res.content;
          this.pageService.total = res.totalElements;
        }
      });
  }

  private handleClickRembursement(row) {
    this.rowItem = { ...row };
    this.pageService.pageIndex = 1;
    this.pageService.pageSize = 20;
    this.queryRepayInfoList();
  }

  private handleChangepPages(pages) {
    this.pageService = { ...pages };
    this.queryRepayInfoList();
  }

  private handleClickFileLook(row) {
    this.rowItem = { ...row };
    const { businessNo } = row;
    this.strengthenNotary.queryFileInfoList({ businessNo }).subscribe((res) => {
      if (Array.isArray(res.data)) {
        this.fileLookList = res.data;
        this.fileLookModal.fileLookVisiable = true;
      }
    });
  }

  // 申请公正弹窗
  private handleModalSubmitForm(values) {
    this.strengthenNotary.apply({ ...values }).subscribe((res) => {
      if (res !== 422 && res !== 500) {
        this.$message.success("发起成功");
        this.applyModal.modalVisiable = false;
        this.getList();
      }
    });
  }
}
</script>

<style lang="less" scoped>
</style>
