<template>
  <section class="component work-user">
    <el-dropdown
      @command="dropdownClickHandle"
      trigger="click"
      placement="bottom-end"
      class="dropdown"
    >
      <div class="row middle-span">
        <i class="el-icon-s-grid" style="color: #2a69c9; font-size: 24px"></i>
      </div>
      <el-dropdown-menu slot="dropdown">
        <el-dropdown-item
          command="password"
          data-area-id="421"
          data-btn-id="495"
          >修改密码</el-dropdown-item
        >
        <el-dropdown-item command="exit" data-area-id="421" data-btn-id="499"
          >退出</el-dropdown-item
        >
      </el-dropdown-menu>
    </el-dropdown>
    <el-dialog
      :visible.sync="dialog.workPassword"
      append-to-body
      width="700px"
      title="修改密码"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      :show-close="false"
      :before-close="onPasswordBeforeClose"
      data-area-id="496"
    >
      <work-password
        ref="work-password"
        @close="dialog.workPassword = false"
        :isHidden="isHidden"
      ></work-password>
    </el-dialog>
    <el-dialog
      :visible.sync="dialog.expressFlag"
      append-to-body
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      class="tips-wrapper"
    >
      <div class="tips-wrapper-content">
        <span>密码即将在{{ userData.passwordOverdueDay }}天后过期，请及时</span>
        <span style="color: #20a0ff; cursor: pointer" @click="expressUpdate"
          >修改密码</span
        >
      </div>
    </el-dialog>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import store from "~/store";
import Component from "vue-class-component";
import { State, Mutation, namespace } from "vuex-class";
import WorkPassword from "~/components/workspace/work-password.vue";
import { Dependencies } from "~/core/decorator";
import { LoginService } from "~/services/management-service/login.service";
import { SoftphoneService } from "~/services/common-service/softphone.service";
import { HeccSoftphoneService } from "~/services/common-service/hecc-softphone.service";
import { Softphone } from "~/utils/softphone.service";
import { SortService } from "~/utils/sort.service";
import { AGENT_TYPE } from "~/config/enum.config";
import { MultiCallService } from "~/services/domain-service/multi-call.service";
import { beforeunloadHandler } from "~/utils/duyan.service";
const workspaceModule = namespace("workspace");
const SoftphoneMutations = namespace("softphone");
const caseBack = namespace("case-back");
const Sort = namespace("sort");

@Component({
  components: {
    WorkPassword,
  },
})
export default class WorkUser extends Vue {
  @Dependencies(LoginService) private loginService: LoginService;
  @Dependencies(SoftphoneService) private softphoneService: SoftphoneService;
  @Dependencies(Softphone) private softphoneWs: Softphone;
  @Dependencies(SortService) private sortService: SortService;
  @Dependencies(MultiCallService) private multiCallService: MultiCallService;
  @Dependencies(HeccSoftphoneService)
  private heccSoftphoneService: HeccSoftphoneService;

  @workspaceModule.Mutation private resetWorkspaceState;
  @workspaceModule.Mutation private updatePaymenDeductionDialog;

  @State((state) => state.workCall) private workCallData;

  @SoftphoneMutations.State private isCallReady;
  @SoftphoneMutations.State private sessionId: string;
  @SoftphoneMutations.Mutation private resetSFState;
  @Sort.Mutation private resetMultiSort;

  @caseBack.Action private closeCase;

  @State private userData;

  private isHidden = false;
  private dialog = {
    workPassword: false,
    expressFlag: false,
  };

  private get isHeccAgent() {
    // 判断是否是自研呼叫中心
    return this.userData.agentType === AGENT_TYPE.HECC;
  }

  private created() {
    this.init();
  }

  private init() {
    if (
      this.userData.passwordOverdueDay &&
      +this.userData.passwordOverdueDay === 0
    ) {
      // this.$message.info("密码过期，请设置密码");
      this.isHidden = true;
      this.dialog.workPassword = true;
    } else if (
      this.userData.passwordOverdueDay &&
      +this.userData.passwordOverdueDay <= 14
    ) {
      this.dialog.expressFlag = true;
    }
  }

  private expressUpdate() {
    this.dialog.expressFlag = false;
    this.dialog.workPassword = true;
  }

  /**
   *  用户操作处理
   */
  private dropdownClickHandle(command) {
    switch (command) {
      case "exit":
        {
          this.multiCallService.findTaskPhoneStatus().subscribe((res) => {
            if (
              res?.data?.status !== undefined &&
              res.data.status === "RUNNING"
            ) {
              this.pauseFn();
            } else {
              this.logout();
            }
          });
        }
        break;
      case "password":
        this.dialog.workPassword = true;
        break;
    }
  }

