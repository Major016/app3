import Vue from "vue";
import Router from "vue-router";
import store from "~/store";
import NProgress from "nprogress";
import storeInit, { loginPath } from "~/core/bootstrap/store.init";
import SystemManageRoute from "~/router/system-manage.route";
import TrafficSettingRoute from "~/router/traffic-settings.route";
import OutsourceManageRoute from "~/router/outsource-manage.route";
import OutsourceCollectionRoute from "~/router/outsource-collection-manage.route";
import CancellationManagement from "~/router/cancellation-management.route";
import CoUrgingManagement from "~/router/co-urging-management.route";
const Login = () => import("~/pages/login.vue");
const LoginLoading = () => import("~/pages/loginLoding.vue");
const Examination = () => import("~/pages/examination/examination.vue");
const ExaminationBefore = () =>
  import("~/pages/examination/examination-before.vue");
const ExaminationResult = () =>
  import("~/pages/examination/examination-result.vue");
const NotFound = () => import("~/pages/not-found.vue");
const Dashboard = () => import("~/pages/dashboard.vue");
const Welcome = () => import("~/pages/welcome.vue");

import TelephoneCollectionManageRoute from "~/router/telephone-collection-manage.route";
import VisitCollectionManageRoute from "~/router/visit-collection-manage.route";
import LegalCollectionManageRoute from "~/router/legal-collection-manage.route";
import CaseImportRoute from "~/router/case-import.route";
import CustomerLitigationRoute from "~/router/customer-litigation.route";
import TempleteManage from "~/router/template-manage.route";
import ApprovalManage from "~/router/approval-manage.route";
import AssistManage from "~/router/assist-manage.route";
import CommonCasespoolManage from "~/router/common-casespool-manage.route";
import CaseVerifyManage from "~/router/case-verify-manage.route";
import LabelingStrategyConfig from "~/router/labeling-strategy-config.route";
import SynthesizeQuery from "~/router/synthesize-query.route";
import ReportManage from "~/router/report-manage.route";
import SmartCollection from "~/router/smart-collection.route";
import ResourceManage from "~/router/resouce-manage.route";
import AssistStay from "~/router/assist-stay.route";
import AssistFraud from "~/router/assist-fraud.route";
import OuterStay from "~/router/outer-stay.route";
import OuterSettle from "~/router/outer-settle.route";
import CarManagement from "./car-management.route";
import QueueManage from "~/router/queue-manage.route";
import LitigationManagement from "~/router/litigation-management.route";
import MediationBusinessManage from "~/router/mediation-business-manage.route";
import StrategicManage from "~/router/strategic-manage.route";
import WorkorderManage from "~/router/workorder-manage.route";
import CustomerGroupManagement from "~/router/customer-group-management.route";
import CollectionWorkbench from "~/router/collection-workbench.route";
import MediationWorkbench from "~/router/mediation-workbench.route";
import DivisionManage from "~/router/division-manage.route";
import TelCollectionManage from "~/router/tel-collection-manage.route";
import StopCollectionManage from "~/router/stop-collection-manage.route";
import SystemMonitoring from "~/router/system-monitoring.route";
import IntegratedManagement from "~/router/integrated-management.route";
import PersonManagement from "~/router/person-management.route";

import MessageNotice from "~/router/message-notice.route";
import PortraitCharacteristics from "~/router/portrait-characteristics.route"; //客户画像

const vm = new Vue();

export const LOGIN_PAGE_NAME = "登录页";

NProgress.configure({ showSpinner: false });

//2018-09-26 催收执行页测试路由，用完删除
const CollectionExecution = () =>
  import("~/pages/collection-execution/collection-execution.vue");

Vue.use(Router);

