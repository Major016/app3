<template>
  <div class="extension-query-table">
    <data-box
      rowKey="index"
      :data="tableList"
      @onPageChange="handlePageChange"
      :page="pageService"
    >
      <template slot="columns">
        <el-table-column
          prop="bpmNo"
          show-overflow-tooltip
          label="BPM审批单号"
        />
        <el-table-column prop="caseNumber" label="客户号" />
        <el-table-column prop="name" label="客户姓名" />
        <el-table-column
          prop="orderNo"
          show-overflow-tooltip
          label="协商还款订单号"
        />
        <el-table-column prop="applyName" label="协商还款发起人姓名" />
        <el-table-column prop="applyTime" label="协商还款发起时间" />
        <el-table-column prop="negotiateAmount" label="协商还款金额" />
        <el-table-column prop="stageNo" label="协商还款期数" />
        <el-table-column prop="firstRepaymentDate" label="首期还款日" />
        <el-table-column prop="statusDesc" label="状态">
          <template slot-scope="{ row }">
            {{ mapStatus(row.status) }}
          </template>
        </el-table-column>
        <el-table-column prop="failReason" label="失败原因" />
        <el-table-column label="操作">
          <template slot-scope="{ row }">
            <el-button
              v-if="detailArr.includes(row.status)"
              type="text"
              @click="handleClickDetail(row)"
            >
              查看详情
            </el-button>
            <el-button
              v-if="row.status === 'SMS_PUSH'"
              type="text"
              @click="exceptionHandling(row)"
            >
              重新发送短信
            </el-button>
            <el-button
              v-if="row.status === 'NOTARY_EXCEPTION'"
              type="text"
              @click="exceptionHandling(row)"
            >
              重新发起赋强
            </el-button>
          </template>
        </el-table-column>
      </template>
    </data-box>
  </div>
</template>
  <script lang="ts">
import { Vue, Component, Prop } from "vue-property-decorator";
@Component
export default class Table extends Vue {
  @Prop({
    default: () => [],
  })
  private statusOptions;

  @Prop({
    default: () => [],
  })
  private tableList: [];

  @Prop({
    default: () => {},
  })
  private pageService;

  private detailArr = ["NEGOTIATE_SUCCESS", "REVOKE"];

  private mapStatus(status) {
    const data = this.statusOptions.find((item) => item.value.includes(status));
    return data?.label ? data.label : status;
  }

  private handlePageChange(pages) {
    this.$emit("handleTablePageChange", pages);
  }

  private handleClickDetail(row) {
    this.$emit("handleClickDetail", row);
  }

  private exceptionHandling(row) {
    this.$emit("exceptionHandling", row);
  }
}
</script>
    
<style lang="less">
.extension-query-table {
  .el-button--text {
    margin-left: 0 !important;
  }
}
</style>