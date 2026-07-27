<!-- audio组件 -->
<template>
  <div class="audio green-audio-player" v-loading="loading">
    <div class="play-pause-btn">
      <i :style="'color:' + rgbx" v-if="!playOrPause" @click="audioPlay" class="el-icon-video-play"></i>
      <i :style="'color:' + rgbx" v-else class="el-icon-video-pause" @click="audioPause"></i>
    </div>
    <div class="controls">
      <span ref="current-time" class="current-time">0:00</span>
      <div @click="sliderClick" ref="slider" class="slider" data-direction="horizontal">
        <div :style="'background:' + rgbx" class="progress" ref="progress">
<!--          <div class="pin" id="progress-pin" data-method="rewind"></div>-->
        </div>
      </div>
      <span ref="total-time" class="total-time">-:-</span>
    </div>
    <el-dropdown>
      <span>
        <i class="el-icon-headset"></i>
      </span>
      <el-dropdown-menu slot="dropdown">
        <el-dropdown-item :icon="rate === 0.7 ? 'el-icon-check' : ''" @click.native="rateChange(0.7)">
          <span>
            0.25倍
          </span>
        </el-dropdown-item>
        <el-dropdown-item :icon="rate === 0.8 ? 'el-icon-check' : ''" @click.native="rateChange(0.8)">
          <span>
            0.5倍
          </span>
        </el-dropdown-item>
        <el-dropdown-item :icon="rate === 0.9 ? 'el-icon-check' : ''" @click.native="rateChange(0.9)">
          <span>
            0.75倍
          </span>
        </el-dropdown-item>
        <el-dropdown-item :icon="rate === 1 ? 'el-icon-check' : ''" @click.native="rateChange(1)">
          <span>
            1倍
          </span>
        </el-dropdown-item>
        <el-dropdown-item :icon="rate === 1.2 ? 'el-icon-check' : ''" @click.native="rateChange(1.2)">
          <span>
            1.25倍
          </span>
        </el-dropdown-item>
        <el-dropdown-item :icon="rate === 1.4 ? 'el-icon-check' : ''" @click.native="rateChange(1.4)">
          <span>
            1.5倍
          </span>
        </el-dropdown-item>
        <el-dropdown-item :icon="rate === 1.6 ? 'el-icon-check' : ''" @click.native="rateChange(1.6)">
          <span>
            1.75倍
          </span>
        </el-dropdown-item>
        <el-dropdown-item :icon="rate === 1.8 ? 'el-icon-check' : ''" @click.native="rateChange(1.8)">
          <span>
            2倍
          </span>
        </el-dropdown-item>
      </el-dropdown-menu>
    </el-dropdown>
  </div>
</template>

<script lang="ts">
import Vue from 'vue';
import Component from 'vue-class-component';
import { namespace, State } from 'vuex-class';
import { Message } from 'element-ui'
import {Prop, Watch} from "vue-property-decorator";


const SoftphoneMutations = namespace('softphone');
let amrGlobal: any = null

@Component({
  components: {
  }
})
export default class Audios extends Vue {
  private response: any;
  private playOrPause: boolean = false;
  private currentTimeFlag: any = null;
  private durationFlag: any = false;
  private loading: boolean = true;
  private startFlag: boolean = false;// start 是否已经执行
  private context: any = '';// 播放对象
  private source: any = '';// 播放对象
  private setCrTime: any = 0;// 播放进度
  private rate: any = 1;// 播放速度
  private rgbx: any = 'black';
  private rgbxInterval: any = undefined;
  private amr;
  private audioType = undefined;

  private mounted() {
    const chance: any = (min, max) => {
      return Math.round(Math.random() * (max-min) + min);
    }
    const rgbx: any = () => {
      return "rgb(" + chance(0, 255) + "," + chance(0, 255) + "," + chance(0, 255) + ")";
    }
    this.rgbxInterval = setInterval(() => {
      this.rgbx = rgbx();
    }, 1000);
  }

  private rateChange(rate) {
    if (this.audioType === 'audio/amr') return;

    if(this.source?.playbackRate) {
      this.source.playbackRate.value = rate;
    }
    this.rate = rate;
    clearInterval(this.currentTimeFlag);
    const type = this.audioType === 'audio/amr' ? 'amr' : this.audioType;
    this.currentTimeStart(type);
  }