  // 当前在一键多呼在进行中，退出登录之前，先暂停
  private pauseFn() {
    if (
      Array.isArray(this.workCallData.dataSet?.plcMultiCallStatusList) ||
      this.workCallData.dataSet?.plcMultiCallStatusList.length
    ) {
      const params = {
        businessNo: this.workCallData?.dataSet?.businessNo,
        operationType: 1,
      };
      this.multiCallService.modifyMulti(params).subscribe((res) => {
        if (res.message === "success") {
          this.logout();
        }
      });
    }
  }

  // 退出云微信
  private exitAoChuang() {
    if ((window as any).AoChuang && store.state.aochuangLogin) {
      store.commit("updateAochuangLogin", false);
      (window as any)?.AoChuang?.logout?.();
      console.log("退出ares系统 AoChuang.logout() 退出");
    }
    (window as any).AoChuang?.removeClientHandle?.();
    (window as any).AoChuang?.destroy?.();
  }

  /**
   * 退出登录
   */
  private logout() {
    this.loginService.logout().subscribe((res) => {
      this.exitAoChuang();
      this.updatePaymenDeductionDialog({ visible: false });
      if (this.userData.agentType !== AGENT_TYPE.DUYAN) {
        this.endSession();
      }
      if ((window as any).rcrai) {
        console.log("rarai logout~");
        (window as any).rcrai("logout");
      } else {
        console.log("rcrai 不存在~");
      }
      this.closeCase();
      this.sortService.reset();
      if (this.userData.agentType === AGENT_TYPE.DUYAN && this.isCallReady) {
        window.removeEventListener("beforeunload", beforeunloadHandler);
        window.$logReport("DYSDK 主动触发登出操作");
        DYSDK.logout();
        // 退出登录后，根据tenantCode跳转不同的页面 万音调解、数源调解
          const tenantCode = this.userData?.selectTenant?.tenantCode
          // 万音调解、数源调解、其他
          let href = '/aresui/'
          if (tenantCode === 'wytj') {
            href = '/aresui/wanyinmediation'
          } else if (tenantCode === 'sytj') {
            href = '/aresui/shuyuanmediation'
          }
          window.location.href = href; // FIXME：需要刷新页面，下次登录才能加载script的url资源
          window.location.reload();
        } else {
          // 万音调解、数源调解、其他
          const tenantCode = this.userData?.selectTenant?.tenantCode
          // 万音调解、数源调解、其他
          if (tenantCode === 'wytj') {
            this.$router.push("/wanyinmediation")
            window.location.reload();
          } else if (tenantCode === 'sytj') {
            this.$router.push("/shuyuanmediation")
            window.location.reload();
          } else {
            this.$router.push("/");
            window.location.reload();
          }
        }
        this.resetMultiSort();
      })

    }

  /**
   * 清空亿讯websocket
   */
  private endSession() {
    this.resetWorkspaceState();
    const sessionId = this.sessionId;
    if (!this.sessionId) return;
    if (this.isHeccAgent) {
        this.heccSoftphoneService.offlineAgent({
          sessionId,
        }).subscribe((res) => {
            this.heccSoftphoneService
            .closeCallSession({
              sessionId,
            })
            .subscribe((closeRes) => {
              window.$logReport(`hecc-sessionId:${sessionId}，用户手动操作了退出登录~`);
                 if(typeof closeRes === 'number'){
                      return;
                }
                localStorage.removeItem('ares_sessionId');
                // 关闭websocket
                if ("WebSocket" in window) {
                  this.softphoneWs?.close(sessionId);
                }
            });
        });
    } else {
      this.softphoneService.agentOffline({}, sessionId).subscribe((res) => {
        // 调用endSession
        this.softphoneService
          .endSession({ operationName: "EndContactCenterSession" }, sessionId)
          .subscribe((res) => {
            window.$logReport("用户手动操作了退出登录~");
          });
        if (res.result === 0 && "WebSocket" in window) {
          // 关闭websocket
          this.softphoneWs.close(sessionId);
        }
      });
    }
  }

  private onPasswordBeforeClose(done) {
    done();
    window.$$TraceSdk?.trace?.({
      label: "关闭icon",
      xAreaId: 496,
      xBtnId: 499,
    });
  }
}
</script>

<style lang="less" scoped>
.work-user.component {
  * {
    padding: 0 10px;
    color: #333;
  }
}
.work-user {
  display: flex;
  align-items: center;
  cursor: pointer;
  width: 45px;
  .dropdown {
    padding: 0;
    .el-dropdown-selfdefine {
      padding: 0;
    }
  }
}
</style>

<style>
.el-dropdown-menu {
  min-width: 100px !important;
}
.tips-wrapper .el-dialog__body {
  padding: 0 !important;
}
.tips-wrapper-content {
  display: flex;
  justify-content: center;
  padding-bottom: 20px;
}
</style>
