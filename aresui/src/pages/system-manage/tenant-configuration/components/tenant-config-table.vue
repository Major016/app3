<template>
  <data-box
    :data="tableList"
    @onPageChange="handlePageChange"
    :page="pageService"
    rowKey="code"
  >
    <template slot="buttons">
      <el-button v-auth="1160" @click="handleClickAddList"> 新增 </el-button>
    </template>

    <template slot="columns">
      <el-table-column prop="code" label="租户代码" />
      <el-table-column prop="name" label="租户名称" />
      <el-table-column
        prop="type"
        label="业务类型"
        :formatter="
          (row) => $filter.dictConvert(row.type, 'TenantBusinessType')
        "
      >
      </el-table-column>
      <el-table-column
        prop="integrationMode"
        label="集成方式"
        :formatter="
          (row) =>
            $filter.dictConvert(row.integrationMode, 'TenantIntegrationMode')
        "
      />
      <el-table-column prop="updatedBy" label="操作人" />
      <el-table-column prop="updatedAt" label="更新时间" />
      <el-table-column
        prop="status"
        label="状态"
        :formatter="(row) => $filter.dictConvert(row.status, 'CommonState')"
      >
      </el-table-column>
      <el-table-column prop="id" label="操作">
        <template slot-scope="{ row }">
          <el-button type="text" v-auth="1161" @click="handleClickEdit(row)">
            编辑
          </el-button>
          <el-button type="text" v-auth="1162" @click="handleClickView(row)">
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

  private handleClickAddList() {
    this.$emit("handleClickAddList");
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
