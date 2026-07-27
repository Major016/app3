<template>
  <el-dialog
    title="扣款详情"
    :visible.sync="deductMoneyVisible"
    :close-on-click-modal="false"
    :close-on-press-escape="false"
    append-to-body
    width="1180px"
    @close="deductMoneyVisible = false"
  >
    <el-table
      :data="
        tableModalList.slice(
          (pagination.current - 1) * pagination.pageSize,
          pagination.current * pagination.pageSize
        )
      "
      max-height="480"
      size="small"
      class="out-table"
    >
      <el-table-column type="index" width="50" label="序号" />
      <el-table-column
        prop="deductTime"
        label="扣款时间"
        show-overflow-tooltip
      />
      <el-table-column
        prop="bookedTime"
        label="入账时间"
        show-overflow-tooltip
      />
      <el-table-column prop="loanNo" label="订单号" show-overflow-tooltip/>
      <el-table-column prop="assetBank" label="资金方" />
      <el-table-column prop="cardNo" label="扣款卡号" show-overflow-tooltip />
      <el-table-column prop="bank" label="所属银行" />
      <el-table-column prop="deductExpectedAmount" label="扣款发起金额" />
      <el-table-column prop="deductSuccessAmount" label="扣款成功金额" />
      <el-table-column prop="deductNo" label="交易流水号" show-overflow-tooltip/>
      <el-table-column prop="channel" label="通道" />
      <el-table-column prop="deductStatus" label="状态">
        <template slot-scope="{ row }">
          {{ handleMapDeductStatus(row) }}
        </template>
      </el-table-column>
    </el-table>
    <el-pagination
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
      :current-page="pagination.current"
      :page-sizes="[20, 40, 60, 100, 200]"
      :page-size="pagination.pageSize"
      layout="total, sizes, prev, pager, next, jumper"
      :total="tableModalList.length"
      size="small"
      style="text-align: right; margin-top: 10px"
    />
  </el-dialog>
</template>
<script lang="ts">
import { Vue, Component, Prop, Watch } from "vue-property-decorator";
import { Options, TabelItem } from "../index.vue";
import { Dependencies } from "~/core/decorator";
import { PageService } from "~/utils/page.service";

interface Pages {
  current: number;
  pageSize: number;
  total: number;
}

@Component
export default class DeductMoneyOrderModal extends Vue {
  @Dependencies(PageService) private pageService: PageService;

  @Prop({
    default: () => [],
  })
  private tableModalList;

  @Prop({
    default: () => [],
  })
  private deductStatusOp: Options[];

  private deductMoneyVisible = false;

  private pagination: Pages = {
    current: 1,
    pageSize: 20,
    total: 0,
  };

  private handleMapDeductStatus(row) {
    const filterOption = this.deductStatusOp.find(
      (item) => item.code === row.deductStatus
    );
    return filterOption?.name;
  }

  private handleSizeChange(pageSize) {
    this.pagination.pageSize = pageSize;
  }

  private handleCurrentChange(current) {
    this.pagination.current = current;
  }
}
</script>
  
<style lang="less" scoped>
</style>