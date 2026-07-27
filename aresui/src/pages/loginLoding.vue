<template>
  <section class="login-page fullScreen">
    <div v-if="isLoading" class="loading-overlay">
      <div class="loading-spinner"></div>
    </div>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import store from "~/store";
import Component from "vue-class-component";
import { Dependencies } from "~/core/decorator";
import { LoginService } from "~/services/management-service/login.service";
import { SortService } from "~/utils/sort.service";
import { Softphone } from "~/utils/softphone.service";
import { Action, State, namespace } from "vuex-class";
import * as Sentry from "@sentry/vue";
import AppConfig from "~/config/app.config";
import { AGENT_TYPE } from "~/config/enum.config";
import { StorageService } from "~/utils/storage.service";
import { SoftphoneService } from "~/services/common-service/softphone.service";
import { CloudWechatService } from "~/services/common-service/cloud-wechat.service";
import { HeccSoftphoneService } from "~/services/common-service/hecc-softphone.service";
import { CollectionWorkbenchService } from "~/services/collection-workbench/collection-workbench.service";
import { CaseFollowSpaceController } from "~/services/collection-workbench/case-follow-space.service";
import docCookies from "~/utils/cookie";
import { CommonService } from "~/utils/common.service";
import { setArmsUserId } from "~/utils/arms.service";
import { ARES_ROOT_ID } from "~/components/workspace/work-menu.vue";

const Sort = namespace("sort");
const caseBack = namespace("case-back");
const workspaceModule = namespace("workspace");
const SoftphoneMutations = namespace("softphone");
const cloudPhoneModule = namespace("cloudPhone");

const COOKIE_UID_NAME = "ARES_USER_ID";
const COOKIE_UID_PATH = "/aresui";
const COOKIE_UID_EXPIRES = 365;

@Component({
  components: {},
})
export default class LoginLoading extends Vue {
  @Dependencies(LoginService) private loginService: LoginService;
  @Dependencies(SortService) private sortService: SortService;
  @Dependencies(Softphone) private softphoneWs: Softphone;
  @Dependencies(SoftphoneService) private softphoneService: SoftphoneService;
  @Dependencies(CollectionWorkbenchService)
  private collectionWorkbenchService: CollectionWorkbenchService;
  @Dependencies(CloudWechatService)
  private cloudWechatService: CloudWechatService;
  @Dependencies(HeccSoftphoneService)
  private heccSoftphoneService: HeccSoftphoneService;
  @Dependencies(CaseFollowSpaceController)
  private caseFollowSpaceController: CaseFollowSpaceController;
  private isLoading: boolean = true; // 添加加载状态变量

  @SoftphoneMutations.Mutation private setAiRouteNo;
  @cloudPhoneModule.Mutation private setCloudPhoneUser;
  @workspaceModule.Mutation private updateMessageBoxVisible;
  @workspaceModule.Mutation private updatedIsMessageShow;
  @workspaceModule.Mutation private resetWorkspaceState;
  @SoftphoneMutations.Mutation private resetSFState;
  @SoftphoneMutations.Mutation private setAiAutoSummarySwitch;
  @Sort.Mutation private resetMultiSort;
  @caseBack.Action private closeCase;

  @Action("updateUserLoginData")
  private updateUserLoginData;
  @Action("updateResourcesData")
  private updateResourcesData;
  @State private menuResource;

  private getRoleTreeData() {
    const option = {
      keyName: "id",
      parentKeyName: "parent",
      sortKey: "resoSort",
    };
    return this.$common.generateTreeData(this.menuResource, option);
  }

  private init() {
    this.initStore();
  }

  private initStore() {
    window.$logReport("[initStore函数]登录页初始化清空缓存", {  });
    this.resetWorkspaceState();
    // 清空vuex缓存
    StorageService.removeItem("userToken", StorageService.session);
    StorageService.removeItem("vuex", StorageService.session);
    docCookies.removeItem(COOKIE_UID_NAME);
    this.resetSFState();
  }

  private created() {
    console.log("登录页面初始化~");
    this.init();

    CommonService.updateTenantImageAndTitle(AppConfig?.tenantCode);
  }

