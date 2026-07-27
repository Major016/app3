<template>
  <section class="login-page fullScreen">
    <el-row
      align="middle"
      class="login-background"
      justify="center"
      type="flex"
    >
      <el-row align="middle" class="login-main" justify="center" type="flex">
        <section class="login-logo">
          <img class="login-logo-img" :src="appConfig.logoSrc" />
          <hr align="center" style="margin-top: -65px" width="220px" />
          <div class="login-logo-title">{{ appConfig.name }}</div>
        </section>
        <div class="login-form">
          <el-row>
            <div
              style="
                font-size: 18px;
                color: #265bb0;
                margin-top: 26px;
                margin-left: 28px;
              "
            >
              登录
            </div>
            <hr />
          </el-row>
          <!-- 第一步：输入账号 -->
          <el-form
            :model="loginModel"
            :rules="rules"
            ref="login-first-form"
            @submit.native.prevent
            v-show="step === 'FIRST'"
          >
            <el-row
              class="form-item"
              justify="center"
              style="margin-top: 20px"
              type="flex"
            >
              <el-form-item prop="userName">
                <el-input
                  auto-complete="off"
                  placeholder="账号"
                  v-model="loginModel.userName"
                  @keyup.enter.native="handleDebounce"
                >
                  <template slot="prefix">
                    <svg-icon
                      :iconSize="22"
                      iconName="yonghuming"
                      style="margin-top: 8px"
                    ></svg-icon>
                  </template>
                </el-input>
              </el-form-item>
            </el-row>
            <el-row class="form-item" justify="center" type="flex">
              <el-form-item class="remember">
                <el-checkbox class="remember_cb" v-model="remeberUserName"
                  >记住用户名</el-checkbox
                >
              </el-form-item>
            </el-row>
            <el-row justify="center" type="flex">
              <el-form-item label-width="0px" style="text-align: center">
                <el-button
                  @click="$refs['login-first-form'].resetFields()"
                  class="reset-button btn btns"
                  >重置</el-button
                >
                <el-button
                  @click="handleDebounce"
                  :loading="submitLoading"
                  class="btn"
                  >下一步</el-button
                >
              </el-form-item>
            </el-row>
          </el-form>

          <!-- 第二步：假页面 -->
          <div v-if="step === 'MOCK'">
            <Login-Mock
              @onFirst="onToFirst"
              :userName="loginModel.userName"
            ></Login-Mock>
          </div>

          <!-- 第二步：密码页面 -->
          <div v-if="step === 'PWD'">
            <Login-Pwd
              ref="loginPwdRef"
              @onLoginFace="onLoginFaceFirst"
              @onLoginPwd="onLoginPwd"
              @onFirst="onToFirst"
              :userName="loginModel.userName"
            ></Login-Pwd>
          </div>

          <!-- 第二步：人脸登录 -->
          <div v-if="step === 'FACE'">
            <Login-Face
              @onFirst="onFaceFist"
              :userName="loginModel.userName"
              :chineseUserName="chineseUserName"
              :contractSign="contractSign"
              :faceAgreementObj="faceAgreementObj"
            ></Login-Face>
          </div>
        </div>
      </el-row>
    </el-row>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import store from "~/store";
import AppConfig from "~/config/app.config";
import Component from "vue-class-component";
import md5 from "md5";
import debounce from "lodash.debounce";
import VerifyCode from "~/components/common/verify-code.vue";
import { Action, State, namespace } from "vuex-class";
import { Dependencies } from "~/core/decorator";
import { StorageService } from "~/utils/storage.service";
import { LoginService } from "~/services/management-service/login.service";
import { SoftphoneService } from "~/services/common-service/softphone.service";
import { AGENT_TYPE } from "~/config/enum.config";
import { Softphone } from "~/utils/softphone.service";
import { SortService } from "~/utils/sort.service";
import docCookies from "~/utils/cookie";
import { setArmsUserId } from "~/utils/arms.service";
import { CollectionWorkbenchService } from "~/services/collection-workbench/collection-workbench.service";
import { HeccSoftphoneService } from "~/services/common-service/hecc-softphone.service";
import { CloudWechatService } from "~/services/common-service/cloud-wechat.service";
import { CaseFollowSpaceController } from "~/services/collection-workbench/case-follow-space.service";
import { ARES_ROOT_ID } from "~/components/workspace/work-menu.vue";
import { CommonService } from "~/utils/common.service";
import * as Sentry from "@sentry/vue";
import LoginMock from "./z-login/login-mock.vue";
import LoginPwd from "./z-login/login-pwd.vue";
import LoginFace from "./z-login/login-face.vue";

