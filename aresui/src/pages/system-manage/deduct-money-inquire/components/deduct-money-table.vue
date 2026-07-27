<template>
  <data-box
    :rowKey="(Math.random() + new Date().getTime()).toString(32).slice(0, 8)"
    :data="tableList"
    @onPageChange="handlePageChange"
    :page="pageService"
  >
    <template slot="columns">
      <el-table-column prop="deductDate" label="扣款日期" />
      <el-table-column prop="caseNumber" label="客户号" />
      <el-table-column prop="customerName" label="客户姓名" />
      <el-table-column prop="deductExpectedAmount" label="扣款发起金额" />
      <el-table-column prop="deductSuccessAmount" label="扣款成功金额" />
      <el-table-column prop="deductWay" label="扣款方式">
        <template slot-scope="{ row }">
          {{ handleMapDeductWay(row) }}
        </template>
      </el-table-column>
      <el-table-column prop="operatorRealName" label="扣款发起人姓名" />
      <el-table-column prop="id" label="操作">
        <template slot-scope="{ row }">
          <el-button type="text" @click="handleClickDetail(row)">
            查看详情
          </el-button>
        </template>
      </el-table-column>
    </template>
  </data-box>
</template>
<script lang="ts">
import { Vue, Component, Prop } from "vue-property-decorator";
import { Options, TabelItem } from "../index.vue";

@Component
export default class DeductMoneyTable extends Vue {
  @Prop({
    default: () => [],
  })
  private tableList: TabelItem[];

  @Prop({
    default: () => {},
  })
  private pageService;

  @Prop({
    default: () => [],
  })
  private deductWayOptions: Options[];

  private handleMapDeductWay(row) {
    const filterOption = this.deductWayOptions.find(
      (item) => item.code === row.deductWay
    );
    return filterOption?.name;
  }

  private handleClickDetail(row) {
    this.$emit("handleClickDetail", row);
  }

  private handlePageChange(pages) {
    this.$emit("handlePageChange", pages);
  }
}
</script>
  
<style lang="less" scoped>
</style>