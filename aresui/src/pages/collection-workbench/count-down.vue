<!-- 推荐工作台-倒计时系统 -->
<template>
  <!-- 倒计时调试时可以打开下列注释 ！！！！！！！！ -->

  <!-- <div class="operate-button">
    <el-tooltip content="拨号" placement="bottom" effect="light">
      <div class="icon-button" @click="setMessage({ eventType: 'EVENT_DIALING', messageType: 'VoiceCallStateChangeMessage' })">
        <svg-icon iconName="btn-biaoji" color="#ffffff" />
      </div>
    </el-tooltip>
    <el-tooltip content="接通" placement="bottom" effect="light">
      <div class="icon-button" @click="setMessage({ eventType: 'EVENT_ESTABLISHED', messageType: 'VoiceCallStateChangeMessage' })">
        <svg-icon iconName="btn-biaoji" color="#ffffff" />
      </div>
    </el-tooltip>
    <el-tooltip content="挂断" placement="bottom" effect="light">
      <div class="icon-button" @click="setMessage({ eventType: 'EVENT_RELEASED', messageType: 'VoiceCallStateChangeMessage' })">
        <svg-icon iconName="btn-biaoji" color="#ffffff" />
      </div>
    </el-tooltip>
    <el-tooltip content="坐席就绪" placement="bottom" effect="light">
      <div class="icon-button" @click="setMessage({ eventType: 'EVENT_AGENT_READY', messageType: 'AgentStatusChangedMessage' })">
        <svg-icon iconName="btn-biaoji" color="#ffffff" />
      </div>
    </el-tooltip>
    <el-tooltip content="坐席未就绪" placement="bottom" effect="light">
      <div class="icon-button" @click="setMessage({ eventType: 'EVENT_AGENT_NOT_READY', messageType: 'AgentStatusChangedMessage' })">
        <svg-icon iconName="btn-biaoji" color="#ffffff" />
      </div>
    </el-tooltip>
    <div>倒计：{{ this.recommendTime }}</div>
  </div> -->
  <!-- <div>倒计：{{ this.recommendTime }}</div> -->
</template>
<script lang="ts">
import Vue from 'vue';
import Component from 'vue-class-component';
import { Watch, Emit } from 'vue-property-decorator';
import { namespace } from "vuex-class";
import { Dependencies } from "~/core/decorator";
import { ConstantConfigService } from "~/services/management-service/constantconfig.service";
import { RecommendService } from "~/services/domain-service/recommend.service";

const SoftphoneMutations = namespace('softphone');
const NO_DIALING = 'noDialing';
const NO_ESTABLISHED = 'noEstablished';
const HAS_ESTABLISHED = 'hasEstablished';

@Component({
  components: {},
})
export default class CountDown extends Vue {
  @Dependencies(ConstantConfigService) private constantConfigService: ConstantConfigService;
  @Dependencies(RecommendService) private recommendService: RecommendService;

  private recommendTime: number = 0; // 倒计时记录时间
  private downDuration: any  = null;
  private countDownType: string = '';
  private count1: number = 0;
  private count2: number = 0;
  private count3: number = 0;
  private dialingFlag: boolean = false; // 是否拨打电话
  private establishedFlag: boolean = false; // 是否接通
  private msgInstance: any = null; // 提示条的实例
  private heartTimer: any = null; // 保活计时器
  @SoftphoneMutations.State private message: any;
  @SoftphoneMutations.Mutation private setMessage; // 倒计时系统调试用，勿删

  private created() {
    this.initCountDown();
  }

  @Emit('collectNext') private collectNext() {}

  /**
   * 监听话务事件
   */
  @Watch('message', { deep: true }) private updateMessage(newMessage) {
    const { eventType, messageType } = newMessage;
    if (messageType === 'AgentStatusChangedMessage') {
      if (eventType === 'EVENT_AGENT_NOT_READY') {
        this.clearDownTimer(); // 坐席切换为未就绪时暂停计时
      }
      if (eventType === 'EVENT_AGENT_READY') {
        this.downTimer(0, this.countDownType); // 坐席切换为就绪时继续计时
      }
    } else if (['CallStateChangeMessage','VoiceCallStateChangeMessage'].includes(messageType)) {
      this.onVoiceCallStateChanged(newMessage);
    }
  }

