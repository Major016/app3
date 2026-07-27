<template>
  <data-box
    :data="tableList"
    @onPageChange="handlePageChange"
    :page="pageService"
  >
    <template slot="columns">
      <el-table-column prop="bpmNo" label="BPM单号" />
      <el-table-column prop="uid" show-overflow-tooltip label="uid" />
      <el-table-column prop="status" label="状态">
        <template slot-scope="{ row }">
          {{ mapStatus(row.status) }}
        </template>
      </el-table-column>
      <el-table-column prop="failReason" label="失败原因" />
      <el-table-column prop="operatorName" label="发起人姓名" />
      <el-table-column prop="adjustmentRange" label="调整范围">
        <template slot-scope="{ row }">
          {{ mapAdjustmentRange(row.adjustmentRange) }}
        </template>
      </el-table-column>
      <el-table-column prop="adjustmentCategory" label="调整分类" />
      <el-table-column prop="adjustmentAmount" label="调整金额" />
      <el-table-column prop="createdAt" label="发起时间" />
      <el-table-column label="操作">
        <template slot-scope="{ row }">
          <el-button
            v-if="row.status === 'NOTARY_WAIT'"
            @click="handleSendTextMes(row)"
            type="text"
          >
            重新发送短信
          </el-button>
        </template>
      </el-table-column>
    </template>
  </data-box>
</template>
        
        
<script lang="ts">
import { Vue, Component, Prop } from "vue-property-decorator";

@Component
export default class DerateApplyTable extends Vue {
  @Prop({
    default: () => [],
  })
  private tableList: [];

  @Prop({
    default: () => [],
  })
  private statusOptions;

  @Prop({
    default: () => [],
  })
  private adjustmentRangeOptions;

  @Prop({
    default: () => {},
  })
  private pageService;

  private mapStatus(status) {
    const data = this.statusOptions.find((item) => item.code?.split(",").includes(status));
    return data?.name ? data?.name : status;
  }

  private mapAdjustmentRange(adjustmentRange) {
    const data = this.adjustmentRangeOptions.find(
      (item) => item.code === adjustmentRange
    );
    return data?.name ? data?.name : adjustmentRange;
  }

  private handlePageChange(pages) {
    this.$emit("handleTablePageChange", pages);
  }

  private handleSendTextMes(row) {
    this.$emit("handleSendTextMes", row);
  }
}
</script>
        
  <style lang="less" scoped>
</style>