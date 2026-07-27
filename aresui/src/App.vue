<template>
  <div id="app" v-loading.fullscreen="!ready">
      <template v-if="ready">
        <component :is="layout"></component>
      </template>
  </div>
</template>

<script lang="ts">
import Vue from 'vue';
import Component from 'vue-class-component';
import store from "~/store";
import AppConfig from "~/config/app.config";
import { State, namespace } from 'vuex-class';
import DefaultLauout from '~/layouts/default.layout.vue';
import WorkspaceLayout from '~/layouts/workspace.layout.vue';
import { Dependencies } from "~/core/decorator";
import { Softphone } from '~/utils/softphone.service';
import { SoftphoneService } from '~/services/common-service/softphone.service';
import { CloudWechatService } from '~/services/common-service/cloud-wechat.service';
import { LoginService } from "~/services/management-service/login.service";
import { StorageService } from "~/utils/storage.service";
import getUserLocalIP from '~/utils/getUserLocalIP';
import { Watch } from 'vue-property-decorator';
import { MessageBox } from "element-ui";
import { observeNetworkChange } from "~/utils/observeNetworkChange"
import { AGENT_TYPE } from './config/enum.config';
import { CommonService as utils } from '~/utils/common.service'
import { beforeunloadHandler } from './utils/duyan.service';

const SoftphoneMutations = namespace('softphone');
const workspaceModule = namespace("workspace");
const caseBack = namespace("case-back");
const cloudPhoneModule = namespace('cloudPhone');

@Component({
  components: {
    default: DefaultLauout,
    workspace: WorkspaceLayout,
  },
})
export default class App extends Vue {
  @Dependencies(Softphone)
  private softphoneWs: Softphone;
  @Dependencies(SoftphoneService) private softphoneService: SoftphoneService;
  @Dependencies(LoginService) private loginService: LoginService;
  @Dependencies(CloudWechatService) private cloudWechatService: CloudWechatService;

  @State private ready: boolean;
  @State private layout: string;
  @State private userToken: string;
  @State private userData: any;
  @SoftphoneMutations.State private sessionId: string;
  @SoftphoneMutations.Mutation private setSessionId;
  @SoftphoneMutations.Mutation private resetSFState;
  @SoftphoneMutations.State private message: any;
  @cloudPhoneModule.Mutation private setCloudPhoneUser;

  @workspaceModule.Mutation private resetWorkspaceState;
  private hasAlert: boolean = false;

  @caseBack.Action private closeCase;

  private get getCacheLayout () {
    const cache: string[] = [];
    if (this.userToken) {
      cache.push('WorkSpaceLayout');
    }
    return cache;
  }

  private created() {
    // 浏览器窗口唯一标识
    window.name = window.name || utils.uuid4();
    window.$logReport(`[App created生命周期]初始化应用 ==> userData: ${JSON.stringify(this.userData)}`)

    // 判断非 iframe
    if (window.self === window.top) {
      window.addEventListener('storage', this.handleLisenStorageChange.bind(this));
    }

    if (this.userData && this.sessionId && this.userData.agentType !== AGENT_TYPE.DUYAN) {
      this.softphoneWs.getLatestSessionId({
        sessionId: this.sessionId || undefined,
        userData: this.userData,
        desc: '页面刷新'
      });
      this.initUserSample(); // 刷新时初始化 o_trace_w_$BizConfigs
    }
    observeNetworkChange();
    this.initAoChuang();
    this.initRcrai();
    this.handlePopstateEvent();
    this.initUserLocalIP();

     window.addEventListener('message', (message) => {
      // 同屏辅助，当关闭的时候，置为false
      if (message?.data?.type === 'CLOSE_WINDOW') {
        utils.setShareSharingStorge('false')
      }
    });
  }

    @Watch('message', { deep: true }) private updateMessage(newMessage) {
      const { eventType, messageType } = newMessage || {};
        // 同屏辅助，通话挂断的时候，关闭同屏辅助页面
      if (['CallStateChangeMessage','VoiceCallStateChangeMessage'].includes(messageType) && ['EVENT_RELEASED','EVENT_ABANDONED'].includes(eventType)) {
          this.closeSharingPage();
      }
    }


  private closeSharingPage() {
     const sameScreenRead = utils.getShareSharingStorge();
     if (sameScreenRead && sameScreenRead.toString() === 'true') {
        // 关闭页面
      const newWindow = window.open('', 'copilotPlayerWindow');
      if (newWindow) {
        newWindow.close();
       }
        utils.setShareSharingStorge('false')
     }

  }

  private addCommonLog(content){
      window.$logReport(content)
  }

  private loginAoChuang(accessToken){
    console.log(`AoChuang.init 参数clientUrl: ${AppConfig.aoChuang.clientUrl}/user/login/`);
      (window as any).AoChuang?.removeClientHandle?.();
      (window as any).AoChuang?.destroy?.();
     (window as any)?.AoChuang?.init?.({
          // clientUrl: `${AppConfig.aoChuang.clientUrl || 'https://aochuang-adm.sit.caijj.net'}/user/login/`, // 登录地址
          clientUrl: `/aresui/aresui_aochuang/user/login/`, // 登录地址
        }).then(() => {
            this.addCommonLog("aresui login AoChuang init成功");
            console.log(`AoChuang.login accessToken: ${accessToken}`);
            (window as any)?.AoChuang?.login?.({
              accessToken
            }).then(()=>{
              // 添加日志
              this.addCommonLog('aresui login AoChuang 登录成功')
              console.log('AoChuang登录成功');
               // 修改状态
              store.commit("updateAochuangLogin", true);
            },err=>{
              // 提示
               this.$message.error('云微信登录失败，请联系运营')
              this.addCommonLog(`aresui login AoChuang 登录失败，err: ${JSON.stringify(err)}`);
            })
         }, (err) => {
            // 提示
            this.$message.error("云微信初始化失败！");
          }
        );
  }

