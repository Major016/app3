<template>
  <div class="duyan-telephone-traffic-tabel">
    <data-box
      :data="tableList"
      @onPageChange="handlePageChange"
      :page="pageService"
    >
      <template slot="buttons">
        <el-button v-auth="251560010155" @click="handleClickBatchAllot">
          批量分配
        </el-button>
        <el-button v-auth="251560010156" @click="handleClickBatchRemove">
          批量移除
        </el-button>
      </template>
      <template slot="columns">
        <el-table-column prop="realName" label="员工姓名" />
        <el-table-column prop="userName" label="用户名" />
        <el-table-column prop="deptName" label="所属机构" />
        <el-table-column prop="accountId" label="度言账号" />
        <el-table-column prop="createdAt" label="创建时间" />
        <el-table-column prop="operatorName" label="操作人" />
        <el-table-column label="操作">
          <template slot-scope="{ row }">
            <el-button
              type="text"
              v-if="row.accountId"
              v-auth="251560010157"
              @click="handleClickRemove(row)"
            >
              移除
            </el-button>
            <el-button
              type="text"
              v-if="!row.accountId"
              v-auth="251560010154"
              @click="handleClickAllot(row)"
            >
              分配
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
export default class DuyanTelephoneTrafficTable extends Vue {
  @Prop({
    default: () => [],
  })
  private tableList;

  @Prop({
    default: () => {},
  })
  private pageService;

  private handleClickBatchAllot() {
    this.$emit("handleClickBatchAllot", "BatchAllot");
  }

  private handleClickBatchRemove() {
    this.$emit("handleClickBatchRemove", "BatchRemove");
  }

  private handleClickRemove(row) {
    this.$emit("handleClickRemove", row.userName);
  }

  private handleClickAllot(row) {
    this.$emit("handleClickAllot", row.userName);
  }

  private handlePageChange(pages) {
    this.$emit("handlePageChange", pages);
  }
}
</script>
  
<style lang="less" scoped>
</style>