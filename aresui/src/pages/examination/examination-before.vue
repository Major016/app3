<template>
  <!--登录之后，需要考试，考试之前的弹窗页-->
  <section class="examination-before-page">
    <div class="examination-notice-type-one" v-if="type === 1">
      <div>您当前有"{{ examTitle }}"需要参加考试，是否进入考试页面？</div>
      <div class="footer-btn">
        <el-button type="primary" class="bgf" @click="cancel">否</el-button>
        <el-button type="primary" @click="toExamination">是</el-button>
      </div>
    </div>
    <div class="examination-notice-type-two" v-if="type === 2">
      <div>
        您目前账号已被"锁止"，需参加并通过"{{
          examTitle
        }}"考试来解锁账号，是否进入考试页面？
      </div>
      <div class="footer-btn">
        <el-button class="bgf" type="primary" @click="cancelToLogin"
          >否</el-button
        >
        <el-button type="primary" @click="toExamination">是</el-button>
      </div>
    </div>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { LoginService } from "~/services/management-service/login.service";
import { Dependencies } from "~/core/decorator";
import * as Sentry from "@sentry/vue";
import { Action, State, namespace } from "vuex-class";
import { AGENT_TYPE } from "~/config/enum.config";
import { Softphone } from "~/utils/softphone.service";
import store from "~/store";
import { SortService } from "~/utils/sort.service";
import AppConfig from "~/config/app.config";
import { StorageService } from "~/utils/storage.service";
import { SoftphoneService } from "~/services/common-service/softphone.service";
import { CloudWechatService } from "~/services/common-service/cloud-wechat.service";
import { HeccSoftphoneService } from "~/services/common-service/hecc-softphone.service";
import { CollectionWorkbenchService } from "~/services/collection-workbench/collection-workbench.service";
import { CaseFollowSpaceController } from "~/services/collection-workbench/case-follow-space.service";
import docCookies from "~/utils/cookie";
import { setArmsUserId } from "~/utils/arms.service";
import { ARES_ROOT_ID } from "~/components/workspace/work-menu.vue";

const Sort = namespace("sort");
const caseBack = namespace("case-back");
const SoftphoneMutations = namespace("softphone");
const cloudPhoneModule = namespace("cloudPhone");
const workspaceModule = namespace("workspace");

const COOKIE_UID_NAME = "ARES_USER_ID";
const COOKIE_UID_PATH = "/aresui";
const COOKIE_UID_EXPIRES = 365;

@Component({
  components: {},
})
export default class ExaminationBefore extends Vue {
  @Dependencies(LoginService) private loginService: LoginService;
  @Dependencies(Softphone) private softphoneWs: Softphone;
  @Dependencies(CollectionWorkbenchService)
  private collectionWorkbenchService: CollectionWorkbenchService;
  @Dependencies(SoftphoneService) private softphoneService: SoftphoneService;
  @Dependencies(CloudWechatService)
  private cloudWechatService: CloudWechatService;
  @Dependencies(SortService) private sortService: SortService;
  @Dependencies(HeccSoftphoneService)
  private heccSoftphoneService: HeccSoftphoneService;
  @Dependencies(CaseFollowSpaceController)
  private caseFollowSpaceController: CaseFollowSpaceController;

  @caseBack.Action private closeCase;
  @SoftphoneMutations.Mutation private setAiRouteNo;
  @SoftphoneMutations.Mutation private setAiAutoSummarySwitch;
  @cloudPhoneModule.Mutation private setCloudPhoneUser;
  @workspaceModule.Mutation private updateMessageBoxVisible;
  @workspaceModule.Mutation private updatedIsMessageShow;
  @Sort.Mutation private resetMultiSort;

  @Action("updateResourcesData")
  private updateResourcesData;
  @Action("updateUserLoginData")
  private updateUserLoginData;
  @State private menuResource;
  private type = 0;
  private examTitle = "";

  private onCloseCallSession(sessionId) {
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
            this.onLogin();
            window.$logReport(`hecc用户上次非正常退出，登录时把上次的endSession，上次的sessionId${sessionId}`, {  });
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

  private onLogin() {
    const loginData = sessionStorage.getItem("ares-loginData") || "{}";
    const loginDataObj = JSON.parse(loginData);
    this.loginService.login({ ...loginDataObj, skipExam: "Y" }).subscribe(
      (user) => {
        if (typeof user === "number") {
          return;
        }
        const { userName, userId } = user;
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

        // 根据角色列表获取资源;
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
              this.initRcrai(user);
              this.initAoChuang();
              this.getAiAutoSummarySwitch();
            });
            this.updateMessageBoxVisible(false);
            this.updatedIsMessageShow(false);
          });
      },
      (err) => {
        this.$router.push(`/login`);
        console.log(err);
      }
    );
  }

  private cancel() {
    const sessionId = localStorage.getItem("ares_sessionId");
    const aresAgentType = StorageService.getItem("aresAgentType");
    if (sessionId && aresAgentType === AGENT_TYPE.HECC) {
      this.onCloseCallSession(sessionId);
    } else {
      this.onLogin();
    }
  }

  private created() {
    const examUserObjStr = sessionStorage.getItem("examUserObj");
    if (examUserObjStr) {
      // 账号状态：WAIT_LOCK-待锁止，LOCKED-锁止，UNLOCK-解锁
      const examUserObj = JSON.parse(examUserObjStr);
      const { examToken, accountStatus, examName } = examUserObj;
      this.examTitle = examName;
      if (accountStatus === "LOCKED" && examToken) {
        this.type = 2;
      } else if (examToken) {
        this.type = 1;
      } else {
        this.$message.error("此账号已被锁止！请联系上级或运营人员");
      }
    }
  }

  // 跳转到考试页面
  private toExamination() {
    // 清空考试编号
    sessionStorage.removeItem("examNo");
    this.$router.push(`/examination`);
  }

  private cancelToLogin() {
    this.$router.push(`/login`);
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

  private getRoleTreeData() {
    const option = {
      keyName: "id",
      parentKeyName: "parent",
      sortKey: "resoSort",
    };
    return this.$common.generateTreeData(this.menuResource, option);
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
.examination-before-page {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  background: #f5f5f5;

  .examination-notice-type-one,
  .examination-notice-type-two {
    background: white;
    padding: 30px 40px;
    border-radius: 8px;
    box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
    text-align: center;

    > div:first-child {
      margin-bottom: 25px;
      font-size: 16px;
      color: #333;
    }

    .el-button {
      margin: 0 15px;
      min-width: 100px;
      padding: 10px 20px;
    }
  }
}
</style>
