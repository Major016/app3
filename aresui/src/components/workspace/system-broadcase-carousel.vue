<!-- 系统通知轮播 -->
<template>
  <el-carousel class="carousel" height="200px" direction="vertical" :autoplay="true" :interval="30000" indicator-position="none">
    <el-carousel-item v-for="item in systemNoticeData" :key="item.id" class="carousel-item">
      <!-- <div class="message-notice">{{item.noticeContent}}</div> -->
      <notice-bar :text="item.noticeContent" />
    </el-carousel-item>
    <i class="el-icon-close close-btn" @click="updateSystemNoticeData([])"></i>
  </el-carousel>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { State, Mutation, Action, namespace } from "vuex-class";
import NoticeBar from './noticeBar.vue';
const workspaceModule = namespace("workspace");

@Component({
  components: { NoticeBar }
})
export default class SystemBroadcastCarousel extends Vue {
  @workspaceModule.State private systemNoticeData;
  @workspaceModule.Mutation private updateSystemNoticeData;
}
</script>

<style lang="less" scoped>
.carousel {
  background: #84D5F9;
  color:red;
  width: 100%;
  position: relative;
  // .carousel-item {
    // text-align: center;
    // line-height: 30px;
    // overflow: hidden;
    // .message-notice {
      // padding-right: 50%;
      // margin-right: 30px;
      // overflow: hidden;
      // text-overflow:ellipsis;
      // white-space: nowrap;
    // }
  // }
  .close-btn {
    position: absolute;
    right: 10px;
    margin: auto;
    line-height: 30px;
    cursor: pointer;
    z-index: 999;
  }
}
</style>

<style>
.carousel .el-carousel__container {
  height: 30px !important;
}
</style>
