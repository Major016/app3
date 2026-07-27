<template>
  <section class="component task-box">
    <data-box
      :data="flowData"
      :selectionList.sync="selectionList"
      rowKey="id"
      @onPageChange="handlePageChange"
      :page="pageService"
      ref="taskDataTable"
    >
      <template slot="buttons">
        <el-button @click="markRead" data-btn-id="429">标记已读</el-button>
        <el-button @click="del(false)" data-btn-id="430">删除</el-button>
        <el-button @click="beenRead" data-btn-id="431">一键已读</el-button>
      </template>
      <template slot="append">
        <el-radio-group v-model="msgStatus" @change="refreshData">
          <el-radio label="ALL" data-btn-id="436">全部消息</el-radio>
          <el-radio label="READ" data-btn-id="437">已读消息</el-radio>
          <el-radio label="UNREAD" data-btn-id="438">未读消息</el-radio>
        </el-radio-group>
      </template>
      <template slot="columns">
        <el-table-column
          label="消息类型"
          prop="msgType"
          :formatter="
            (row) => $filter.dictConvert(row.msgType, 'NoticeMsgType')
          "
          show-overflow-tooltip
        ></el-table-column>
        <el-table-column
          label="消息名称"
          prop="msgName"
          :formatter="
            (row) => $filter.dictConvert(row.msgName, 'NoticeMsgName')
          "
          show-overflow-tooltip
        ></el-table-column>
        <el-table-column
          label="消息内容"
          prop="msgContent"
          :min-width="$helper.getColumnWidth(10)"
          show-overflow-tooltip
        >
          <template slot-scope="{ row }">
            <span v-if="row.msgName === 'PRIVATE_SMS_TEMPLATE'">{{
              row.msgContent
            }}</span>
            <span v-else>
              {{ handleText01(row.msgContent) }}
              <span
                style="color: #3582fb; cursor: pointer; padding: 0px"
                @click="toWorkbench(handleCaseNumber(row.msgContent), row)"
                v-if="handleCaseNumber(row.msgContent)"
              >
                {{ handleCaseNumber(row.msgContent) }}
              </span>
              {{ handleText02(row.msgContent) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column
          label="时间"
          prop="createdAt"
          show-overflow-tooltip
        ></el-table-column>
        <el-table-column label="操作">
          <template slot-scope="scope">
            <el-button
              @click="view(scope.row)"
              type="text"
              data-btn-id="439"
              :data-btn-attach-value="scope.row.id"
              >查看</el-button
            >
            <el-button
              @click="del(scope.row)"
              type="text"
              data-btn-id="442"
              :data-btn-attach-value="scope.row.id"
              >删除</el-button
            >
          </template>
        </el-table-column>
      </template>
    </data-box>

    <el-dialog
      title="消息详情"
      :visible.sync="messageInfoFlag"
      @close="closeInfoDialog"
      :before-close="onBeforeClose"
      append-to-body
      width="1000px"
      data-area-id="440"
    >
      <el-table
        :data="infoData"
        :show-header="false"
        :cell-style="changeCellStyle"
        size="small"
        border
      >
        <el-table-column
          prop="infoTitle"
          show-overflow-tooltip
        ></el-table-column>
        <el-table-column
          prop="infoContent"
          :min-width="$helper.getColumnWidth(15)"
          show-overflow-tooltip
        >
          <span v-if="row.message" slot-scope="{ row }">
            <span v-if="row.infoType === 'PRIVATE_SMS_TEMPLATE'">{{
              row.infoContent
            }}</span>
            <span v-else>
              {{ handleText01(row.infoContent) }}
              <span
                style="color: #3582fb; cursor: pointer; padding: 0px"
                @click="
                  toWorkbench(handleCaseNumber(row.infoContent), currentRow)
                "
                v-if="handleCaseNumber(row.infoContent)"
              >
                {{ handleCaseNumber(row.infoContent) }}
              </span>
              {{ handleText02(row.infoContent) }}
            </span>
          </span>
          <span v-else slot-scope="{ row }">
            <span>
              {{ row.infoContent }}
            </span>
          </span>
        </el-table-column>
      </el-table>
    </el-dialog>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { Prop } from "vue-property-decorator";
import { MessageService } from "~/services/common-service/message.service";
import { State, namespace } from "vuex-class";
import { PEMISSION_TYPE } from "~/config/enum.config";

const workspaceModule = namespace("workspace");
const SoftphoneMutations = namespace("softphone");
const CollectionWorkbenchStore = namespace("collection-workbench");
@Component({
  components: {},
})
export default class TaskBox extends Vue {
  @CollectionWorkbenchStore.Mutation private setCaseEventType;
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(MessageService) private messageService: MessageService;
  @workspaceModule.Mutation private updateTaskNoticeData;
  @SoftphoneMutations.Mutation private setWorkRouter;
  @State private userData: any;
  @Prop({ type: Function }) private closeDia;

  private flowData: any = [];
  private selectionList: any = [];
  private msgStatus = "ALL";
  private messageInfoFlag = false;
  private infoData: any = [];
  private currentRow: any;

  public resetTaskBox() {
    this.flowData = [];
    this.selectionList = [];
    this.msgStatus = "ALL";
    this.infoData = [];
    this.currentRow = undefined;
  }

  private created() {
    this.getData();
  }

  private handlePageChange(pages) {
    this.pageService.pageIndex = pages.pageIndex;
    this.pageService.pageSize = pages.pageSize;
    this.getData();
  }

  private getData() {
    const params = {
      noticeType: "TASK",
      msgStatus: this.msgStatus,
      userId: this.userData.id,
      noticeMsgType: "ALL",
      urlid: 702,
    };
    this.messageService
      .getAllNotice(params, this.pageService)
      .subscribe((res) => {
        this.flowData = Array.isArray(res) ? res : [];
      });
  }

  /**
   * 刷新数据
   */
  private refreshData(clearSelection) {
    if(clearSelection){ // 清空多选
        if (this.$refs.taskDataTable) {
          (this.$refs['taskDataTable'] as any).clearSelection();
        }
    }
    this.pageService.pageIndex = 1;
    this.pageService.pageSize = 20;
    this.getData();
  }

  private toWorkbench(caseNumber, row) {
    const newCaseNumber = [
    "APPROVE",
    "CASE_TURN",
    "REPAY_APPOINTMENT",
    "NEXT_FOLLOW_UP",
    "APP_LOGIN",
    "REAL_TIME_REPAYMENT",
    "STAFF_ENTRY",
    "STAFF_LEAVE",
    "INBOUND",
    "TRANSFER_TO_MANUAL",
    "ALL",
    "CALL_ALERT",
    "WORKORDER_PROCESSING",
    "FOLLOWUP_RECORD_REPAIR",
    "URGE_ORDER",
    "STRATEGY_RECOMMERD",
    "UPLOAD",
    "SMS_REPLY",
  ].includes(row.msgType) ? caseNumber : row.caseNumber;
    this.setWorkRouter(true);
    this.setCaseEventType(
      this.userData.departmentType === "OUTER" ? "OUTER-PERSON" : "PERSONCASE"
    );
    let permission = PEMISSION_TYPE.TEL_PERSONAL;
    if(this.userData.departmentType === "OUTER"){
      permission = PEMISSION_TYPE.OUTER_PERSONAL;
    }
    this.$router.push({
      path: `/${
        this.userData.isMediationTenant
          ? "mediation-workbench"
          : "collection-workbench"
      }/${this.$common.Encrypt(newCaseNumber)}?from=99999&permission=${permission}`,
    });
  }

  private handleCaseNumber(msg) {
    if (!msg) return "";
    if (msg.match(/(?<={).*?(?=})/)) {
      return msg.match(/(?<={).*?(?=})/)[0];
    } else {
      return "";
    }
  }

  private handleText01(msg) {
    if (!msg) return "";
    const caseNumber = this.handleCaseNumber(msg);
    const index = msg.indexOf(caseNumber);
    return msg.slice(0, index);
  }

  private handleText02(msg) {
    if (!msg) return "";
    const caseNumber = this.handleCaseNumber(msg);
    const text01 = this.handleText01(msg);
    const index = caseNumber.length + text01.length;
    return msg.slice(index);
  }

  private changeCellStyle(row) {
    if (row.columnIndex === 0) {
      return "background: #D7D7D7 !important;";
    }
  }

  private view(row) {
    this.currentRow = row;
    this.messageService.getNoticeById({ id: row.id }).subscribe((res) => {
      this.infoData.push(
        {
          infoTitle: "消息时间",
          infoContent: res.createdAt,
        },
        {
          infoTitle: "消息类型",
          infoContent: this.$filter.dictConvert(res.msgType, "NoticeMsgType"),
        },
        {
          infoTitle: "消息名称",
          infoContent: this.$filter.dictConvert(row.msgName, "NoticeMsgName"),
        },
        {
          infoTitle: "消息内容",
          infoContent: res.msgContent,
          infoType: res.msgName,
          message: true,
        }
      );
      this.messageInfoFlag = true;
      this.refreshData(false);
    });
  }

  private beenRead() {
    this.$confirm("确定要标记全部消息为已读？", "提示", {
      distinguishCancelAndClose: true,
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    })
      .then(() => {
        const params = {
          messageType: "TASK_NOTICE",
          msgStatus: "READ",
          noticeStatus: "UNREAD",
          noticeType: "TASK",
        };

        this.messageService.updateMatchNoticeStatus(params).subscribe((res) => {
            if(typeof res !== 'number'){
                this.refreshData(true);
                this.updateTaskNoticeData(0);
            }
        });
        window.$$TraceSdk?.trace?.({
          label: "确定",
          xAreaId: 432,
          xBtnId: 433,
        });
      })
      .catch((action) => {
        if (action === "cancel") {
          window.$$TraceSdk?.trace?.({
            label: "取消",
            xAreaId: 432,
            xBtnId: 434,
          });
        } else {
          window.$$TraceSdk?.trace?.({
            label: "关闭icon",
            xAreaId: 432,
            xBtnId: 435,
          });
        }
        return;
      });
  }

  private del(row?) {
    const data = row ? [row] : this.selectionList;
    if (data.length === 0) {
      this.$message("请选择要删除的消息");
      return;
    }
    this.$confirm("确定要删除以选择的消息？", "提示", {
      distinguishCancelAndClose: true,
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    })
      .then(() => {
        const ids = data.map((item) => item.id);
        this.messageService
          .updateNoticeStatus({
            ids,
            msgStatus: "DEL",
            messageType: "TASK_NOTICE",
          })
          .subscribe(
            (res) => {
               if(typeof res !== 'number'){
                  this.refreshData(true);
               }
            },
            (err) => console.log(err)
          );

        window.$$TraceSdk?.trace?.({
          label: "确定",
          xAreaId: 443,
          xBtnId: 444,
          xAreaAttachValue: row?.id,
        });
      })
      .catch((action) => {
        if (action === "cancel") {
          window.$$TraceSdk?.trace?.({
            label: "取消",
            xAreaId: 443,
            xBtnId: 445,
            xAreaAttachValue: row?.id,
          });
        } else {
          window.$$TraceSdk?.trace?.({
            label: "关闭icon",
            xAreaId: 443,
            xBtnId: 446,
            xAreaAttachValue: row?.id,
          });
        }
        return;
      });
  }

  private markRead(type?) {
    const ids = this.selectionList.map((item) => item.id);
    if (type) {
      this.messageService
        .updateNoticeStatus({
          ids,
          msgStatus: "READ",
          messageType: "TASK_NOTICE",
        })
        .subscribe(
          (res) => {
             if(typeof res !== 'number'){
                this.refreshData(true);
             }
          },
          (err) => console.log(err)
        );
    } else {
      if (this.selectionList.length === 0) {
        this.$message("请选择要标记的消息");
        return;
      }
      this.messageService
        .updateNoticeStatus({
          ids,
          msgStatus: "READ",
          messageType: "TASK_NOTICE",
        })
        .subscribe(
          (res) => {
             if(typeof res !== 'number'){
               this.refreshData(true);
             }
          },
          (err) => console.log(err)
        );
    }
  }

  private closeInfoDialog() {
    this.infoData = [];
  }

  private onBeforeClose(done) {
    done();
    window.$$TraceSdk?.trace?.({
      label: "关闭icon",
      xAreaId: 440,
      xBtnId: 441,
      xAreaAttachValue: this.currentRow?.id,
    });
  }
}
</script>

<style lang="less">
</style>
