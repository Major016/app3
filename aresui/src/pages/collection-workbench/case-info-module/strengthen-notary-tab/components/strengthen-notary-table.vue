<template>
  <div class="strengthen-notary-table">
    <data-box
      :data="tableList"
      :page="pageService"
      :height="300"
      @onPageChange="handlePageChange"
      @expandChange="expandChange"
      :hiddenIndex="true"
      rowKey="id"
    >
      <template slot="buttons">
        <el-button
          type="primary"
          v-auth="authControlMethod.applyNotary"
          @click="handleClickApply"
          data-btn-id="297"
        >
          申请公证
        </el-button>
      </template>
      <template slot="columns">
        <el-table-column type="expand">
          <template slot-scope="props">
            <el-table
              :data="props.row.childTableList"
              style="margin-left: 40px; margin-top: 20px; width: 50%"
            >
              <el-table-column prop="serialNo" label="序号" />
              <el-table-column
                v-for="(item, index) in childColumn"
                :label="item.label"
                :prop="item.prop"
                :key="index"
              />
            </el-table>
          </template>
        </el-table-column>
        <el-table-column prop="orderNo" width="130px" label="订单编号" />
        <el-table-column
          label="公证业务编号"
          width="130px"
          show-overflow-tooltip
        >
          <template slot-scope="{ row }">
            <span
              style="color: #409eff; cursor: pointer"
              @click="handleClickDetail(row, 'detail')"
            >
              {{ row.applyBusId }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="applyAt" label="公证发起时间" width="130px" />
        <el-table-column
          prop="executeBusId"
          label="执行业务编号"
          width="130px"
          show-overflow-tooltip
        />
        <el-table-column prop="executeAt" label="执行发起时间" width="130px" />
        <el-table-column prop="businessScene" label="业务场景" width="100px">
          <template slot-scope="{ row }">
            {{ $filter.dictConvert(row.businessScene, "BusinessSceneEnum") }}
          </template>
        </el-table-column>
        <el-table-column
          prop="applyReason"
          label="发起理由"
          width="100px"
          show-overflow-tooltip
        />
        <el-table-column prop="status" label="业务状态" width="100px">
          <template slot-scope="{ row }">
            <span style="color: red">
              {{ $filter.dictConvert(row.status, "NotaryStatusEnum") }}
            </span>
          </template>
        </el-table-column>
        <el-table-column
          prop="unpaidPrincipal"
          label="本金（公证）"
          width="100px"
        />
        <el-table-column prop="interest" label="利息（公证）" width="100px" />
        <el-table-column prop="fee" label="罚息（公证）" width="100px" />
        <el-table-column prop="lateFee" label="违约金（公证）" width="120px" />
        <el-table-column
          prop="otherFee"
          label="其他费用（公证）"
          width="120px"
        />
        <el-table-column
          prop="unpaidAmount"
          label="还款总额（公证）"
          width="120px"
        />
        <el-table-column label="操作" fixed="right" width="350px">
          <template slot-scope="{ row }">
            <el-button
              type="text"
              v-auth="authControlMethod.signProgress"
              @click="handleClickProgress(row)"
              data-btn-id="303"
              :data-btn-attach-value="row.id"
            >
              签署进展
            </el-button>
            <el-button
              type="text"
              v-auth="authControlMethod.rembursement"
              @click="handleClickRembursement(row)"
              data-btn-id="308"
              :data-btn-attach-value="row.id"
            >
              还款查询
            </el-button>
            <el-button
              type="text"
              v-auth="authControlMethod.execution"
              @click="handleClickDetail(row, '')"
              data-btn-id="311"
              :data-btn-attach-value="row.id"
            >
              公证执行
            </el-button>
            <el-button
              type="text"
              v-auth="authControlMethod.materials"
              @click="handleClickUpload(row)"
              data-btn-id="316"
              :data-btn-attach-value="row.id"
            >
              材料补充
            </el-button>
            <el-button
              type="text"
              v-auth="authControlMethod.fileLook"
              @click="handleClickFileLook(row)"
              data-btn-id="322"
              :data-btn-attach-value="row.id"
            >
              文件查阅
            </el-button>
          </template>
        </el-table-column>
      </template>
    </data-box>
  </div>
</template>

<script lang="ts">
import { Vue, Component, Prop } from "vue-property-decorator";
import { Dependencies } from "~/core/decorator";
import { StrengthenNotary } from "~/services/collection-workbench/strengthen-notary-service";
import { authControl } from "../authControl";

@Component
export default class StrengthenNotaryTable extends Vue {
  @Dependencies(StrengthenNotary) private strengthenNotary: StrengthenNotary;

  @Prop({ type: Array, default: () => [] }) private tableList;
  @Prop({ type: Object, default: () => {} }) private pageService;

  private childColumn = [
    {
      prop: "repayDate",
      label: "约定还款日期",
    },
    {
      prop: "repayAmount",
      label: "还款金额",
    },
  ];

  private childTableList = [];

  private get authControlMethod() {
    return authControl(this.$route.query.from);
  }

  private expandChange(row) {
    if (row.expandedRows.length) {
      this.strengthenNotary
        .queryRepayPlan({
          businessNo: row.row.businessNo,
          orderNo: row.row.orderNo,
        })
        .subscribe((res) => {
          if (Array.isArray(res.data)) {
            this.$emit("handleExpandChange", res.data, row.row.id);
          }
        });
    }
  }

  private handlePageChange(page) {
    this.$emit("handlePageChange", page);
  }

  private handleClickApply() {
    this.$emit("handleClickApply");
  }

  private handleClickDetail(row, type) {
    this.$emit("handleClickDetail", row, type);
  }

  private handleClickUpload(row) {
    this.$emit("handleClickUpload", row);
  }

  private handleClickProgress(row) {
    this.$emit("handleClickProgress", row);
  }

  private handleClickRembursement(row) {
    this.$emit("handleClickRembursement", row);
  }

  private handleClickFileLook(row) {
    this.$emit("handleClickFileLook", row);
  }
}
</script>

<style lang="less" scoped>
</style>
