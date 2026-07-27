<!-- 公告栏组件 -->
<template>
  <div class="notice-bar" @click="tipClick">
    <div ref="wrap" class="notice-bar__wrap">
      <el-tooltip :content="text" placement="bottom" effect="light">
        <div ref="content" class="notice-bar__content" :style="contentStyle">{{ text }}</div>
      </el-tooltip>
    </div>
  </div>
</template>

<script lang="ts">
import { Vue, Component, Prop } from "vue-property-decorator";

@Component({
  name: 'NoticeBar'
})
export default class NoticeBar extends Vue {
  @Prop({ type: String, default: '' }) private text;
  @Prop({ type: Number, default: 50 }) private speed;
  @Prop({ type: Number, default: 375 }) private defaultWidth;

  private contentStyle: Record<string, any> = { transitionDuration: '0s', transform: 'translateX(0px)' };
  private wrapWidth: any = 0;
  private contentWidth: any = 0;
  private time: any = 0;
  private timer: any = null;
  private convertSpeed: any = 1;

  private mounted () {
    // this.$nextTick(() => {
    //   this.init();
    // });
  }

  private init () {
    const  windowInnerWidth = window.innerWidth;
    const wrapOffsetWidth = (this.$refs.wrap as any).offsetWidth;
    const contentOffsetWidth = (this.$refs.content as any).offsetWidth;
    this.convertSpeed = windowInnerWidth / this.defaultWidth * this.speed;  // 根据分辨率转化成不同的速度
    this.wrapWidth = wrapOffsetWidth;
    this.contentWidth = contentOffsetWidth;
    this.startAnimate();
    this.timer = setInterval(() => this.startAnimate(), this.time * 1000);
    this.$once('hook:beforeDestroy', () => {
      clearInterval(this.timer);
      this.timer = null;
    })
  }

  private startAnimate () {
    this.contentStyle.transitionDuration = '0s';
    this.contentStyle.transform = 'translateX(' + this.wrapWidth + 'px)';
    this.time = (this.wrapWidth + this.contentWidth) / this.convertSpeed;
    setTimeout(() => {
      this.contentStyle.transitionDuration = this.time + 's';
      this.contentStyle.transform = 'translateX(-' + this.contentWidth + 'px)';
    }, 200);
  }

  private tipClick() {
    this.$emit('click')
  }
}
</script>

<style lang="less" scoped>
.notice-bar {
  position: relative;
  width: 100%;
  height: 30px;
  display: flex;
  align-items: center;
  .notice-bar__wrap {
    position: relative;
    display: flex;
    flex: 1;
    height: 100%;
    align-items: center;
    overflow: hidden;
    .notice-bar__content {
      position: absolute;
      white-space: nowrap;
      transition-timing-function: linear;
    }
    .notice-bar__content {
      width: 100%;
      margin-right: 30px;
      text-align: center;
      overflow: hidden;
      text-overflow:ellipsis;
      white-space: nowrap;
    }
  }
}
</style>