  private formatTime(time) {
    const min = Math.floor(time / 60);
    const sec = Math.floor(time % 60);
    return min + ':' + (sec < 10 ? '0' + sec : sec);
  }

  private sourceBack(item) {
    this.source = item;
  }

  private playAmr(reader: any) {

  }

  private initAmrSound(res, SELF?) {
    if (!(window as any).BenzAMRRecorder) {
      return;
    }
    const reader: any = new FileReader();
    reader.readAsArrayBuffer(res);
    reader.onload = function (e) {
      const amr = new (window as any).BenzAMRRecorder();
      amrGlobal = amr;
      if (amrGlobal.isInit()) {
        // amrGlobal.play();
        return;
      }
      amr.initWithArrayBuffer(reader.result).then(() => {
        if (!amrGlobal || !SELF.$refs) return;
        if (SELF.$refs['total-time']) {
          (SELF.$refs['total-time'] as any).innerText = SELF.formatTime(amrGlobal.getDuration());
        }
        amr.play();
        SELF.loading = false;
        SELF.playOrPause = true;
        const max: any = (SELF.$refs['slider'] as any)?.offsetWidth;
        if(SELF.currentTimeFlag){
           clearInterval(SELF.currentTimeFlag);
        }
        SELF.currentTimeFlag = setInterval(() => {
           if(!amrGlobal){
               clearInterval(SELF.currentTimeFlag);
               SELF.currentTimeFlag = null;
               return;
           }
          if (SELF.setCrTime >= amrGlobal.getDuration()) {
            const duration = amrGlobal.getDuration();
            SELF.setCrTime = duration;
            if(SELF.$refs['current-time']){
               (SELF.$refs['current-time'] as any).innerText = SELF.formatTime(duration);
            }
            SELF.startFlag = false;
            clearInterval(SELF.currentTimeFlag);
            SELF.currentTimeFlag = null;
            amrGlobal?.stop();
            SELF.playOrPause = false;
            return;
          }
          const currentTime = SELF.setCrTime ++;
          if(!SELF.$refs['progress']){
            clearInterval(SELF.currentTimeFlag);
            SELF.currentTimeFlag = null;
            return;
          }
          (SELF.$refs['progress'] as any).style.width = (currentTime / amrGlobal.getDuration()) * max + 'px';
          (SELF.$refs['current-time'] as any).innerText = SELF.formatTime(currentTime);
        }, 1000 / SELF.rate);
      });
      amr.onPlay(() => {
        console.log('onPlay........')
        // SELF.playOrPause = true;
      });
      amr.onEnded(() => {
        SELF.loading = false;
        // SELF.playOrPause = false;
      });
    }
  }

  private initSound(res, flag?, callBack?) {
    if (flag) {
      this.response = res;
    }
    if (!res) return;
    const SELF = this
    this.source = undefined;
    this.context = undefined;
    this.loading = true;
    clearInterval(this.currentTimeFlag);
    const audioType = res.type;
    this.audioType = audioType;
    if (amrGlobal) {
      amrGlobal?.stop()
      amrGlobal=null
    }
    if (audioType === 'audio/amr') {
      this.initAmrSound(res, this);
      return;
    }
    (window as any).AudioContext = (window as any).AudioContext || (window as any).webkitAudioContext || (window as any).mozAudioContext || (window as any).msAudioContext;
    this.context = new window.AudioContext();
    const context: any = this.context;
    const source: any = this.source;
    const sourceBack: any = this.sourceBack;
    const reader: any = new FileReader();
    const getSou: any = this.getSou;
    reader.readAsArrayBuffer(res);
    reader.onload = function (e) {
      // 非amr格式
      context.decodeAudioData(reader.result, function(buffer) { //解码成功时的回调函数
        const source: any = context.createBufferSource();
        source.buffer = buffer;
        source.connect(context.destination);
        sourceBack(source);
        if(!callBack) {
          const callBack: any = () => {
            SELF.currentTimeStart();
            SELF.source.playbackRate.value = SELF.rate;
            SELF.source?.start(0, SELF.setCrTime);
            SELF.startFlag = true;
            SELF.playOrPause = true;
          }
          getSou(callBack);
          return;
        }
        getSou(callBack);
      }).catch((e) => {
        console.log('解码失败', e);
        Message.error('录音播放失败');
      });
    }
  }

