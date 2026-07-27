<template>
  <data-box
    :data="tableList"
    @onPageChange="handlePageChange"
    :page="pageService"
  >
    <template slot="buttons">
      <el-button @click="handleClickAddList" v-auth="25147001030">
        新增
      </el-button>
      <el-button @click="handleClickUpload" v-auth="25147001034">
        减免账户月度数据上传
      </el-button>
    </template>
    <template slot="columns">
      <el-table-column prop="code" label="规则代码" />
      <el-table-column prop="name" label="规则名称" />
      <el-table-column prop="status" label="状态">
        <template slot-scope="{ row }">
          {{ row.status === 1 ? "启用" : "停用" }}
        </template>
      </el-table-column>
      <el-table-column prop="operatorRealName" label="操作人" />
      <el-table-column prop="updatedAt" label="操作时间" />
      <el-table-column prop="id" label="操作">
        <template slot-scope="{ row }">
          <el-button
            type="text"
            v-auth="25147001032"
            @click="handleClickDel(row)"
          >
            删除
          </el-button>
          <el-button
            type="text"
            v-auth="25147001031"
            @click="handleClickEdit(row)"
          >
            编辑
          </el-button>
        </template>
      </el-table-column>
    </template>
  </data-box>
</template>
    
    
<script lang="ts">
import { Vue, Component, Prop } from "vue-property-decorator";

@Component
export default class DerateRuleTable extends Vue {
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

  private handleClickUpload() {
    this.$emit("handleClickUpload");
  }

  private handleClickDel(row) {
    this.$emit("handleClickDel", row);
  }

  private handleClickEdit(row) {
    this.$emit("handleClickEdit", row);
  }
}
</script>
    
<style lang="less" scoped>
</style>