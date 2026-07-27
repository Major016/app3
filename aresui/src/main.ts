import Vue from 'vue'
import App from './App.vue'
import store from './store'
import router from './router'
import bootstrap from '~/core/bootstrap'
import mixins from '~/core/mixins'
import { registerComponent } from "~/extension/global-register"
import "~/extension/directives"
import initSentry from '~/utils/sentry.services';
import initArms from '~/utils/arms.service';
import { StorageService } from './utils/storage.service'
import 'hacktimer/HackTimer.min.js'; // FIXED: 处理定时器在浏览器最小化时降频问题
import TraceSdk from '@shuhejs/tracesdk'
import { logReport } from './utils/logReport'

// 初始化 TraceSdk
if (typeof window !== 'undefined') {
  const traceSdkIns = new TraceSdk('aresui', 'ares', false, true);
  traceSdkIns.init();
  // @ts-ignore
  window.$$TraceSdk = TraceSdk;  // 挂载到 window
  window.$logReport = logReport;     // 挂载公共日志方法
}

async function startUp() {
  // 启动主体业务逻辑
  await bootstrap({ store, router });

  // 生成提示信息
  Vue.config.productionTip = false;

  mixins({Vue, store});

  registerComponent(Vue);

  if (process.env.NODE_ENV !== "development") {
    initSentry(Vue, router);
  }

  // 初始化 ARMS
  initArms();

  StorageService.setItem("env", process.env.NODE_ENV || 'prod', StorageService.session);
  const vueInstance = new Vue({
    router,
    store,
    render: h => h(App)
  }).$mount("#app")
  // throw('sentry test error!!!');
}


// 打印版本发布信息
if (process.env.BUILD_TIME) {
  console.log('当前环境:' + process.env.BUILD_ENV)
  console.log('版本发布时间:' + process.env.BUILD_TIME)
}

// 应用程序启动
startUp()

