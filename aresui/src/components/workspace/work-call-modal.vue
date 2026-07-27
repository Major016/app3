<template>
  <div class="work-call-modal">
    <el-dialog
      class="class_dialog_hospital"
      v-dialogDrag
      :visible.sync="workCallData.dialog.workcall"
      :modal="false"
      append-to-body
      @close="handleModalClose"
      width="700px"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
    >
      <data-box
        :data="
          Array.isArray(dataSet.plcMultiCallStatusList)
            ? getCircuitSceneSourceList()
            : []
        "
        :selectionRow="selectionRow"
        @onRowClick="handleSelectionRow"
        hiddenIndex
        :maxHeight="300"
        rowKey="id"
      >
        <template slot="columns">
          <el-table-column width="60" prop="callStatus" show-overflow-tooltip>
            <template slot-scope="scope">
              <div class="icon-status">
                <el-tooltip effect="dark" content="外呼未开始" placement="left">
                  <div class="icon-box" v-show="scope.row.callStatus === '-1'">
                    <svg-icon iconSize="20" iconName="more-call-status-1" />
                  </div>
                </el-tooltip>

                <el-tooltip
                  effect="dark"
                  content="呼叫/通话中"
                  placement="left"
                >
                  <div class="icon-box" v-show="scope.row.callStatus === '1'">
                    <svg-icon iconSize="18" iconName="more-call-status1" />
                  </div>
                </el-tooltip>

                <el-tooltip effect="dark" content="挂断" placement="left">
                  <div class="icon-box" v-show="scope.row.callStatus === '2'">
                    <svg-icon iconSize="20" iconName="more-call-status2" />
                  </div>
                </el-tooltip>

                <el-tooltip
                  effect="dark"
                  content="通话已完成（未接通/异常）"
                  placement="left"
                >
                  <div class="icon-box" v-show="scope.row.callStatus === '3'">
                    <svg-icon iconSize="18" iconName="more-call-status3" />
                  </div>
                </el-tooltip>

                <el-tooltip
                  effect="dark"
                  content="通话已完成（呼损）"
                  placement="left"
                >
                  <div class="icon-box" v-show="scope.row.callStatus === '4'">
                    <svg-icon iconSize="21" iconName="more-call-status4" />
                  </div>
                </el-tooltip>

                <el-tooltip effect="dark" content="通话已完成" placement="left">
                  <div class="icon-box" v-show="scope.row.callStatus === '5'">
                    <svg-icon iconSize="21" iconName="more-call-status5" />
                  </div>
                </el-tooltip>
              </div>
            </template>
          </el-table-column>
          <el-table-column
            prop="caseNumber"
            label="客户号"
            show-overflow-tooltip
          />
          <el-table-column
            prop="contValue"
            label="号码"
            show-overflow-tooltip
          />
          <el-table-column
            prop="contactRelation"
            label="号码类型"
            show-overflow-tooltip
          />
          <el-table-column
            prop="contName"
            label="联系人姓名"
            show-overflow-tooltip
          />
          <el-table-column
            prop="talkTime"
            label="通话时长"
            show-overflow-tooltip
          />
          <el-table-column
            prop="circuitSceneName"
            label="线路场景"
            show-overflow-tooltip
          />
        </template>
      </data-box>
      <div slot="footer" class="dialog-footer">
        <div
          class="operation-content"
          v-if="
            dataSet.plcMultiCallStatusList !== undefined &&
            Array.isArray(dataSet.plcMultiCallStatusList) &&
            dataSet.plcMultiCallStatusList.length > 0
          "
        >
          <span class="status-text">
            外呼活动<b>
            {{ dataSet.status === "INIT" ? "未启动" : null}}
            {{ dataSet.status === "RUNNING" ? "进行中" : null}}
            {{ dataSet.status === "PAUSED" ? "已暂停" : null }}
            {{ dataSet.status === "FINISHED" ? "已结束" : null }}
            </b>
            ，并发数：<b>{{dataSet.concurrent }}</b>
            ，发起时间：<b>{{ dateTime(new Date(dataSet.createdAt), "YYYY-MM-DD HH:mm") }}</b>
          </span>
          <div class="btns" v-if="dataSet.status">
             <div
              class="operating-button"
              :disabled="dataSet.isCrossDay"
              v-if="dataSet.status === 'INIT' && !dataSet.isCrossDay"
            >
             <span @click="handleClickInit">
                <svg-icon iconSize="32" iconName="play-fill" />
              </span>
            </div>
            <div
              class="operating-button"
              :disabled="dataSet.isCrossDay"
              v-if="dataSet.status === 'PAUSED'"
            >
              <i
                class="el-icon-video-play iconSize"
                @click="handleClickPlay"
              ></i>
            </div>
            <div
              class="operating-button"
              :disabled="dataSet.isCrossDay"
              v-if="dataSet.status === 'RUNNING'"
            >
              <i
                class="el-icon-video-pause iconSize"
                @click="handleClickPause"
              ></i>
            </div>
            <div
              class="operating-button"
            >
            <!-- v-if="dataSet.status === 'RUNNING' || dataSet.status === 'PAUSED'|| dataSet.status === 'INIT'" -->
              <span @click="handleClickFinish">
                <svg-icon iconSize="40" iconName="finish" />
              </span>
            </div>

            <div class="operating-button">
              <i
                class="el-icon-refresh-right iconSize"
                @click="handleClickRefresh"
              ></i>
            </div>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script lang="ts">