  /**
   * 话务响应事件
   */
  private onVoiceCallStateChanged(message) {
    const { eventType } = message;
    if (eventType === 'EVENT_DIALING') {
      this.clearDownTimer();
      this.dialingFlag = true;
    } else if (['EVENT_ESTABLISHED','EVENT_INCALL'].includes(eventType)) {
      this.establishedFlag = true;
    } else if (eventType === 'EVENT_RELEASED' || eventType === 'EVENT_ABANDONED') {
      if (this.establishedFlag) {
        this.countDownType = HAS_ESTABLISHED;
        this.recommendTime = this.count3;
      } else {
        this.countDownType = NO_ESTABLISHED;
        this.recommendTime = this.count2;
      }
      this.downTimer(0, this.countDownType);
      this.establishedFlag = false;
    }
  }

  /**
   * 推荐-倒计时器系统初始化
   */
  private initCountDown() {
    this.heartStart();
    this.constantConfigService.queryConstant({ parentParamCode: "countDown", paramStatus: 0 }).subscribe(res => {
      res.content?.forEach(el => {
        if (el.paramCode === 'countDown1') this.count1 = parseInt(el.paramValue);
        if (el.paramCode === 'countDown2') this.count2 = parseInt(el.paramValue);
        if (el.paramCode === 'countDown3') this.count3 = parseInt(el.paramValue);
      });
      this.downTimer(this.count1, NO_DIALING);
    });
  }

  /**
   * 倒计时器
   */
  private downTimer(duration, countDownType) {
    // 暂停时，duration 取 recommendTime 的值为初始值
    if (this.recommendTime > 0) duration = this.recommendTime;

    this.clearDownTimer();
    this.downDuration = setInterval(() => {
      if (duration > 0) {
        this.countDownType = countDownType;
        if (duration <= 10 && countDownType !== NO_DIALING) {
          if (!this.msgInstance) {
            this.msgInstance = this.$message({
              message: '还剩10s剩余时间，将自动获取下一个案件',
              customClass: 'highLight',
              duration: this.recommendTime * 1000
            });
          }
        }
        this.recommendTime = duration;
        duration--;
      } else {
        this.clearDownTimer();
        this.recommendTime = 0;
        this.countDownType = '';
        if (countDownType === NO_DIALING && !this.dialingFlag) this.downTimer(this.count2, NO_ESTABLISHED);
        if (countDownType === NO_ESTABLISHED || countDownType === HAS_ESTABLISHED) this.collectNext();
      }
    }, 1000);
  }

  /**
   * 清除倒计时
   */
  private clearDownTimer() {
    if (this.msgInstance) {
      this.msgInstance.close();
      this.msgInstance = null;
    }
    if (this.downDuration) {
      clearInterval(this.downDuration);
      this.downDuration = null;
    }
  }

  /**
   * 案件保活
   */
  private heartStart() {
    this.heartClear();
    this.heartTimer = setInterval(() => {
      this.recommendService.heartBeat(this.$route.params.id).then(() => {});
    }, 30 * 1000);
  }

  private heartClear() {
    if (this.heartTimer) {
      clearInterval(this.heartTimer);
    }
  }

  private beforeDestroy() {
    this.clearDownTimer();
    this.heartClear();
  }
}
</script>

<style lang='less' scoped>
.operate-button {
  position: absolute;
  top: 10px;
  right: 350px;
  display: flex;
  z-index: 1;

  .icon-button {
    padding: 7px 7px;
    background-color: #3582fb;
    color: #ffffff;
    border-color: #3582fb;
    border-radius: 3px;
    cursor: pointer;

    &:not(:first-child) {
      margin-left: 8px;
    }

    &:hover {
      background-color: #0064bf;
    }
  }
}
</style>
<style lang="less">
.highLight {
  background-color: #fef0f0 !important;
  border-color: #fde2e2 !important;
  .el-message__content,
  .el-icon-info {
    color: #F56C6C;
  }
}
</style>
