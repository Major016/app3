<template>
  <div class="ai-parameter-configuration-config-table">
    <data-box
      :data="tableList"
      @onPageChange="handlePageChange"
      :page="pageService"
    >
      <template slot="buttons">
        <el-button v-auth="251560010275" @click="handleClickAdd">
          新增
        </el-button>
      </template>
      <template slot="columns">
        <el-table-column prop="queueNames" show-overflow-tooltip label="队列" />
        <el-table-column prop="occurs" label="并发数" />
        <el-table-column prop="mode" label="选案模式">
          <template slot-scope="{ row }">
            {{ row.mode.includes("MANUAL") ? "手动选案" : null }}
            {{ row.mode.includes("STRATEGY") ? "策略选案" : null }}
          </template>
        </el-table-column>
        <el-table-column prop="limitInfo" label="时间次数限制" />
        <el-table-column prop="applyTime" label="任务发起时间" />
        <el-table-column prop="status" label="状态">
          <template slot-scope="{ row }">
            {{ row.status === "ENABLE" ? "启用" : null }}
            {{ row.status === "DISABLE" ? "停用" : null }}
          </template>
        </el-table-column>
        <el-table-column label="操作">
          <template slot-scope="{ row }">
            <el-button
              type="text"
              v-auth="251560010276"
              @click="handleClick('look', row)"
            >
              查看
            </el-button>
            <el-button
              type="text"
              v-auth="251560010277"
              @click="handleClick('edit', row)"
            >
              编辑
            </el-button>
            <el-button
              type="text"
              v-auth="251560010278"
              @click="handleClick('copy', row)"
            >
              复制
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
export default class AiSupportStrategyConfigTable extends Vue {
  @Prop({
    type: Object,
    default: () => {},
  })
  private pageService;

  @Prop({
    type: Array,
    default: () => [],
  })
  private tableList;

  @Prop({
    type: Array,
    default: () => [],
  })
  private phoneTypeOptions;

  private mapStatus(phoneType) {
    const data = this.phoneTypeOptions.find((item) => item.code === phoneType);
    return data?.name ? data?.name : phoneType;
  }

  private handleClickAdd() {
    this.$emit("handleClickAdd");
  }

  private handlePageChange(pages) {
    this.$emit("handlePageChange", pages);
  }

  private handleClick(code, row) {
    this.$emit("handleClick", code, row);
  }
}
</script>
    
<style lang="less" scoped>
</style>