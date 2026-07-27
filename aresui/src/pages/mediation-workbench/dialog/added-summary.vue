<template>
  <div>
    <el-table
      :data="tableData"
      :border="true"
      style="width: 100%"
      max-height="404"
      :header-cell-style="rowStyle"
      :cell-style="rowStyle"
    >
      <el-table-column prop="contValue" label="电话号码" />
      <el-table-column prop="contactRelation" label="号码类型" />
      <el-table-column
        prop="contName"
        label="联系人姓名"
        show-overflow-tooltip
      />
      <el-table-column prop="socialRelation" label="社会关系" />
      <el-table-column prop="callTypeDesc" label="呼叫类型" width="100" align="center" :show-overflow-tooltip="true" />
      <el-table-column prop="callTime" label="拨打时间" />
      <el-table-column prop="aiPhoneCode" label="电话码(AI识别)" align="center" width="120"/>
      <el-table-column prop="aiCollectionRecord" label="催记(AI识别)" align="center" width="120" :show-overflow-tooltip="true"></el-table-column>
      <el-table-column label="操作">
        <template slot-scope="{ row }">
          <el-button
            type="text"
            @click="handleClickTelSummary(row.contValue, row)"
            data-btn-id="384"
            :data-btn-attach-value="row.callId"
            >总结</el-button
          >
        </template>
      </el-table-column>
    </el-table>
    <div class="footPages">
      <div></div>
      <el-pagination
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="pagination.current"
        :page-sizes="[5, 10, 20]"
        :page-size="pagination.pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="pagination.total"
        size="small"
      />
    </div>
  </div>
</template>


<script lang="ts">
import { Vue, Component, Prop } from "vue-property-decorator";

export interface RowItem {
  isSelf?: string;
  contValue: string;
  contactRelation: string;
  contName: string;
  callType: string;
  callTime: string;
}

export interface Pagination {
  current: number | string;
  pageSize: number | string;
  total: number | string;
}

@Component
export default class AddedSummary extends Vue {
  @Prop({
    default: () => [],
  })
  private tableData!: RowItem[];

  @Prop({
    default: {
      current: 1,
      pageSize: 5,
      total: 0,
    },
  })
  private pagination!: Pagination;

  private rowStyle() {
    return "text-align:center";
  }

  private handleSizeChange(pageSize: string | number) {
    this.$emit("handleSizeChange", pageSize);
  }

  private handleCurrentChange(current: string | number) {
    this.$emit("handleCurrentChange", current);
  }

  private handleClickTelSummary(contValue: string, row: RowItem) {
    this.$emit("handleClickTelSummary", contValue, row);
  }
}
</script>

<style lang="less" scoped>
.footPages {
  padding-top: 20px;
  display: flex;
  justify-content: space-between;
}
</style>
