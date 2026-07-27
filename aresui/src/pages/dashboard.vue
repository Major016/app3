<!-- 驾驶舱 -->
<template>
  <section class="ifram-content">
    <divine-call />
    <fragment v-if="urlList.length">
      <iframe v-for="(item, index) in urlList" :src="item" frameborder="0" width="100%" class="ifram-item" :key="index"></iframe>
    </fragment>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { State, namespace } from 'vuex-class';
import { SoftphoneService } from '~/services/common-service/softphone.service';
import { Auth, Layout, Dependencies } from "~/core/decorator";
import { DashboardService } from "~/services/home/dashboard.service";
import DivineCall from "~/pages/divine-call.vue";
import { VeRing } from "v-charts";
import { StorageService } from "~/utils/storage.service";
@Layout("workspace")
@Component({
  components: {
    DivineCall
  }
})
export default class Dashboard extends Vue {
  @Dependencies(DashboardService) private dashboardService: DashboardService;
  @Dependencies(SoftphoneService) private softphoneService: SoftphoneService;

  @State private userData: any;

  private urlList = [];
  private timer: any = null;

  private created() {
    const env = StorageService.getItem("env", StorageService.session);
    console.log('created的时候env', env, env !== 'development')
    if (env !== 'development') {
      this.dashboardService.getUrlList({ baseUrl: window.location.origin }).subscribe(res => {
        if (Object.prototype.toString.call(res) === "[object Array]") {
          this.urlList = res;
          this.removeThreePoints();
        }
      }, err => console.log(err))
    }
    // this.initRcrai();
  }

  private mounted() {
    const timer = setTimeout(() => {
      if (this.timer) {
        clearInterval(this.timer);
      }
      clearTimeout(timer);
    }, 90000)
  }

  private removeThreePoints() {
    this.timer = setInterval(() => {
      const iframeDocument: any = document.getElementsByTagName('iframe')[0];
      if (iframeDocument) {
        const navigationBar = iframeDocument.contentDocument?.getElementsByClassName('row-flex-center jc-end br-2 gd-color-bg-card gd-absolute gd-shadow-dark-bottom gd-show-hover _tool5');
        // const navigationBar = iframeDocument.contentDocument?.getElementsByClassName('work-container row col-span end-span');
        if (navigationBar) {
          for (const [key, element] of Object.entries(navigationBar)) {
            (element as any).lastChild.style.display = 'none';
          }
        }
      }
    }, 50)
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
      window.$logReport(`HTTP rcrai init at dashboard ${params}`);
      (window as any).rcrai('init', params);
    } else if (this.userData.callAssistInfo.message) {
      this.$notify.error(this.userData.callAssistInfo.message)
    }
  }

  private beforeDestroy() {
    if (this.timer) {
      clearInterval(this.timer);
    }
  }
}
</script>

<style lang="less" scoped>
.ifram-content {
  min-height: 700px;
  flex-grow: 1;
  .ifram-item {
    height: 100%;
  }
}
</style>