 private initAoChuang(){
     // 登录云微信
      if (!this.userData?.id) {
        this.addCommonLog('AoChuang initAoChuang 无userData')
        return;
      }
      // 初始化云微信sdk
      if (!(window as any).AoChuang) {
        this.addCommonLog('AoChuang initAoChuang sdk 未加载')
        console.log('AoChuang sdk 未加载 ');
        return;
      }
     store.commit("updateAochuangLogin", false);
      // 查询当前用户的云手机号码
    this.cloudWechatService.queryByUser().subscribe((res) => {
      this.setCloudPhoneUser(res||'');
    });
    this.cloudWechatService.queryMobileAccountByUser().subscribe((res) => {
      if (![500, 422, 404].includes(res) && res) {
         // 获取token
          this.cloudWechatService.getToken().subscribe((res) => {
              if (![500, 422, 404].includes(res) && res) {
                  this.loginAoChuang(res)
              }else{ // 添加日志
                this.addCommonLog('aresui login AoChuang 获取token失败,res:'+res);
              }
          },err=>{
              this.$message.error('云微信登录失败，请联系运营')
          });
      }
    });
 }

  private initRcrai() {
    if (!this.userData || !this.userData.callAssistInfo) {
      return;
    }
    if ((!window as any).rcrai) {
      console.log('找不到循环辅助的全局函数rcrai');
      return;
    }
    // 获取循环坐席的token
    if (
      this.userData.callAssistInfo
      && this.userData.callAssistInfo.assistToken
      && !this.userData.callAssistInfo.message
    ) {
      const params = {
        token: this.userData.callAssistInfo.assistToken,
        ...this.userData.callAssistInfo
      };
      console.log('rcrai init params: ', params);
      window.$logReport(`HTTP rcrai init at App ${params}`);
      (window as any).rcrai('init', params);
    } else if (this.userData.callAssistInfo.message) {
      this.$notify.error(this.userData.callAssistInfo.message)
    } else {
      console.log('参数错误，循环辅助没有初始化')
    }
  }

  private initUserSample() {
    this.loginService.getUserSimple().subscribe(userSimple => {
      const { userId, realName, jobMarket, deptName, employeeNumber: handCode, roles } = userSimple;
      const roleNames = roles?.map(d => d.roleName).join(',');
      const localIp = StorageService.getItem("aresLocalIP", StorageService.session) || 'localipnull';
      (window as any)['o_trace_w_$BizConfigs'] = {
        uid: userId,
        uname: realName,
        extensionData: {
          roleNames,
          jobMarket,
          deptName,
          handCode,
          localIp,
        }
      }
    })
  }

  private initUserLocalIP() {
    getUserLocalIP((ip) => {
      StorageService.setItem("aresLocalIP", ip, StorageService.session);
    })
  }

  private handlePopstateEvent() {
    window.addEventListener('popstate', (e) => {
      const pathname = (e.target as any).location.pathname;
      const aresAgentType = StorageService.getItem("aresAgentType");
      if (['/', '/aresui/'].includes(pathname) && aresAgentType === AGENT_TYPE.DUYAN) {
        window.removeEventListener('beforeunload', beforeunloadHandler);
        window.location.reload(); // FIXME:刷新页面，下次登录度言时才能加载工具条
      }
    })
  }

  private handleLisenStorageChange(e) {
    // 在同一个浏览器中登录同一个账号，第一个登录的账号提示退出
    const isNotLastLoginUserId = (e.key !== 'last_login_user_id') || (typeof e.newValue !== 'string');
    if (isNotLastLoginUserId) return;
    try {
      const lastLoginUserId = JSON.parse(e.newValue as string);
      if (this.userData.id === lastLoginUserId.id && !this.hasAlert) {
        this.hasAlert = true;
        this.closeCase();
        window.$logReport('[handleLisenStorageChange]监听到用户新开Tab页')
        this.$router.push("/").then(() => {
          MessageBox.alert("用户登录过期,请重新登录", "提示", {
            confirmButtonText: "知道了",
            callback: () => {
              window.removeEventListener('beforeunload', beforeunloadHandler);
              window.location.reload();
            }
          });
        });
      }
    } catch (err) {
      console.log(err);
    }
  }

  private removeLisenStorageChange() {
    // 移除 storage 事件监听
    this.hasAlert = false;
    window.removeEventListener('storage', this.handleLisenStorageChange);
  }

  @Watch("$route", { deep: true }) private changeRoute(to, from) {
    if (to.path === "/") {
      console.log('[$route]进入登录页面')
      window.$logReport('[$route]进入登录页面')
      if (this.userData.agentType !== AGENT_TYPE.DUYAN) {
        this.softphoneWs.clearHttpHeart();
        this.softphoneWs.close(this.sessionId);
      }
      this.removeLisenStorageChange();
    }
  }
}
</script>

<style lang="less">
.el-table th.gutter {
  display: table-cell !important;
}
// 取消input type为number时的上下箭头
input::-webkit-outer-spin-button,
input::-webkit-inner-spin-button {
  -webkit-appearance: none;
}
input[type='number'] {
  padding-right: 3px !important;
}

@import 'normalize-css/normalize.css';
@import 'components/data-layout/layout.less';
@import 'assets/styles/layout.less';
@import 'assets/styles/common.less';
@import 'assets/styles/default.less';
@import 'assets/styles/theme.less';
@import 'assets/styles/transition.less';
</style>
