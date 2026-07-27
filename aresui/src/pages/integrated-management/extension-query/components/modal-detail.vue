<template>
  <div class="modal-detail">
    <el-dialog
      title="协商还款详情"
      :visible.sync="modalVisible"
      width="62%"
      v-dialogDrag
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      append-to-body
    >
      <section class="component">
        <data-box :data="tableData">
          <template slot="columns">
            <el-table-column prop="stageNo" label="期数" />
            <el-table-column prop="repaymentDate" label="还款日" />
            <el-table-column prop="statusDesc" label="还款状态" />
            <el-table-column prop="totalAmount" label="应还金额" />
            <el-table-column prop="repaidAmount" label="已还金额" />
            <el-table-column prop="leftAmount" label="剩余未还金额" />
          </template>
        </data-box>
        <div class="confirm-button">
          <el-button @click="modalVisible = false">
            关闭
          </el-button>
        </div>
      </section>
    </el-dialog>
  </div>
</template>
<script lang="ts">
import { Vue, Component } from "vue-property-decorator";

@Component
export default class ModalDetail extends Vue {
  private modalVisible = false;

  private tableData = [];
}
</script>
  
<style lang="less" scoped>
</style>