  private onCloseCallSession(params, sessionId) {
    this.heccSoftphoneService
      .offlineAgent({
        sessionId,
      })
      .subscribe((res) => {
        this.heccSoftphoneService
          .closeCallSession({
            sessionId,
          })
          .subscribe((res) => {
            window.$logReport(`hecc用户上次非正常退出，登录时把上次的endSession，上次的sessionId${sessionId}`, {  });
            this.onLogin(params);
          });
      });
  }

  // 获取ai总结的开关
  private getAiAutoSummarySwitch() {
    this.caseFollowSpaceController.queryAiSummarySwitch().subscribe(
      (res) => {
        if (typeof res !== "number") {
          this.setAiAutoSummarySwitch(res);
        }
      },
      (err) => {
        console.log(err);
      }
    );
  }

  private onLogin(params) {
    this.loginService.login(params).subscribe(
      (user) => {
        if (typeof user === "number") {
          this.$router.push(`/login`);
          this.isLoading = false;
          return;
        }
        const { userName, userId, token, accountStatus } = user;
        if (token) {
          // 保存最近一次登录供应商类型
          StorageService.setItem("aresAgentType", user.agentType);
          Sentry.setUser({ userName, id: userId });
          // 设置 ARMS 用户标识
          setArmsUserId({ userId, userName });
          this.resetStore();
          // 更新登录数据
          this.updateUserLoginData(user);
          if (user.agentExt && user.agentType !== AGENT_TYPE.DUYAN) {
            this.softphoneWs.getLatestSessionId({
              sessionId: undefined,
              userData: user,
              desc: "登录成功后",
            });
          }
          this.loginService.getUserSimple().subscribe((userSimple) => {
            const userInfo = {
              ...user,
              ...userSimple,
            };
            this.trace(userInfo);
          });

          docCookies.setItem(
            COOKIE_UID_NAME,
            user.userId,
            COOKIE_UID_EXPIRES,
            COOKIE_UID_PATH
          );
          // 登录之后获取ai转人工路由号
          this.collectionWorkbenchService.getAllRouteNo({}).subscribe((res) => {
            this.setAiRouteNo(res?.aiRouteNo);
          });

          // 根据角色列表获取资源
          this.loginService
            .getAllResourcesByRoleId(user)
            .subscribe((resources) => {
              // 更新资源信息
              this.updateResourcesData(resources);
              // 跳转到菜单的第一个子菜单
              let tree = this.getRoleTreeData();
              tree = tree.filter((x) => x.id === ARES_ROOT_ID); // 过滤出aresui菜单数据
              tree = tree[0]?.children?.length ? tree[0].children : [];
              const url = tree.length
                ? tree[0].children
                  ? tree[0].children[0].url
                  : tree[0].url
                : "/welcome";
              this.$router.push(url).then(() => {
                this.isLoading = false;
                this.initRcrai(user);
                this.initAoChuang();
                this.getAiAutoSummarySwitch();
              });
              this.updateMessageBoxVisible(false);
              this.updatedIsMessageShow(false);
            });
        } else if (accountStatus) {
          sessionStorage.setItem("examUserObj", JSON.stringify(user));
          this.$router.push({
            path: `/examination-before`,
          });
        }
      },
      (err) => {
        this.$router.push(`/login`);
        console.log(err);
      }
    );
  }

  private mounted() {
    const queryParams = this.$route.query;
    const params = {
      loginWay: "FACE",
      faceLogin: {
        orderNo: queryParams["orderNo"] || "",
        code: queryParams["code"] || "",
        newSign: queryParams["newSign"] || "",
        h5faceId: queryParams["h5faceId"] || "",
      },
      userName: queryParams["userName"] || "",
      ...(AppConfig.isMediationLogin && {
        tenantCode: AppConfig.tenantCode,
      }),
    };

    // 用户登录
    sessionStorage.setItem("ares-loginData", JSON.stringify(params));
    const sessionId = localStorage.getItem("ares_sessionId");
    const aresAgentType = StorageService.getItem("aresAgentType");
    if (sessionId && aresAgentType === AGENT_TYPE.HECC) {
      this.onCloseCallSession(params, sessionId);
    } else {
      this.onLogin(params);
    }
  }

  private addCommonLog(content) {
    window.$logReport(content);
  }

