<template>
  <el-dialog
    width="900px"
    title="还款查询"
    :visible.sync="rembursementVisiable"
    :close-on-click-modal="false"
    :close-on-press-escape="false"
    @close="uploadVisiable = false"
    data-area-id="309"
    :data-area-attach-value="rowItem.id"
    :before-close="onBeforeClose"
  >
    <el-form label-width="90px">
      <el-row :gutter="24">
        <el-col :span="10">
          <el-form-item label="订单编号:">
            {{ rowItem.orderNo }}
          </el-form-item>
        </el-col>
        <el-col :span="10">
          <el-form-item label="还款日期:">
            {{ rowItem.applyAt ? rowItem.applyAt + " - 至今" : null }}
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>
    <data-box
      :data="rembursementList"
      :page="pageService"
      :hiddenIndex="true"
      :height="300"
      @onPageChange="handlePageChange"
    >
      <template slot="columns">
        <el-table-column width="130" prop="repayDate" label="还款时间" />
        <el-table-column
          width="130"
          prop="repayUpdateDate"
          label="还款更新时间"
        />
        <el-table-column prop="repayAmount" label="还款金额" />
        <el-table-column prop="successAmount" label="成功金额" />
        <el-table-column prop="repayFailureAmount" label="失败金额" />
        <el-table-column prop="repayType" label="还款方式" />
        <el-table-column
          prop="repayId"
          label="交易日志编号"
          show-overflow-tooltip
          width="repayId"
        />
      </template>
    </data-box>
  </el-dialog>
</template>
<script lang="ts">
import { Vue, Component, Prop } from "vue-property-decorator";

@Component
export default class RembursementModal extends Vue {
  @Prop({ type: Array, default: () => [] }) private rembursementList;
  @Prop({ type: Object, default: () => {} }) private pageService;
  @Prop({ type: Object, default: () => {} }) private rowItem;

  private rembursementVisiable = false;

  private handlePageChange(pages) {
    this.$emit("handleChangepPages", pages);
  }

  private onBeforeClose(done) {
    done();
    window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 309, xBtnId: 310, xAreaAttachValue: this.rowItem.id });
  }
}
</script>

<style lang="less" scoped>
</style>
