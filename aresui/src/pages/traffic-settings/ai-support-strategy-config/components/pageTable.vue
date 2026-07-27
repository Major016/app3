<template>
  <div class="ai-support-strategy-config-table">
    <data-box
      :data="tableList"
      @onPageChange="handlePageChange"
      :page="pageService"
    >
      <template slot="buttons">
        <el-button v-auth="251560010271" @click="handleClickAdd">
          新增
        </el-button>
      </template>
      <template slot="columns">
        <el-table-column prop="name" label="AI辅助策略名称" />
        <el-table-column prop="templateCode" label="AI外呼模版代码" />
        <el-table-column prop="templateName" label="AI外呼模版名称" />
        <el-table-column prop="phoneType" label="号码类型">
          <template slot-scope="{ row }">
            {{ mapStatus(row.phoneType) }}
          </template>
        </el-table-column>
        <el-table-column prop="mode" label="选案模式">
          <template slot-scope="{ row }">
            {{ row.mode === "MANUAL" ? "手动选案" : null }}
            {{ row.mode === "STRATEGY" ? "策略选案" : null }}
          </template>
        </el-table-column>
        <el-table-column prop="hengineCode" label="案件筛选策略" />
        <el-table-column prop="callMode" label="拨打模式">
          <template slot-scope="{ row }">
            {{ row.callMode === "STAT" ? "立即拨打" : null }}
            {{ row.callMode === "TMG" ? "定时拨打" : null }}
          </template>
        </el-table-column>
        <el-table-column prop="callTime" label="定时拨打时间" />
        <el-table-column prop="status" label="状态">
          <template slot-scope="{ row }">
            {{ row.status === "ENABLE" ? "启用" : null }}
            {{ row.status === "DISABLE" ? "停用" : null }}
          </template>
        </el-table-column>
        <el-table-column label="操作">
          <template slot-scope="{ row }">
            <el-button
              v-auth="251560010272"
              type="text"
              @click="handleClick('look', row)"
            >
              查看
            </el-button>
            <el-button
              v-auth="251560010273"
              type="text"
              @click="handleClick('edit', row)"
            >
              编辑
            </el-button>
            <el-button
              v-auth="251560010274"
              type="text"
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