// 生成路由配置
const routes = [
  {
    path: "/",
    name: "login",
    component: Login
  },
  {
    path: "/loginLoading",
    name: "loginLoading", //人脸识别回调页
    component: LoginLoading
  },
  {
    path: "/examination",
    name: "examination", //考试页面
    component: Examination
  },
  {
    path: "/examination-before",
    name: "examination-before", //考试之前的过渡页面
    component: ExaminationBefore
  },
  {
    path: "/examination-result",
    name: "examination-result", //考试结果页
    component: ExaminationResult
  },
  {
    path: "/wanyinmediation",
    name: "login",
    component: Login
  },
  {
    path: "/shuyuanmediation",
    name: "login",
    component: Login
  },
  {
    path: "/welcome",
    name: "welcome",
    component: Welcome
  },
  {
    path: "/dashboard",
    name: "dashboard",
    component: Dashboard,
    meta: { traceName: "我的主页/驾驶舱" }
  },
  {
    path: "/collection-execution/:debt?",
    name: "collection-execution",
    component: CollectionExecution,
    props: true
  },
  ...IntegratedManagement, // 数禾 - 综合管理
  ...SystemMonitoring, // 数禾 - 系统监控
  ...StopCollectionManage, // 数禾 - 停催管理
  ...LabelingStrategyConfig,
  ...CaseVerifyManage,
  ...CommonCasespoolManage,
  ...CaseImportRoute,
  ...CustomerLitigationRoute,
  ...SystemManageRoute,
  ...OutsourceManageRoute,
  ...OutsourceCollectionRoute,
  ...CancellationManagement,
  ...CoUrgingManagement,
  ...TelephoneCollectionManageRoute,
  ...LegalCollectionManageRoute,
  ...VisitCollectionManageRoute,
  ...TempleteManage,
  ...ApprovalManage, // 数禾 - 审批管理
  ...WorkorderManage, // 数禾 - 工单管理
  ...AssistManage,
  ...SynthesizeQuery,
  ...ReportManage,
  ...SmartCollection,
  ...ResourceManage,
  ...AssistStay,
  ...AssistFraud,
  ...OuterStay,
  ...OuterSettle,
  ...CarManagement,
  ...CustomerGroupManagement,
  ...QueueManage,
  ...LitigationManagement,
  ...StrategicManage,
  ...CollectionWorkbench,
  ...MediationWorkbench,
  ...DivisionManage,
  ...TelCollectionManage,
  ...MessageNotice, // 数禾 - 系统广播
  ...TrafficSettingRoute,
  ...PortraitCharacteristics, //客户画像
  ...PersonManagement, //人员管理
  ...MediationBusinessManage,
  // 有路由在这里添加
  {
    path: "*",
    name: "not-found",
    component: NotFound
  }
];

const originalPush: any = Router.prototype.push;
const originalReplace: any = Router.prototype.replace;

Router.prototype.push = function push(location) {
  return originalPush.call(this, location).catch(err => err);
};

Router.prototype.replace = function replace(location) {
  return originalReplace.call(this, location).catch(err => err);
};

// 生成路由实体
const router = new Router({
  base: loginPath,
  mode: "history",
  routes
});

router.openCaseDetail = (caseId, detailOptions) => {
  store.dispatch("collection-execution/setCollectionData", {
    caseId,
    detailOptions
  });

  store.commit("call-center/updateCallId", "");
  // 打开催收执行页面
  return router.push("/collection-execution");
};

router.beforeEach(async (to, from, next) => {
  NProgress.start();
  if (
    to.path === loginPath ||
    to.path === "/" ||
    to.path === "/wanyinmediation" ||
    to.path === "/shuyuanmediation" ||
    to.path === "/loginLoading"
  ) {
    if ((window as any)?.AoChuang && store.state.aochuangLogin) {
      store.commit("updateAochuangLogin", false);
      console.log("AoChuang.logout() 退出");
      (window as any).AoChuang?.logout?.().catch(() => {});
    }
    (window as any).AoChuang?.removeClientHandle?.();
    if ((window as any).rcrai) {
      console.log("rarai logout~");
      (window as any).rcrai("logout");
    } else {
      console.log("rcrai 不存在~");
    }
    await store.dispatch("clearUserLoginData");
  }

  if (!store.state.ready) {
    await storeInit({
      store,
      router
    });
  }

  const decryptName = [
    "collection-workbench",
    "history-workbench",
    "mediation-workbench"
  ];

  if (to.params?.id && decryptName.includes(to.name as any)) {
    // 解密caseNumber
    to.params.id = vm.$common.Decrypt(
      vm.$common.Decrypt(vm.$common.Encrypt(to.params.id))
    );
  }

  trace(to);

  NProgress.done();
  next();
});

