<template>
  <section class="components work-seater">
    <el-badge :is-dot="workCallData.dataSet.status === 'INIT'">
      <a
        @click="handleClickIcon"
        data-btn-id="422"
        :data-btn-attach-value="getCampaignId"
      >
        <svg-icon iconName="phoneBook" id="phoneBook"></svg-icon>
      </a>
    </el-badge>
    <work-call-modal
      ref="work-call-modal"
      :dataSet="workCallData.dataSet"
      @handleModalClose="handleModalClose"
      @handleClickInit="handleClickInit"
      @handleClickPlay="handleClickPlay"
      @handleClickPause="handleClickPause"
      @handleClickFinish="handleClickFinish"
      @handleClickRefresh="handleClickRefresh"
    />
  </section>
</template>

<script lang="ts">
import { Vue, Component, Watch } from "vue-property-decorator";
import { State, namespace } from "vuex-class";
import CollectionWorkbench from "~/pages/collection-workbench/collection-workbench.vue";
import "~/utils/directives.service";
import { Dependencies } from "~/core/decorator";
import { RoleService } from "~/services/management-service/role.service";
import { MultiCallService } from "~/services/domain-service/multi-call.service";
import WorkCallModal from "./work-call-modal.vue";
import { WORK_TYPE, COLLECTION_TYPE ,PEMISSION_TYPE,AGENT_TYPE} from "~/config/enum.config";

const Softphone = namespace("softphone");
const WorkCallModule = namespace("workCall");

@Component({
  components: {
    CollectionWorkbench,
    WorkCallModal,
  },
})
export default class WorkCall extends Vue {
  @Dependencies(RoleService) private roleService: RoleService;
  @Dependencies(MultiCallService) private multiCallService: MultiCallService;
  @State private userData;
  @State((state) => state.workCall) private workCallData;

  @Softphone.State private message;
  @Softphone.State private isLogin;
  @Softphone.State private isReady;
  @Softphone.State private outboundData;
  @Softphone.State private isOneKeyCall;

  @WorkCallModule.State private circuitSceneSourceList;
  @WorkCallModule.Mutation private setDialogWorkcall;
  @Softphone.Mutation private setIsOneKeyCall;
  @Softphone.Mutation private setMoreCallCircuitScene;

  private interval: any = null;
  private beforeUnload: any = "";
  private Handler: any = "";


  @Watch("workCallData.dialog.workcall", { deep: true }) private changeVisiable(
    newVal
  ) {
    if (newVal) {
      this.findTaskPhoneStatus();
      // if (!this.workCallData.isEnd) {
        this.startRefresh();
      // }
    }
  }

  @Watch("message", { deep: true }) private updateMessage(newMessage) {
    const { messageType, eventType,data={}} = newMessage;
    // 手动操作
    if (
      messageType === "AgentStatusChangedMessage" &&
     eventType === "EVENT_AGENT_READY" // 签入 就绪
    ) {
      // 签入后更新状态，查看任务是否还在进行中，则暂停
      this.findTaskPhoneStatus("unusual");
    } else if (
      messageType === "AgentStatusChangedMessage" &&
      eventType === "EVENT_AGENT_NOT_READY" // 签出 未就绪
    ) {
         this.findTaskPhoneStatus("unusual");
    }
    // SSG_GTRUNK 一键多呼
    if (this.message.ani === "SSG_GTRUNK" || data?.callType ==='SSG') {
      if (
        messageType === "AgentStatusChangedMessage" &&
        eventType === "EVENT_AGENT_NOT_READY" // 签出 未就绪
      ) {
          this.findTaskPhoneStatus("unusual");
      } else if (
         ['CallStateChangeMessage','VoiceCallStateChangeMessage'].includes(messageType)  &&
         ['EVENT_ESTABLISHED','EVENT_INCALL'].includes(eventType)// 接通
      ) {
        this.startRefresh();
        this.pauseFn();
      }
    }
  }

  get getCampaignId() {
   return  this.workCallData?.dataSet?.businessNo;
  }

  // 防止关闭浏览器后，暂停中vuex状态丢失问题
  private created() {
    this.findTaskPhoneStatus("created");
  }

  private get isHeccAgent() {
    // 判断是否是自研呼叫中心
    return this.userData.agentType === AGENT_TYPE.HECC;
  }

  private pauseFn() {
    if (
      Array.isArray(this.workCallData.dataSet?.plcMultiCallStatusList) &&
      this.workCallData.dataSet?.plcMultiCallStatusList.length
    ) {
      const params = {
        businessNo: this.workCallData?.dataSet?.businessNo,
        operationType: 1,
      };
      this.composite(params).then(() => {
        this.findTaskPhoneStatus();
      });
    }
  }

