<template>
  <div class="risk-info-table">
    <data-box
      :data="tableList"
      :page="pageService"
      :height="300"
      @onPageChange="handlePageChange"
    >
      <template slot="columns">
        <el-table-column prop="createdAt" label="调额时间" />
        <el-table-column prop="businessType" label="账户类型" />
        <el-table-column prop="changeType" label="调整方向" />
        <el-table-column prop="limit" label="调整后额度" >
          <template slot-scope="{row}">
            {{ $filter.toThousands(row.limit) }}
          </template>
        </el-table-column>
        <el-table-column prop="scene" label="调额场景" />
        <el-table-column prop="adjustLimitType" label="调整额度类型" />
        <el-table-column prop="dueDate" label="额度到期日" />
      </template>
    </data-box>
  </div>
</template>
  
  <script lang="ts">
import { Vue, Component, Prop } from "vue-property-decorator";
import { PageService } from "~/utils/page.service";
import { Dependencies } from "~/core/decorator";

@Component
export default class RiskInfoTable extends Vue {
  @Prop({ type: Object, default: () => {} }) private pageService;

  @Prop({ type: Array, default: () => [] }) private tableList;

  @Prop({ type: Array, default: () => [] }) private businessTypesOptions;

  @Prop({ type: Array, default: () => [] }) private scenesOptions;

  @Prop({ type: Array, default: () => [] }) private typesOptions;

  private mapType(arr, value) {
    const type = arr.find((item) => item.code === value);
    return type?.name ? type.name : "";
  }

  private handlePageChange(page) {
    this.$emit("handlePageChange", page);
  }
}
</script>
    
<style lang="less" scoped>
</style>