import { Vue, Component, Prop, Watch } from "vue-property-decorator";
import "~/utils/directives.service";
import { State, namespace } from "vuex-class";
import { format as DateFormat } from "date-fns";

const Softphone = namespace('softphone');
const WorkCallModule = namespace("workCall");

@Component
export default class WorkCall extends Vue {
  @Prop({ type: Object, required: true }) private dataSet;
  @Prop({ type: Boolean, default: false }) private modalVisible;

  @State((state) => state.workCall) private workCallData;
  @Softphone.State private outboundData;

  @WorkCallModule.State private circuitSceneSourceList;
  @WorkCallModule.State private selectionRow;
  @WorkCallModule.Mutation private setDialogWorkcall;
  @WorkCallModule.Mutation private setSelectionRow;

  private dateTime = DateFormat;

  @Watch("$route", { deep: true }) private routeChange(newVal, lodVal) {
    if (
      lodVal?.name === "collection-workbench" &&
      lodVal?.meta?.traceName === "工作台" &&
      newVal.name !== "collection-workbench"
    ) {
      this.setSelectionRow(null);
    }
  }


  @Watch("outboundData", { deep: true })
  private watchSoftphone(val) {
    console.log('outboundData val @Watch:', val);
    if (val && Object.keys(val).length > 0) {
      // 高亮当前跳转工作台的联系人
      const currentRow =
        this.workCallData.dataSet?.plcMultiCallStatusList?.find(
          (v) => (v.callId === val.callId)
        );
      this.setSelectionRow(currentRow);
    }
  }

  private getCircuitSceneName(code) {
    const index = this.circuitSceneSourceList.findIndex(itm => itm.paramCode === code);
    return index > -1 ? this.circuitSceneSourceList[index].paramName : "";
  }

  private getCircuitSceneSourceList() {
    const plcMultiCallStatusList = this.dataSet.plcMultiCallStatusList.map(itm => ({
      ...itm,
      circuitSceneName: this.getCircuitSceneName(itm.circuitScene),
    }));
    return plcMultiCallStatusList;
  }

  private handleModalClose() {
    this.setDialogWorkcall(false);
  }

  private handleSelectionRow(row) {
    if (!this.dataSet.isCrossDay) {
      this.setSelectionRow(row);
      const workCall = this.$parent as any;
      if (!workCall) return;
      workCall.toCollectionWorkbench(row.caseNumber, row.circuitScene);
    } else {
      this.$message.warning(
        "活动过期，不可通过面板打开案件！请结束活动后重新发起。"
      );
    }
  }

// 初始化
  private  handleClickInit(){
    this.$emit("handleClickInit");
  }

  private handleClickPlay() {
    this.$emit("handleClickPlay");
  }

  private handleClickPause() {
    this.$emit("handleClickPause");
  }

  private handleClickFinish() {
    this.$emit("handleClickFinish");
  }

  private handleClickRefresh() {
    this.$emit("handleClickRefresh");
  }
}
</script>

<style lang="less" scoped>
.svg-icon {
  cursor: pointer;
}
.operation-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.status-text {
  font-size: 15px;
  font-weight: bold;
  > b {
    color: red;
    display: inline-block;
  }
}

.btns {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  .iconSize {
    cursor: pointer;
    font-size: 30px;
    color: #2f96ff;
  }
  .operating-button {
    width: 40px;
    height: 40px;
    display: flex;
    align-items: center;
    justify-content: center;
  }
}
.operating-button[disabled] {
  cursor: not-allowed;
  > i {
    pointer-events: none;
    color: #ccc;
  }
  > span {
    pointer-events: none;
    color: #ccc;
  }
}
</style>

<style lang="less">
.class_dialog_hospital {
  pointer-events: none;
  .component.data-box {
    padding: 0 !important;
  }
  .el-dialog {
    pointer-events: auto;
      box-shadow: -5px 0 15px rgba(50, 50, 50, 0.15),
      5px 0 15px rgba(50, 50, 50, 0.15), 0 -5px 15px rgba(50, 50, 50, 0.15),
      0 5px 15px rgba(50, 50, 50, 0.15);
  }
  .el-dialog__headerbtn {
    width: 20px;
    height: 20px;
    border: 1px solid #909399;
    border-radius: 50%;
    right: 5px;
    top: 6px;
  }
  .el-dialog__body {
    padding: 0;
  }
  .el-dialog__footer {
    padding: 0 6px 6px;
  }
  .dialog-footer {
    margin: 0;
  }
  .el-table__body {
    .el-table__row.current-row td {
      color: #3582fb !important;
      font-weight: bolder;
    }
  }
}
</style>