  private clearData() {
    this.stopRefresh();
    this.$store.commit("softphone/setOutboundData", {}, { root: true });
    this.$store.commit("workCall/setShowClose", false, { root: true });
    this.$store.commit("workCall/setIsEnd", true, { root: true });
    this.$store.commit("workCall/setIsCall", false, { root: true });
  }

  // 头部一键多呼icon
  private handleClickIcon() {
    this.setDialogWorkcall(true);
  }

  // 关闭弹窗按钮
  private handleModalClose() {
    this.setDialogWorkcall(false);
  }

  // 刷新状态按钮
  private handleClickRefresh() {
    this.findTaskPhoneStatus();
  }

  /**
   * @description: 点击初始化按钮
   */
  private async handleClickInit() {
    if (this.isLogin && this.isReady) {
      const res: any = await this.findTaskPhoneStatus();
      if (res?.message === "success") {
        if (res?.data?.isCrossDay) {
          this.$message.warning(
            "存在跨天过期的活动，需先结束当前任务后，再重新发起！"
          );
        } else {
          const params = {
            businessNo: res?.data.businessNo,
            operationType: 4,
          };
          this.composite(params, "操作成功，请等待").then(() => {
            this.$store.commit("workCall/setIsEnd", true, { root: true });
            this.findTaskPhoneStatus();
            this.startRefresh();
          });
        }
      }
    } else {
      this.$message.warning("请先签入坐席或就绪坐席");
    }
  }
  /**
   * @description: 开始接听电话
   */
  private async handleClickPlay() {
    if (this.isLogin && this.isReady) {
      const res: any = await this.findTaskPhoneStatus();
      if (res?.message === "success") {
        this.$store.commit("workCall/setIsEnd", false, { root: true });
        const dataSet = this.workCallData.dataSet.plcMultiCallStatusList;
        if (!Array.isArray(dataSet) || !dataSet.length) return;
        const params = {
          businessNo: this.workCallData?.dataSet?.businessNo,
          operationType: 2,
        };
        // 通话中继续点击开始，需要二次确认
        const isConfirm = dataSet.some(
          (v) =>
            Number(v.codeStatus) === 0 ||
            Number(v.codeStatus) === 1 ||
            Number(v.codeStatus) === 2
        );
        if (isConfirm) {
          this.$confirm(
            "识别出通话中(等待接通中)情况，继续后续的拨打将造成呼损，是否确认继续？",
            "提示",
            {
              confirmButtonText: "确定",
              cancelButtonText: "取消",
              type: "warning",
            }
          ).then(() => {
            this.composite(params, "操作成功，请等待").then(() => {
              this.findTaskPhoneStatus();
              this.startRefresh();
            });
          });
        } else {
          this.composite(params, "操作成功，请等待").then(() => {
            this.findTaskPhoneStatus();
            this.startRefresh();
          });
        }
      }
    } else {
      this.$message.warning("请先签入坐席或就绪坐席");
    }
  }

  /**
   * @description: 暂停接通电话
   */
  private handleClickPause() {
    const dataSet = this.workCallData.dataSet.plcMultiCallStatusList;
    if (!Array.isArray(dataSet) || !dataSet.length) return;
    const [first] = dataSet;
    const params = {
      businessNo: this.workCallData?.dataSet?.businessNo,
      operationType: 1,
    };
    this.composite(params, "操作成功，请等待").then(() => {
      this.$store.commit("workCall/setIsEnd", true, { root: true });
      this.findTaskPhoneStatus();
    });
  }

  /**
   * @description: 结束外呼
   */
  private handleClickFinish() {
    this.$confirm("确定结束本次外呼吗？", "提示", {
      distinguishCancelAndClose: true,
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    })
      .then(() => {
        const dataSet = this.workCallData?.dataSet?.plcMultiCallStatusList;
        if (!Array.isArray(dataSet) || !dataSet.length) return;
        const params = {
          businessNo: this.workCallData?.dataSet?.businessNo,
          operationType: 3,
        };
        this.composite(params)
          .then(() => {
            this.$message({ type: "success", message: "结束成功!" });
            this.findTaskPhoneStatus();
          })
          .catch((err) => {
            this.$message.error(err);
          });
        window.$$TraceSdk?.trace?.({
          label: "结束Modal-确定",
          xAreaId: 31,
          xBtnId: 32,
        });
      })
      .catch((action) => {
        this.$message({
          type: "info",
          message: "操作取消",
        });
        if (action === "cancel") {
          window.$$TraceSdk?.trace?.({
            label: "结束Modal-取消",
            xAreaId: 31,
            xBtnId: 33,
          });
        } else {
          window.$$TraceSdk?.trace?.({
            label: "结束Modal-关闭icon",
            xAreaId: 31,
            xBtnId: 34,
          });
        }
      });
  }