const workspaceModule = namespace("workspace");
const SoftphoneMutations = namespace("softphone");
const caseBack = namespace("case-back");
const Sort = namespace("sort");
const cloudPhoneModule = namespace("cloudPhone");

const COOKIE_UID_NAME = "ARES_USER_ID";
const COOKIE_UID_PATH = "/aresui";
const COOKIE_UID_EXPIRES = 365;

@Component({
  components: {
    VerifyCode,
    LoginMock,
    LoginPwd,
    LoginFace
  }
})
export default class Login extends Vue {
  @Dependencies(LoginService) private loginService: LoginService;
  @Dependencies(SoftphoneService) private softphoneService: SoftphoneService;
  @Dependencies(Softphone) private softphoneWs: Softphone;
  @Dependencies(SortService) private sortService: SortService;
  @Dependencies(CollectionWorkbenchService)
  private collectionWorkbenchService: CollectionWorkbenchService;
  @Dependencies(CloudWechatService)
  private cloudWechatService: CloudWechatService;
  @Dependencies(HeccSoftphoneService)
  private heccSoftphoneService: HeccSoftphoneService;
  @Dependencies(CaseFollowSpaceController)
  private caseFollowSpaceController: CaseFollowSpaceController;

  @SoftphoneMutations.State private sessionId: string;
  @workspaceModule.Mutation private updateMessageBoxVisible;
  @workspaceModule.Mutation private updatedIsMessageShow;
  @workspaceModule.Mutation private resetWorkspaceState;
  @cloudPhoneModule.Mutation private setCloudPhoneUser;
  @SoftphoneMutations.Mutation private resetSFState;
  @SoftphoneMutations.Mutation private setAiRouteNo;
  @SoftphoneMutations.Mutation private setAiAutoSummarySwitch;
  @Sort.Mutation private resetMultiSort;
  @caseBack.Action private closeCase;

  @Action("updateUserLoginData")
  private updateUserLoginData;
  @Action("updateResourcesData")
  private updateResourcesData;
  @State private menuResource;
  private appConfig: any = AppConfig;
  private submitLoading: boolean = false;
  private step = "FIRST";
  private prevStep = "";

  private contractSign = ""; // 人脸登录时，记录签协议
  private chineseUserName = ""; // 人脸登录时，记录真实名字
  private faceAgreementObj = {}; // 人脸登录时，记录协议内容
  private remeberUserName = false;
  private loginModel: any = {
    userName: ""
  };

  private rules: any = {
    userName: {
      required: true,
      message: "请输入账号！",
      trigger: "change"
    }
  };

  private handleDebounce = debounce(() => {
    this.onLoginFirst();
  }, 500);

  private onLoginFirst() {
    const loginForm: any = this.$refs["login-first-form"];
    loginForm.validate(success => {
      if (!success) {
        return;
      }
      const userName = this.loginModel.userName;
      this.onSetLocalUserName(this.remeberUserName, this.loginModel.userName);
      this.submitLoading = true;
      this.loginService.loginCheck({ userName }).subscribe(
        res => {
          this.submitLoading = false;
          if (typeof res === "number") {
            return;
          }
          this.prevStep = "FIRST";
          if (res?.code === 15000009) {
            // 用户名错误，进mock登录页
            this.step = "MOCK";
          } else if (res?.code === 15000010) {
            // 姓名错误，进人脸页
            this.step = "FACE";
            this.contractSign = "NO";
            this.chineseUserName = "";
            this.unSignAgreement();
            setTimeout(() => {
              this.$message.error(
                res?.msg || "姓名获取异常，请检查用户名或联系运营"
              );
            }, 500);
          } else if (!res.success) {
            this.$message.error(res?.msg || "接口异常！");
          } else {
            const { data = {} } = res || {};
            const {
              loginWay,
              realName,
              contractSign,
              hasEffectiveFacePhoto
            } = data;
            if (loginWay === "FACE_OR_PASSWORD") {
              this.step = "PWD";
            } else if (loginWay === "FACE") {
              this.contractSign = contractSign;
              this.chineseUserName = realName;
              if (contractSign === "NO") {
                // 展示身份信息输入页（含协议签署），调用查询人脸授权协议接口
                this.unSignAgreement();
              } else if (contractSign === "YES") {
                if (hasEffectiveFacePhoto === "NO") {
                  this.step = "FACE";
                } else {
                  // 调用【获取人脸识别url】接口，，跳转人脸识别页
                  const req = {
                    callbackUrl: `${window.location.origin}/aresui/loginLoading?userName=${userName}`,
                    userName
                  };
                  this.toFaceRecognize(req);
                }
              }
            }
          }
        },
        err => {
          console.log(err);
          this.submitLoading = false;
        }
      );
    });
  }

