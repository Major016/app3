<template>
  <data-box
    :data="tableList"
    @onPageChange="handlePageChange"
    :page="pageService"
  >
    <template slot="columns">
      <el-table-column prop="bpmNo" label="BPM单号" />
      <el-table-column prop="uid" label="uid" />
      <el-table-column prop="status" label="状态">
        <template slot-scope="{ row }">
          {{ mapStatus(row.status) }}
        </template>
      </el-table-column>
      <el-table-column prop="operatorName" label="发起人姓名" />
      <el-table-column prop="adjustmentRange" label="调整范围">
        <template slot-scope="{ row }">
          {{ mapAdjustmentRange(row.adjustmentRange) }}
        </template>
      </el-table-column>
      <el-table-column prop="adjustmentCategory" label="调整分类" />
      <el-table-column prop="adjustmentAmount" label="调整金额" />
      <el-table-column prop="createdAt" label="发起时间" />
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
    const data = this.statusOptions.find((item) => item.code === status);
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
}
</script>
        
  <style lang="less" scoped>
</style>