/**
 * 路由解析守卫
 * 权限检测
 */
router.beforeResolve(({ matched, path }, from, next) => {
  const component = getComponent(matched);
  if (
    path !== "/" &&
    path !== loginPath &&
    path !== "/loginLoading" &&
    path !== "/examination" &&
    path !== "/examination-before" &&
    path !== "/examination-result"
  ) {
    if (!store.state.userToken) {
      console.log("store", store);
      if (path === "/wanyinmediation") {
        next();
      } else if (path.startsWith("/wanyinmediation")) {
        next("/wanyinmediation");
      } else if (path === "/shuyuanmediation") {
        next()
      } else if (path.startsWith("/shuyuanmediation")) {
        next("/shuyuanmediation");
      } else if (path === "/loginLoading") {
        next("/loginLoading");
      } else if (path === "/examination") {
        next("/examination");
      } else if (path === "/examination-before") {
        next("/examination-before");
      } else if (path === "/examination-result") {
        next("/examination-result");
      } else {
        next("/");
      }
    } else {
      if (authCheck(component)) {
        next("/404");
      } else {
        next();
      }
    }
  } else {
    next();
  }
});

/**
 * 路由后置守卫
 * 布局检测
 */
router.afterEach((to, from) => {
  //  布局检测
  layoutCheck(to.matched);
});

function authCheck(component = {}) {
  const auth = component["$auth"];
  if (auth) {
    const menuResource = Array.isArray(store.state.menuResource)
      ? store.state.menuResource
      : [];
    const someCallback = x =>
      Number.parseInt(x.id) === Number.parseInt(auth) || auth < 0;
    const result = menuResource.some(someCallback);
    return !result;
  } else {
    return false;
  }
}

// 布局监测
function layoutCheck(matched) {
  const component = getComponent(matched);
  if (component) {
    const targetLayout = component["$layout"] || "default";
    if (store.state.layout !== targetLayout) {
      store.commit("updateLayout", targetLayout);
    }
  }
}

function getComponent(matched) {
  if (matched && matched.length > 0) {
    const [{ components }] = matched;
    return components.default;
  }
}

/**
 * 埋点记录
 */
function trace(toPath) {
  const win: any = window;
  // 登录页面
  if (toPath.path === "/" || toPath.path === loginPath) {
    traceAction("", LOGIN_PAGE_NAME);
    return;
  }
  const user = store.state.userData;
  if (user) {
    const uid = user.id;
    // 优先取路由里配置的 meta traceName 值
    if (toPath.meta?.traceName) {
      traceAction(uid, toPath.meta?.traceName);
      return;
    }
    // 常规目录埋点
    const menuList = store.state.menuResource;
    const childRoute = menuList.find(el => toPath.path === el.url);
    const parentRoute = menuList.find(
      el => Number(childRoute?.parent) === Number(el.id)
    );
    const pageName =
      parentRoute && childRoute
        ? `${parentRoute?.name}/${childRoute?.name}`
        : "unknown";
    traceAction(user.id, pageName);
  }
}

/**
 * 埋点动作
 */
function traceAction(uid, pageName) {
  const win: any = window;
  const isLoginPage = pageName === LOGIN_PAGE_NAME;
  const oldBizConfigs = win["o_trace_w_$BizConfigs"] || {};

  win["o_trace_w_$BizConfigs"] = {
    ...(isLoginPage ? {} : oldBizConfigs),
    uid,
    pageName
  };
}

export default router;