  private audioPlay() {
    const max = (this.$refs.slider as any).offsetWidth;
    const progress = (this.$refs['progress'] as any)?.offsetWidth;
    if(progress >= max) {
      this.setCrTime = 0;
      (this.$refs['progress'] as any).style.width = 0 + 'px';
    }

    if (amrGlobal) {
      if (this.setCrTime >= amrGlobal.getDuration()) {
        return
      } else {
        clearInterval(this.currentTimeFlag);
        this.startFlag = true;
        this.playOrPause = true;
        this.currentTimeStart('amr');
        amrGlobal?.stop()
        amrGlobal.play(this.setCrTime);
      }
      return;
    }

    const callBack: any = () => {
      this.currentTimeStart();
      this.source.playbackRate.value = this.rate;
      this.source?.start(0, this.setCrTime);
      this.startFlag = true;
      this.playOrPause = true;
    }
    this.initSound(this.response, false, callBack);
  }

  private getSou(callBack) {
    if(this.durationFlag){
      clearInterval(this.durationFlag);
    }
    this.durationFlag = setInterval(() => {
       if(!this.$refs['total-time'] as any){
         clearInterval(this.durationFlag);
         this.durationFlag = null;
         return;
       }
      if (this.source && this.source?.buffer && this.source?.buffer.duration ) {
        (this.$refs['total-time'] as any).innerText = this.formatTime(this.source?.buffer.duration);
        this.loading = false;
        if (callBack) {
          callBack();
        }
        clearInterval(this.durationFlag);
        this.durationFlag = null;
        return;
      }
      this.getSou(callBack);
    }, 500);
  }

  private clearAllIntervals() {
      if (this.currentTimeFlag) {
        clearInterval(this.currentTimeFlag);
        this.currentTimeFlag = null;
      }
      if (this.durationFlag) {
        clearInterval(this.durationFlag);
        this.durationFlag = null;
      }
  }

  private audioPause() {
    this.startFlag = false;
    this.clearAllIntervals();
    if (amrGlobal) {
      amrGlobal?.stop();
      this.playOrPause = false;
      return;
    }
    this.playOrPause = false;
    this.source?.stop();
  }

  private sliderClick(e) {
    if (this.startFlag) {
      if(this.source) {
        this.source?.stop();
        this.startFlag = false;
        this.playOrPause = false;
      }
      if (amrGlobal) {
        amrGlobal?.stop()
        this.startFlag = false;
        this.playOrPause = false;
      }
    }
    if (this.audioType === 'audio/amr') {
      clearInterval(this.currentTimeFlag);
      const max: any = (this.$refs['slider'] as any)?.offsetWidth;
      const duration: any = amrGlobal.getDuration();
      amrGlobal.play(duration * e.offsetX / max + 1);
      (this.$refs['progress'] as any).style.width = e.offsetX + 'px';
      (this.$refs['current-time'] as any).innerText = this.formatTime(duration * e.offsetX / max);
      this.startFlag = true;
      this.playOrPause = true;
      this.setCrTime = duration * e.offsetX / max
      this.currentTimeStart('amr');
      return;
    }

    const callBack = () => {
      const max: any = (this.$refs['slider'] as any).offsetWidth;
      const duration: any = this.source?.buffer.duration;
      (this.$refs['progress'] as any).style.width = e.offsetX + 'px';
      (this.$refs['current-time'] as any).innerText = this.formatTime(duration * e.offsetX / max);
      this.source.playbackRate.value = this.rate;
      this.source.start(0, duration * e.offsetX / max + 1);
      this.startFlag = true;
      this.playOrPause = true;
      this.setCrTime = duration * e.offsetX / max
      this.currentTimeStart();
    }
    this.initSound(this.response, false, callBack);
  }

  private currentTimeStart(type?) {
    const self = this
    const max: any = (self.$refs.slider as any).offsetWidth;
    if (self.currentTimeFlag) {
       clearInterval(self.currentTimeFlag);
    }
    self.currentTimeFlag = setInterval(() => {
      const duration = type === 'amr' ? amrGlobal.getDuration() : self.source?.buffer.duration;
      if (self.setCrTime >= duration) {
        self.setCrTime = duration;
        (self.$refs['current-time'] as any).innerText = self.formatTime(duration);
        if (type !== 'amr') {
          self.audioPause();
        } else {
          self.startFlag = false;
          clearInterval(this.currentTimeFlag);
          amrGlobal?.stop();
          self.playOrPause = false;
        }
        return;
      }
      const currentTime = self.setCrTime ++;
      const progressNum =  ((currentTime + 1) / duration) * max;
      (self.$refs['progress'] as any).style.width = progressNum > max ? max + 'px': progressNum + 'px';
      (self.$refs['current-time'] as any).innerText = self.formatTime(currentTime);
    }, 1000 / self.rate);
  }