  private resetData() {
    // 重置数据
    this.contractSign = "";
    this.chineseUserName = "";
    this.faceAgreementObj = {};
  }

  private onToFirst() {
    this.step = "FIRST";
    this.resetData();
  }

  private onFaceFist() {
    this.step = this.prevStep;
    this.resetData();
  }

  private onCloseCallSession(params, sessionId) {
    this.heccSoftphoneService
      .offlineAgent({
        sessionId
      })
      .subscribe(res => {
        this.heccSoftphoneService
          .closeCallSession({
            sessionId
          })
          .subscribe(res => {
            this.onLogin(params);
            window.$logReport(`hecc用户上次非正常退出，登录时把上次的endSession，上次的sessionId${sessionId}`)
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
      user => {
        if (typeof user === "number") {
          this.submitLoading = false;
          return;
        }
        const { userName, userId, token, accountStatus } = user;
        if (token) {
          // 保存最近一次登录供应商类型
          StorageService.setItem("aresAgentType", user.agentType);
          Sentry.setUser({ userName, id: userId });
          this.resetStore();
          // 更新登录数据
          this.updateUserLoginData(user);
          // 登录亿迅供应商时，坐席初始化获取session，连接软电话ws
          if (user.agentExt && user.agentType !== AGENT_TYPE.DUYAN) {
            this.softphoneWs.getLatestSessionId({
              sessionId: undefined,
              userData: user,
              desc: "登录成功后"
            });
          }
          this.loginService.getUserSimple().subscribe(userSimple => {
            const userInfo = {
              ...user,
              ...userSimple
            };
            this.trace(userInfo);
          });

          docCookies.setItem(
            COOKIE_UID_NAME,
            user.userId,
            COOKIE_UID_EXPIRES,
            COOKIE_UID_PATH
          );

          // 设置 ARMS 用户标识
          setArmsUserId({ userId, userName });

          // 登录之后获取ai转人工路由号
          this.collectionWorkbenchService.getAllRouteNo({}).subscribe(res => {
            this.setAiRouteNo(res?.aiRouteNo);
          });

          // 根据角色列表获取资源
          this.loginService
            .getAllResourcesByRoleId(user)
            .subscribe(resources => {
              // 更新资源信息
              this.updateResourcesData(resources);

              // 跳转到菜单的第一个子菜单
              let tree = this.getRoleTreeData();
              tree = tree.filter(x => x.id === ARES_ROOT_ID); // 过滤出aresui菜单数据
              tree = tree[0]?.children?.length ? tree[0].children : [];
              const url = tree.length
                ? tree[0].children
                  ? tree[0].children[0].url
                  : tree[0].url
                : "";
              this.$router.push(url).then(() => {
                this.submitLoading = false;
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
            path: `/examination-before`
          });
        }
      },
      err => {
        this.submitLoading = false;
        // 验证码
        if (err?.data?.code === 10013010) {
          const loginPwdRef: any = this.$refs["loginPwdRef"];
          if (loginPwdRef && typeof loginPwdRef.onShowCode === "function") {
            loginPwdRef.onShowCode();
          }
        }
      }
    );
  }
  // 密码登录
  private onLoginPwd(res) {
    this.submitLoading = true;
    const { password, code, codeId } = res;
    const params = {
      userName: this.loginModel.userName,
      password: md5(password),
      codeId,
      code,
      ...(AppConfig.isMediationLogin && {
        tenantCode: AppConfig.tenantCode
      })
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

  // 人脸登录第一步
  private onLoginFaceFirst() {
    this.submitLoading = true;
    this.loginService
      .faceRecognizeCheck({ userName: this.loginModel.userName })
      .subscribe(
        res => {
          this.submitLoading = false;
          if (typeof res === "number") {
            return;
          }
          this.prevStep = "PWD";
          if (res?.code === 15000009) {
            // 用户名错误，进mock登录页
            this.step = "MOCK";
          } else if (res?.code === 15000010) {
            // 姓名错误，进人脸页
            this.step = "FACE";
            this.contractSign = "NO";
            this.chineseUserName = "";
            this.unSignAgreement();
            setTimeout(() => {
              this.$message.error(
                res?.msg || "姓名获取异常，请检查用户名或联系运营"
              );
            }, 500);
          } else if (res?.success) {
            const { data = {} } = res || {};
            const { realName, contractSign, hasEffectiveFacePhoto } = data;
            this.contractSign = contractSign;
            this.chineseUserName = realName;
            if (contractSign === "NO") {
              // 展示身份信息输入页（含协议签署），调用查询人脸授权协议接口
              this.unSignAgreement();
            } else if (contractSign === "YES") {
              if (hasEffectiveFacePhoto === "NO") {
                this.step = "FACE";
              } else {
                // 调用【获取人脸识别url】接口，，跳转人脸识别页
                const req = {
                  callbackUrl: `${window.location.origin}/aresui/loginLoading?userName=${this.loginModel.userName}`,
                  userName: this.loginModel.userName
                };
                this.toFaceRecognize(req);
              }
            }
          } else if (!res.success) {
            this.$message.error(res?.msg || "接口异常！");
          }
        },
        err => {
          console.log(err);
          this.submitLoading = false;
        }
      );
  }

  // 人脸登录，未勾选协议
  private unSignAgreement() {
    this.submitLoading = false;
    this.loginService.faceAgreement().subscribe(res => {
      this.submitLoading = false;
      if (typeof res === "number") {
        return;
      }
      const { data = {} } = res || {};
      this.faceAgreementObj = data?.faceAgreement;
      this.step = "FACE";
    });
  }

  // 记住用户名
  private onSetLocalUserName(remember, userName) {
    if (remember) {
      localStorage.setItem("ares-remeber-username", userName);
      // 记录是否有点击取消记住用户名
      localStorage.setItem("ares-remeber-username-cancel", "false");
    } else {
      localStorage.removeItem("ares-remeber-username");
      localStorage.setItem("ares-remeber-username-cancel", "true");
    }
  }
  /**
   * 跳转人脸识别页
   * @param reqData 请求数据
   */
  private toFaceRecognize(reqData) {
    this.submitLoading = true;
    this.loginService.faceRecognizeUrl(reqData).subscribe(res => {
      this.submitLoading = false;
      if (typeof res === "number") {
        return;
      }
      location.href = res?.data?.url;
    });
  }

  private addCommonLog(content) {
    window.$logReport(content)
  }
  // 登录云微信
  private loginAoChuang(accessToken) {
    console.log(
      `AoChuang.init 参数clientUrl: ${AppConfig.aoChuang.clientUrl}/user/login/`
    );
    (window as any).AoChuang?.destroy?.();
    (window as any).AoChuang.init?.({
      // clientUrl: `${AppConfig.aoChuang.clientUrl||'https://aochuang-adm.sit.caijj.net'}/user/login/`, // 登录地址
      clientUrl: `/aresui/aresui_aochuang/user/login/`
    }).then(
      () => {
        this.addCommonLog("aresui login AoChuang init成功");
        console.log(`AoChuang.login accessToken: ${accessToken}`);
        (window as any)?.AoChuang?.login?.({
          accessToken
        }).then(
          () => {
            // 添加日志
            this.addCommonLog("aresui login AoChuang 登录成功");
            console.log("AoChuang登录成功");
            // 修改状态
            store.commit("updateAochuangLogin", true);
          },
          err => {
            // 提示
            this.$message.error("云微信登录失败，请联系运营");
            this.addCommonLog(
              `aresui login AoChuang 登录失败，err: ${JSON.stringify(err)}`
            );
          }
        );
      },
      err => {
        console.log(err, "err"); // 提示
        this.$message.error("云微信初始化失败！");
      }
    );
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
    this.cloudWechatService.queryByUser().subscribe(res => {
      this.setCloudPhoneUser(res || "");
    });
    // 查询当前用户是否有云手机账号
    this.cloudWechatService.queryMobileAccountByUser().subscribe(res => {
      if (![500, 422, 404].includes(res) && res) {
        // 获取token
        this.cloudWechatService.getToken().subscribe(
          res => {
            if (![500, 422, 404].includes(res) && res) {
              this.loginAoChuang(res);
            } else {
              // 添加日志
              this.addCommonLog(
                "aresui login AoChuang 获取token失败,res:" + res
              );
            }
          },
          err => {
            this.$message.error("云微信登录失败，请联系运营");
          }
        );
      }
    });
  }

  /**
   * 初始化
   */
  private created() {
    console.log("登录页面初始化~");
    this.init();
    CommonService.updateTenantImageAndTitle(AppConfig?.tenantCode);
  }
  /**
   * 初始化循环辅助
   * @param userData 用户数据
   */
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
        ...userData.callAssistInfo
      };
      console.log("rcrai init params: ", params);
      window.$logReport(`HTTP rcrai init at login ${params}`);
      (window as any).rcrai("init", params);
    } else if (userData.callAssistInfo.message) {
      this.$notify.error(userData.callAssistInfo.message);
    } else {
      console.log("参数错误，循环辅助没有初始化");
    }
  }

  private init() {
    this.initStore();
  }

  /**
   * 初始化vuex缓存
   */
  private initStore() {
    window.$logReport("[initStore函数]登录页初始化清空缓存")
    this.resetWorkspaceState();
    // 清空vuex缓存
    StorageService.removeItem("userToken", StorageService.session);
    StorageService.removeItem("vuex", StorageService.session);
    docCookies.removeItem(COOKIE_UID_NAME);
    this.resetSFState();
  }

  /**
   * 获取角色树数据
   * @returns 角色树数据
   */
  private getRoleTreeData() {
    const option = {
      keyName: "id",
      parentKeyName: "parent",
      sortKey: "resoSort"
    };
    return this.$common.generateTreeData(this.menuResource, option);
  }

  private mounted() {
    const rememberUserName = localStorage.getItem("ares-remeber-username");
    if (rememberUserName) {
      this.loginModel = {
        userName: rememberUserName
      };
      this.remeberUserName = true;
    } else {
      if (localStorage.getItem("ares-remeber-username-cancel") === "true") {
        this.remeberUserName = false;
      } else {
        this.remeberUserName = true;
      }
    }
  }

  /**
   * 登录-埋点初始化
   */
  private trace(user: any = {}) {
    const { userId, realName, jobMarket, deptName, handCode, roles } = user;
    const roleNames = roles?.map(d => d.roleName).join(",");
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
        localIp
      }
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
.imageCode {
  cursor: pointer;
}

.login-page.fullScreen {
  .el-input--prefix .el-input__inner {
    padding-left: 45px;
  }
}

.fullScreen {
  width: 100%;
  height: 100%;
}

.login-background {
  background: url("../assets/images/common/login_bg.jpg");
  background-repeat: round;
  background-size: cover;
  height: 100%;
}

.login-main {
  height: 380px;
  border-radius: 3px;
}

.login-logo {
  width: 268px;
  height: 380px;
  background-color: #1671c5;
  border-radius: 3px 0 0 3px;
}

.login-logo-img {
  display: block;
  margin: 0 auto;
  margin-top: 100px;
  margin-bottom: 110px;
}

.login-logo-title {
  color: #ffffff;
  width: 267px;
  height: 14px;
  font-size: 14px;
  line-height: 12px;
  margin-top: 30px;
  margin-left: 40px;
  letter-spacing: 10px;

  background: 50% 100%/50% 50% no-repeat
    radial-gradient(ellipse at bottom, #dca6a6, transparent, transparent);
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-animation: reveal 3000ms ease-in-out forwards 200ms,
    glow 2500ms linear infinite 2000ms;
  animation: reveal 3000ms ease-in-out forwards 200ms,
    glow 2500ms linear infinite 2000ms;
}

@-webkit-keyframes reveal {
  80% {
    letter-spacing: 8px;
  }
  100% {
    background-size: 300% 300%;
  }
}
@keyframes reveal {
  80% {
    letter-spacing: 8px;
  }
  100% {
    background-size: 300% 300%;
  }
}
@-webkit-keyframes glow {
  40% {
    text-shadow: 0 0 8px #fff;
  }
}
@keyframes glow {
  40% {
    text-shadow: 0 0 8px #fff;
  }
}

.login-form {
  width: 425px;
  height: 380px;
  border-radius: 0px 3px 3px 0px;
  background-color: #ffffff;
}

.el-form-item {
  width: 366px;
  height: 44px;
}

.btn {
  width: 173px;
  height: 35px;
  padding: 0px 20px;
}

.form-item {
  height: 55px;
}

.remember {
  text-align: left;
  color: red;
}

.remember_cb {
  color: #333;
}
.copyright {
  position: absolute;
  bottom: 60px;
  font-size: 14px;
  color: #91918e;
}
.btns {
  background-color: white !important;
  color: #265bb0 !important;
}
</style>

<style lang="less">
.login-form .el-tabs__nav {
  height: 50px;
  line-height: 50px;
  margin-top: 10px;
  margin-left: 30px;
}

.login-form .el-tabs__nav .el-tabs__item {
  font-size: 16px;
}
</style>
