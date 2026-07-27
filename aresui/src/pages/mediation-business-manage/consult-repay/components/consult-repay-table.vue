<template>
  <data-box
    :data="tableList"
    rowKey="id"
    @onPageChange="handlePageChange"
    :page="pageService"
    hiddenIndex
  >
    <template slot="columns">
      <el-table-column
        prop="caseNumber"
        label="客户号"
        width="140px"
        show-overflow-tooltip
      />
      <el-table-column
        prop="channelCustNo"
        label="渠道客户标识"
        width="140px"
        show-overflow-tooltip
      />
      <el-table-column
        prop="customerName"
        label="客户姓名"
        show-overflow-tooltip
      />
      <el-table-column
        prop="applyName"
        label="申请人名称"
        width="140px"
        show-overflow-tooltip
      />
      <el-table-column
        prop="caseStatusDesc"
        label="案件状态"
        show-overflow-tooltip
      />
      <el-table-column
        prop="medFilingDate"
        label="调解立案日期"
        width="150px"
        show-overflow-tooltip
      />
      <el-table-column
        prop="medExpiryDate"
        label="调解截止日期"
        width="150px"
        show-overflow-tooltip
      />
      <el-table-column
        prop="consultAmt"
        label="协商还款金额"
        width="150px"
        show-overflow-tooltip
      />
      <el-table-column
        prop="exemptionAmt"
        label="减免金额"
        show-overflow-tooltip
      />
      <el-table-column
        prop="consultAmtProportion"
        label="协商还款金额占本金比例"
        width="180px"
        show-overflow-tooltip
      />
      <el-table-column
        prop="consultDate"
        label="协商日期"
        show-overflow-tooltip
      />
      <el-table-column
        prop="consultPeriods"
        label="协商期数"
        show-overflow-tooltip
      />
      <el-table-column
        prop="firstRepayDate"
        label="首期还款日"
        width="140px"
        show-overflow-tooltip
      />
      <el-table-column
        prop="repayStatusDesc"
        label="协商还款状态"
        width="150px"
        show-overflow-tooltip
      />
      <el-table-column
        prop="createdAt"
        label="创建时间"
        width="150px"
        show-overflow-tooltip
      />
      <el-table-column prop="id" label="操作" fixed="right">
        <template slot-scope="{ row }">
          <el-button
            type="text"
            v-auth="1163"
            v-if="row.repayStatus === 'REPAYMENT_IN_PROGRESS'"
            @click="handleClickEdit(row)"
          >
            更新
          </el-button>
          <el-button type="text" v-auth="1164" @click="handleClickView(row)">
            查看
          </el-button>
        </template>
      </el-table-column>
    </template>
  </data-box>
</template>


<script lang="ts">
import { Vue, Component, Prop } from "vue-property-decorator";

@Component
export default class TenantConfigTable extends Vue {
  @Prop({
    default: () => [],
  })
  private tableList: [];

  @Prop({
    default: () => {},
  })
  private pageService;

  private handlePageChange(pages) {
    this.$emit("handlePageChange", pages);
  }

  private handleClickEdit(row) {
    this.$emit("handleClickEdit", row);
  }
  private handleClickView(row) {
    this.$emit("handleClickView", row);
  }
}
</script>

<style lang="less" scoped>
.tenant-config {
  .data-box {
    padding: 10px 10px 0 10px;
  }
}
</style>