  // 初始化
  private initAoChuang() {
    store.commit("updateAochuangLogin", false);
    if (!(window as any).AoChuang) {
      this.addCommonLog("aresui login AoChuang initAoChuang sdk 未加载");
      console.log("aresui login AoChuang sdk 未加载 ");
      return;
    }
    // 查询当前用户的云手机号码
    this.cloudWechatService.queryByUser().subscribe((res) => {
      this.setCloudPhoneUser(res || "");
    });
    // 查询当前用户是否有云手机账号
    this.cloudWechatService.queryMobileAccountByUser().subscribe((res) => {
      if (![500, 422, 404].includes(res) && res) {
        // 获取token
        this.cloudWechatService.getToken().subscribe(
          (res) => {
            if (![500, 422, 404].includes(res) && res) {
              this.loginAoChuang(res);
            } else {
              // 添加日志
              this.addCommonLog(
                "aresui login AoChuang 获取token失败,res:" + res
              );
            }
          },
          (err) => {
            this.$message.error("云微信登录失败，请联系运营");
          }
        );
      }
    });
  }

  private initRcrai(userData) {
    if (!userData || !userData.callAssistInfo) {
      return;
    }
    if ((!window as any).rcrai) {
      console.log("找不到循环辅助的全局函数rcrai");
      return;
    }
    // 获取循环坐席的token
    if (
      userData.callAssistInfo &&
      userData.callAssistInfo.assistToken &&
      !userData.callAssistInfo.message
    ) {
      const params = {
        token: userData.callAssistInfo.assistToken,
        ...userData.callAssistInfo,
      };
      console.log("rcrai init params: ", params);
      window.$logReport(`HTTP rcrai init at login ${params}`, {  });
      (window as any).rcrai("init", params);
    } else if (userData.callAssistInfo.message) {
      this.$notify.error(userData.callAssistInfo.message);
    } else {
      console.log("参数错误，循环辅助没有初始化");
    }
  }

  // 登录云微信
  private loginAoChuang(accessToken) {
    console.log(
      `AoChuang.init 参数clientUrl: ${AppConfig.aoChuang.clientUrl}/user/login/`
    );
    (window as any).AoChuang?.destroy();
    (window as any).AoChuang.init({
      clientUrl: `/aresui/aresui_aochuang/user/login/`,
    }).then(
      () => {
        this.addCommonLog("aresui login AoChuang init成功");
        console.log(`AoChuang.login accessToken: ${accessToken}`);
        (window as any).AoChuang.login({
          accessToken,
        }).then(
          () => {
            // 添加日志
            this.addCommonLog("aresui login AoChuang 登录成功");
            console.log("AoChuang登录成功");
            // 修改状态
            store.commit("updateAochuangLogin", true);
          },
          (err) => {
            // 提示
            this.$message.error("云微信登录失败，请联系运营");
            this.addCommonLog(
              `aresui login AoChuang 登录失败，err: ${JSON.stringify(err)}`
            );
          }
        );
      },
      (err) => {
        console.log(err, "err"); // 提示
        this.$message.error("云微信初始化失败！");
      }
    );
  }

  /**
   * 登录-埋点初始化
   */
  private trace(user: any = {}) {
    const { userId, realName, jobMarket, deptName, handCode, roles } = user;
    const roleNames = roles?.map((d) => d.roleName).join(",");
    const localIp =
      StorageService.getItem("aresLocalIP", StorageService.session) ||
      "localipnull";
    const oldBizConfigs = window["o_trace_w_$BizConfigs"] || {};

    (window as any)["o_trace_w_$BizConfigs"] = {
      ...oldBizConfigs,
      uid: userId,
      uname: realName,
      extensionData: {
        roleNames,
        jobMarket,
        deptName,
        handCode,
        localIp,
      },
    };
  }
  /**
   * 登陆时清空 store 里的数据
   */
  private resetStore() {
    this.closeCase();
    this.sortService.reset();
    this.resetMultiSort();
  }
}
</script>

<style lang="less" scoped>
.loading-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(255, 255, 255, 0.8);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 9999;
}

.loading-spinner {
  border: 4px solid rgba(0, 0, 0, 0.1);
  width: 36px;
  height: 36px;
  border-radius: 50%;
  border-left-color: #09f;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}
</style>
