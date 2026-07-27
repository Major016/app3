<template>
  <div class="layout full" style="overflow:auto;" v-watermark="watermarkConfig">
<!--    <keep-alive max="5">-->
<!--      <router-view/>-->
<!--    </keep-alive>-->
    <keep-alive>
      <router-view v-if="$route.meta.keepAlive"/>
    </keep-alive>
    <router-view v-if="!$route.meta.keepAlive"/>
  </div>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { State } from 'vuex-class';

@Component({
  components: {}
})
export default class DefalutLayout extends Vue {
  @State
  private userData: any;
  private watermarkConfig = {
    text:'',
    font:'14px PingFangSC-Ultralight, Hiragino Sans GB',
    textColor:'#d9d9d9',
    width : 350, //水印文字的水平间距
    height : 150,  //水印文字的高度间距（低于文字高度会被替代）
    extRotate : -30 //-90到0， 负数值，不包含-90
  }

  private created() {
    const realName = this.userData.realName || '';
    const handCode = this.userData.handCode || '';
    this.watermarkConfig.text = realName + handCode;
  }
}
</script>

<style lang='less'>
.special-case-message {
  display: flex;
  justify-content: center;
  align-items: flex-start;
  padding-top: 20vh;
  height: 70vh;
  width: 100%;
  position: relative;

  .special-case-content {
    font-size: 24px;
    font-weight: bold;
    color: #ff4d4f;
  }

  .return-button {
    position: absolute;
    top: 20px;
    right: 20px;
    padding: 8px 16px;
    background-color: #409eff;
    color: white;
    border-radius: 4px;
    cursor: pointer;
    font-size: 14px;
    border: none;

    &:hover {
      background-color: #0064bf;
    }
  }
}
</style>
