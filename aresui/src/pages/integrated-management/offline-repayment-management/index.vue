<template>
  <div class="bank-statement-query">
    <page-form
      ref="pageForm"
      @handleClickSearch="handleClickSearch"
      @handleResetForm="handleResetForm"
    />
    <div class="tabs-container">
      <el-tabs
        type="border-card"
        v-model="activeName"
        @tab-click="handleTabClick"
      >
        <el-tab-pane label="预约成功列表" name="appointment">
          <AppointmentTable
            :tableList="tableList"
            :pageService="successPage"
            @handleTablePageChange="handleSuccessTablePageChange"
            @onDetail="onDetail"
            @onInvalid="onInvalid"
          />
        </el-tab-pane>
        <el-tab-pane label="历史预约列表" name="history">
          <HistoryTable
            :tableList="historyTableList"
            :pageService="historyPage"
            @handleTablePageChange="handleHistoryTablePageChange"
            @onDetail="onDetail"
          />
        </el-tab-pane>
      </el-tabs>
    </div>

    <DetailModal ref="detailgModal" :rowData="rowData" />
  </div>
</template>
<script lang="ts">
import { Vue, Component, Ref } from "vue-property-decorator";
import { Layout, Dependencies } from "~/core/decorator";
import { OfflineRepaymentService } from "~/services/collection-workbench/offline-repayment.service";

@Layout("workspace")
@Component({
  components: {
    PageForm: () => import("./components/form.vue"),
    AppointmentTable: () => import("./components/table.vue"),
    HistoryTable: () => import("./components/history-table.vue"),
    DetailModal: () => import("./components/detail-modal.vue"),
  },
})
export default class BankStatementQuery extends Vue {
  @Dependencies(OfflineRepaymentService)
  private offlineRepaymentService: OfflineRepaymentService;

  @Ref("detailgModal") private detailModal!: any;
  @Ref("pageForm") private pageForm!: any;

  private rowData = {};
  private tableList = [];
  private formValues: any = {
    date: [
      new Date().toISOString().split("T")[0],
      new Date().toISOString().split("T")[0],
    ],
  };
  private activeName = "appointment";
  private successPage = {
    page: 1,
    size: 10,
    total: 0,
  };

  private historyTableList = [];
  private historyPage = {
    page: 1,
    size: 10,
    total: 0,
  };

  private created() {
    this.handleClickSearch({
      date: [
        new Date().toISOString().split("T")[0],
        new Date().toISOString().split("T")[0],
      ],
    });
  }

  private handleTabClick(val) {
    this.activeName = val?.name;
  }

  private onDetail(row) {
    this.rowData = row;
    this.detailModal.modalVisible = true;
    // 查看明细
  }
  private onInvalid(row) {
    // 置为失效
    this.offlineRepaymentService
      .setValid({ reserveNo: row.reserveNo })
      .then((res) => {
        if (res?.code !== 200) return;
        this.getList({ page: 1, size: this.successPage.size });
        this.getHistoryList({ page: 1, size: this.historyPage.size });
      });
  }

  private getList({ page, size }) {
    const pages = {
      page,
      size,
    };

    this.offlineRepaymentService
      .getAppoinmentList({ ...this.formValues, ...pages, type: 0 })
      .then((res) => {
        if (res?.code !== 200) return;
        const { content = [], totalElements = 0 } = res?.data || {};
        this.tableList = content;
        this.successPage = {
          ...pages,
          total: totalElements,
        };
      });
  }

  private handleClickSearch(formValues) {
    const { customerName, uid, date, status, orderNo, reserveNo } =
      formValues;
    const params: any = {
      customerName,
      uid,
      status,
      orderNo,
      reserveNo,
    };

    if (date?.length > 0) {
      params.startTime = this.$filter.dateFormat(date[0] || "") + " 00:00:00";
      params.endTime = this.$filter.dateFormat(date[1] || "") + " 23:59:59";
    }
    for (const item in params) {
      if (params[item] === "" || !params[item]) {
        params[item] = undefined;
      }
    }
    this.formValues = { ...params };
    this.getList({ page: 1, size: this.successPage.size });
    this.getHistoryList({ page: 1, size: this.historyPage.size });
  }

  private handleSuccessTablePageChange(pages) {
    this.getList(pages);
  }

  private getHistoryList({ page, size }) {
    const pages = {
      page,
      size,
    };

    this.offlineRepaymentService
      .getAppoinmentList({ ...this.formValues, ...pages, type: 1 })
      .then((res) => {
        if (res?.code !== 200) return;
        const { content = [], totalElements = 0 } = res?.data || {};
        this.historyTableList = content;
        this.historyPage = {
          ...pages,
          total: totalElements,
        };
      });
  }

  private handleHistoryTablePageChange(pages) {
    this.getHistoryList(pages);
  }

  private handleResetForm() {
  }
}
</script>

<style lang="less" scoped>
.tabs-container {
  padding: 10px;
}
</style>
