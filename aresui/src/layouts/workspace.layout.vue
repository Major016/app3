<template>
  <el-container style="height: 100%;">
    <el-header style="height: 30px; padding: 0;" v-show="systemNoticeData.length !== 0">
      <system-broadcast-carousel></system-broadcast-carousel>
    </el-header>
    <el-container>
      <work-menu class="work-menu" v-if="hasMenu"></work-menu>
      <div class="col-span col rightHeight" style="padding: 0;" v-watermark="watermarkConfig">
        <work-header class="work-header" :hasNav="hasNav" />
        <transition name="fade-transform" mode="out-in">
          <keep-alive max="5">
            <router-view v-if="$route.meta.keepAlive"/>
          </keep-alive>
        </transition>
        <transition name="fade-transform" mode="out-in">
          <router-view v-if="!$route.meta.keepAlive"/>
        </transition>
      </div>
    </el-container>
    <case-back class="case-back"></case-back>
    <div  v-if="tenantCode === 'shuhe'">
         <manual-payment-deduction ></manual-payment-deduction>
    </div>
  </el-container>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { State, namespace } from "vuex-class";
import { Watch } from "vue-property-decorator";
import WorkHeader from "~/components/workspace/work-header.vue";
import WorkMenu from "~/components/workspace/work-menu.vue";
import SystemBroadcastCarousel from "~/components/workspace/system-broadcase-carousel.vue";
import ManualPaymentDeduction from "~/components/workspace/manual-payment-deduction.vue";
import CaseBack from "~/components/case-back/case-back.vue";
import { CommonService } from "~/utils/common.service"

const workspaceModule = namespace("workspace");

@Component({
  components: {
    WorkHeader,
    WorkMenu,
    SystemBroadcastCarousel,
    CaseBack,
    ManualPaymentDeduction
  }
})
export default class WorkSpaceLayout extends Vue {
  @workspaceModule.State private systemNoticeData;

  @State private userData;

  private get tenantCode() {
    return this.userData?.selectTenant?.tenantCode;
  }


  private watermarkConfig = {
    text:'',
    font:"14px PingFangSC-Ultralight, Hiragino Sans GB",
    textColor:'#d9d9d9',
    width : 350, //水印文字的水平间距
    height : 150,  //水印文字的高度间距（低于文字高度会被替代）
    extRotate : -30 //-90到0， 负数值，不包含-90
  }
  private showNoticeCarousel = false;

  private get hasMenu() {
    return this.$route.name !== 'collection-workbench' && this.$route.name !== 'loadingPage' && this.$route.name !== 'history-workbench' && this.$route.name !== 'mediation-workbench'
  }

  private get hasNav() {
    return this.$route.name !== 'collection-workbench' && this.$route.name !== 'loadingPage' && this.$route.name !== 'history-workbench' && this.$route.name !== 'mediation-workbench'
  }

  private created() {
    this.watermarkConfig.text = this.userData.realName + this.userData.handCode;
    CommonService.updateTenantImageAndTitle(this.userData?.selectTenant?.tenantCode)
  }
}
</script>

<style lang="less" scoped>
.el-card__body {
  padding: 0 !important;
}

.case-back {
  position: fixed;
  right: 1%;
  z-index: 999999;
}
@media screen and (max-width: 1440px) {
  .case-back {
    top: 20%;
  }
}
@media screen and (min-width: 1440px) {
  .case-back {
    top: 15%;
  }
}
</style>
