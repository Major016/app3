<!-- 同屏流水-->
<template>
  <section class="component" data-area-id="582">
    <data-box :data="list" class="box-table">
      <template slot="columns">
        <el-table-column
          label="发起时间"
          prop="applyTime"
          :show-overflow-tooltip="true"
        ></el-table-column>
        <el-table-column
          label="话务场景"
          prop="callTypeDesc"
          :show-overflow-tooltip="true"
        ></el-table-column>
        <el-table-column
          label="发起人"
          prop="applyName"
          :show-overflow-tooltip="true"
        ></el-table-column>
        <el-table-column
          label="接收人"
          prop="receiveName"
          :show-overflow-tooltip="true"
        ></el-table-column>
        <el-table-column
          label="会话时长"
          prop="time"
          :show-overflow-tooltip="true"
        ></el-table-column>
        <el-table-column
          label="发起状态"
          prop="result"
          :show-overflow-tooltip="true"
        ></el-table-column>
        <el-table-column label="操作" width="100px">
          <template slot-scope="scope">
            <el-button
              type="text"
              :data-btn-attach-value="scope.row.sessionId"
              @click="handlePlayBack(scope.row)"
              data-btn-id="583"
              v-if="scope.row.sessionId"
              >回放</el-button
            >
          </template>
        </el-table-column>
      </template>
    </data-box>
    <el-pagination
      @current-change="pageIndexChange"
      class="paginn"
      :current-page="page"
      :page-size="size"
      layout="total, prev, pager, next, jumper"
      :total="total"
    ></el-pagination>
    <div class="confirm-button">
      <el-button @click="emitClose" data-btn-id="550">关闭</el-button>
    </div>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import { Prop, Emit } from "vue-property-decorator";
import Component from "vue-class-component";
import { Dependencies } from "~/core/decorator";
import DataBox from "~/components/common/data-box.vue";
import { CommonService } from "~/utils/common.service";
import { CollectionWorkbenchService } from "~/services/collection-workbench/collection-workbench.service";

@Component({
  components: {
    DataBox,
  },
})
export default class ScreenRecord extends Vue {
  @Dependencies(CollectionWorkbenchService)
  private collectionWorkbenchService: CollectionWorkbenchService;
  @Prop({ type: Object }) private screenSharingObj: any;

  private list: any = [];
  private page: any = 1;
  private total: any = 0;
  private size: any = 10;
  private newPage: any = null;
  private currRow: any = null;
  // 同屏协助回放的定时器
  private pollingInterval: any = null;
  private pollingCount: number = 0;
  private maxPollingAttempts: number = 20;
  private pollingIntervalDuration: number = 2000;

  @Emit("close")
  private emitClose() {
    console.log("---");
  }

  private created() {
    this.refreshData();
  }

  private startPolling() {
    // 先清空旧定时器
    this.handleCreateSharingReceive();
    this.pollingInterval = setInterval(() => {
      if (this.pollingCount >= this.maxPollingAttempts) {
        clearInterval(this.pollingInterval);
        this.pollingInterval = null;
        return;
      }
      if (this.newPage && this.currRow) {
        this.newPage.postMessage(
          {
            type: "CREATE_SHARING",
            data: {
              sessionId: this.currRow.sessionId,
            },
          },
          "*"
        );
      }
      this.pollingCount++;
    }, this.pollingIntervalDuration);
  }

  private handleCreateSharingReceive() {
    if (this.pollingInterval) {
      this.newPage = null;
      this.currRow = null;
      clearInterval(this.pollingInterval);
      this.pollingInterval = null;
    }
  }

  private mounted() {
    window.addEventListener("message", (message) => {
      // CREATE_SHARING_RECEVIE 表示接收到消息
      if (message.data?.type === "CREATE_SHARING_RECEVIE") {
        this.handleCreateSharingReceive();
      }
    });
  }

  private beforeDestroy() {
    this.handleCreateSharingReceive();
  }

  private refreshData() {
    const params = {
      page: this.page,
      caseNumber: this.screenSharingObj.caseNumber,
      callId: this.screenSharingObj.callId,
      size: this.size,
    };
    this.collectionWorkbenchService.screenDataList(params).subscribe((res) => {
      if ([400, 422, 500].includes(res)) {
        return;
      }
      this.list = res.content;
      this.total = res.totalElements;
    });
  }

  private pageIndexChange(val) {
    this.page = val;
    this.refreshData();
  }

  private handlePlayBack(row) {
    const newOrigin = CommonService.getOriginScreenSharing();
    const currUrl = `${newOrigin}copilotplayerui/#/historyList`;
    this.newPage = window.open(currUrl, "_blank");
    this.currRow = row;
    this.startPolling();
  }
}
</script>

<style lang='less' scoped>
.paginn {
  margin-top: 20px;
  margin-right: 5px;
  text-align: right;
}
</style>