  private beforeDestroy() {
     // 清理所有定时器
    this.clearAllIntervals()
    if (this.rgbxInterval) {
      clearInterval(this.rgbxInterval);
      this.rgbxInterval = null;
    }

    if (amrGlobal) {
      amrGlobal?.stop();
      amrGlobal = null;
    }
    if (this.playOrPause && this.source) {
      try {
        this.source?.stop();
      } catch (e) {
        console.log('Source stop error:', e);
      }
    }
    this.source = undefined;
    this.context = undefined;
    amrGlobal = undefined;
  }
}
</script>

<style lang='less' scoped>
.audio.green-audio-player {
  width: 240px;
  min-width: 220px;
  height: 56px;
  box-shadow: 0 4px 16px 0 rgba(0, 0, 0, 0.07);
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 5px;
  border-radius: 4px;
  user-select: none;
  -webkit-user-select: none;
  background-color: #fff;
  margin-left: 10px;
}
.audio.green-audio-player .play-pause-btn {
  cursor: pointer;
  i {
    font-size: 30px;
  }
}
.audio.green-audio-player .slider {
  flex-grow: 1;
  background-color: #D8D8D8;
  cursor: pointer;
  position: relative;
  width: 59.5px!important;
}
.audio.green-audio-player .slider .progress {
  //background-color: #44BFA3;
  border-radius: inherit;
  position: absolute;
  pointer-events: none;
}
.audio.green-audio-player .slider .progress .pin {
  height: 6px;
  width: 6px;
  border-radius: 8px;
  background-color: #44BFA3;
  position: absolute;
  pointer-events: all;
  box-shadow: 0 1px 1px 0 rgba(0, 0, 0, 0.32);
}
.audio.green-audio-player .controls {
  font-family: 'Roboto', sans-serif;
  font-size: 16px;
  line-height: 18px;
  color: #55606E;
  display: flex;
  flex-grow: 1;
  justify-content: space-between;
  align-items: center;
  margin-left: 4px;
  margin-right: 4px;
}
.audio.green-audio-player .controls .slider {
  margin-left: 10px;
  margin-right: 10px;
  border-radius: 2px;
  height: 4px;
}
.audio.green-audio-player .controls .slider .progress {
  width: 0;
  height: 100%;
}
.audio.green-audio-player .controls .slider .progress .pin {
  right: -8px;
  top: -6px;
}
.audio.green-audio-player .controls span {
  cursor: default;
}
.audio.green-audio-player .volume {
  position: relative;
}
.audio.green-audio-player .volume .volume-btn {
  cursor: pointer;
}
.audio.green-audio-player .volume .volume-btn.open path {
  fill: #44BFA3;
}
.audio.green-audio-player .volume .volume-controls {
  width: 30px;
  height: 135px;
  background-color: rgba(0, 0, 0, 0.62);
  border-radius: 7px;
  position: absolute;
  left: -3px;
  bottom: 52px;
  flex-direction: column;
  align-items: center;
  display: flex;
}
.audio.green-audio-player .volume .volume-controls.hidden {
  display: none;
}
.audio.green-audio-player .volume .volume-controls .slider {
  margin-top: 12px;
  margin-bottom: 12px;
  width: 6px;
  border-radius: 3px;
}
.audio.green-audio-player .volume .volume-controls .slider .progress {
  bottom: 0;
  height: 100%;
  width: 6px;
}
.audio.green-audio-player .volume .volume-controls .slider .progress .pin {
  left: -5px;
  top: -8px;
}
.total-time {
  font-size: 14px;
  width: 40px;
}
.current-time {
  font-size: 14px;
  width: 40px;
}
.el-icon-video-play {
  transition: 1s all;
}
.el-icon-video-pause {
  transition: 1s all;
}
.el-icon-headset {
  cursor: pointer;
}
</style>