  /**
   * @description: 修改状态通用接口
   */
  private composite(data, message?) {
    return new Promise((reslove, reject) => {
      this.multiCallService.modifyMulti(data).subscribe((res) => {
        if(res.status === '1'){
            this.$message.error(res.message);
            // 接口失败的时候，立马调用状态接口，也正常调
            reslove(res);
        }else{
          switch (res.message) {
              case "success":
                if (message) {
                  this.$message.success(message);
                }
                reslove(res);
              case "成功":
                  if (message) {
                  this.$message.success(message);
                  }
              reslove(res);
              break;
            }
        }

      });
    });
  }

  /**
   * @description: 更新列表状态
   */

  private findTaskPhoneStatus(type?) {
    return new Promise((resovle, reject) => {
      this.multiCallService.findTaskPhoneStatus().subscribe((res) => {
        if (res !== 422 && res !== 500 && res.message === "success") {
          this.$store.commit(
            "workCall/setDataSet",
            res.data !== undefined ? res.data : {},
            { root: true }
          );

          if (
            type === "created" &&
            res?.data?.status !== undefined &&
            ["RUNNING", "PAUSED", "INIT"].includes(res?.data?.status)
          ) {
            if ("INIT" === res?.data?.status) {
              // 当前存在有跨天的“未启动”的一键多呼活动, 不允许添加/追加
              // if (res?.data?.isCrossDay) {
              //   this.$store.commit("workCall/setIsEnd", false, { root: true });
              // } else {
                this.$store.commit("workCall/setIsEnd", true, { root: true });
              // }
            } else {
              // 暂停的时候，案件信息页还是可以继续打的
              if("PAUSED".includes(res?.data?.status) && this.isLogin && this.isReady){
                this.$store.commit("workCall/setIsEnd", true, { root: true });
              }
              if("RUNNING".includes(res?.data?.status)){
                this.$store.commit("workCall/setIsEnd", false, { root: true });
              }
            }
          } else if (
            res?.data?.status !== undefined &&
            res?.data?.status === "INIT"
          ) {
            // 当前存在有跨天的“未启动”的一键多呼活动, 不允许添加/追加
            // if (res?.data?.isCrossDay) {
            //   this.$store.commit("workCall/setIsEnd", false, { root: true });
            // } else {
              this.$store.commit("workCall/setIsEnd", true, { root: true });
            // }
          } else if (
            res?.data?.status !== undefined &&
            res?.data?.status === "FINISHED"
          ) {
            this.clearData();
          } else if (
            type !== undefined &&
            res?.data?.status !== undefined &&
            res?.data?.status === "RUNNING"
          ) {
            this.pauseFn();
          }else if(!res?.data){
             this.$store.commit("workCall/setIsEnd", true, { root: true });
          }
          resovle(res);
        } else {
          reject(res);
        }
      });
    });
  }

  /**
   * @description: 定时调用 更新列表状态
   */
  private startRefresh() {
    if (this.interval) return;
    console.log("开始持续获取通话列表状态");
    this.$nextTick(() => {
      this.interval = setInterval(() => this.findTaskPhoneStatus(), 5000);
    });
  }

  /**
   * @description: 跳转工作台页面
   */
  private toCollectionWorkbench(caseNumber, circuitScene) {
    const name = this.$route.name;
    const type = this.$route.query.type;
    const query: any = {};
    if (
      name === "outsource-tel-person-case-manage" ||
      type === COLLECTION_TYPE.OUTER
    ) {
      query.type = COLLECTION_TYPE.OUTER;
      query.from = WORK_TYPE.OUTER_PERSON;
      query.permission = PEMISSION_TYPE.OUTER_PERSONAL;
    } else {
      query.from = WORK_TYPE.TEL_PERSON;
      query.permission = PEMISSION_TYPE.TEL_PERSONAL;
    }
    query.ismorecall = "y";

    this.setMoreCallCircuitScene(this.getCircuitSceneName(circuitScene));
    const toPath = `/${
      this.userData.isMediationTenant
        ? "mediation-workbench"
        : "collection-workbench"
    }/${this.$common.Encrypt(caseNumber)}`;
    if (this.$route.path !== toPath) {
      this.$router.push({
        path: `/${
          this.userData.isMediationTenant
            ? "mediation-workbench"
            : "collection-workbench"
        }/${this.$common.Encrypt(caseNumber)}`,
        query,
      });
    }
  }

