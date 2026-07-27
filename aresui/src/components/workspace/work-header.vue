<template>
  <div class="component work-header row between-span middle-span" ref="work-header" data-area-id="421">
    <div class="col-span row middle-span header-container">
      <nav-info class="nav-info" v-if="hasNav"></nav-info>
      <div class="work-container row col-span end-span">
        <my-badge v-show="showMyBadge()" />
        <!-- <my-badge v-auth="['251560012258']" /> -->
        <div class="todayAmount" v-if="!userData.isMediationTenant">
          <span>
            当日回款金额：{{this.$filter.toThousands(amount.sumRepay)}}/<span class="highlight-amount">{{this.$filter.toThousands(amount.sumOverdueRepay)}}</span>,
          </span>
          <span>
            组最高：{{this.$filter.toThousands(amount.bigDecimalGroup)}}/<span class="highlight-amount">{{this.$filter.toThousands(amount.bigDecimalOverdueGroup)}}</span>
          </span>
        </div>
        <work-call />
        <work-ai-call v-if="!userData.isMediationTenant" v-auth-or="['251560010267', '251560010268']" />
        <work-incoming-call :visibleDialog="callFlag" @showIncomingCallFlag="value => callFlag = value" v-if="incomingCallStauts" />
        <work-task />
        <work-message-legal :isLegalMessage="true" />
        <work-user-info @showIncomingCall="callFlag = true"  :violationData="violationData"/>
        <work-user />
      </div>
    </div>
  </div>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { MessageBox } from "element-ui";
import { AGENT_TYPE } from "~/config/enum.config";
import { beforeunloadHandler } from '~/utils/duyan.service';
import workUserInfo from '~/components/workspace/work-user-info.vue';
import WorkUser from "~/components/workspace/work-user.vue";
import WorkBreadcrumb from "~/components/workspace/work-breadcrumb.vue";
import WorkMessage from "~/components/workspace/work-message.vue";
import WorkMessageLegal from "~/components/workspace/work-message-legal.vue";
import WorkIncomingCall from "~/components/workspace/work-incoming-call.vue";
import WorkTask from "~/components/workspace/work-task.vue";
import { State, Mutation, namespace } from 'vuex-class';
import NavInfo from "~/components/workspace/header/nav-info.vue"
import WorkSeater from "./work-seater.vue"
import { Prop } from "vue-property-decorator";
import WorkCall from './work-call.vue'
import MyBadge from './my-badge.vue'
import WorkAiCall from './work-ai-call.vue'
import {Dependencies} from "~/core/decorator";
import {ConstantConfigService} from "~/services/management-service/constantconfig.service";
import { RuleConfigService } from "~/services/management-service/derate-rule-config.service";
import { LoginService } from "~/services/management-service/login.service";
import { UserService } from "~/services/management-service/user.service";
import { StorageService } from "~/utils/storage.service";
import { SoftphoneService } from '~/services/common-service/softphone.service';

interface DarateUser {
  canAdjustNum?: number;
  paidAdjustNum?: number;
  unpaidAdjustNum?: number;
  adjustAmountRate?: string;
  availableAdjustAmount?: string;
  canAdjustAmount?: string;
  paidAdjustAmount?: string;
  usedAdjustAmountL?: string;
}

const SoftphoneMutations = namespace('softphone');

const GET_MONEY_INTERVAL: number = 10 * 60 * 1000;

function CloseWebPage() {
  const userAgent = navigator.userAgent;
  if (userAgent.indexOf("MSIE") > 0) {
    if (userAgent.indexOf("MSIE 6.0") > 0) {
      window.opener = null;
      window.close();
    } else {
      window.open('', '_top');
      window.top?.close();
    }
  } else if (userAgent.indexOf("Firefox") > 0) {
    window.open("about:blank", "_self");
    window.close();
  } else {
    window.opener = null;
    window.open('about:blank', '_self', '');
    window.close();
  }
}

@Component({
  components: {
    workUserInfo,
    WorkUser,
    WorkTask,
    WorkMessage,
    WorkBreadcrumb,
    NavInfo,
    WorkMessageLegal,
    WorkSeater,
    WorkIncomingCall,
    WorkCall,
    WorkAiCall,
    MyBadge,
  }
})
export default class WorkHeader extends Vue {
  @SoftphoneMutations.State private incomingCallStauts;
  @State private userData: any;
  @State
  private userToken: string;
  @Prop({ type: Boolean, default: true }) private readonly hasNav!: boolean;
  @State('menuCollapse') private mMenuCollapse;
  @Mutation private updateMenuCollapse;
  @Dependencies(ConstantConfigService) private constantConfigService: ConstantConfigService;
  @Dependencies(RuleConfigService) private ruleConfigService: RuleConfigService;
  @Dependencies(LoginService) private loginService: LoginService;
  @Dependencies(SoftphoneService) private softphoneService: SoftphoneService;
  @Dependencies(UserService) private userService: UserService;

