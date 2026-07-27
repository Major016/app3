
<template>
  <section class="order-history" data-area-id="271" :data-area-attach-value="getUid">
      <el-table
          :data="tableData"
          height="375"
          class="out-table"
          border
          style="width: 100%">
        <el-table-column
            prop="orderType"
            label="工单类型"
            :formatter="row => $filter.dictConvert(row.orderType, 'WorkOrderType')"
          >
          </el-table-column>
          <el-table-column
              prop="bpmNo"
              show-overflow-tooltip
              label="工单编号"
          >
          </el-table-column>
          <el-table-column
              prop="uid"
              show-overflow-tooltip
              label="uid"
          >
          </el-table-column>
          <el-table-column
              prop="mobile"
              :min-width="$helper.getColumnWidth(4)"
              label="手机号码"
          >
          </el-table-column>
          <el-table-column
              prop="createdAt"
              show-overflow-tooltip
              :formatter="row => $filter.dateTimeFormat(row.createdAt)"
              label="工单创建时间"
          >
          </el-table-column>
          <el-table-column
              prop="orderStatus"
              label="工单状态"
          >
          </el-table-column>
          <el-table-column
              prop="taskType"
              :formatter="row => workOrderTaskTypeOpsMap(row.taskType)"
              label="任务摘要"
          >
          </el-table-column>
          <el-table-column
              prop="handler"
              label="处理人"
          >
          </el-table-column>
          <el-table-column
              prop="handleTime"
              :formatter="row => $filter.dateTimeFormat(row.handleTime)"
              label="处理时间"
          >
          </el-table-column>
          <el-table-column
              prop="handleResult"
              label="处理结果"
          >
          </el-table-column>
          <el-table-column
              prop="auditResult"
              label="审批结果"
          >
        </el-table-column>
        <el-table-column label="操作" fixed="right" :width="$helper.getColumnWidth(10)">
            <template slot-scope="scope">
                <el-button type="text" size="small" @click="showMore(scope.row)" v-auth="25147001017" data-btn-id="272" :data-btn-attach-value="scope.row.bpmNo">查看</el-button>
            </template>
        </el-table-column>
      </el-table>
      <el-pagination
          :current-page="page"
          layout="total, sizes, prev, pager, next, jumper"
          :page-size="size"
          :page-sizes="pageSizeOpts"
          :total="total"
          @current-change="pageIndexChange"
          @size-change="pageSizeChange"
          size="small"
          style="margin: 10px 0; text-align: right;"
      ></el-pagination>
      <el-dialog
          :visible.sync="detailInfo.dialogDetailType"
          append-to-body
          :title="detailInfo.title || '查看'"
          width="70%"
          @close="detailInfo.dialogDetailType = false;refreshData()"
          data-area-id="273"
          :data-area-attach-value="orderDetailTraceValues.bpmNo"
          :before-close="onBeforeClose"
      >
          <workorder-detail
          :info="detailInfo"
          v-if="detailInfo.dialogDetailType"
          @close="detailInfo.dialogDetailType = false;refreshData()"
          :traceValues="orderDetailTraceValues"
          >
          </workorder-detail>
      </el-dialog>
  </section>
</template>

<script lang="ts">
import Vue from 'vue';
import { Dependencies } from "~/core/decorator";
import { Prop } from 'vue-property-decorator';
import { CaseWorkorderPageService } from '~/services/domain-service/case-workorder-page.service';
import Component from "vue-class-component";
import WorkorderDetail from '~/components/workorder-component/workorderDetail.vue'

@Component({
  components: {
    WorkorderDetail
  }
})
export default class WorkorderTab extends Vue {

  @Dependencies(CaseWorkorderPageService)
  private caseWorkorderPageService: CaseWorkorderPageService;
  @Prop({ type: Object, default: {} })
  private passData;

  private workOrderTaskTypeOps:any = [];
  private page: any = 1;
  private size: any = 20;
  private total: any = 0;
  private pageSizeOpts: any[] = [20, 40, 60, 100, 200];
  private tableData: any = []
  private detailInfo: any = {
    dialogDetailType: false,
    row: null,
    title: '',
    status: null
  }
  private orderDetailTraceValues: any = {};

  private get getUid() {
    return this.passData?.uid
  }

  private refreshData () {
    const params = {
        uid: this.passData?.uid,
        page: this.page - 1,
        size: this.size
    }
    this.caseWorkorderPageService
        .queryWorkOrderHistory(params)
        .subscribe(res => {
            if (res) {
                this.tableData = res.content
                this.total = res.totalElements
            }
        });
  }
  // 查看更多
  private showMore(row) {
    console.log(row)
    const { bpmNo } = row;
    this.caseWorkorderPageService
      .queryWorkOrder({
        bpmNo
      })
      .subscribe(res => {
        console.log('workorder res: ', res);
        if (res) {
            this.detailInfo.row = {...res};
            this.detailInfo.title = '查看'
            this.detailInfo.status = ''
            this.detailInfo.dialogDetailType = true
        }
      });

    this.orderDetailTraceValues = {
      areaId: 273,
      bpmNo: row?.bpmNo,
      historyOrder: 274,
      playRecord: 275,
      back: 276,
    }
  }
  private pageSizeChange(val) {
    this.size = val;
    this.page = 1;
    this.refreshData();
  }
  private pageIndexChange(val) {
    this.page = val;
    this.refreshData();
  }
  private workOrderTaskTypeOpsMap(taskType) {
    const index = this.workOrderTaskTypeOps.findIndex((v)=> v.code === taskType);
    if (index !== -1) {
      return this.workOrderTaskTypeOps[index].name;
    } else {
        return null;
    }
  }

  private created() {
    this.refreshData();
    this.caseWorkorderPageService
      .constantconfigGetConfig("workOrderTaskType")
      .then((res) => {
        if (Array.isArray(res.data)) {
          this.workOrderTaskTypeOps = res.data;
        }
      });
  }
  private onBeforeClose(done) {
    done();
    window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 273, xBtnId: 277, xAreaAttachValue: this.orderDetailTraceValues?.bpmNo });
  }
}
</script>

<style lang='less' scoped>
.order-history {
  overflow: auto;
}
/deep/.el-table--scrollable-x .el-table__body-wrapper {
  overflow-y: auto;
}
</style>