  /**
   * @description: 停止刷新联系人通话状态
   */
  private stopRefresh() {
    if (this.interval) console.log("清除更新联系人状态定时器");
    clearInterval(this.interval);
    this.interval = null;
  }

  private beforeunloadHandler(e) {
    this.beforeUnload = new Date().getTime();
  }

  private unloadHandler(e) {
    this.Handler = new Date().getTime() - this.beforeUnload;
    //判断是窗口关闭还是刷新
    if (this.Handler <= 5) {
      this.findTaskPhoneStatus("unusual");
    }
  }

  private getIncomingSource() {
    this.roleService
      .getConstantconfigQuery({
        parentParamCode: "ibRouteCode",
      })
      .subscribe((res) => {
        if (Array.isArray(res.content) && res.content.length > 0) {
          this.$store.commit(
            "workCall/setCircuitSceneSourceList",
            res.content,
            { root: true }
          );
        }
      });
  }

  private getCircuitSceneName(code) {
    const index = this.circuitSceneSourceList.findIndex(
      (itm) => itm.paramCode === code
    );
    return index > -1 ? this.circuitSceneSourceList[index].paramName : "";
  }

  private mounted() {
    window.addEventListener("beforeunload", (e) => this.beforeunloadHandler(e));
    window.addEventListener("unload", (e) => this.unloadHandler(e));
    this.getIncomingSource();
  }

  private beforeDestroy() {
    this.stopRefresh();
    window.removeEventListener("beforeunload", (e) =>
      this.beforeunloadHandler(e)
    );
    window.removeEventListener("unload", (e) => this.unloadHandler(e));
  }

  /**
   * @description: 监听一键多呼电话挂断后刷新列表
   */
  @Watch("isOneKeyCall", { immediate: true })
  private watchIsOneKeyCall(val) {
    console.log("isOneKeyCall @Watch: ", val);
    if (val) {
      this.findTaskPhoneStatus();
      this.setIsOneKeyCall(false);
      this.$store.commit("workCall/setIsEnd", true, { root: true });
    }
  }

  /**
   * @description: 监听外呼信息
   */
  @Watch("outboundData", { deep: true })
  private watchSoftphone(val) {
    console.log(
      "outboundData and length @Watch: ",
      val,
      this.outboundData.caseNumber,
      this.outboundData.circuitScene
    );
    if (val && Object.keys(val).length > 0) {
      // FIXME: updateMultiCallStatus 通话中调用接口移除，改为亿迅回调通知ares
      this.$store.commit("workCall/setIsCall", true, { root: true });
      this.$store.commit("workCall/setDialogWorkcall", false, { root: true });
      this.$store.commit("workCall/showBackIcon", true, { root: true });
      // 跳转当前工作台
      this.toCollectionWorkbench(
        this.outboundData.caseNumber,
        this.outboundData.inboundBusinessCode || ""
      );
    } else {
      this.$store.commit("workCall/setIsCall", false, { root: true });
    }
  }
}
</script>

<style lang="less" scoped>
.components.work-seater {
  padding-top: 5px;
  margin-right: 25px;
  #phoneBook {
    font-size: 23px !important;
    margin-bottom: -8px !important;
  }
  #start,
  #pause,
  #finish {
    font-size: 35px !important;
  }
  .el-col {
    text-align: left !important;
    padding-left: 10px;
  }
  #operate {
    text-align: right !important;
    margin-left: -4px;
  }
  #img {
    width: 55px;
    position: absolute;
    top: -34px;
    left: 47%;
  }
  /deep/.el-dialog__header {
    padding: 30px 20px 0px !important;
    font-weight: bold;
  }
  .el-input-number--mini {
    line-height: 24px !important;
  }
  #image {
    width: 55px;
    z-index: 9999;
  }
  .vmodal {
    position: fixed;
    left: 0;
    top: 0;
    width: 100%;
    height: 100%;
    background: #0000005c;
    z-index: 1;
  }
  /deep/#collectionDialog > .el-dialog {
    margin-top: 10vh !important;
  }
  .title {
    display: inline-block;
    width: 20px;
    text-align: center;
    margin-left: 10px;
    background: #afaeae;
    color: #fff;
    font-weight: bold;
    border-radius: 50%;
    vertical-align: middle;
  }
}
</style>