  private interfaceTimer: any = null;
  private callFlag = false;
  private getSumTodayMoneyInt: any = undefined;
  private amount: object = {};
  private violationData:any = {};

  private showMyBadge() {
    const vm = new Vue();
    const menuResource = vm.$store.state.menuResource || [];
    return menuResource.findIndex((x) => x.id === 251560012258) > -1;
  }

  private created() {
    // this.listenerTokenChange();
    // this.$on('hook:destroyed', this.removeListenerTokenChange);
  }

  private listenerTokenChange() {
    window.addEventListener("storage", this.handleTokenChange);
  }

  private removeListenerTokenChange() {
    window.removeEventListener("storage", this.handleTokenChange);
  }

  private handleTokenChange(e) {
    if (e.key !== 'userToken') return;
    const tokenChange = e.newValue && e.newValue !== this.userToken;
    // const tokenChange = (e.newValue || e.oldValue) && e.newValue !== this.userToken;
    // if (tokenChange) window.location.reload();
    if (tokenChange) {
      CloseWebPage()
    }
  }

  private set menuCollapse(value) {
    this.updateMenuCollapse(value);
  }

  private get menuCollapse() {
    return this.mMenuCollapse;
  }

  private requestSessionExpireTime() {
    this.loginService.getSessionExpireTime().subscribe((res) => {
      if (res === 0 || res === -1) {
        this.$router.push("/").then(() => {
          MessageBox.alert("用户登录过期,请重新登录", "提示", {
            confirmButtonText: "知道了",
            callback: () => {
              window.removeEventListener("beforeunload", beforeunloadHandler);
              window.location.reload();
            },
          });
        });
      } else if (typeof res === 'number' && res > 0) {
        clearInterval(this.interfaceTimer);
        this.interfaceTimerFn(res * 1000);
      } else {
        clearInterval(this.interfaceTimer);
        this.interfaceTimerFn(5 * 1000);
      }
    });
  }

  // 定时调用
  private interfaceTimerFn(timer) {
    console.log("当前循环计时时间", timer);
    window.$logReport(`getSessionExpireTime-当前循环计时时间${timer}ms`);
    this.interfaceTimer = setInterval(() => {
      this.requestSessionExpireTime();
    }, timer);
  }

  private sessionExpireTime() {
    this.loginService.getSessionExpireTime().subscribe((res) => {
      if (res !== 500) {
        this.interfaceTimerFn(res * 1000);
      }
    });
  }


  /**
   * 获取违规亮灯
   */
  private getAlarmLevel(){
    this.userService.isViolation().subscribe((res) => {
        if (typeof res === 'object') {
          this.violationData = res;
        }
    });
  }

  private mounted () {
    this.sessionExpireTime();
    const getSumTodayMoney: any = () => {
      this.constantConfigService.getSumTodayMoney({}).subscribe(res => {
        if (typeof res === 'object') {
          this.amount = res;
        }
      }, err => {
        console.error(err)
        if (err?.data?.status === 403) {
          clearInterval(this.getSumTodayMoneyInt);
        }
      });
    }
    getSumTodayMoney();
    this.getSumTodayMoneyInt = setInterval(() => {
      getSumTodayMoney();
    }, GET_MONEY_INTERVAL);
    (this.$refs['work-header'] as any).oncopy=() => {
      if (this.userData.isOpenPaste) {
        return true;
      } else {
        this.$message.info('禁止复制！');
        return false;
      }
    }
    this.getAlarmLevel()
  }



  private beforeDestroy() {
    clearInterval(this.getSumTodayMoneyInt);
    clearInterval(this.interfaceTimer);
  }
}
</script>

<style lang="less" scoped>
.component.work-header {
  position: sticky;
  top: 0px;
  height: 60px;
  background-color: #fff;
  z-index: 9;

  .nav-info {
    flex-basis: 260px;
    padding-left: 10px;
  }

  .header-container {
    height: 60px;
    // border-bottom: 1px solid #f2f2f2;
    box-shadow: 2px 2px 2px #d1d0d0;
    padding: 0;
  }
}
.icon-style {
  font-size: 30px;
  color: #333;
}
.col-padding {
  padding-left: 10px;
}
.todayAmount {
  height: 45px;
  line-height: 45px;
  transition: 3s all;
  font-size: 14px;
  padding-right: 6px;
}
.highlight-amount{
  color:red;
}

</style>
